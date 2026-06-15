FROM maven:3.9-eclipse-temurin-21 AS buildar
WORKDIR /app
COPY pom.xml .
COPY /src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21
WORKDIR /app
COPY --from=buildar /app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]