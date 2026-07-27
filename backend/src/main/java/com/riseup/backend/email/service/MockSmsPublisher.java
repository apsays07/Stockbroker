package com.riseup.backend.email.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "sms.provider", havingValue = "mock", matchIfMissing = true)
public class MockSmsPublisher implements SmsPublisher {

    private static final Logger log = LoggerFactory.getLogger(MockSmsPublisher.class);

    @Override
    public void sendSms(String phoneNumber, String message) {
        log.info("[Mock SMS] Sending to {}: {}", phoneNumber, message);
    }
}
