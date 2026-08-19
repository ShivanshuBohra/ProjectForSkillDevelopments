FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml /app/pom.xml
COPY order-service/pom.xml /app/order-service/pom.xml
COPY payment-service/pom.xml /app/payment-service/pom.xml
COPY api-gateway/pom.xml /app/api-gateway/pom.xml
COPY payment-service/src /app/payment-service/src
RUN mvn -pl payment-service -am clean package -DskipTests

FROM eclipse-temurin:8-jre
WORKDIR /opt/app
COPY --from=build /app/payment-service/target/payment-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","app.jar"]
