FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

# Configure environments & JVM memory optimizations
ENV PORT=5029 \
    JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

# Create a non-root group and user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy build artifact from host target directory
COPY auth-service/target/auth-service-1.0.0.jar app.jar

# Adjust permissions
RUN chown -R appuser:appgroup /app
USER appuser

# Expose port
EXPOSE 5029

# Run the auth service
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
