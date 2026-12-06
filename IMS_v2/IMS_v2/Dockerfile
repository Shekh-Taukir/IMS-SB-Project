#////////////////////////////////////////////////
#//
#// Name: Docker file
#//
#// Description:
#//
#// Version history:
#//
#// v1.1 || type : Change || Dec 06, 2026 || TaukirS (ER 1028 - dockerize the project)
#////////////////////////////////////////////////

#Stage 1
FROM maven:3.9.4-eclipse-temurin-21-alpine AS builder

WORKDIR /app

COPY .mvn .mvn
COPY pom.xml mvnw ./

#//Dec 06, 2026 TaukirS (ER 1028 - dockerize the project) - added permission setting, to download the dependencies
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline

COPY src ./src
RUN ./mvnw clean package -DskipTests

#Stage 2
FROM eclipse-temurin:21-jre

WORKDIR /app

#copies the target jar file, to get running that
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 9081

ENTRYPOINT ["java", "-jar", "app.jar"]

#to build the image
#docker build -t taukirpredator/ims-v2-service:1.0 -t taukirpredator/ims-v2-service:latest .
#docker-compose up
