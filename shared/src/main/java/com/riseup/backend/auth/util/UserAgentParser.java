package com.riseup.backend.auth.util;

import com.riseup.backend.auth.dto.response.DeviceInfoResponse;
import org.springframework.stereotype.Component;

@Component
public class UserAgentParser {

    public DeviceInfoResponse parse(String userAgentHeader) {
        if (userAgentHeader == null || userAgentHeader.isBlank()) {
            return new DeviceInfoResponse("Unknown Device", "Unknown Browser", "Unknown OS", "Unknown");
        }

        String userAgent = userAgentHeader.toLowerCase();
        String browser = "Unknown Browser";
        String os = "Unknown OS";
        String deviceName = "Desktop"; // Default

        // Extract OS
        if (userAgent.contains("windows")) {
            os = "Windows";
        } else if (userAgent.contains("macintosh") || userAgent.contains("mac os")) {
            os = "macOS";
        } else if (userAgent.contains("iphone")) {
            os = "iOS";
            deviceName = "iPhone Mobile";
        } else if (userAgent.contains("ipad")) {
            os = "iOS";
            deviceName = "iPad Tablet";
        } else if (userAgent.contains("android")) {
            os = "Android";
            deviceName = "Android Mobile";
        } else if (userAgent.contains("linux")) {
            os = "Linux";
        }

        // Extract Browser
        if (userAgent.contains("edg/")) {
            browser = "Edge";
        } else if (userAgent.contains("chrome") && !userAgent.contains("chromium")) {
            browser = "Chrome";
        } else if (userAgent.contains("safari") && !userAgent.contains("chrome")) {
            browser = "Safari";
        } else if (userAgent.contains("firefox")) {
            browser = "Firefox";
        } else if (userAgent.contains("opera") || userAgent.contains("opr/")) {
            browser = "Opera";
        }

        return new DeviceInfoResponse(deviceName, browser, os, userAgentHeader);
    }
}
