CREATE UNIQUE INDEX user_points_geom
  ON user_points (geom btree_geometry_ops);