--liquibase formatted sql

--changeset US_71:add-calculation-mode-and-direction-to-isochrone runOnChange:true

ALTER TABLE isochrones
    ADD COLUMN IF NOT EXISTS calculation_mode text;
ALTER TABLE isochrones
    ADD COLUMN IF NOT EXISTS direction text;


DROP TABLE IF EXISTS osm_road_segments_calculation_queue;

CREATE TABLE osm_road_segments_calculation_queue
(
    seg_id    bigint,
    node_from bigint,
    node_to   bigint,
    seg_geom  geometry,
    seg_point geometry,
    point_id  uuid
);

create index osm_road_segments_calculation_queue_point_id_seg_geom_idx
    on osm_road_segments_calculation_queue (point_id, seg_geom);

create index osm_road_segments_calculation_queue_nodes_point_idx
    on osm_road_segments_calculation_queue (node_from, node_to, point_id);