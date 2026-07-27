import React from "react";
import useMarketData from "../hooks/useMarketData";
import "./IndicesTopBar.css";

const GlobeIcon = () => (
  <svg
    className="tmt-globe-icon"
    width="16"
    height="16"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <circle cx="12" cy="12" r="10" />
    <line x1="2" y1="12" x2="22" y2="12" />
    <path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z" />
  </svg>
);

function IndicesTopBar() {
  const { prices } = useMarketData();

  const renderIndex = (label, priceKey, fallbackBase) => {
    const p = prices[priceKey];
    const ltp = p?.ltp ?? fallbackBase;
    const change = p?.change ?? 0;
    const pct = p?.pct ?? 0;
    const isUp = change >= 0;

    const formattedLtp = ltp.toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });
    const formattedChange = Math.abs(change).toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });
    const formattedPct = Math.abs(pct).toFixed(2);

    return (
      <div className="top-bar-index-item" key={priceKey}>
        <span className="top-bar-index-name">{label}</span>
        <span className="top-bar-index-value">{formattedLtp}</span>
        <span className={`top-bar-index-change ${isUp ? "up" : "down"}`}>
          {isUp ? "" : "-"}{formattedChange} ({isUp ? "" : "-"}{formattedPct}%)
        </span>
      </div>
    );
  };

  return (
    <div className="indices-top-bar">
      <div className="indices-top-bar-container">
        <div className="indices-top-bar-list">
          {renderIndex("NIFTY", "NIFTY50", 24225.50)}
          {renderIndex("SENSEX", "SENSEX", 77772.18)}
          {renderIndex("BANKNIFTY", "BANKNIFTY", 57864.35)}
          {renderIndex("MIDCPNIFTY", "MIDCPNIFTY", 14731.60)}
          {renderIndex("FINNIFTY", "FINNIFTY", 26705.80)}
        </div>
        <div className="indices-top-bar-right">
          <button className="globe-icon-button" title="Global Markets">
            <GlobeIcon />
          </button>
        </div>
      </div>
    </div>
  );
}

export default IndicesTopBar;
