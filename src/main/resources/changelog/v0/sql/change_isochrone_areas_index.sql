drop index isochrone_areas_geom_isochrone_id_idx;

create index isochrone_areas_isochrone_id_min_idx
    on isochrone_areas (isochrone_id, min);