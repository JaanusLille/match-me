FROM openjdk:21-jdk-slim

WORKDIR /app

COPY mvnw .
COPY .mvn ./.mvn
COPY pom.xml .
COPY src ./src

RUN chmod +x ./mvnw

RUN ./mvnw dependency:go-offline

RUN ./mvnw package -DskipTests

RUN ls target/*.jar # For debugging
RUN cp target/*-exec.jar app.jar # Copy the executable JAR

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]