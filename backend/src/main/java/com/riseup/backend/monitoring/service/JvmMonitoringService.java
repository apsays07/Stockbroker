package com.riseup.backend.monitoring.service;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.lang.management.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JvmMonitoringService {

    private final MeterRegistry meterRegistry;

    public JvmMonitoringService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public Map<String, Object> getMemoryMetrics() {
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = memory.getHeapMemoryUsage();
        MemoryUsage nonHeap = memory.getNonHeapMemoryUsage();

        Map<String, Object> map = new HashMap<>();
        map.put("heapUsedBytes", heap.getUsed());
        map.put("heapMaxBytes", heap.getMax());
        map.put("heapCommittedBytes", heap.getCommitted());
        map.put("nonHeapUsedBytes", nonHeap.getUsed());
        map.put("nonHeapMaxBytes", nonHeap.getMax());
        
        double heapAfterGc = 0;
        try {
            heapAfterGc = meterRegistry.find("jvm.gc.memory.allocated").gauge().value();
        } catch (Exception e) {
            heapAfterGc = heap.getUsed();
        }
        map.put("heapUsedAfterGcBytes", heapAfterGc);
        
        return map;
    }

    public Map<String, Object> getThreadMetrics() {
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        Map<String, Object> map = new HashMap<>();
        map.put("liveThreadsCount", threads.getThreadCount());
        map.put("peakThreadsCount", threads.getPeakThreadCount());
        map.put("daemonThreadsCount", threads.getDaemonThreadCount());
        map.put("totalStartedThreadsCount", threads.getTotalStartedThreadCount());

        long[] deadlocked = threads.findDeadlockedThreads();
        map.put("deadlockedThreadsCount", deadlocked != null ? deadlocked.length : 0);

        return map;
    }

    public Map<String, Object> getGcMetrics() {
        List<GarbageCollectorMXBean> gcs = ManagementFactory.getGarbageCollectorMXBeans();
        Map<String, Object> map = new HashMap<>();
        long count = 0;
        long time = 0;
        for (GarbageCollectorMXBean gc : gcs) {
            count += gc.getCollectionCount();
            time += gc.getCollectionTime();
        }
        map.put("gcCollectionsCount", count);
        map.put("gcCollectionTimeMs", time);
        
        double gcPauseMax = 0;
        try {
            gcPauseMax = meterRegistry.find("jvm.gc.pause").timer().max(java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            gcPauseMax = 0.0;
        }
        map.put("gcPauseMaxMs", gcPauseMax);
        
        return map;
    }

    public Map<String, Object> getCpuMetrics() {
        Map<String, Object> map = new HashMap<>();
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        map.put("availableProcessors", os.getAvailableProcessors());
        map.put("systemLoadAverage", os.getSystemLoadAverage());
        
        double systemCpu = 0;
        double processCpu = 0;
        if (os instanceof com.sun.management.OperatingSystemMXBean) {
            com.sun.management.OperatingSystemMXBean sunOs = (com.sun.management.OperatingSystemMXBean) os;
            systemCpu = sunOs.getCpuLoad();
            processCpu = sunOs.getProcessCpuLoad();
        }
        map.put("systemCpuLoad", systemCpu);
        map.put("processCpuLoad", processCpu);

        return map;
    }

    public Map<String, Object> getFileDescriptorMetrics() {
        Map<String, Object> map = new HashMap<>();
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        long open = -1;
        long max = -1;
        if (os instanceof com.sun.management.UnixOperatingSystemMXBean) {
            com.sun.management.UnixOperatingSystemMXBean unixOs = (com.sun.management.UnixOperatingSystemMXBean) os;
            open = unixOs.getOpenFileDescriptorCount();
            max = unixOs.getMaxFileDescriptorCount();
        }
        map.put("openFileDescriptors", open);
        map.put("maxFileDescriptors", max);
        return map;
    }
}
