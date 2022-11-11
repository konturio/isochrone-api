#!/bin/sh

set -ex

if [ -z "${PBF_FILE}" ] || [ -z "${PBF_DIR}" ] || [ -z "${SOURCE_URL}" ]
then
  echo PBF_FILE, PBF_DIR, SOURCE_URL must be set
  exit 1
fi

PBF_FILE=${PBF_FILE}
PBF_DIR=${PBF_DIR}

SOURCE_URL=${SOURCE_URL}

#exit if .lock exists
if [ -f "$PBF_DIR/$PBF_FILE.lock" ]; then
  echo lock file exists, exiting
  exit 1
else
  echo no lock file exists, proceeding
fi

#just logging
echo checking if PBF exists
if [ -f "$PBF_DIR/$PBF_FILE" ]; then
    echo "$PBF_DIR/$PBF_FILE exists and will be replaced."
    ls -l "$PBF_DIR/$PBF_FILE"
else
    echo "$PBF_DIR/$PBF_FILE does not exist."
fi

#download to temp file name
cd "$PBF_DIR"
rm -f "$PBF_DIR/download.aoi.osm.pbf"
aria2c "$SOURCE_URL" --seed-time=0 --allow-overwrite=true --index-out=1="download.aoi.osm.pbf" --out="download.aoi.osm.pbf" --dir="$PBF_DIR"
ls -l "download.aoi.osm.pbf"

#create lock file in target dir
echo creating "$PBF_DIR/$PBF_FILE.lock"
touch "$PBF_DIR/$PBF_FILE.lock"
#move downloaded to target file
mv "download.aoi.osm.pbf" "$PBF_DIR/$PBF_FILE"
#remove lock file
rm "$PBF_DIR/$PBF_FILE.lock"
echo removed lock "$PBF_DIR/$PBF_FILE.lock"

echo 'downloaded file in final dir:'
ls -al "$PBF_DIR/$PBF_FILE"

##TODO: apply hourly diffs and check
#############
##
##data/planet-latest-updated.osm.pbf: data/planet-latest.osm.pbf | data ## Update planet-latest.osm.pbf OpenStreetMap extract with hourly diff.
#rm -f data/planet-diff.osc
#
#if [ -f data/planet-latest.seq ]; then
#  pyosmium-get-changes -vv -s 50000 --server "https://planet.osm.org/replication/hour/" -f data/planet-latest.seq -o data/planet-diff.osc;
#else
#  pyosmium-get-changes -vv -s 50000 --server "https://planet.osm.org/replication/hour/" -O data/planet-latest.osm.pbf -f data/planet-latest.seq -o data/planet-diff.osc;
#fi || true
#
#rm -f data/planet-latest-updated.osm.pbf data/planet-latest-updated.osm.pbf.meta.json
#osmium apply-changes data/planet-latest.osm.pbf data/planet-diff.osc -f pbf,pbf_compression=false -o data/planet-latest-updated.osm.pbf
## TODO: smoke check correctness of file
#cp -lf data/planet-latest-updated.osm.pbf data/planet-latest.osm.pbf
##touch $@
##
##data/planet-check-refs: data/planet-latest-updated.osm.pbf | data ## Check if planet-latest.osm.pbf OSM extraction is referentially complete using Osmium tool (osmcode.org/osmium-tool/manual.html#checking-references).
#osmium check-refs -r --no-progress data/planet-latest.osm.pbf || touch data/planet-is-broken
##	touch $@
##
