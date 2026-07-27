package com.riseup.market.controller;

import com.riseup.market.dto.IndexData;
import com.riseup.market.dto.MarketOverviewResponse;
import com.riseup.market.service.IndexService;
import com.riseup.market.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/market")
@RequiredArgsConstructor
@Slf4j
public class MarketController {

    private final StockService stockService;
    private final IndexService indexService;

    @GetMapping("/overview")
    public ResponseEntity<MarketOverviewResponse> getMarketOverview() {
        log.info("Request to fetch market overview statistics");
        MarketOverviewResponse response = stockService.getMarketOverview();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/indices")
    public ResponseEntity<Map<String, IndexData>> getIndicesData() {
        log.info("Request to fetch market index updates");
        Map<String, IndexData> response = indexService.getIndicesData();
        return ResponseEntity.ok(response);
    }
}
