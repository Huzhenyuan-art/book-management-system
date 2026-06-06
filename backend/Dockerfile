# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy settings.xml and pom.xml first
COPY settings.xml .
COPY pom.xml .

# Optimize dependency download - use go-offline:resolve goal for better reproducibility
RUN mvn -s settings.xml de.qaware.maven:go-offline-maven-plugin:resolve-dependencies -B || \
    mvn -s settings.xml dependency:go-offline -B

# Copy source and package
COPY src ./src
RUN mvn -s settings.xml clean package -DskipTests -q

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*

EXPOSE 13471
HEALTHCHECK --interval=30s --timeout=10s --start-period=120s --retries=5 \
    CMD curl -f http://localhost:13471/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
