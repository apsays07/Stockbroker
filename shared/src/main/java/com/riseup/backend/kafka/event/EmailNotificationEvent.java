package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EmailNotificationEvent extends BaseEvent {
    private String recipient;
    private String subject;
    private String templateName;
    private Map<String, Object> templateVariables;
}
