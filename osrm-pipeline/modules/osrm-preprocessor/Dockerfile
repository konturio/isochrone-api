FROM osrm/osrm-backend:latest as builder
LABEL stage=osrm-builder

# Copy files to docker
COPY profiles /data/profiles

COPY start.sh /start.sh

RUN chmod +x /start.sh

CMD [ "/start.sh" ]
