delete
from spanning_tree
where point_id in
      (select i.id
       from user_points i,
            (select geom from user_points group by geom having count(*) > 1) as t
       where st_equals(i.geom, t.geom));


delete
from user_points
where id in
      (select i.id
       from user_points i,
            (select geom from user_points group by geom having count(*) > 1) as t
       where st_equals(i.geom, t.geom));

CREATE UNIQUE INDEX user_points_geom
  ON user_points (geom btree_geometry_ops);