package com.riseup.backend.email.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "sms.provider", havingValue = "msg91")
public class Msg91SmsPublisher implements SmsPublisher {

    private static final Logger log = LoggerFactory.getLogger(Msg91SmsPublisher.class);

    @Override
    public void sendSms(String phoneNumber, String message) {
        log.info("[MSG91 SMS] Sending to {}: {}", phoneNumber, message);
    }
}
