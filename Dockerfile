FROM gradle:jdk21-alpine AS builder

WORKDIR /app

COPY . .

RUN chmod +x ./gradlew

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar JornadaAPI.jar

EXPOSE 9102

ENTRYPOINT ["java", "-jar", "JornadaAPI.jar"]
