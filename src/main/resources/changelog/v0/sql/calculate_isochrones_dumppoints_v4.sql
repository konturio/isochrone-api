DROP FUNCTION IF EXISTS calculate_isochrones_dumppoints;

CREATE OR REPLACE FUNCTION calculate_isochrones_dumppoints(IN pointid uuid[],
                                                           IN accuracy INT,
                                                           IN time_limit INT DEFAULT 2 * 60 * 60,
                                                           IN isochrone_interval INT DEFAULT 5 * 60)
    RETURNS TABLE(
                     min INT,
                     geom geometry
                 )
AS
$body$
DECLARE
    extra_radius integer := 3000;
BEGIN
    RETURN QUERY
        with delaunay_triangles as (
            select
                ST_ZMin(z.geom) as tmin,
                ST_ZMax(z.geom) as tmax,
                z.geom
            from
                (select (ST_Dump(ST_ConstrainedDelaunayTriangles(ST_Collect(tst.geom order by tst.geom)))).geom geom
                 from (select (st.geom).geom as geom
                       from (select st_dumppoints(c.geom) as geom
                             from (select distinct on (ST_FORCE2D(t.geom)) ST_Segmentize(t.geom::geography, accuracy)::geometry as geom
                                   from spanning_tree t
                                   where point_id = ANY(pointid)
                                   order by ST_FORCE2D(t.geom), st_zmax(t.geom)) as c
                             order by st_zmax(c.geom)) as st) as tst) as z
            where ST_Perimeter(z.geom) < extra_radius
        )
        select
                (isochrone_number * isochrone_interval) / 60 as min,
            ST_ChaikinSmoothing(
                    ST_CollectionExtract(
                            ST_Union(
                                    ST_ConvexHull(
                                            ST_LocateBetweenElevations(
                                                    ST_Boundary(t.geom),
                                                    (isochrone_number - 1) * isochrone_interval,
                                                    isochrone_number * isochrone_interval
                                                )
                                        )
                                ), 3
                        )
                ) as geom
        from
            generate_series(1, ceil(time_limit / isochrone_interval)::integer) isochrone_number
                join lateral (select *
                              from
                                  delaunay_triangles
                              where
                                      tmin <= isochrone_number * isochrone_interval
                                and tmax >= (isochrone_number - 1) * isochrone_interval
                ) t on true
        group by 1;
END;
$body$
LANGUAGE plpgsql;
