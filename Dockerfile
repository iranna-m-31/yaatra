# Multi-stage build: React SPA + Spring Boot monolith (API + Restate handlers).
FROM node:22-alpine AS client
WORKDIR /client
ENV CI=true
RUN corepack enable
COPY src/main/client/package.json src/main/client/pnpm-lock.yaml src/main/client/pnpm-workspace.yaml ./
RUN pnpm install --frozen-lockfile
COPY src/main/client/ ./
RUN pnpm run build

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
ENV SKIP_JOOQ=true
COPY . .
COPY --from=client /client/dist/ src/main/resources/static/
RUN ./gradlew bootJar -x test -x buildClient -x generateJooq

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /app/data/itineraries /app/uploads
COPY --from=build /workspace/build/libs/*.jar app.jar
EXPOSE 8080 9080
HEALTHCHECK --interval=15s --timeout=5s --retries=10 --start-period=120s \
  CMD curl -f http://localhost:8080/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
