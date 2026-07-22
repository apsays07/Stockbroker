package com.riseup.backend.config;

import io.micrometer.context.ContextSnapshot;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

@Component
public class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        // Capture the tracing and logging contexts from the caller thread
        ContextSnapshot snapshot = ContextSnapshot.captureAll();
        return () -> {
            try (ContextSnapshot.Scope scope = snapshot.setThreadLocals()) {
                runnable.run();
            }
        };
    }
}
