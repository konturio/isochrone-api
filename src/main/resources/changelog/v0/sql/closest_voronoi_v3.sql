drop function if exists closest_voronoi;

create or replace function closest_voronoi(isochrone_id uuid)
  returns TABLE
  (
    geom     geometry,
    point_id uuid
  )
as
$$
begin
  return query
  with tree as (
                select distinct on (ST_FORCE2D(t.geom)) t.geom, st_z(t.geom) point_id --distinct by X,Y coordinates and use Z as point_id
                      from (select (ST_DumpPoints(x.geom)).geom geom --dump points of a triangle
                            from (select y.geom, ST_ZMin(y.geom) as min, ST_ZMax(y.geom) as max --find min/max Z per triangle
                                  from (select z.geom --remove st_dump.path
                                        from (select (ST_Dump(ST_ConstrainedDelaunayTriangles(ST_Collect(ST_MakePoint(ST_X(tst.geom),ST_Y(tst.geom),tst.point_index))))).geom as geom --create Delaunay triangulation for points using (X,Y, point_index) as coordinates
                                              from (select (st.geom).geom as geom, point_index --segments with point_index (remove st_dumppoints path)
                                                    from (select st_dumppoints(c.geom) as geom, point_index
                                                          from (select distinct on (ST_FORCE2D(t.geom)) ST_Segmentize(t.geom :: geography, 50) :: geometry geom, up.point_index --split spanning_tree segments by length (50)
                                                                from spanning_tree t, --select spanning tree segments
                                                                     user_points up
                                                                where t.point_id = up.id
                                                                  and t.point_id in
                                                                      (select u.id --find user points belonging to isochrone_id
                                                                       from user_points u,
                                                                            isochrones i
                                                                       where i.id = isochrone_id
                                                                         and u.profile = i.profile
                                                                         and u.reversed = i.reversed
                                                                        -- todo #7370 add mode (dist/time)
                                                                         and st_intersects(u.geom, i.points))
                                                                order by ST_FORCE2D(t.geom), st_zmax(t.geom)) as c
                                                          order by st_zmax(c.geom)) as st) as tst) as z) as y
                                  group by y.geom) as x
                            where x.min <> x.max) as t
      )

  select ST_Buffer(ST_Collect(p.geom), 0) as geom, up.id --join the results into bigger pieces (st_buffer)
  from (select t.point_id, ST_Collect(t.geom) as geom from tree t group by t.point_id) v, --select trees (per point_id)
       (select (ST_Dump(ST_VoronoiPolygons(ST_Collect(t.geom)))).geom as geom from tree as t) p, --build Voronoi polygons for all points in the ENTIRE tree
       user_points up
  where ST_Intersects(v.geom, p.geom) and up.point_index = v.point_id --intersections of the entire tree Voronoi's and subtrees (per point_id)
  group by up.id;

end;
$$
LANGUAGE plpgsql;