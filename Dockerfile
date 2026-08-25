FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /workspace

COPY grpc-contracts ./grpc-contracts
RUN mvn -q -f grpc-contracts/pom.xml -DskipTests install

COPY order-grpc-service ./order-grpc-service
RUN mvn -q -f order-grpc-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY --from=build /workspace/order-grpc-service/target/order-grpc-service-1.0.0-exec.jar app.jar

EXPOSE 50052
ENTRYPOINT ["sh","-c","java -Ddynamodb.endpoint=${DYNAMODB_ENDPOINT:-http://localhost:8000} -jar /app/app.jar"]
