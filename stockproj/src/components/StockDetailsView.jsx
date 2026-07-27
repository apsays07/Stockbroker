import React, { useState } from "react";
import {
  ArrowLeft,
  Bell,
  Bookmark,
  ChevronDown,
  Settings,
  TrendingUp,
  CheckCircle2,
} from "lucide-react";
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  ResponsiveContainer,
} from "recharts";
import ExactMarketHeader from "./ExactMarketHeader";
import Sidebar from "./Sidebar";
import "./StockDetailsView.css";

/* ── Generate 120-Point High-Density Tick Graph ── */
function generateDetailedTicks(basePrice) {
  const times = ["09:15", "10:00", "10:45", "11:30", "12:15", "13:00", "13:45", "14:30", "15:15", "15:30"];
  const patternMultipliers = [
    0.0, 0.4, 1.2, 2.5, 3.2, 1.8, 1.1, 1.7, 2.2, 1.4, 2.0, 1.5, 2.8, 3.1, 2.6, 2.2,
    2.5, 2.1, 1.9, 2.3, 1.8, 2.4, 2.9, 2.6, 2.3, 2.8, 3.4, 3.0, 2.7, 2.9, 2.8, 2.6,
    2.8, 2.7, 2.9, 2.8, 2.6, 2.4, 2.7, 2.9, 2.8, 3.0, 2.9, 2.7, 2.8, 2.9, 2.8, 2.7,
    2.6, 2.4, 2.6, 2.8, 2.7, 2.9, 2.8, 2.6, 2.7, 2.9, 2.8, 3.1, 3.8, 4.2, 3.6, 3.4,
    3.6, 3.3, 3.2, 3.4, 3.5, 3.4, 3.7, 3.6, 3.5, 3.4, 3.6, 3.5, 3.4, 3.3, 3.5, 3.4,
    3.6, 3.5, 3.7, 3.6, 3.5, 3.7, 3.6, 3.5, 3.7, 3.9, 3.6, 3.7, 3.9, 3.7, 3.5, 3.8,
    4.1, 3.9, 4.6, 5.2
  ];

  const totalPoints = patternMultipliers.length;
  const data = [];

  for (let i = 0; i < totalPoints; i++) {
    const noise = Math.sin(i * 12.3) * (basePrice * 0.008) + Math.cos(i * 7.1) * (basePrice * 0.005);
    const trend = (patternMultipliers[i] / 5.2) * (basePrice * 0.1176);
    const value = parseFloat((basePrice * 0.89 + trend + noise).toFixed(2));

    let timeLabel = "";
    const step = Math.floor(totalPoints / (times.length - 1));
    if (i % step === 0 && Math.floor(i / step) < times.length) {
      timeLabel = times[Math.floor(i / step)];
    }

    data.push({
      date: timeLabel,
      value: value,
    });
  }

  // Force last point to match stock price
  data[data.length - 1].value = basePrice;
  data[data.length - 1].date = "15:30";
  return data;
}

