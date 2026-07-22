package com.riseup.backend.monitoring;

import ch.qos.logback.classic.AsyncAppender;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.*;

public class LogbackVerificationTest {

    @Test
    public void verifyLogbackConfigurationAndRotation() throws JoranException, IOException, InterruptedException {
        // Set dynamic system properties for SpringPropertyAction to resolve
        String serviceName = "backend-test-" + System.currentTimeMillis();
        System.setProperty("spring.application.name", serviceName);
        System.setProperty("logging.json.enabled", "false");

        // 1. Create a temporary logback config with 10KB maxFileSize to trigger rollover easily
        Path origConfig = Paths.get("src/main/resources/logback-spring.xml");
        Path testConfig = Paths.get("src/main/resources/logback-spring-test.xml");
        String configXml = Files.readString(origConfig);
        
        // Assert standard properties from original config first
        assertTrue(configXml.contains("<maxFileSize>10MB</maxFileSize>"), "Original maxFileSize should be 10MB");
        assertTrue(configXml.contains("<maxHistory>30</maxHistory>"), "Original maxHistory should be 30");
        assertTrue(configXml.contains("<totalSizeCap>5GB</totalSizeCap>"), "Original totalSizeCap should be 5GB");
        assertTrue(configXml.contains(".log.gz"), "Original pattern should contain .log.gz");

        // Replace 10MB with 10KB for runtime rotation verification
        String modifiedXml = configXml.replace("<maxFileSize>10MB</maxFileSize>", "<maxFileSize>10KB</maxFileSize>");
        Files.writeString(testConfig, modifiedXml);

        // 2. Initialize Logback context with test configuration
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        context.reset();
        context.putProperty("SERVICE_NAME", serviceName);
        context.putProperty("JSON_LOGGING_ENABLED", "false");

        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.doConfigure(testConfig.toFile());

        // 3. Clean up previous test logs on a best-effort basis
        Path logsDir = Paths.get("logs");
        if (Files.exists(logsDir)) {
            File[] oldFiles = new File("logs").listFiles((dir, name) -> name.contains("backend-test-"));
            if (oldFiles != null) {
                for (File f : oldFiles) {
                    f.delete();
                }
            }
        }

        // 4. Verify Configuration Structures via API
        Logger rootLogger = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        
        Appender<ILoggingEvent> asyncAppenderRef = rootLogger.getAppender("ASYNC_ROLLING_FILE");
        assertNotNull(asyncAppenderRef, "AsyncAppender ASYNC_ROLLING_FILE should be attached to root logger");
        assertTrue(asyncAppenderRef instanceof AsyncAppender, "ASYNC_ROLLING_FILE should be an instance of AsyncAppender");
        AsyncAppender asyncAppender = (AsyncAppender) asyncAppenderRef;

        Appender<ILoggingEvent> rollingFileAppenderRef = asyncAppender.getAppender("ROLLING_FILE");
        assertNotNull(rollingFileAppenderRef, "RollingFileAppender ROLLING_FILE should be wrapped by AsyncAppender");
        assertTrue(rollingFileAppenderRef instanceof RollingFileAppender, "ROLLING_FILE should be an instance of RollingFileAppender");
        
        @SuppressWarnings("unchecked")
        RollingFileAppender<ILoggingEvent> rollingAppender = (RollingFileAppender<ILoggingEvent>) rollingFileAppenderRef;
        
        assertEquals("logs/" + serviceName + ".log", rollingAppender.getFile(), "File path should match");

        assertTrue(rollingAppender.getRollingPolicy() instanceof SizeAndTimeBasedRollingPolicy, 
                "SizeAndTimeBasedRollingPolicy should be used");
        
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedRollingPolicy<ILoggingEvent> policy = 
                (SizeAndTimeBasedRollingPolicy<ILoggingEvent>) rollingAppender.getRollingPolicy();

        try {
            FileSize maxFileSize = (FileSize) getField(policy, "maxFileSize");
            assertEquals(FileSize.valueOf("10KB").getSize(), maxFileSize.getSize(), "Max file size should be 10KB in test config");
        } catch (Exception e) {
            fail("Failed to read maxFileSize: " + e.getMessage());
        }

        assertEquals(30, policy.getMaxHistory(), "Max history should be 30");

        try {
            FileSize totalSizeCap = (FileSize) getField(policy, "totalSizeCap");
            assertEquals(FileSize.valueOf("5GB").getSize(), totalSizeCap.getSize(), "Total size cap should be 5GB");
        } catch (Exception e) {
            fail("Failed to read totalSizeCap: " + e.getMessage());
        }

        assertTrue(policy.getFileNamePattern().endsWith(".log.gz"), "fileNamePattern must end with .log.gz");

        // Detach async appender and attach rolling appender directly for synchronous logging in test
        rootLogger.detachAppender("ASYNC_ROLLING_FILE");
        rootLogger.addAppender(rollingAppender);

        // Reflectively replace the invocationGate with a pass-through gate that always allows size checks
        try {
            Object fnatp = getField(policy, "timeBasedFileNamingAndTriggeringPolicy");
            Field gateField = fnatp.getClass().getDeclaredField("invocationGate");
            gateField.setAccessible(true);
            gateField.set(fnatp, new ch.qos.logback.core.util.InvocationGate() {
                @Override
                public boolean isTooSoon(long now) {
                    return false;
                }
            });
            System.out.println("Successfully replaced invocationGate with pass-through gate!");
        } catch (Exception e) {
            fail("Failed to replace invocationGate: " + e.getMessage());
        }

        // 5. Generate log traffic to exceed 10KB threshold
        Logger logger = context.getLogger("com.riseup.backend");
        
        // Create a 5KB message block
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 50; i++) {
            sb.append("1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890"); // 100 bytes
        }
        String msg = sb.toString();

