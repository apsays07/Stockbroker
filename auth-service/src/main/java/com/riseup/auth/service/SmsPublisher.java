package com.riseup.auth.service;

public interface SmsPublisher {
    void sendSms(String phoneNumber, String message);
}
