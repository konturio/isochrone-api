drop function if exists time_annotated_spanning_tree_osrm;

create or replace function time_annotated_spanning_tree_osrm(
    start_geom geometry, -- start geometry
    max_speed float, -- maximum speed in mps
    time_limit float, -- time limit in seconds
    profile iso_profile, -- isochrone profile
    reversed boolean default false -- calculate reversed routes
)
    returns TABLE
            (
                geom geometry
            )
    language plpgsql
as
$$
declare
    start_node_id bigint;
    start_point   geometry;
    max_area      geometry;
    cost_column   text;
begin
    -- calculate the maximum possible area
    max_area = ST_Buffer(ST_PointOnSurface(start_geom)::geography, max_speed * time_limit)::geometry;

    -- choose id and geom of the nearest node in roads
    select (array [node_from, node_to])[p.path[1]], p.geom
    from (select *
          from osm_road_segments
          where ST_Intersects(seg_geom, max_area)
          and case
            when profile = 'foot'::iso_profile then walk_time
            else drive_time end
            is not null
          order by start_geom <-> seg_geom
         ) s,
         ST_DumpPoints(s.seg_geom) p
    order by start_geom <-> p.geom
    limit 1
    into start_node_id, start_point;

    if start_node_id is null then
        raise exception 'Cannot find start_node_id for point %!', start_geom;
    end if;

    -- choose cost column for pgrouting by profile
    if profile = 'foot'::iso_profile then
        cost_column = 'walk_time';
    elsif profile in ('car', 'emergency', 'motorbike') then
        cost_column = 'drive_time';
    else
        raise exception 'Unknown OSRM Profile requested: %', profile;
    end if;

    return query
        -- get road segments in max_area
        with segments as materialized (
            select *
            from osm_road_segments s
            where ST_Intersects(seg_geom, max_area)
            and case
                when profile = 'foot'::iso_profile then walk_time
                else drive_time end
                is not null
        ),
             -- extract spanning tree with distances less then max_distance
             driving_distance as (
                 select d.node, s.seg_id, s.node_from, s.node_to, s.seg_geom
                 from pgr_drivingdistance('select seg_id as id, ' ||
                                          '       node_from as source, ' ||
                                          '       node_to as target, ' ||
                                          '       ' || cost_column || ' as cost, ' ||
                                          '       ' || cost_column || ' as reverse_cost' ||
                                          ' from osm_road_segments' ||
                                          ' where ' ||
                                          ' ST_Intersects(seg_geom, ''' ||
                                          max_area::text ||
                                          '''::geometry) ' ||
                                          'and ' || cost_column || ' is not null',
                                          array [start_node_id]::bigint[],
                                          time_limit * 1.1,
                                          false,
                                          true
                          ) d,
                      segments s
                 where d.edge = s.seg_id
             ),
             -- build spanning tree with extra edges
             spanning_tree as (
                 select seg_id, node_from, node_to, seg_geom
                 from driving_distance
                 union all
                 select t.seg_id, t.node_from, t.node_to, t.seg_geom
                 from segments t
                          left join driving_distance d1
                                    on d1.seg_id = t.seg_id
                          left join driving_distance d2
                                    on t.node_from = d2.node
                          left join driving_distance d3
                                    on t.node_to = d3.node
                 where d1.seg_id is null
                   and (d2.seg_id is not null or d3.seg_id is not null)
             ),
             -- extract nodes from spanning tree
             nodes as (
                 select distinct (array [node_from, node_to])[p.path[1]] "node_id",
                                 p.geom
                 from spanning_tree,
                      ST_DumpPoints(seg_geom) p
                 where p.geom is not null
                 order by p.geom
             ),
             -- calculate ETAs using OSRM tables
             etas as (
                 select coalesce(o1.eta, o2.eta) "eta", coalesce(o1.finish, o2.start) "geom"
                 from (
                          select array [start_point] "sources",
                                 array_agg(p.geom)   "destinations"
                          from nodes p
                      ) p
                          left join calculate_osrm_eta(sources, destinations, profile) o1
                                    on (not reversed)
                          left join calculate_osrm_eta(destinations, sources, profile) o2
                                    on (reversed)
                 where o1.finish is not null
                 or o2.start is not null
                 order by 2
             ),
             -- combine nodes with ETAs
             etas_node_id as (
                 select n.node_id, ST_PointZ(ST_X(node_4326), ST_Y(node_4326), e.eta, 4326) "geom"
                 from nodes n,
                      etas e,
                      ST_Transform(n.geom, 4326) "node_4326"
                 where n.geom = e.geom
             )
-- create time annotated spanning tree
select ST_MakeLine(e1.geom, e2.geom) as geom
from spanning_tree s,
     etas_node_id e1,
     etas_node_id e2
where s.node_from = e1.node_id
  and s.node_to = e2.node_id
  and e1.geom is not null
  and e2.geom is not null;
end;
$$;