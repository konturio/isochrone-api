# OSRM related modules

There are a few things that have to be run before OSRM backend can be started:
1. AOI (area of interest) PBF file should be downloaded
2. PBF file should be pre-processed by OSRM creating a few files required for OSRM backend

## pbf-downloader

A simple image that downloads the PBF image. Three environment variables must be set:
- ```SOURCE_URL``` - source URL (.torrent file may be used)
- ```PBF_DIR``` - target directory
- ```PBF_FILE``` - target file name

The image uses a temporary file in ```PBF_DIR``` and moves it to ```PBF_FILE``` only once the download is completed. Lock file (```$PBF_DIR/$PBF_FILE.lock```) is created before the move happens and is removed afterwards.

## osrm-preprocessor

Performs the OSRM pre-processing. The following environment variables are required:
- ```PBF_DIR``` - source dir containing the PBF file
- ```PBF_FILE``` - source PBF file to process
- ```OUT_DIR``` - output dir
- ```THREADS``` - number of threads to use
- ```PROFILE``` - .lua profile to be used for pre-processing (see in .```/osrm-preprocessor/profiles```), i.e. ```car.lua```

```PBF_DIR``` and ```OUT_DIR``` may be set to different paths - so that different PVC can be used in k8s env. For instance, PVC 1 (```PBF_DIR```) can be shared with ```pbf-downloader``` container and PVC 2 (```OUT_DIR```) can be shared with OSRM Backend container.

This image also uses two lock files:
- If ```$PBF_DIR/$PBF_FILE.lock``` file exists - it fails (exit 1) without even starting osrm preprocessing
- If preprocessing succeeds - ```$OUT_DIR/aoi.osrm.preprocessed``` is created