#!/bin/sh
./gradlew clean build -x test \
  && docker-compose up --build -d \
  && docker logs price-radar-app -f
