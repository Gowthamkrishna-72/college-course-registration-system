FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /app
COPY src ./src
COPY scripts/build.sh ./scripts/build.sh
RUN chmod +x scripts/build.sh && ./scripts/build.sh

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/college-course-registration.jar ./college-course-registration.jar
RUN mkdir -p /app/data /app/logs
ENV APP_ENV=production
ENV APP_DB_PATH=/app/data/database.ser
VOLUME ["/app/data"]
ENTRYPOINT ["java", "-jar", "/app/college-course-registration.jar"]
