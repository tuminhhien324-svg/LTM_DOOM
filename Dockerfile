FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends iproute2 net-tools && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /app/target/ltm-dele-platform-1.0.0.jar app.jar
RUN mkdir -p /app/data/sandbox
EXPOSE 8080 5000 5001 6000/udp 1099 1100
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
