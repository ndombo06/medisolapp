FROM openjdk:21-slim-bookworm AS builder


RUN apt-get update && apt-get install -y \
curl

RUN apt update && apt upgrade \
   && apt add --no-cache ttf-dejavu \
   # Install windows fonts as well. Not required..
   && apt add --no-cache msttcorefonts-installer \
   && update-ms-fonts && fc-cache -f \

RUN apt-get update; apt-get install -y fontconfig libfreetype6

EXPOSE 80

ADD app/target/*.jar /opt/app.jar

WORKDIR /opt

CMD ["java", "-Xms512m", "-Xmx1g", "-jar" , "app.jar"]

EXPOSE 80
