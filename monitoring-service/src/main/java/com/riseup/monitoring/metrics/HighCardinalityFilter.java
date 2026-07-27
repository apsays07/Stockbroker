package com.riseup.monitoring.metrics;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class HighCardinalityFilter {

    private static final Pattern UUID_PATTERN = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    public String sanitizeTagValue(String tagValue) {
        if (tagValue == null) return "unknown";
        if (UUID_PATTERN.matcher(tagValue).find()) {
            return "{id}";
        }
        return tagValue;
    }
}
