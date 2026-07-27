package com.riseup.notification.controller;

import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.dto.NotificationRequest;
import com.riseup.notification.dto.SendEmailTestRequest;
import com.riseup.notification.dto.SendPushTestRequest;
import com.riseup.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class NotificationTestController {

    private final NotificationService notificationService;

    @PostMapping("/email")
    public ResponseEntity<NotificationDTO> testEmail(@Valid @RequestBody SendEmailTestRequest request) {
        NotificationRequest notifReq = NotificationRequest.builder()
                .userId(java.util.UUID.randomUUID())
                .recipient(request.getTo())
                .channel("EMAIL")
                .category("SYSTEM")
                .priority("HIGH")
                .templateKey("SYSTEM_TEST")
                .variables(Map.of("subject", request.getSubject(), "content", request.getBody()))
                .build();
        return ResponseEntity.ok(notificationService.sendNotification(notifReq));
    }

    @PostMapping("/push")
    public ResponseEntity<NotificationDTO> testPush(@Valid @RequestBody SendPushTestRequest request) {
        NotificationRequest notifReq = NotificationRequest.builder()
                .userId(request.getUserId())
                .recipient(request.getUserId().toString())
                .channel("PUSH")
                .category("SYSTEM")
                .priority("HIGH")
                .templateKey("SYSTEM_TEST")
                .variables(Map.of("title", request.getTitle(), "message", request.getMessage()))
                .build();
        return ResponseEntity.ok(notificationService.sendNotification(notifReq));
    }
}
