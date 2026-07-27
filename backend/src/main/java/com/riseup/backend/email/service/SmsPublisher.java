package com.riseup.backend.email.service;

public interface SmsPublisher {
    void sendSms(String phoneNumber, String message);
}
