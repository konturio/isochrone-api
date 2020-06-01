--liquibase formatted sql

--changeset US_71:spanning-tree-edge-calculation-function runOnChange:true

-- drop function if exists spanning_tree_edge_calculation;
drop function if exists spanning_tree_edge_geometry;


create or replace function spanning_tree_edge_geometry(line geometry, end_distance float)
    returns geometry
    language sql
as
$$
select ST_SetSRID(
        ST_MakeLine(
                ST_MakePoint(
                        ST_X(ST_StartPoint(line)),
                        ST_Y(ST_StartPoint(line)),
                        end_distance - st_length(line, true)
                    ),
                ST_MakePoint(
                        ST_X(ST_EndPoint(line)),
                        ST_Y(ST_EndPoint(line)),
                        end_distance
                    )
            ),
        4326
    ) as geom
$$;

create or replace function spanning_tree_edge_geometry(start_point geometry,
                                                          end_point geometry,
                                                          start_distance float,
                                                          total_distance float)
    returns geometry
    language sql
as
$$
select ST_SetSRID(
        ST_MakeLine(
                ST_MakePoint(
                        ST_X(start_point),
                        ST_Y(start_point),
                        start_distance
                    ),
                ST_MakePoint(
                        ST_X(end_point),
                        ST_Y(end_point),
                        total_distance
                    )
            ),
        4326
    ) as geom

$$;

-- create or replace function spanning_tree_edge_calculation(start_point_id bigint,
--                                                           end_point_id bigint,
--                                                           start_distance float,
--                                                           total_distance float)
--     returns table
--             (
--                 geom geometry
--             )
--     language plpgsql
-- as
-- $$
-- begin
--     return query
--         select ST_SetSRID(
--                 ST_MakeLine(
--                         ST_MakePoint(
--                                 ST_X(ST_StartPoint(seg_geom)),
--                                 ST_Y(ST_StartPoint(seg_geom)),
--                                 start_distance
--                             ),
--                         ST_MakePoint(
--                                 ST_X(ST_EndPoint(seg_geom)),
--                                 ST_Y(ST_EndPoint(seg_geom)),
--                                 total_distance
--                             )
--                     ),
--                 4326
--             ) as geom
--         from osm_road_segments_calculation_queue
--         where node_from = start_point_id
--           and node_to = end_point_id;
-- end
-- $$;

