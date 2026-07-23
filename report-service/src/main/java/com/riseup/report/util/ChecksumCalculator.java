package com.riseup.report.util;

import java.security.MessageDigest;

public class ChecksumCalculator {

    public static String calculateSha256(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new RuntimeException("SHA-256 calculation failed", ex);
        }
    }
}
