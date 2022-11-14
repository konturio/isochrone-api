#use this for local builds

all: pbf-downloader osrm-preprocessor

pbf-downloader:
	docker build modules/pbf-downloader -t nexus.kontur.io:8085/konturdev/pbf-downloader:latest
	docker push nexus.kontur.io:8085/konturdev/pbf-downloader:latest

osrm-preprocessor:
	docker build modules/osrm-preprocessor -t nexus.kontur.io:8085/konturdev/osrm-preprocessor
	docker push nexus.kontur.io:8085/konturdev/osrm-preprocessor:latest