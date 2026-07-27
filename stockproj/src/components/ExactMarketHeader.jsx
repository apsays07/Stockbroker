import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { SignedIn, SignedOut, SignInButton, UserButton } from "@clerk/clerk-react";
import useMarketData from "../hooks/useMarketData";
import "./ExactMarketHeader.css";

const ExactMarketHeader = ({ activeTab = "Stocks", onSelectIndex }) => {
  const navigate = useNavigate();
  const [currentTab, setCurrentTab] = useState(activeTab);
  const { prices } = useMarketData();

  const handleTabClick = (tab) => {
    setCurrentTab(tab);
    if (tab === "Stocks") navigate("/dashboard");
    else if (tab === "F&O") navigate("/Futureandoption");
    else if (tab === "Mutual Funds") navigate("/mutual-funds");
  };

  const renderIndexBlock = (label, priceKey, fallbackBase) => {
    const p = prices[priceKey];
    const ltp = p?.ltp ?? fallbackBase;
    const change = p?.change ?? 0;
    const pct = p?.pct ?? 0;
    const isUp = change >= 0;

    const formattedLtp = ltp.toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });
    const formattedChange = (isUp ? "+" : "") + Math.abs(change).toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });
    const formattedPct = (isUp ? "+" : "") + pct.toFixed(2) + "%";

    return (
      <div
        className="exact-index-item"
        key={priceKey}
        style={{ cursor: "pointer" }}
        onClick={() => onSelectIndex?.({ name: label, val: ltp, change, changePercent: pct })}
      >
        <div className="exact-index-top">
          <span className="exact-index-label">{label}</span>
        </div>
        <div className="exact-index-bottom">
          <span className="exact-index-price">{formattedLtp}</span>
          <div className={`exact-index-change-col ${isUp ? "green" : "red"}`}>
            <span className="exact-pct-badge">{formattedPct}</span>
            <span className="exact-abs-val">{formattedChange}</span>
          </div>
          <div className="exact-sparkline-wrap">
            <svg width="85" height="34" viewBox="0 0 85 34">
              <defs>
                <linearGradient id={`grad-${priceKey}`} x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor={isUp ? "#00C28E" : "#EB5757"} stopOpacity="0.3" />
                  <stop offset="100%" stopColor={isUp ? "#00C28E" : "#EB5757"} stopOpacity="0.0" />
                </linearGradient>
              </defs>
              <path
                d={isUp ? "M 0,26 C 15,24 25,20 35,16 C 45,18 55,10 65,8 C 75,9 80,4 85,3 L 85,34 L 0,34 Z" : "M 0,4 C 15,7 25,12 38,18 C 50,14 62,22 72,25 C 78,24 82,28 85,30 L 85,34 L 0,34 Z"}
                fill={`url(#grad-${priceKey})`}
              />
              <path
                d={isUp ? "M 0,26 C 15,24 25,20 35,16 C 45,18 55,10 65,8 C 75,9 80,4 85,3" : "M 0,4 C 15,7 25,12 38,18 C 50,14 62,22 72,25 C 78,24 82,28 85,30"}
                fill="none"
                stroke={isUp ? "#00C28E" : "#EB5757"}
                strokeWidth="2"
                strokeLinecap="round"
              />
            </svg>
          </div>
        </div>
      </div>
    );
  };

  return (
    <div className="exact-header-wrapper">
      {/* ===== TOP NAVBAR ===== */}
      <header className="exact-navbar">
        {/* Left Nav Tabs */}
        <div className="exact-nav-tabs">
          {["Stocks", "F&O", "Mutual Funds"].map((tab) => (
            <button
              key={tab}
              className={`exact-tab-btn ${currentTab === tab ? "active" : ""}`}
              onClick={() => handleTabClick(tab)}
            >
              {tab}
              {currentTab === tab && <div className="exact-tab-indicator" />}
            </button>
          ))}
        </div>

        {/* Middle Search Bar */}
        <div className="exact-search-container">
          <svg className="exact-search-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#94A3B8" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <circle cx="11" cy="11" r="8" />
            <line x1="21" y1="21" x2="16.65" y2="16.65" />
          </svg>
          <input
            type="text"
            className="exact-search-input"
            placeholder="Search for stocks, mutual funds, ETFs..."
          />
          <span className="exact-kbd-badge">Ctrl + K</span>
        </div>

        {/* Right Action Icons & Profile */}
        <div className="exact-header-actions">
          <button className="exact-deposit-btn">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2.5" />
              <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
            </svg>
            Deposit
          </button>

          <button className="exact-bell-btn" title="Notifications">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#334155" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" />
              <path d="M10.3 21a1.94 1.94 0 0 0 3.4 0" />
            </svg>
            <span className="exact-bell-dot" />
          </button>

          <SignedOut>
            <SignInButton mode="modal">
              <div className="exact-avatar-circle" title="Account">A</div>
            </SignInButton>
          </SignedOut>
          <SignedIn>
            <UserButton afterSignOutUrl="/" />
          </SignedIn>
        </div>
      </header>

      {/* ===== MARKET INDICES CARD BAR ===== */}
      <div className="exact-indices-card">
        <div className="exact-indices-flex">
          {renderIndexBlock("NIFTY 50", "NIFTY50", 24225.50)}
          <div className="exact-divider" />
          {renderIndexBlock("SENSEX", "SENSEX", 77772.18)}
          <div className="exact-divider" />
          {renderIndexBlock("NIFTY BANK", "BANKNIFTY", 51647.23)}
          <div className="exact-divider" />
          {renderIndexBlock("FINNIFTY", "FINNIFTY", 26705.80)}

          <div className="exact-divider" />

          {/* Far Right: Market Status */}
          <div className="exact-market-status">
            <span className="exact-market-text">Market is</span>
            <span className="exact-status-badge open">Live</span>
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#64748B" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="m6 9 6 6 6-6" />
            </svg>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ExactMarketHeader;
