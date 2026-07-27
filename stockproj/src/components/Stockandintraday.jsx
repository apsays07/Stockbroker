import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import StockDetailsView from "./StockDetailsView";
import CompanyLogo from "./CompanyLogo";
import {
  TrendingUp,
  TrendingDown,
  Activity,
  Flame,
  Zap,
  Filter,
  Search,
  ChevronDown,
  ArrowUpRight,
  ArrowDownRight,
  Sparkles,
  BarChart3,
  Layers,
  ShieldCheck,
  CheckCircle2,
  Clock,
} from "lucide-react";
import "./Stockandintraday.css";

/* ── Top Intraday Gainers ── */
const topGainers = [
  { name: "Ratnaveer Precision", ticker: "RATNAVEER", price: 199.61, change: 21.0, percent: 11.76, logoText: "RV", logoBg: "#059669" },
  { name: "Tamilnad Mercantile", ticker: "TMB", price: 893.65, change: 89.15, percent: 11.08, logoText: "TM", logoBg: "#db2777" },
  { name: "Caliber Mining & Log", ticker: "CALIBER", price: 570.55, change: 42.35, percent: 8.02, logoText: "CM", logoBg: "#6b21a8" },
  { name: "Bluestone Jewellery", ticker: "BLUESTONE", price: 820.75, change: 48.35, percent: 6.26, logoText: "BS", logoBg: "#0f172a" },
];

/* ── Top Intraday Losers ── */
const topLosers = [
  { name: "Vedanta Iron & Steel", ticker: "VEDL", price: 273.45, change: -9.1, percent: -3.22, logoText: "VD", logoBg: "#991b1b" },
  { name: "TATSILV ETF", ticker: "TATSILV", price: 21.02, change: -0.64, percent: -2.95, logoText: "TS", logoBg: "#c2410c" },
  { name: "TATAGOLD ETF", ticker: "TATAGOLD", price: 13.5, change: -0.32, percent: -2.32, logoText: "TG", logoBg: "#b45309" },
  { name: "HDFC Bank Ltd", ticker: "HDFCBANK", price: 1610.2, change: -14.8, percent: -0.91, logoText: "HD", logoBg: "#0f172a" },
];

