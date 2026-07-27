package com.riseup.monitoring.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TraceSummaryConsumer {

    private static final Logger log = LoggerFactory.getLogger(TraceSummaryConsumer.class);

    public TraceSummaryConsumer() {
        log.info("Initialized TraceSummaryConsumer for OpenTelemetry span extraction");
    }
}
