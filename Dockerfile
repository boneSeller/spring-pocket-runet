FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY ./gradlew ./
COPY ./build.gradle.kts ./
COPY ./settings.gradle.kts ./
COPY ./gradle ./gradle
RUN chmod +x gradlew
RUN ./gradlew dependencies --no-daemon
COPY ./src ./src
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]