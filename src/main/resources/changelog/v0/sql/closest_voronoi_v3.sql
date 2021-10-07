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
  with tree as (select r.geom, st_z(r.geom) point_id
                from (select distinct on (ST_FORCE2D(t.geom)) t.geom
                      from (select (ST_DumpPoints(x.geom)).geom geom
                            from (select y.geom, min(st_z(y.point)) as min, max(st_z(y.point)) as max
                                  from (select z.geom, (ST_DumpPoints(z.geom)).geom as point
                                        from (select (ST_Dump(ST_ConstrainedDelaunayTriangles(ST_Collect(ST_MakePoint(ST_X(tst.geom),ST_Y(tst.geom),tst.point_index))))).geom as geom
                                              from (select (st.geom).geom as geom, point_index
                                                    from (select st_dumppoints(c.geom) as geom, point_index
                                                          from (select distinct on (ST_FORCE2D(t.geom)) ST_Segmentize(t.geom :: geography, 50) :: geometry geom, up.point_index
                                                                from spanning_tree t,
                                                                     user_points up
                                                                where t.point_id = up.id
                                                                  and t.point_id in
                                                                      (select u.id
                                                                       from user_points u,
                                                                            isochrones i
                                                                       where i.id = isochrone_id
                                                                         and u.profile = i.profile --todo test
                                                                         and u.reversed = i.reversed --todo test
                                                                        -- todo #7370 add mode (dist/time)
                                                                         and st_intersects(u.geom, i.points))
                                                                order by ST_FORCE2D(t.geom), st_zmax(t.geom)) as c
                                                          order by st_zmax(c.geom)) as st) as tst) as z) as y
                                  group by y.geom) as x
                            where x.min <> x.max) as t
                      group by t.geom) as r)

  select ST_Buffer(ST_Collect(p.geom), 0) as geom, up.id
  from (select t.point_id, ST_Collect(t.geom) as geom from tree t group by t.point_id) v,
       (select (ST_Dump(ST_VoronoiPolygons(ST_Collect(t.geom)))).geom as geom from tree as t) p,
       user_points up
  where ST_Intersects(v.geom, p.geom) and up.point_index = v.point_id
  group by up.id;

end;
$$
LANGUAGE plpgsql;