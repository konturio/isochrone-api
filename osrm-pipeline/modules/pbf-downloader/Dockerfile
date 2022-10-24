FROM debian:stable-slim

RUN apt-get update && apt-get -y install wget

COPY start.sh /start.sh

RUN chmod +x /start.sh
RUN mkdir /data

CMD [ "/start.sh" ]