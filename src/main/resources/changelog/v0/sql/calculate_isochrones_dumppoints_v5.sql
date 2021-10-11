drop function if exists calculate_isochrones_dumppoints;

create or replace function calculate_isochrones_dumppoints(
    pointid uuid[],
    time_limit float,
    isochrone_interval integer
)
    returns TABLE
            (
                min  int,
                geom geometry
            )
    language plpgsql
as
$$
BEGIN
    RETURN QUERY
        with virtual_tree as ( --distinct segments by X,Y and take the lowest Z (which is the time)
            select distinct on (ST_FORCE2D(t.geom)) t.geom
            from spanning_tree t
            where point_id = ANY(pointid)
            order by ST_FORCE2D(t.geom), ST_ZMin(t.geom)
        ),
            delaunay_triangles as (
                select (ST_Dump(ST_ConstrainedDelaunayTriangles(ST_Collect(ST_Transform(t.geom, 3857))))).geom
                from virtual_tree t
            ),
                 delaunay_minmax as (
                     select d.geom, ST_ZMin(d.geom) "minim", ST_ZMax(d.geom) "max"
                     from delaunay_triangles d
                 )
        select isochrone_number * isochrone_interval / 60 "min",
               (ST_Dump(ST_MakeValid(
                       ST_ChaikinSmoothing(
                               ST_CollectionExtract(
                                       ST_Union(
                                               ST_LocateBetweenElevations(
                                                       d.geom,
                                                       (isochrone_number - 1) * isochrone_interval,
                                                       isochrone_number * isochrone_interval
                                                   )
                                           ),
                                       3
                                   )
                           )
                   ))).geom                               "geom"
        from generate_series(1, ceil(time_limit / isochrone_interval)::integer) isochrone_number,
             lateral (
                 select t.geom
                 from delaunay_minmax t
                 where minim <= isochrone_number * isochrone_interval
                   and max >= (isochrone_number - 1) * isochrone_interval
                 ) d
        group by 1;
END;
$$