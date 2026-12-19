FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

COPY build.gradle.kts gradlew ./
COPY gradle/ gradle/
RUN ./gradlew dependencies --no-daemon

COPY src/ src/
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

RUN apk add --no-cache curl
COPY --from=build /app/build/libs/CoHab-chat.jar app.jar

EXPOSE 7000 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
