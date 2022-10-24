#export PGDATABASE = gis
#current_date:=$(shell date '+%Y%m%d')

all: pbf-downloader osrm-preprocessor

pbf-downloader:
	docker build modules/pbf-downloader -t nexus.kontur.io:8085/konturdev/pbf-downloader:latest
	docker push nexus.kontur.io:8085/konturdev/pbf-downloader:latest

osrm-preprocessor:
	docker build modules/osrm-preprocessor -t nexus.kontur.io:8085/konturdev/osrm-preprocessor
	docker push nexus.kontur.io:8085/konturdev/osrm-preprocessor:latest

#only-isochrones: deploy/geocint/isochrone_tables db/function/build_isochrone

#deploy/geocint/isochrone_tables: db/table/osm_road_segments db/table/osm_road_segments_new db/index/osm_road_segments_new_seg_id_node_from_node_to_seg_geom_idx db/index/osm_road_segments_new_seg_geom_idx ## Make sure OpenStreetMap road graph for City Split Tool is ready.
#	touch $@
### db/table/osm_road_segments and related ones are used by others