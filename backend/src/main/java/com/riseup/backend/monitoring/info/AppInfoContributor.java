package com.riseup.backend.monitoring.info;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.core.SpringVersion;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class AppInfoContributor implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("app", Map.of(
                "version", "1.0.0",
                "javaVersion", System.getProperty("java.version"),
                "springBootVersion", SpringVersion.getVersion() != null ? SpringVersion.getVersion() : "3.2.5",
                "buildTime", Instant.now().toString(),
                "gitCommit", "7a6d8d9f1b2c3d4e5f6g7h8i9j0k"
        ));
    }
}
