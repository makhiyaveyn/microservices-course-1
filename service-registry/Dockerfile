FROM gradle:jdk17-alpine as registry-builder

WORKDIR /app

COPY service-registry/build.gradle build.gradle
COPY gradlew gradlew
COPY gradle gradle

RUN ./gradlew dependencies --no-daemon

COPY service-registry/src src
RUN ./gradlew assemble --no-daemon -x test

FROM eclipse-temurin:17-jre-alpine-3.24

WORKDIR /app

COPY --from=registry-builder /app/build/libs/*.jar service-registry.jar

EXPOSE 8761
CMD ["java", "-jar", "service-registry.jar"]
