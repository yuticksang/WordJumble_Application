FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /workspace

# Copy the Maven Wrapper and project descriptor first so dependency downloads
# remain cached when only application source files change.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw --batch-mode dependency:go-offline

COPY src/ src/
RUN ./mvnw --batch-mode clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy AS runtime

RUN useradd --system --uid 10001 --create-home appuser
WORKDIR /app

COPY --from=build --chown=appuser:appuser /workspace/target/word-jumble.jar app.jar

USER appuser
EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
