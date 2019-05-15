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
  with tree as (select tst.geom, st_centroid(tst.geom) as center, tst.point_id
                from (select c.geom, c.point_id
                      from (select distinct on (ST_FORCE2D(t.geom)) t.geom, t.point_id
                            from spanning_tree t
                            where t.point_id in
                                  (select u.id
                                   from user_points u,
                                        isochrones i
                                   where i.id = isochrone_id
                                     and st_intersects(u.geom, i.points))
                            order by ST_FORCE2D(t.geom), st_zmax(t.geom)) as c
                      order by st_zmax(c.geom)) as tst)

  select ST_Buffer(ST_Collect(p.geom), 0) as geom, v.point_id
  from (select (ST_Dump(ST_VoronoiPolygons(ST_Collect(center)))).geom as geom from tree) p,
       (select t.point_id, ST_Collect(t.center) as geom from tree t group by t.point_id) v
  where ST_Intersects(p.geom, v.geom)
  group by v.point_id;
end;
$$
LANGUAGE plpgsql;
