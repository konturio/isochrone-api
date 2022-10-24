FROM debian:stable-slim

RUN apt-get update && apt-get -y install aria2

COPY start.sh /start.sh

RUN chmod +x /start.sh

CMD [ "/start.sh" ]