/* ── Full Stocks Screener Data ── */
const fullScreenerData = [
  { name: "Reliance Industries", ticker: "RELIANCE", sector: "Oil & Gas", price: 2857.65, change: 35.25, changePercent: 1.25, dayHigh: 2872.0, dayLow: 2820.0, volume: "85.4L", marketCap: "₹19.3L Cr", category: "Large Cap", isGainer: true, isHot: true, logoBg: "#0284c7", logoText: "RE", sparkCurve: "M 2,18 L 12,12 L 22,15 L 32,8 L 42,12 L 52,6 L 66,2" },
  { name: "Tata Consultancy Services", ticker: "TCS", sector: "IT Services", price: 4215.1, change: 35.1, changePercent: 0.84, dayHigh: 4240.0, dayLow: 4180.0, volume: "42.1L", marketCap: "₹15.2L Cr", category: "Large Cap", isGainer: true, isHot: false, logoBg: "#0f172a", logoText: "TC", sparkCurve: "M 2,19 L 10,14 L 20,17 L 30,10 L 40,13 L 52,7 L 66,3" },
  { name: "Infosys Ltd", ticker: "INFY", sector: "IT Services", price: 1845.0, change: 22.4, changePercent: 1.23, dayHigh: 1860.0, dayLow: 1820.0, volume: "98.2L", marketCap: "₹7.6L Cr", category: "Large Cap", isGainer: true, isHot: true, logoBg: "#0076c8", logoText: "IN", sparkCurve: "M 2,17 L 14,11 L 24,14 L 34,7 L 44,10 L 54,4 L 66,2" },
  { name: "HDFC Bank Ltd", ticker: "HDFCBANK", sector: "Private Bank", price: 1610.2, change: -14.8, changePercent: -0.91, dayHigh: 1632.0, dayLow: 1602.0, volume: "124.5L", marketCap: "₹12.2L Cr", category: "Large Cap", isGainer: false, isHot: false, logoBg: "#0f172a", logoText: "HD", sparkCurve: "M 2,3 L 12,8 L 22,5 L 32,12 L 42,9 L 52,16 L 66,21" },
  { name: "Bluestone Jewellery", ticker: "BLUESTONE", sector: "Retail", price: 820.75, change: 48.35, changePercent: 6.26, dayHigh: 840.0, dayLow: 775.0, volume: "65.8L", marketCap: "₹24.5K Cr", category: "Mid Cap", isGainer: true, isHot: true, logoBg: "#4c1d95", logoText: "BS", sparkCurve: "M 2,19 L 10,14 L 22,16 L 34,8 L 44,11 L 54,5 L 66,2" },
  { name: "Ratnaveer Precision", ticker: "RATNAVEER", sector: "Engineering", price: 199.61, change: 21.0, changePercent: 11.76, dayHigh: 205.0, dayLow: 178.0, volume: "142.0L", marketCap: "₹8.2K Cr", category: "Small Cap", isGainer: true, isHot: true, logoBg: "#059669", logoText: "RV", sparkCurve: "M 2,20 L 10,12 L 20,15 L 30,7 L 42,10 L 52,3 L 66,1" },
  { name: "Caliber Mining & Log", ticker: "CALIBER", sector: "Mining", price: 570.55, change: 42.35, changePercent: 8.02, dayHigh: 585.0, dayLow: 525.0, volume: "54.1L", marketCap: "₹14.8K Cr", category: "Mid Cap", isGainer: true, isHot: true, logoBg: "#6b21a8", logoText: "CM", sparkCurve: "M 2,18 L 12,11 L 24,14 L 36,6 L 46,9 L 56,4 L 66,2" },
  { name: "Vedanta Iron & Steel", ticker: "VEDL", sector: "Metals", price: 273.45, change: -9.1, changePercent: -3.22, dayHigh: 284.0, dayLow: 270.0, volume: "185.0L", marketCap: "₹1.0L Cr", category: "Large Cap", isGainer: false, isHot: false, logoBg: "#991b1b", logoText: "VD", sparkCurve: "M 2,2 L 12,6 L 22,4 L 32,10 L 42,8 L 52,15 L 66,20" },
];

/* ── Theme Buckets ── */
const themeBuckets = [
  { title: "EV & Green Energy", count: "18 Stocks", bg: "linear-gradient(135deg, #047857 0%, #065f46 100%)", icon: Zap },
  { title: "AI & IT Leaders", count: "24 Stocks", bg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)", icon: Sparkles },
  { title: "Banking & Financials", count: "32 Stocks", bg: "linear-gradient(135deg, #4338ca 0%, #3730a3 100%)", icon: Layers },
  { title: "Defense & Aerospace", count: "14 Stocks", bg: "linear-gradient(135deg, #7e22ce 0%, #6b21a8 100%)", icon: Flame },
];

