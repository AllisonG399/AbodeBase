# ============================================
# Build stage: compile the API into a jar
# ============================================
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Download dependencies first, so Docker can reuse them
# when only the source code changes
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src/ src/
RUN ./mvnw package -DskipTests -B

# ============================================
# Run stage: only Java and the jar
# ============================================
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --uid 1001 abodebase
COPY --from=build /app/target/*.jar app.jar
USER abodebase

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]