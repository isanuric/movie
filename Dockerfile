# Build inside the image, so neither Docker nor Minikube needs a local JDK.
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
COPY src src
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:25-jre-alpine
COPY --from=build /app/build/libs/movie-0.0.1-SNAPSHOT.jar /

#  Executable to start during container booting.
ENTRYPOINT ["java","-jar","/movie-0.0.1-SNAPSHOT.jar"]
