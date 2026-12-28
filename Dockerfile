FROM eclipse-temurin:25-jre-alpine

# Copy jar file into the image.
COPY build/libs/movie-0.0.1-SNAPSHOT.jar movie-0.0.1-SNAPSHOT.jar

#  Executable to start during container booting.
ENTRYPOINT ["java","-jar","/movie-0.0.1-SNAPSHOT.jar"]
