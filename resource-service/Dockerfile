FROM gradle:jdk17-alpine as resource-builder

WORKDIR /app

COPY resource-service/build.gradle build.gradle
COPY gradlew gradlew
COPY gradle gradle

RUN ./gradlew dependencies --no-daemon

COPY resource-service/src src
RUN ./gradlew assemble --no-daemon -x test

FROM eclipse-temurin:17-jre-alpine-3.24

WORKDIR /app

COPY --from=resource-builder /app/build/libs/*.jar resource-service.jar

EXPOSE 8081 
CMD ["java", "-jar", "resource-service.jar"]
