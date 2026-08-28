FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Baixa as dependencias primeiro: sem mudanca no pom, esta camada e reaproveitada.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

# Nao rodar como root.
RUN useradd --system --create-home --shell /usr/sbin/nologin pagamento
USER pagamento

COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
