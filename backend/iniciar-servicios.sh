#!/usr/bin/env bash
# Levanta usuarios-service (8081), checkins-service (8082) y citas-service (8083). Requiere JDK 17+ y Maven.
cd "$(dirname "$0")"
(cd usuarios-service && mvn spring-boot:run) &
sleep 15
(cd checkins-service && mvn spring-boot:run) &
(cd citas-service && mvn spring-boot:run) &
wait
