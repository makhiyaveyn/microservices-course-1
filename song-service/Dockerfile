FROM gradle:jdk17-alpine as song-builder

WORKDIR /app

COPY song-service/build.gradle build.gradle
COPY gradlew gradlew
COPY gradle gradle

RUN ./gradlew dependencies --no-daemon

COPY song-service/src src
RUN ./gradlew assemble --no-daemon -x test

FROM eclipse-temurin:17-jre-alpine-3.24

WORKDIR /app

COPY --from=song-builder /app/build/libs/*.jar song-service.jar

EXPOSE 8081 
CMD ["java", "-jar", "song-service.jar"]
