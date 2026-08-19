FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml /app/pom.xml
COPY order-service/pom.xml /app/order-service/pom.xml
COPY payment-service/pom.xml /app/payment-service/pom.xml
COPY api-gateway/pom.xml /app/api-gateway/pom.xml
COPY order-service/src /app/order-service/src
RUN mvn -pl order-service -am clean package -DskipTests

FROM eclipse-temurin:8-jre
WORKDIR /opt/app
COPY --from=build /app/order-service/target/order-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","app.jar"]
