FROM amazoncorretto:21-alpine as app-build
ARG VERSION
COPY . /app
WORKDIR /app
RUN ./gradlew build -x test -P projVersion=$VERSION

FROM amazoncorretto:21-alpine as app-deployment
ARG VERSION

# switch to amazoncorretto's non-root user for the remainder of the work
USER nobody

COPY --from=app-build /app/build/libs/price-radar-*-all.jar app.jar
RUN true

CMD ["java", \
     "-Duser.timezone=UTC", \
     "-Dcom.sun.management.jmxremote", \
     "-XX:MaxRAMPercentage=75.0", \
     "-Ddd.profiling.enabled=false", \
     "-jar", \
     "app.jar"]
