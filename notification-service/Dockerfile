FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

ENV PORT=5035 \
    JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY notification-service/target/notification-service-1.0.0.jar app.jar

RUN chown -R appuser:appgroup /app
USER appuser

EXPOSE 5035

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
