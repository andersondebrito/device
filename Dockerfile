FROM eclipse-temurin:21-jdk-jammy
VOLUME /tmp
ARG JAR_FILE=target/devices-api-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar

# Enable remote debug on port 5005
ENTRYPOINT ["java","-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005","-jar","/app.jar"]

