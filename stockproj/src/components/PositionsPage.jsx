import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { Plus } from "lucide-react";
import "./PositionsPage.css";

const initialPositions = [
  {
    name: "NIFTY 23502 CALL",
    product: "INTRADAY",
    qty: 150,
    buyPrice: 142.5,
    ltp: 168.2,
    pnl: 3855.0,
    pnlPercent: 18.03,
    up: true,
  },
  {
    name: "BANKNIFTY 51647 PUT",
    product: "INTRADAY",
    qty: 75,
    buyPrice: 220.0,
    ltp: 198.4,
    pnl: -1620.0,
    pnlPercent: -9.81,
    up: false,
  },
];

const PositionsPage = () => {
  const [positions, setPositions] = useState(initialPositions);

  const handleClearAll = () => {
    setPositions([]);
  };

  return (
    <div className="positions-exact-page">
      <Sidebar activeTab="Positions" />

      <div className="positions-exact-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="positions-exact-main">
          {positions.length > 0 ? (
            <>
              <div className="positions-header-row">
                <div>
                  <h1 className="positions-page-title">Positions ({positions.length})</h1>
                  <p className="positions-page-subtitle">Active F&O and Intraday Trading Positions</p>
                </div>
                <button className="clear-positions-btn" onClick={handleClearAll}>
                  Exit All Positions
                </button>
              </div>

              <div className="holdings-table-card">
                <div className="holdings-table-header">
                  <span className="h-col-stock">Instrument / Contract</span>
                  <span className="h-col-qty">Product</span>
                  <span className="h-col-qty">Qty</span>
                  <span className="h-col-avg">Buy Price</span>
                  <span className="h-col-ltp">LTP</span>
                  <span className="h-col-pnl">P&L</span>
                </div>

                <div className="holdings-table-body">
                  {positions.map((item, idx) => (
                    <div className="holdings-row" key={idx}>
                      <div className="h-col-stock info">
                        <span className="stock-title-main">{item.name}</span>
                        <span className="stock-ticker-sub">NSE NFO</span>
                      </div>
                      <div className="h-col-qty val">{item.product}</div>
                      <div className="h-col-qty val">{item.qty}</div>
                      <div className="h-col-avg val">₹{item.buyPrice.toFixed(2)}</div>
                      <div className="h-col-ltp val">₹{item.ltp.toFixed(2)}</div>
                      <div className={`h-col-pnl val ${item.up ? "green" : "red"}`}>
                        <span>{item.up ? "+" : ""}₹{item.pnl.toFixed(2)}</span>
                        <span className="pnl-sub">({item.up ? "+" : ""}{item.pnlPercent.toFixed(2)}%)</span>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </>
          ) : (
            /* ═══ EXACT EMPTY STATE MATCH (ROCKET ILLUSTRATION) ═══ */
            <div className="positions-empty-container">
              <div className="empty-illustration-wrapper">
                {/* SVG Rocket Illustration */}
                <svg width="260" height="220" viewBox="0 0 260 220" fill="none">
                  {/* Background Mountains */}
                  <path d="M 10 200 L 70 100 L 130 200 Z" fill="none" stroke="#93C5FD" strokeWidth="1.8" />
                  <path d="M 50 200 L 120 70 L 190 200 Z" fill="#BFDBFE" opacity="0.6" />

                  {/* Launch Pad Tower Structure */}
                  <line x1="180" y1="50" x2="180" y2="200" stroke="#93C5FD" strokeWidth="1.5" />
                  <line x1="210" y1="50" x2="210" y2="200" stroke="#93C5FD" strokeWidth="1.5" />
                  <line x1="180" y1="70" x2="210" y2="90" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="210" y1="70" x2="180" y2="90" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="180" y1="100" x2="210" y2="120" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="210" y1="100" x2="180" y2="120" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="180" y1="130" x2="210" y2="150" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="210" y1="130" x2="180" y2="150" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="180" y1="160" x2="210" y2="180" stroke="#93C5FD" strokeWidth="1.2" />
                  <line x1="210" y1="160" x2="180" y2="180" stroke="#93C5FD" strokeWidth="1.2" />

                  {/* Rocket Body */}
                  <g transform="translate(130, 60)">
                    {/* Left Dark Half */}
                    <path d="M 20 0 C 20 0 0 40 0 90 L 20 90 Z" fill="#1E293B" />
                    {/* Right Emerald Half */}
                    <path d="M 20 0 C 20 0 40 40 40 90 L 20 90 Z" fill="#00C28E" />
                    {/* Fins */}
                    <path d="M 0 70 L -12 90 L 0 90 Z" fill="#1E293B" />
                    <path d="M 40 70 L 52 90 L 40 90 Z" fill="#00C28E" />
                    {/* Window */}
                    <circle cx="20" cy="35" r="5" fill="#ffffff" />
                    {/* Rocket Exhaust Nozzle */}
                    <rect x="14" y="90" width="12" height="6" fill="#F59E0B" />
                  </g>

                  {/* Launch Cloud Smoke Base */}
                  <path d="M 20 210 Q 40 170 70 210 Q 100 170 140 210 Q 180 170 220 210 Z" fill="#DBEAFE" />
                  <path d="M 40 220 Q 70 180 110 220 Q 150 180 190 220 Z" fill="#ffffff" />
                </svg>
              </div>

              {/* Text Side */}
              <div className="empty-text-wrapper">
                <h2 className="empty-title">No open positions</h2>
                <p className="empty-subtitle">
                  Equity intraday and MTF positions will appear here
                </p>
                <button
                  className="explore-stocks-btn"
                  onClick={() => setPositions(initialPositions)}
                >
                  Reload Mock Positions
                </button>
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
};

export default PositionsPage;
