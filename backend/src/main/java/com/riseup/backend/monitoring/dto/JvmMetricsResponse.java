package com.riseup.backend.monitoring.dto;

import java.util.Map;

public class JvmMetricsResponse {
    private Map<String, Object> memory;
    private Map<String, Object> threads;
    private Map<String, Object> gc;
    private Map<String, Object> cpu;
    private Map<String, Object> fileDescriptors;

    public JvmMetricsResponse() {}

    public JvmMetricsResponse(Map<String, Object> memory, Map<String, Object> threads, Map<String, Object> gc, Map<String, Object> cpu, Map<String, Object> fileDescriptors) {
        this.memory = memory;
        this.threads = threads;
        this.gc = gc;
        this.cpu = cpu;
        this.fileDescriptors = fileDescriptors;
    }

    public Map<String, Object> getMemory() { return memory; }
    public void setMemory(Map<String, Object> memory) { this.memory = memory; }

    public Map<String, Object> getThreads() { return threads; }
    public void setThreads(Map<String, Object> threads) { this.threads = threads; }

    public Map<String, Object> getGc() { return gc; }
    public void setGc(Map<String, Object> gc) { this.gc = gc; }

    public Map<String, Object> getCpu() { return cpu; }
    public void setCpu(Map<String, Object> cpu) { this.cpu = cpu; }

    public Map<String, Object> getFileDescriptors() { return fileDescriptors; }
    public void setFileDescriptors(Map<String, Object> fileDescriptors) { this.fileDescriptors = fileDescriptors; }
}
