package com.riseup.backend.email.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "sms.provider", havingValue = "aws")
public class AwsSnsSmsPublisher implements SmsPublisher {

    private static final Logger log = LoggerFactory.getLogger(AwsSnsSmsPublisher.class);

    @Override
    public void sendSms(String phoneNumber, String message) {
        log.info("[AWS SNS SMS] Sending to {}: {}", phoneNumber, message);
    }
}
