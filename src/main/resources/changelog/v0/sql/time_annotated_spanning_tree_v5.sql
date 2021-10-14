drop function if exists time_annotated_spanning_tree;

create or replace function time_annotated_spanning_tree(start_geom geometry,
                                                        max_speed float default 1.4,
                                                        time_limit float default 2 * 60 * 60,
                                                        reversed boolean default false,
                                                        extra_radius float default 3000
)
  returns TABLE
  (
    geom geometry
  )
language plpgsql
as
$$
declare
    possible_area geometry;
    start_node_id bigint;
    source_pgr_column text;
    target_pgr_column text;
begin
    -- choose source/target column for pgrouting depending on 'reversed'
    if (reversed) then
        source_pgr_column = 'node_from';
        target_pgr_column = 'node_to';
    else
        source_pgr_column = 'node_to';
        target_pgr_column = 'node_from';
    end if;

    possible_area = ST_Buffer(start_geom::geography, greatest(time_limit * max_speed, extra_radius))::geometry;
    start_node_id = (
        select
            node_from
        from
            osm_road_segments
        where
              walk_time is not null
          and ST_Intersects(seg_geom, possible_area)
        order by start_geom <-> seg_geom
        limit 1
    );
    if (start_node_id is null) then
        return;
    end if;

    time_limit = 1.1 * time_limit;
    return query
        with
            virtualTree as materialized (
                select * from osm_road_segments where walk_time is not null and ST_Intersects(seg_geom, possible_area)
            ),
            drivingDistance as (
              select edge, node, agg_cost, seg_id, node_from, node_to, seg_geom, length, walk_time
              from lateral (
                       select edge, node, agg_cost
                       from pgr_drivingDistance(
                              'select seg_id as id, ' || source_pgr_column || ' as source, ' ||
                              target_pgr_column || ' as target,' ||
                              ' walk_time as cost, walk_time as reverse_cost' ||
                              ' from osm_road_segments where walk_time is not null and ST_Intersects(seg_geom, ''' ||
                              ST_AsEWKT(possible_area) || '''::geometry)',
                              array [start_node_id] :: bigint [],
                              time_limit,
                              false,
                              true
                                ) d
                       ) d
                     join osm_road_segments z on z.seg_id = d.edge
          )
        select
            g.geom::geometry
        from
            (
                select
                    ST_SetSRID(
                            ST_MakeLine(
                                    ST_MakePoint(
                                            ST_X(ST_StartPoint(seg_geom)),
                                            ST_Y(ST_StartPoint(seg_geom)),
                                            case
                                                when node_from = node
                                                    then
                                                    agg_cost
                                                else
                                                    agg_cost - walk_time
                                                end
                                        ),
                                    ST_MakePoint(
                                            ST_X(ST_EndPoint(seg_geom)),
                                            ST_Y(ST_EndPoint(seg_geom)),
                                            case
                                                when node_from = node
                                                    then
                                                    agg_cost - walk_time
                                                else
                                                    agg_cost
                                                end
                                        )
                                ),
                            4326
                        ) as geom
                from
                    (
                        select *
                        from
                            drivingDistance
                        union all
                        (
                            select
                                tree.seg_id               as edge,
                                m2.node,
                                m2.agg_cost,
                                tree.seg_id,
                                tree.node_from,
                                tree.node_to,
                                tree.seg_geom,
                                tree.length,
                                m2.agg_cost - m3.agg_cost as walk_time
                            from
                                virtualTree tree
                                    left join drivingDistance m1
                                              on tree.seg_id = m1.seg_id
                                    join drivingDistance m2
                                         on tree.node_from = m2.node
                                    join drivingDistance m3
                                         on tree.node_to = m3.node
                            where
                                m1.seg_id is null
                        )
                    ) as t
            ) as g
        where
            g.geom is not null;
end;
$$;