const StockDetailsView = ({ stock, onBack }) => {
  const [orderSide, setOrderSide] = useState("BUY");
  const [productType, setProductType] = useState("Delivery");
  const [orderType, setOrderType] = useState("Limit");
  const [quantity, setQuantity] = useState(1);
  const [limitPrice, setLimitPrice] = useState(
    stock ? stock.price.toString() : "199.61"
  );
  const [activeFilter, setActiveFilter] = useState("1D");
  const [isBookmarked, setIsBookmarked] = useState(false);
  const [orderSuccess, setOrderSuccess] = useState(false);

  // Fallback stock if none selected
  const currentStock = stock || {
    name: "Ratnaveer Precision Engineering",
    ticker: "RATNAVEER",
    exchange: "NSE",
    price: 199.61,
    change: 21.0,
    changePercent: 11.76,
    logoType: "pinwheel",
  };

  const chartData = generateDetailedTicks(currentStock.price);
  const approxRequired = (
    (parseFloat(limitPrice) || currentStock.price) * (parseInt(quantity, 10) || 1)
  ).toFixed(2);

  const handlePlaceOrder = () => {
    setOrderSuccess(true);
    setTimeout(() => setOrderSuccess(false), 3500);
  };

  return (
    <div className="stock-details-page">
      <Sidebar activeTab="Stocks" />

      <div className="stock-details-body">
        <ExactMarketHeader activeTab="Stocks" />

        {/* ── TOP BACK NAVIGATION BAR ── */}
        <div className="stock-details-top-bar">
          <button className="stock-back-btn" onClick={onBack}>
            <ArrowLeft size={18} />
            <span>Back to Dashboard</span>
          </button>
        </div>

        {/* ── MAIN CONTENT 2-COLUMN GRID ── */}
        <main className="stock-details-main">
          <div className="stock-details-grid">
            {/* ═══ LEFT COLUMN (70%): LARGE GRAPH & STOCK OVERVIEW ═══ */}
            <div className="stock-left-col">
              {/* Header Info Row */}
              <div className="stock-header-card">
                <div className="stock-header-left">
                  <div className="stock-details-logo">
                    {currentStock.logoType === "pinwheel" ? (
                      <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
                        <circle cx="8" cy="9" r="4.2" fill="#0284C7" />
                        <circle cx="16" cy="9" r="4.2" fill="#00C28E" />
                        <circle cx="12" cy="17" r="4.2" fill="#F59E0B" />
                      </svg>
                    ) : (
                      <div className="stock-logo-initial">
                        {currentStock.name.substring(0, 2).toUpperCase()}
                      </div>
                    )}
                  </div>

                  <div className="stock-meta-info">
                    <div className="stock-ticker-row">
                      <span className="stock-ticker-tag">
                        {currentStock.ticker || "RATNAVEER"} • {currentStock.exchange || "NSE"}
                      </span>
                      <ChevronDown size={14} className="ticker-chevron" />
                    </div>
                    <h1 className="stock-full-name">{currentStock.name}</h1>
                  </div>
                </div>

                {/* Right Action Icons */}
                <div className="stock-action-icons">
                  <button className="icon-circle-btn" title="Set Alert">
                    <Bell size={18} />
                  </button>
                  <button
                    className={`icon-circle-btn ${isBookmarked ? "bookmarked" : ""}`}
                    onClick={() => setIsBookmarked(!isBookmarked)}
                    title="Add to Watchlist"
                  >
                    <Bookmark size={18} fill={isBookmarked ? "#00C28E" : "none"} color={isBookmarked ? "#00C28E" : "#64748B"} />
                  </button>
                </div>
              </div>

              {/* Price Display Row */}
              <div className="stock-price-display-row">
                <span className="stock-main-price">
                  ₹{currentStock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                </span>
                <span className="stock-price-chg green">
                  +{currentStock.change ? currentStock.change.toFixed(2) : "21.00"} (+{currentStock.changePercent ? currentStock.changePercent.toFixed(2) : "11.76"}%)
                </span>
                <span className="stock-period-tag">1D</span>
              </div>

              {/* ── LARGE HIGH-RESOLUTION INTERACTIVE CHART ── */}
              <div className="stock-big-chart-card">
                <ResponsiveContainer width="100%" height={380}>
                  <AreaChart
                    data={chartData}
                    margin={{ top: 20, right: 20, left: 10, bottom: 0 }}
                  >
                    <defs>
                      <linearGradient id="bigStockGreenGrad" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="#00C28E" stopOpacity={0.28} />
                        <stop offset="60%" stopColor="#00C28E" stopOpacity={0.05} />
                        <stop offset="100%" stopColor="#00C28E" stopOpacity={0.0} />
                      </linearGradient>
                      <filter id="bigStockNeonGlow" x="-20%" y="-20%" width="140%" height="140%">
                        <feDropShadow dx="0" dy="4" stdDeviation="4" floodColor="#00C28E" floodOpacity="0.35" />
                      </filter>
                    </defs>

                    <CartesianGrid strokeDasharray="4 4" vertical={false} stroke="#f1f5f9" />

                    <XAxis
                      dataKey="date"
                      axisLine={false}
                      tickLine={false}
                      tick={{ fontSize: 11.5, fill: "#94A3B8", fontWeight: 500 }}
                      dy={8}
                    />
                    <YAxis
                      axisLine={false}
                      tickLine={false}
                      tick={{ fontSize: 11.5, fill: "#94A3B8", fontWeight: 500 }}
                      tickFormatter={(v) => `₹${v.toFixed(1)}`}
                      domain={["dataMin - 2", "dataMax + 2"]}
                      width={65}
                    />
                    <Tooltip
                      content={({ active, payload, label }) => {
                        if (!active || !payload || !payload.length) return null;
                        return (
                          <div className="stock-chart-tooltip">
                            <span className="tooltip-dot" />
                            <span className="tooltip-time">{label || "Tick"}</span>
                            <span className="tooltip-val">₹{payload[0].value.toFixed(2)}</span>
                          </div>
                        );
                      }}
                    />
                    <Area
                      type="linear"
                      dataKey="value"
                      stroke="#00C28E"
                      strokeWidth={2.5}
                      filter="url(#bigStockNeonGlow)"
                      fill="url(#bigStockGreenGrad)"
                      activeDot={{
                        r: 6,
                        fill: "#00C28E",
                        stroke: "#ffffff",
                        strokeWidth: 2.5,
                      }}
                    />
                  </AreaChart>
                </ResponsiveContainer>

                {/* Timeframe Filter Pills Bar */}
                <div className="stock-chart-timeframes">
                  {["1D", "1W", "1M", "1Y", "5Y", "ALL"].map((tf) => (
                    <button
                      key={tf}
                      className={`tf-pill-btn ${activeFilter === tf ? "active" : ""}`}
                      onClick={() => setActiveFilter(tf)}
                    >
                      {tf}
                    </button>
                  ))}
                </div>
              </div>
            </div>

            {/* ═══ RIGHT COLUMN (30%): ORDER EXECUTION PANEL ═══ */}
            <div className="stock-right-col">
              <div className="stock-order-panel">
                {/* Header Stock Summary */}
                <div className="order-panel-header">
                  <h2 className="order-stock-title">{currentStock.name}</h2>
                  <div className="order-stock-sub-prices">
                    <span>NSE ₹{currentStock.price.toFixed(2)} (+{currentStock.changePercent ? currentStock.changePercent.toFixed(2) : "11.76"}%)</span>
                    <span className="dot-sep">•</span>
                    <span>BSE ₹{(currentStock.price + 0.04).toFixed(2)}</span>
                    <a href="#" className="depth-link">Depth</a>
                  </div>
                </div>

                {/* Buy / Sell Tabs */}
                <div className="order-panel-tabs">
                  <button
                    className={`order-tab-btn buy ${orderSide === "BUY" ? "active" : ""}`}
                    onClick={() => setOrderSide("BUY")}
                  >
                    BUY
                  </button>
                  <button
                    className={`order-tab-btn sell ${orderSide === "SELL" ? "active" : ""}`}
                    onClick={() => setOrderSide("SELL")}
                  >
                    SELL
                  </button>
                </div>

                {/* Product Type Chips */}
                <div className="order-product-chips">
                  {["Delivery", "Intraday", "MTF 2.74x"].map((pt) => (
                    <button
                      key={pt}
                      className={`product-chip ${productType === pt ? "active" : ""}`}
                      onClick={() => setProductType(pt)}
                    >
                      {pt}
                    </button>
                  ))}
                  <button className="gear-config-btn">
                    <Settings size={16} />
                  </button>
                </div>

                {/* Form Field: Quantity */}
                <div className="order-form-row-item">
                  <div className="order-input-lbl-group">
                    <span>Qty</span>
                    <span className="lbl-bold-tag">NSE <ChevronDown size={12} /></span>
                  </div>
                  <input
                    type="number"
                    min="1"
                    className="order-num-input"
                    value={quantity}
                    onChange={(e) => setQuantity(e.target.value)}
                  />
                </div>

                {/* Form Field: Price Limit */}
                <div className="order-form-row-item">
                  <div className="order-input-lbl-group">
                    <span>Price</span>
                    <span className="lbl-bold-tag">Limit <ChevronDown size={12} /></span>
                  </div>
                  <input
                    type="number"
                    step="0.05"
                    className="order-num-input"
                    value={limitPrice}
                    onChange={(e) => setLimitPrice(e.target.value)}
                  />
                </div>

                {/* Footer Balance & Required Calculation */}
                <div className="order-panel-footer-info">
                  <span className="bal-lbl">Balance : ₹50,000</span>
                  <span className="req-lbl">Approx req. : ₹{approxRequired}</span>
                </div>

                {/* Order Submit Button */}
                <button
                  className={`order-submit-action-btn ${orderSide.toLowerCase()}`}
                  onClick={handlePlaceOrder}
                >
                  {orderSide === "BUY" ? "Buy" : "Sell"}
                </button>

                {orderSuccess && (
                  <div className="stock-order-success-msg">
                    <CheckCircle2 size={16} />
                    <span>Order for {quantity} share(s) placed successfully!</span>
                  </div>
                )}
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  );
};

export default StockDetailsView;
