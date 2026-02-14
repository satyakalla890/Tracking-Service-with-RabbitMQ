FROM maven:3.8.4-openjdk-17-slim
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "target/producer-service-0.0.1-SNAPSHOT.jar"]
