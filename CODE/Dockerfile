# Stage 1: Build Spring Boot executable JAR
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
RUN mvn -B clean package -DskipTests && \
    cp target/*.jar /workspace/app.jar

# Stage 2: Minimal JRE runtime with non-root user
FROM eclipse-temurin:17-jre
WORKDIR /app

RUN groupadd --system app && \
    useradd --system --gid app --home-dir /app --shell /sbin/nologin app && \
    mkdir -p /app/uploads && \
    chown -R app:app /app

COPY --from=build --chown=app:app /workspace/app.jar /app/app.jar

ENV JAVA_TOOL_OPTIONS="-Duser.timezone=Asia/Ho_Chi_Minh"

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
