delete
from isochrone_voronoi
where isochrone_id in
      (select i.id
       from isochrones i,
            (select points from isochrones group by points having count(*) > 1) as t
       where st_equals(i.points, t.points));

delete
from isochrone_areas
where isochrone_id in
      (select i.id
       from isochrones i,
            (select points from isochrones group by points having count(*) > 1) as t
       where st_equals(i.points, t.points));


delete
from isochrones
where id in
      (select i.id
       from isochrones i,
            (select points from isochrones group by points having count(*) > 1) as t
       where st_equals(i.points, t.points));



CREATE UNIQUE INDEX isochrones_points_shape
  ON isochrones (points btree_geometry_ops, shape btree_geometry_ops)
  WHERE shape IS NOT NULL;

CREATE UNIQUE INDEX isochrones_points
  ON isochrones (points btree_geometry_ops)
  WHERE shape IS NULL;