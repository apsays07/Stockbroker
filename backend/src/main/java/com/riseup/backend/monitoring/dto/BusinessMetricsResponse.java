package com.riseup.backend.monitoring.dto;

import java.util.Map;

public class BusinessMetricsResponse {
    private Map<String, Object> authentication;
    private Map<String, Object> trading;
    private Map<String, Object> wallet;
    private Map<String, Object> portfolio;
    private Map<String, Object> notifications;
    private Map<String, Object> audits;
    private Map<String, Object> kpis;

    public BusinessMetricsResponse() {}

    public BusinessMetricsResponse(Map<String, Object> authentication, Map<String, Object> trading, Map<String, Object> wallet, Map<String, Object> portfolio, Map<String, Object> notifications, Map<String, Object> audits, Map<String, Object> kpis) {
        this.authentication = authentication;
        this.trading = trading;
        this.wallet = wallet;
        this.portfolio = portfolio;
        this.notifications = notifications;
        this.audits = audits;
        this.kpis = kpis;
    }

    public Map<String, Object> getAuthentication() { return authentication; }
    public void setAuthentication(Map<String, Object> authentication) { this.authentication = authentication; }

    public Map<String, Object> getTrading() { return trading; }
    public void setTrading(Map<String, Object> trading) { this.trading = trading; }

    public Map<String, Object> getWallet() { return wallet; }
    public void setWallet(Map<String, Object> wallet) { this.wallet = wallet; }

    public Map<String, Object> getPortfolio() { return portfolio; }
    public void setPortfolio(Map<String, Object> portfolio) { this.portfolio = portfolio; }

    public Map<String, Object> getNotifications() { return notifications; }
    public void setNotifications(Map<String, Object> notifications) { this.notifications = notifications; }

    public Map<String, Object> getAudits() { return audits; }
    public void setAudits(Map<String, Object> audits) { this.audits = audits; }

    public Map<String, Object> getKpis() { return kpis; }
    public void setKpis(Map<String, Object> kpis) { this.kpis = kpis; }
}
