package com.riseup.gateway.controller;

import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
public class DebugController {

    private final ReactiveDiscoveryClient discoveryClient;

    public DebugController(ReactiveDiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/debug/services")
    public Flux<String> getServices() {
        return discoveryClient.getServices();
    }

    @GetMapping("/debug/instances/{serviceId}")
    public Flux<String> getInstances(@PathVariable String serviceId) {
        return discoveryClient.getInstances(serviceId)
                .map(instance -> String.format("id=%s, service=%s, host=%s, port=%d, uri=%s",
                        instance.getInstanceId(),
                        instance.getServiceId(),
                        instance.getHost(),
                        instance.getPort(),
                        instance.getUri()));
    }
}