        System.out.println("Generating log entries to trigger rotation...");
        
        // Write 5 entries of 5KB each = 25KB, exceeding the 10KB threshold
        for (int i = 0; i < 5; i++) {
            logger.info("Entry #{}: {}", i, msg);
        }

        // Log one more to trigger the rollover check after threshold is exceeded
        logger.info("Rollover trigger entry");
        System.out.println("Logged trigger entry, current file length: " + new File("logs/" + serviceName + ".log").length());
        
        // Allow time for background compression thread to finish compressing and writing the .log.gz archive
        Thread.sleep(3000);

        // Log an entry to force recreating the active log file
        logger.info("Post rollover entry to recreate active file");
        Thread.sleep(500);

        System.out.println("--- Triggering Policy Diagnostics ---");
        try {
            ch.qos.logback.classic.spi.LoggingEvent testEvent = new ch.qos.logback.classic.spi.LoggingEvent();
            testEvent.setLevel(ch.qos.logback.classic.Level.INFO);
            testEvent.setMessage("Diagnostic trigger message");
            testEvent.setTimeStamp(System.currentTimeMillis());
            
            File activeFile = new File("logs/" + serviceName + ".log");
            System.out.println("Active file exists: " + activeFile.exists());
            System.out.println("Active file length: " + activeFile.length());
            
            boolean isTrigger = rollingAppender.getTriggeringPolicy().isTriggeringEvent(activeFile, testEvent);
            System.out.println("isTriggeringEvent returned: " + isTrigger);
            
            Object fnatp = getField(policy, "timeBasedFileNamingAndTriggeringPolicy");
            System.out.println("FNATP Class: " + fnatp.getClass().getName());
        
        // Print SimpleInvocationGate fields
        try {
            Field gateField = fnatp.getClass().getDeclaredField("invocationGate");
            gateField.setAccessible(true);
            Object gate = gateField.get(fnatp);
            System.out.println("Gate: " + gate);
            for (Field f : gate.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                System.out.println("  Gate field: " + f.getName() + " = " + f.get(gate));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("--- FNATP DECLARED FIELDS ---");
            for (java.lang.reflect.Field field : fnatp.getClass().getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    System.out.println("  " + field.getName() + " = " + field.get(fnatp));
                } catch (Exception ex) {
                    System.out.println("  " + field.getName() + " = <error: " + ex.getMessage() + ">");
                }
            }
            System.out.println("--- FNATP SUPERCLASS DECLARED FIELDS ---");
            for (java.lang.reflect.Field field : fnatp.getClass().getSuperclass().getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    System.out.println("  " + field.getName() + " = " + field.get(fnatp));
                } catch (Exception ex) {
                    System.out.println("  " + field.getName() + " = <error: " + ex.getMessage() + ">");
                }
            }
            System.out.println("----------------------------------------");
        } catch (Exception e) {
            System.out.println("Diagnostics failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("-------------------------------------");

        System.out.println("--- Logback Final Status ---");
        ch.qos.logback.core.util.StatusPrinter.print(context);
        System.out.println("----------------------------");

        // 6. Verify log files created
        Path activeLogPath = Paths.get("logs/" + serviceName + ".log");
        assertTrue(Files.exists(activeLogPath), "Active log file should exist");
        System.out.println("Active log file size: " + activeLogPath.toFile().length() + " bytes");

        System.out.println("Listing all files in logs/ directory:");
        Files.list(Paths.get("logs")).forEach(p -> System.out.println(" - " + p.getFileName() + " (" + p.toFile().length() + " bytes)"));

        // Find the rotated log file
        File[] files = new File("logs").listFiles((dir, name) -> name.startsWith(serviceName + "-") && name.endsWith(".log.gz"));
        assertNotNull(files, "Rotated files list should not be null");
        assertTrue(files.length > 0, "At least one rotated .log.gz archive should be created");

        File rotatedFile = files[0];
        System.out.println("Rotation occurred successfully: " + rotatedFile.getName());

        // 7. Verify Compression (valid gzip archive)
        try (GZIPInputStream gzis = new GZIPInputStream(new FileInputStream(rotatedFile))) {
            byte[] buffer = new byte[1024];
            int read = gzis.read(buffer);
            assertTrue(read > 0, "Rotated file should be a valid gzip archive and contain data");
        }
        System.out.println("Rotated file is a valid gzip archive.");

        // 8. Verify Active Log continues receiving entries (check it's not empty after rotation)
        assertTrue(activeLogPath.toFile().length() > 0, "Active log file should continue receiving new entries after rotation");
        System.out.println("Active log was successfully recreated and contains data.");

        // Cleanup
        context.stop();
        Files.deleteIfExists(testConfig);
        Files.deleteIfExists(activeLogPath);
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
    }

    private Object getField(Object obj, String fieldName) throws Exception {
        Class<?> clazz = obj.getClass();
        while (clazz != null) {
            try {
                java.lang.reflect.Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(obj);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
