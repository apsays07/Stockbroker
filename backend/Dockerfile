FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

# Configure environments & JVM memory optimizations
ENV PORT=5027 \
    JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

# Create a non-root group and user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy build artifact from host target directory
COPY backend/target/backend-1.0.0.jar app.jar

# Adjust permissions
RUN chown -R appuser:appgroup /app
USER appuser

# Expose port
EXPOSE 5027

# Readiness healthcheck
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD wget -q --spider http://localhost:5027/actuator/health/readiness || exit 1

# Run the backend
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