function Stockandintraday() {
  const [activeTab, setActiveTab] = useState("Market Screener");
  const [activeFilter, setActiveFilter] = useState("All Stocks");
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedStock, setSelectedStock] = useState(null);

  const filteredStocks = fullScreenerData.filter((stock) => {
    const matchesSearch =
      stock.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      stock.ticker.toLowerCase().includes(searchQuery.toLowerCase());

    if (!matchesSearch) return false;
    if (activeFilter === "Top Gainers") return stock.isGainer;
    if (activeFilter === "Top Losers") return !stock.isGainer;
    if (activeFilter === "Intraday Hot") return stock.isHot;
    if (activeFilter === "Large Cap") return stock.category === "Large Cap";
    if (activeFilter === "Mid Cap") return stock.category === "Mid Cap";
    if (activeFilter === "Small Cap") return stock.category === "Small Cap";
    return true;
  });

  if (selectedStock) {
    return (
      <StockDetailsView
        stock={selectedStock}
        onBack={() => setSelectedStock(null)}
      />
    );
  }

  return (
    <div className="stocks-terminal-page">
      <Sidebar activeTab="Stocks" />

      <div className="stocks-terminal-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="stocks-terminal-main">
          {/* ═══ ULTRA PREMIUM TOP HEADER BAR ═══ */}
          <div className="stocks-page-top-header">
            <div>
              <h1 className="stocks-page-title">Stocks & Intraday Screener</h1>
              <p className="stocks-page-subtitle">Real-time stock quotes, intraday technical breakouts, and market heatmaps</p>
            </div>

            <div className="stocks-top-tabs-card">
              {["Market Screener", "Intraday Breakouts", "FnO Heatmap", "52-Wk High/Low"].map((tab) => (
                <button
                  key={tab}
                  className={`stocks-top-tab-btn ${activeTab === tab ? "active" : ""}`}
                  onClick={() => setActiveTab(tab)}
                >
                  {tab}
                </button>
              ))}
            </div>
          </div>

          {/* ═══ MARKET SENTIMENT & BREADTH BANNER ═══ */}
          <div className="sentiment-banner-card">
            <div className="sentiment-left">
              <div className="sentiment-icon-box">
                <Activity size={22} />
              </div>
              <div>
                <h2 className="sentiment-title">Market Sentiment & Advance / Decline Ratio</h2>
                <div className="sentiment-stats-row">
                  <span className="sent-badge green">Advancing: 1,420 (67%)</span>
                  <span className="sent-badge red">Declining: 680 (32%)</span>
                  <span className="sent-badge gray">Unchanged: 110</span>
                </div>
              </div>
            </div>

            <div className="vix-gauge-right">
              <div className="vix-card-box">
                <span className="vix-label">INDIA VIX</span>
                <span className="vix-val">13.42</span>
                <span className="vix-chg green">-1.85% (Stable Volatility)</span>
              </div>
            </div>
          </div>

          {/* ═══ TOP MOVERS GRID (GAINERS & LOSERS CARDS - EXACT MATCH) ═══ */}
          <div className="movers-grid-section">
            {/* Top Gainers Column */}
            <div className="movers-col-card">
              <div className="movers-card-header">
                <div className="header-title-icon green">
                  <TrendingUp size={18} />
                  <h3>Top Intraday Gainers</h3>
                </div>
                <span className="movers-tag green">NSE LIVE</span>
              </div>

              <div className="movers-list-body">
                {topGainers.map((st, idx) => (
                  <div
                    className="mover-row-item"
                    key={idx}
                    onClick={() => setSelectedStock({ name: st.name, ticker: st.ticker, exchange: "NSE", price: st.price, change: st.change, changePercent: st.percent, logoText: st.logoText, logoBg: st.logoBg })}
                  >
                    <div className="mover-left">
                      <CompanyLogo ticker={st.ticker} name={st.name} size={42} />
                      <div>
                        <span className="mover-name-str">{st.name}</span>
                        <span className="mover-sub-str">{st.ticker} • NSE</span>
                      </div>
                    </div>
                    <div className="mover-right">
                      <span className="mover-price">₹{st.price.toFixed(2)}</span>
                      <span className="mover-chg green">+{st.change.toFixed(2)} (+{st.percent.toFixed(2)}%)</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Top Losers Column */}
            <div className="movers-col-card">
              <div className="movers-card-header">
                <div className="header-title-icon red">
                  <TrendingDown size={18} />
                  <h3>Top Intraday Losers</h3>
                </div>
                <span className="movers-tag red">NSE LIVE</span>
              </div>

              <div className="movers-list-body">
                {topLosers.map((st, idx) => (
                  <div
                    className="mover-row-item"
                    key={idx}
                    onClick={() => setSelectedStock({ name: st.name, ticker: st.ticker, exchange: "NSE", price: st.price, change: st.change, changePercent: st.percent, logoText: st.logoText, logoBg: st.logoBg })}
                  >
                    <div className="mover-left">
                      <CompanyLogo ticker={st.ticker} name={st.name} size={42} />
                      <div>
                        <span className="mover-name-str">{st.name}</span>
                        <span className="mover-sub-str">{st.ticker} • NSE</span>
                      </div>
                    </div>
                    <div className="mover-right">
                      <span className="mover-price">₹{st.price.toFixed(2)}</span>
                      <span className="mover-chg red">{st.change.toFixed(2)} ({st.percent.toFixed(2)}%)</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* ═══ THEME BUCKETS ═══ */}
          <div className="theme-buckets-row">
            {themeBuckets.map((bucket, idx) => {
              const IconComponent = bucket.icon;
              return (
                <div
                  className="theme-bucket-card"
                  key={idx}
                  style={{ background: bucket.bg }}
                >
                  <div className="bucket-icon">
                    <IconComponent size={20} />
                  </div>
                  <div>
                    <h4 className="bucket-title">{bucket.title}</h4>
                    <span className="bucket-count">{bucket.count}</span>
                  </div>
                </div>
              );
            })}
          </div>

          {/* ═══ MAIN SCREENER TABLE SECTION ═══ */}
          <div className="screener-section-card">
            {/* Screener Controls Bar */}
            <div className="screener-controls-bar">
              {/* Category Filter Chips */}
              <div className="filter-chips-scroll">
                {[
                  "All Stocks",
                  "Top Gainers",
                  "Top Losers",
                  "Intraday Hot",
                  "Large Cap",
                  "Mid Cap",
                  "Small Cap",
                ].map((chip) => (
                  <button
                    key={chip}
                    className={`screener-chip ${activeFilter === chip ? "active" : ""}`}
                    onClick={() => setActiveFilter(chip)}
                  >
                    {chip}
                  </button>
                ))}
              </div>

              {/* Search Bar */}
              <div className="screener-search-box">
                <Search size={16} />
                <input
                  type="text"
                  placeholder="Filter stocks by name or ticker..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
              </div>
            </div>

            {/* Screener Table */}
            <div className="screener-table-wrapper">
              <div className="screener-table-header">
                <span className="s-col-stock">Company / Sector</span>
                <span className="s-col-price">LTP</span>
                <span className="s-col-chg">1D Change</span>
                <span className="s-col-range">Day's Range</span>
                <span className="s-col-vol">Volume</span>
                <span className="s-col-mcap">Market Cap</span>
                <span className="s-col-trend">Trend</span>
                <span className="s-col-action">Action</span>
              </div>

              <div className="screener-table-body">
                {filteredStocks.map((stock, idx) => (
                  <div
                    className="screener-row-item"
                    key={idx}
                    onClick={() => setSelectedStock(stock)}
                  >
                    {/* Company Info */}
                    <div className="s-col-stock info">
                      <CompanyLogo ticker={stock.ticker} name={stock.name} size={38} />
                      <div style={{ marginLeft: "12px" }}>
                        <div className="stock-title-row">
                          <span className="stock-full-name">{stock.name}</span>
                          {stock.isHot && <span className="hot-pill">HOT</span>}
                        </div>
                        <span className="stock-sub-meta">
                          {stock.ticker} • {stock.sector}
                        </span>
                      </div>
                    </div>

                    {/* LTP */}
                    <div className="s-col-price val">
                      ₹{stock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </div>

                    {/* 1D Change */}
                    <div className="s-col-chg val">
                      <span className={`chg-pill ${stock.isGainer ? "green" : "red"}`}>
                        {stock.isGainer ? "+" : ""}
                        {stock.change.toFixed(2)} ({stock.isGainer ? "+" : ""}
                        {stock.changePercent.toFixed(2)}%)
                      </span>
                    </div>

                    {/* Day's Range */}
                    <div className="s-col-range">
                      <div className="range-labels">
                        <span>L: ₹{stock.dayLow}</span>
                        <span>H: ₹{stock.dayHigh}</span>
                      </div>
                      <div className="range-bar-bg">
                        <div className="range-bar-fill" style={{ width: "65%" }} />
                      </div>
                    </div>

                    {/* Volume */}
                    <div className="s-col-vol val">{stock.volume}</div>

                    {/* Market Cap */}
                    <div className="s-col-mcap val">{stock.marketCap}</div>

                    {/* Sparkline */}
                    <div className="s-col-trend">
                      <svg width="68" height="22" viewBox="0 0 68 22">
                        <path
                          d={stock.sparkCurve}
                          fill="none"
                          stroke={stock.isGainer ? "#00C28E" : "#EB5757"}
                          strokeWidth="2"
                          strokeLinecap="round"
                        />
                      </svg>
                    </div>

                    {/* Trade Action Button */}
                    <div className="s-col-action">
                      <button
                        className="trade-quick-btn"
                        onClick={(e) => {
                          e.stopPropagation();
                          setSelectedStock(stock);
                        }}
                      >
                        Trade
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  );
}

export default Stockandintraday;
