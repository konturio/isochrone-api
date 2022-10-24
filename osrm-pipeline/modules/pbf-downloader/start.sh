#!/bin/sh

set -ex

if [ -z "${PBF_FILE}" ] || [ -z "${PBF_DIR}" ]
then
  echo PBF_FILE, PBF_DIR must be set
  exit 1
fi

PBF_FILE=${PBF_FILE}
PBF_DIR=${PBF_DIR}

SOURCE=https://download.geofabrik.de/europe/slovakia-latest.osm.pbf

echo checking if PBF exists
if test -f "$PBF_DIR/$PBF_FILE"; then
    echo "$PBF_DIR/$PBF_FILE exists and will be replaced."
    ls -l "$PBF_DIR/$PBF_FILE"
else
    echo "$PBF_DIR/$PBF_FILE does not exist."
fi

wget "$SOURCE" -O download.aoi.osm.pbf
ls -l download.aoi.osm.pbf

#replace the existing file
mv download.aoi.osm.pbf "$PBF_DIR/$PBF_FILE"

echo 'downloaded file in final dir:'
ls -al "$PBF_DIR/$PBF_FILE"