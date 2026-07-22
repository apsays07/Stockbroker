package com.riseup.backend.email.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "sms.provider", havingValue = "twilio")
public class TwilioSmsPublisher implements SmsPublisher {

    private static final Logger log = LoggerFactory.getLogger(TwilioSmsPublisher.class);

    @Override
    public void sendSms(String phoneNumber, String message) {
        log.info("[Twilio SMS] Sending to {}: {}", phoneNumber, message);
    }
}
