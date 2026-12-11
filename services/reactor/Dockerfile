FROM gradle:8.14-jdk21 AS build

WORKDIR /app

COPY . .

RUN gradle :app:clean :app:build -x test --no-daemon


FROM eclipse-temurin:21-jre

WORKDIR /app

ARG OTEL_AGENT_VERSION=2.34.0

ADD --chmod=644 \
    https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v${OTEL_AGENT_VERSION}/opentelemetry-javaagent.jar \
    /otel/opentelemetry-javaagent.jar

COPY --from=build /app/app/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-javaagent:/otel/opentelemetry-javaagent.jar", "-jar", "app.jar"]