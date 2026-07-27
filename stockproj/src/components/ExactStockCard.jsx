import React from "react";
import "./ExactStockCard.css";

const ExactStockCard = ({ stock, onClick }) => {
  const isUp = stock.up;

  return (
    <div className="exact-stock-card" onClick={() => onClick && onClick(stock)} style={{ cursor: "pointer" }}>
      <div className="exact-logo-box">
        {stock.logoType === "globe" && (
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="9" stroke="#00C28E" strokeWidth="2" />
            <path d="M2.5 12h19M12 2.5a14 14 0 0 1 4 9.5 14 14 0 0 1-4 9.5 14 14 0 0 1-4-9.5z" stroke="#3B82F6" strokeWidth="1.8" />
          </svg>
        )}
        {stock.logoType === "tata" && (
          <div className="tata-logo-badge">
            <span className="tata-text">TATA</span>
            <span className="tata-sub">MUTUAL FUND</span>
          </div>
        )}
        {stock.logoType === "shield" && (
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="9" stroke="#00C28E" strokeWidth="2" />
            <path d="M12 7v10M7 12h10" stroke="#00C28E" strokeWidth="2" strokeLinecap="round" />
          </svg>
        )}
        {stock.logoType === "generic" && (
          <div className="generic-avatar" style={{ background: `${stock.color || "#00C28E"}15`, color: stock.color || "#00C28E" }}>
            {stock.ticker.substring(0, 2)}
          </div>
        )}
      </div>

      <div className="exact-card-body">
        <div className="exact-stock-title">{stock.name}</div>
        <div className="exact-stock-price">
          ₹{stock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
        </div>
        <div className={`exact-stock-chg ${isUp ? "green" : "red"}`}>
          {isUp ? "+" : ""}{stock.change.toFixed(2)} ({isUp ? "+" : ""}{stock.changePercent.toFixed(2)}%)
        </div>
      </div>
    </div>
  );
};

export default ExactStockCard;
