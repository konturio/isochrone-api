#!/bin/sh

set -ex


if [ -z "${PBF_FILE}" ] || [ -z "${PBF_DIR}" ] || [ -z "${OUT_DIR}" ] || [ -z "${THREADS}" ] || [ -z "${PROFILE}" ]
then
  echo PBF_FILE, PBF_DIR, OUT_DIR, THREADS, PROFILE must be set
  exit 1
fi

PBF_FILE=${PBF_FILE}
PBF_DIR=${PBF_DIR}
OUT_DIR=${OUT_DIR}
THREADS=${THREADS}
PROFILE=${PROFILE}

echo 'source file:'
ls -al "$PBF_DIR/$PBF_FILE"
#exit if .lock exists: PBF
if [ -f "$PBF_DIR/$PBF_FILE.lock" ]; then
  echo lock file on source PBF exists, exiting
  exit 1
fi
#exit if .lock exists: OSRM files
if [ -f "$OUT_DIR/aoi.pbf.lock" ]; then
  echo lock file on OSRM file exists, exiting
  exit 1
fi

#create locks
touch "$PBF_DIR/$PBF_FILE.lock"
touch "$OUT_DIR/aoi.pbf.lock"

echo 'removing old PBF link'
rm -f "$OUT_DIR/aoi.pbf"
ln -s "$PBF_DIR/$PBF_FILE" "$OUT_DIR/aoi.pbf"
echo 'created link to AOI file: '
ls -al "$OUT_DIR/aoi.pbf"

echo 'available profiles: '
ls -l /data/profiles

#take care not to remove locks (but do remove aoi.osrm.preprocessed)
echo 'removing existing OSRM files'
rm -f "$OUT_DIR/aoi.osrm.*"

ls -l  "/data/profiles/$PROFILE"
echo "using $PROFILE profile"

osrm-extract -p "/data/profiles/$PROFILE" -t $THREADS "$OUT_DIR/aoi.pbf"
echo "$OUT_DIR after extract"
ls -al "$OUT_DIR"

osrm-partition "$OUT_DIR/aoi.osrm"
echo "$OUT_DIR after partition"
ls -al "$OUT_DIR"

osrm-customize "$OUT_DIR/aoi.osrm"
echo "$OUT_DIR after customize"
ls -al "$OUT_DIR"

touch "$OUT_DIR/aoi.osrm.preprocessed"

#remove locks
rm -f "$PBF_DIR/$PBF_FILE.lock"
rm -f "$OUT_DIR/aoi.pbf.lock"
echo removed locks "$PBF_DIR/$PBF_FILE.lock" and "$OUT_DIR/aoi.pbf.lock"