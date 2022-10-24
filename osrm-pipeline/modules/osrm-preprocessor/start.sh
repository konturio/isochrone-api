#!/bin/sh

set -ex


if [ -z "${PBF_FILE}" ] || [ -z "${PBF_DIR}" ] || [ -z "${OUT_DIR}" ]
then
  echo PBF_FILE, PBF_DIR, OUT_DIR must be set
  exit 1
fi

PBF_FILE=${PBF_FILE}
PBF_DIR=${PBF_DIR}
OUT_DIR=${OUT_DIR}

echo 'source file:'
ls -al "$PBF_DIR/$PBF_FILE"

ln -s "$PBF_DIR/$PBF_FILE" "$OUT_DIR/aoi.pbf"
echo 'created link to AOI file: '
ls -al "$OUT_DIR/aoi.pbf"

echo 'available profiles: '
ls -l /data/profiles

echo 'removing existing OSRM files'
rm -f "$OUT_DIR/aoi.osrm.*"

osrm-extract -p /data/profiles/bicycle.lua "$OUT_DIR/aoi.pbf"
echo "$OUT_DIR after extract"
ls -al "$OUT_DIR"

osrm-partition "$OUT_DIR/aoi.osrm"
echo "$OUT_DIR after partition"
ls -al "$OUT_DIR"

osrm-customize "$OUT_DIR/aoi.osrm"
echo "$OUT_DIR after customize"
ls -al "$OUT_DIR"