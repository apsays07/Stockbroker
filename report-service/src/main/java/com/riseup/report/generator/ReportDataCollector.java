package com.riseup.report.generator;

import com.riseup.report.entity.enums.ReportType;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

@Component
public class ReportDataCollector {

    public List<Map<String, Object>> collectDataset(ReportType reportType, UUID userId, Instant snapshotTimestamp) {
        List<Map<String, Object>> records = new ArrayList<>();

        if (reportType == ReportType.TRADE_HISTORY || reportType == ReportType.CONTRACT_NOTE) {
            records.add(Map.of(
                    "tradeId", "TRD-1001",
                    "symbol", "TCS",
                    "side", "BUY",
                    "quantity", 50,
                    "price", 3450.00,
                    "amount", 172500.00,
                    "timestamp", snapshotTimestamp.toString()
            ));
            records.add(Map.of(
                    "tradeId", "TRD-1002",
                    "symbol", "INFY",
                    "side", "SELL",
                    "quantity", 20,
                    "price", 1520.50,
                    "amount", 30410.00,
                    "timestamp", snapshotTimestamp.toString()
            ));
        } else if (reportType == ReportType.HOLDINGS || reportType == ReportType.PORTFOLIO_SUMMARY) {
            records.add(Map.of(
                    "symbol", "RELIANCE",
                    "quantity", 100,
                    "avgPrice", 2400.00,
                    "currentPrice", 2550.00,
                    "totalValue", 255000.00,
                    "pnl", 15000.00
            ));
            records.add(Map.of(
                    "symbol", "HDFCBANK",
                    "quantity", 75,
                    "avgPrice", 1600.00,
                    "currentPrice", 1680.00,
                    "totalValue", 126000.00,
                    "pnl", 6000.00
            ));
        } else {
            records.add(Map.of(
                    "date", snapshotTimestamp.toString(),
                    "category", "TRANSACTION",
                    "description", "Wallet Deposit via UPI",
                    "amount", 50000.00,
                    "balance", 150000.00
            ));
        }

        return records;
    }
}
