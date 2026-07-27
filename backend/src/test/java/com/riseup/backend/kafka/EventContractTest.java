package com.riseup.backend.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class EventContractTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @Test
    public void testUserRegisteredEventSerialization() throws Exception {
        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .eventId("event-123")
                .eventType("user.registered")
                .timestamp(Instant.now())
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .name("John Doe")
                .phone("1234567890")
                .preferredVerificationMethod("EMAIL")
                .build();

        String json = objectMapper.writeValueAsString(event);
        UserRegisteredEvent deserialized = objectMapper.readValue(json, UserRegisteredEvent.class);

        assertEquals(event.getEventId(), deserialized.getEventId());
        assertEquals(event.getUserId(), deserialized.getUserId());
        assertEquals(event.getEmail(), deserialized.getEmail());
        assertEquals(event.getName(), deserialized.getName());
    }

    @Test
    public void testUserVerifiedEventSerialization() throws Exception {
        UserVerifiedEvent event = UserVerifiedEvent.builder()
                .eventId("event-456")
                .eventType("user.verified")
                .timestamp(Instant.now())
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .method("EMAIL")
                .build();

        String json = objectMapper.writeValueAsString(event);
        UserVerifiedEvent deserialized = objectMapper.readValue(json, UserVerifiedEvent.class);

        assertEquals(event.getEventId(), deserialized.getEventId());
        assertEquals(event.getUserId(), deserialized.getUserId());
        assertEquals(event.getMethod(), deserialized.getMethod());
    }

    @Test
    public void testUserUpdatedEventSerialization() throws Exception {
        UserUpdatedEvent event = UserUpdatedEvent.builder()
                .eventId("event-789")
                .eventType("user.updated")
                .timestamp(Instant.now())
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .phone("1234567890")
                .status("ACTIVE")
                .roles(Set.of("USER", "ADMIN"))
                .build();

        String json = objectMapper.writeValueAsString(event);
        UserUpdatedEvent deserialized = objectMapper.readValue(json, UserUpdatedEvent.class);

        assertEquals(event.getEventId(), deserialized.getEventId());
        assertEquals(event.getUserId(), deserialized.getUserId());
        assertEquals(event.getRoles(), deserialized.getRoles());
    }

    @Test
    public void testEmailNotificationEventSerialization() throws Exception {
        EmailNotificationEvent event = EmailNotificationEvent.builder()
                .eventId("event-abc")
                .eventType("notification.email")
                .recipient("test@example.com")
                .subject("Welcome")
                .templateName("WELCOME")
                .templateVariables(Map.of("name", "John Doe"))
                .build();

        String json = objectMapper.writeValueAsString(event);
        EmailNotificationEvent deserialized = objectMapper.readValue(json, EmailNotificationEvent.class);

        assertEquals(event.getEventId(), deserialized.getEventId());
        assertEquals(event.getRecipient(), deserialized.getRecipient());
        assertEquals(event.getTemplateVariables().get("name"), deserialized.getTemplateVariables().get("name"));
    }

    @Test
    public void testSmsNotificationEventSerialization() throws Exception {
        SmsNotificationEvent event = SmsNotificationEvent.builder()
                .eventId("event-def")
                .eventType("notification.sms")
                .phoneNumber("1234567890")
                .message("Hello")
                .build();

        String json = objectMapper.writeValueAsString(event);
        SmsNotificationEvent deserialized = objectMapper.readValue(json, SmsNotificationEvent.class);

        assertEquals(event.getEventId(), deserialized.getEventId());
        assertEquals(event.getPhoneNumber(), deserialized.getPhoneNumber());
        assertEquals(event.getMessage(), deserialized.getMessage());
    }
}
