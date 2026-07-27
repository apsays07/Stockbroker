package com.riseup.backend.controller;

import com.riseup.backend.model.IndexData;
import com.riseup.backend.service.IndexService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@Tag(name = "Market Data", description = "Endpoints for retrieving stock quotes, historical data, search, and market gainers/losers")
public class IndexController {

    private final IndexService indexService;

    public IndexController(IndexService indexService) {
        this.indexService = indexService;
    }

    @GetMapping("/indices")
    @Operation(summary = "Get Market Indices", description = "Retrieves live data for major market indices (e.g. NIFTY 50, SENSEX)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Indices data retrieved successfully")
    })
    public Map<String, IndexData> getIndices() {
        return indexService.getIndicesData();
    }

    @GetMapping("/instance")
    @Operation(summary = "Get Instance Info", description = "Retrieves information about the current backend instance handling the request")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instance info retrieved successfully")
    })
    public Map<String, String> getInstanceInfo() {
        String hostname = System.getenv("HOSTNAME");
        if (hostname == null || hostname.isEmpty()) {
            try {
                hostname = java.net.InetAddress.getLocalHost().getHostName();
            } catch (java.net.UnknownHostException e) {
                hostname = "unknown";
            }
        }
        String instanceName = System.getenv("INSTANCE_NAME");
        if (instanceName == null || instanceName.isEmpty()) {
            instanceName = hostname;
        }
        return Map.of(
            "instance", instanceName,
            "hostname", hostname,
            "pid", String.valueOf(ProcessHandle.current().pid()),
            "timestamp", java.time.Instant.now().toString(),
            "version", "1.0.0"
        );
    }
}
