FROM osrm/osrm-backend:latest as builder
LABEL stage=osrm-builder

# Copy files to docker
COPY profiles /data/profiles

COPY start.sh /start.sh

RUN chmod +x /start.sh

CMD [ "/start.sh" ]

## Stage 2 - run backend - todo move out to backend deployment
#FROM osrm/osrm-backend:latest
#ARG PORT
#LABEL stage=osrm-backend
#ENV PORT=$PORT
#COPY --from=builder /data/ /data/
#CMD osrm-routed --port ${PORT} --algorithm mld --max-table-size 10000 /data/data.osrm
#EXPOSE ${PORT}