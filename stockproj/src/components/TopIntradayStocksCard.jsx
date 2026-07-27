import React from "react";
import "./TopIntradayStocksCard.css";

const TopIntradayStocksCard = ({ stock, onClick }) => {
  return (
    <div className="intraday-stock-card" onClick={() => onClick && onClick(stock)} style={{ cursor: "pointer" }}>
      <div className="intraday-logo-box">
        {stock.logoType === "pinwheel" ? (
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
            <circle cx="8" cy="9" r="4.2" fill="#0284C7" />
            <circle cx="16" cy="9" r="4.2" fill="#00C28E" />
            <circle cx="12" cy="17" r="4.2" fill="#F59E0B" />
          </svg>
        ) : stock.logoBorder ? (
          <div className="intraday-bordered-logo" style={{ color: stock.logoColor }}>
            {stock.logoText}
          </div>
        ) : (
          <div className="intraday-filled-logo" style={{ background: stock.logoBg, color: stock.logoColor }}>
            {stock.logoText}
          </div>
        )}
      </div>

      <div className="intraday-card-body">
        <div className="intraday-stock-name">{stock.name}</div>
        <div className="intraday-stock-price">
          ₹{stock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
        </div>
        <div className="intraday-stock-chg">
          {stock.change.toFixed(2)} ({stock.changePercent.toFixed(2)}%)
        </div>
      </div>
    </div>
  );
};

export default TopIntradayStocksCard;
