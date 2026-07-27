import React, { useState } from "react";
import { ChevronDown, ChevronRight } from "lucide-react";
import "./TopMoversTable.css";

const initialMovers = {
  Gainers: [
    {
      name: "Eternal (Zomato)",
      price: 295.85,
      change: 15.85,
      changePercent: 5.66,
      volume: "4,80,12,383",
      logoType: "zomato",
      up: true,
    },
    {
      name: "Interglobe Aviation",
      price: 5230.0,
      change: 245.0,
      changePercent: 4.91,
      volume: "17,31,299",
      logoType: "indigo",
      up: true,
    },
    {
      name: "Lodha Developers",
      price: 1198.7,
      change: 54.6,
      changePercent: 4.77,
      volume: "49,71,286",
      logoType: "lodha",
      up: true,
    },
    {
      name: "Infosys",
      price: 1079.2,
      change: 38.3,
      changePercent: 3.68,
      volume: "1,59,56,349",
      logoType: "infosys",
      up: true,
    },
    {
      name: "Cholamandalam Invest",
      price: 1785.2,
      change: 60.8,
      changePercent: 3.53,
      volume: "19,63,093",
      logoType: "chola",
      up: true,
    },
    {
      name: "Bajaj Finance",
      price: 1048.3,
      change: 35.5,
      changePercent: 3.51,
      volume: "76,10,916",
      logoType: "bajaj",
      up: true,
    },
  ],
  Losers: [
    {
      name: "TATAGOLD ETF",
      price: 13.5,
      change: -0.32,
      changePercent: -2.32,
      volume: "82,14,500",
      logoType: "generic",
      color: "#EB5757",
      up: false,
    },
    {
      name: "HDFC Bank Ltd",
      price: 1610.2,
      change: -14.8,
      changePercent: -0.91,
      volume: "1,12,40,900",
      logoType: "generic",
      color: "#EB5757",
      up: false,
    },
    {
      name: "Vedanta Ltd",
      price: 273.45,
      change: -9.1,
      changePercent: -3.22,
      volume: "54,20,100",
      logoType: "generic",
      color: "#EB5757",
      up: false,
    },
  ],
  "Volume shockers": [
    {
      name: "Suzlon Energy",
      price: 64.2,
      change: 3.05,
      changePercent: 4.99,
      volume: "12,40,80,000",
      logoType: "generic",
      color: "#00C28E",
      up: true,
    },
    {
      name: "Tata Steel Ltd",
      price: 168.9,
      change: 3.4,
      changePercent: 2.05,
      volume: "8,90,50,000",
      logoType: "generic",
      color: "#00C28E",
      up: true,
    },
  ],
};

const TopMoversTable = () => {
  const [activeCategory, setActiveCategory] = useState("Gainers");

  const moversList = initialMovers[activeCategory] || initialMovers["Gainers"];

  return (
    <div className="top-movers-section">
      {/* Title */}
      <h3 className="movers-section-title">Top movers today</h3>

      {/* Filter Chips */}
      <div className="movers-filter-row">
        {["Gainers", "Losers", "Volume shockers"].map((cat) => (
          <button
            key={cat}
            className={`movers-filter-chip ${activeCategory === cat ? "active" : ""}`}
            onClick={() => setActiveCategory(cat)}
          >
            {cat}
          </button>
        ))}

        <div className="movers-dropdown-chip">
          <span>NIFTY 100</span>
          <ChevronDown size={14} />
        </div>
      </div>

      {/* Table Container */}
      <div className="movers-table-card">
        <div className="movers-table-header">
          <span className="col-company">Company</span>
          <span className="col-chart">Trend</span>
          <span className="col-price">Market price (1D)</span>
          <span className="col-volume">Volume</span>
        </div>

        <div className="movers-table-body">
          {moversList.map((item, index) => (
            <div className="movers-row" key={index}>
              {/* Company Info */}
              <div className="col-company-info">
                <div className="mover-logo-box">
                  {item.logoType === "zomato" && (
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
                      <circle cx="12" cy="12" r="10" fill="#0f172a" />
                      <path d="M7 8h10M7 12h10M7 16h6" stroke="#ffffff" strokeWidth="2" strokeLinecap="round" />
                    </svg>
                  )}
                  {item.logoType === "indigo" && (
                    <div className="indigo-logo-bg">
                      <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                        <path d="M12 2L2 12l10 10 10-10L12 2z" fill="#ffffff" />
                      </svg>
                    </div>
                  )}
                  {item.logoType === "lodha" && (
                    <span className="lodha-text">LODHA</span>
                  )}
                  {item.logoType === "infosys" && (
                    <div className="infosys-logo-bg">infy</div>
                  )}
                  {item.logoType === "chola" && (
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                      <path d="M12 3v18M3 12h18" stroke="#DC2626" strokeWidth="3" />
                    </svg>
                  )}
                  {item.logoType === "bajaj" && (
                    <div className="bajaj-logo-bg">B</div>
                  )}
                  {item.logoType === "generic" && (
                    <div className="generic-logo-bg" style={{ color: item.color }}>
                      {item.name.substring(0, 2)}
                    </div>
                  )}
                </div>
                <span className="mover-company-name">{item.name}</span>
              </div>

              {/* Sparkline Trend */}
              <div className="col-chart-box">
                <svg width="110" height="24" viewBox="0 0 110 24">
                  <line x1="0" y1="18" x2="110" y2="18" stroke="#e2e8f0" strokeDasharray="3 3" strokeWidth="1" />
                  <path
                    d={
                      item.up
                        ? "M 0,16 Q 25,12 50,8 T 110,4"
                        : "M 0,4 Q 25,8 50,12 T 110,18"
                    }
                    fill="none"
                    stroke={item.up ? "#00C28E" : "#EB5757"}
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              </div>

              {/* Market Price (1D) */}
              <div className="col-price-box">
                <span className="mover-price-main">
                  ₹{item.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                </span>
                <span className={`mover-price-chg ${item.up ? "green" : "red"}`}>
                  {item.up ? "" : ""}
                  {item.change.toFixed(2)} ({item.up ? "" : ""}
                  {item.changePercent.toFixed(2)}%)
                </span>
              </div>

              {/* Volume */}
              <div className="col-volume-val">{item.volume}</div>
            </div>
          ))}
        </div>
      </div>

      {/* Bottom Link */}
      <a href="#" className="movers-see-more-link">
        See more <ChevronRight size={16} />
      </a>
    </div>
  );
};

export default TopMoversTable;
