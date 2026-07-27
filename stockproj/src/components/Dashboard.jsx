// src/components/Dashboard.jsx
import React, { useState } from "react";
import Sidebar from "./Sidebar";
import PortfolioHero from "./portfolio/PortfolioHero";
import ExactMarketHeader from "./ExactMarketHeader";
import ExactStockCard from "./ExactStockCard";
import TopIntradayStocksCard from "./TopIntradayStocksCard";
import TopMoversTable from "./TopMoversTable";
import StocksInNewsSection from "./StocksInNewsSection";
import TradingScreensSection from "./TradingScreensSection";
import InvestmentToolsSection from "./InvestmentToolsSection";
import CorporateActionsSection from "./CorporateActionsSection";
import RecentIposSection from "./RecentIposSection";
import StockDetailsView from "./StockDetailsView";
import IndexOptionsView from "./IndexOptionsView";
import {
  TrendingUp,
  ShieldCheck,
  Wallet,
  ArrowUpRight,
  Star,
  CheckCircle2,
  ChevronRight,
  ChevronDown,
  PieChart,
  Activity,
} from "lucide-react";
import "./Dashboard.css";
import "./TopIntradayStocksCard.css";

/* ── Most Bought Stocks Data ── */
const mostBoughtData = [
  {
    name: "Vedanta Iron & Steel",
    ticker: "VEDL",
    exchange: "NSE",
    price: 30.88,
    change: 1.47,
    changePercent: 5.0,
    up: true,
    logoType: "globe",
  },
  {
    name: "TATAGOLD",
    ticker: "TATAGOLD",
    exchange: "NSE",
    price: 13.5,
    change: -0.32,
    changePercent: -2.32,
    up: false,
    logoType: "tata",
  },
  {
    name: "Vedanta",
    ticker: "VEDL",
    exchange: "NSE",
    price: 273.45,
    change: -9.1,
    changePercent: -3.22,
    up: false,
    logoType: "shield",
  },
  {
    name: "TATSILV",
    ticker: "TATSILV",
    exchange: "NSE",
    price: 21.02,
    change: -0.64,
    changePercent: -2.95,
    up: false,
    logoType: "tata",
  },
];

/* ── Top Intraday Stocks Data ── */
const topIntradayData = [
  {
    name: "Bluestone Jewellery",
    ticker: "BLUESTONE",
    price: 820.75,
    change: 48.35,
    changePercent: 6.26,
    logoText: "BS",
    logoBg: "#0f172a",
    logoColor: "#ffffff",
  },
  {
    name: "Ratnaveer Precision",
    ticker: "RATNAVEER",
    price: 199.61,
    change: 21.0,
    changePercent: 11.76,
    logoType: "pinwheel",
  },
  {
    name: "Caliber Mining & Log",
    ticker: "CALIBER",
    price: 570.55,
    change: 42.35,
    changePercent: 8.02,
    logoText: "CALIBER",
    logoBg: "#ffffff",
    logoColor: "#6b21a8",
    logoBorder: true,
  },
  {
    name: "Tamilnad Mercantile",
    ticker: "TMB",
    price: 893.65,
    change: 89.15,
    changePercent: 11.08,
    logoText: "TMB",
    logoBg: "#ffffff",
    logoColor: "#db2777",
    logoBorder: true,
  },
];

/* ── Watchlist Data ── */
const watchlistData = [
  {
    name: "RELIANCE",
    fullName: "Reliance Industries",
    price: 2857.65,
    changePercent: 1.25,
    up: true,
    avatarBg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
    avatarText: "RE",
    sparkCurve: "M 2,18 L 12,12 L 22,15 L 32,8 L 42,12 L 52,6 L 66,2",
  },
  {
    name: "TCS",
    fullName: "Tata Consultancy Services",
    price: 4215.1,
    changePercent: 0.84,
    up: true,
    avatarBg: "linear-gradient(135deg, #0f172a 0%, #334155 100%)",
    avatarText: "TC",
    sparkCurve: "M 2,19 L 10,14 L 20,17 L 30,10 L 40,13 L 52,7 L 66,3",
  },
  {
    name: "INFY",
    fullName: "Infosys Ltd",
    price: 1845.0,
    changePercent: 1.23,
    up: true,
    avatarBg: "linear-gradient(135deg, #0076c8 0%, #0284c7 100%)",
    avatarText: "IN",
    sparkCurve: "M 2,17 L 14,11 L 24,14 L 34,7 L 44,10 L 54,4 L 66,2",
  },
  {
    name: "HDFCBANK",
    fullName: "HDFC Bank Ltd",
    price: 1610.2,
    changePercent: -0.91,
    up: false,
    avatarBg: "linear-gradient(135deg, #1e293b 0%, #0f172a 100%)",
    avatarText: "HD",
    sparkCurve: "M 2,3 L 12,8 L 22,5 L 32,12 L 42,9 L 52,16 L 66,21",
  },
];

/* ── Sector Performance Data ── */
const sectorData = [
  { name: "NIFTY IT", change: "+1.85%", up: true },
  { name: "NIFTY BANK", change: "-0.23%", up: false },
  { name: "NIFTY AUTO", change: "+2.14%", up: true },
  { name: "NIFTY METAL", change: "+1.42%", up: true },
  { name: "NIFTY PHARMA", change: "-0.54%", up: false },
  { name: "NIFTY REALTY", change: "+3.05%", up: true },
];

function Dashboard() {
  const [activeTab, setActiveTab] = useState("Explore");
  const [orderSide, setOrderSide] = useState("BUY");
  const [orderStock, setOrderStock] = useState("RELIANCE");
  const [orderQty, setOrderQty] = useState(1);
  const [walletAmount, setWalletAmount] = useState("");
  const [activeSelectedStock, setActiveSelectedStock] = useState(null);
  const [selectedIndex, setSelectedIndex] = useState(null);

  const selectedStockData =
    mostBoughtData.find((s) => s.ticker === orderStock) || mostBoughtData[0];

  // If user clicked on an Index, render IndexOptionsView!
  if (selectedIndex) {
    return (
      <IndexOptionsView
        indexItem={selectedIndex}
        onBack={() => setSelectedIndex(null)}
      />
    );
  }

  // If user clicked on a stock, render full screen StockDetailsView!
  if (activeSelectedStock) {
    return (
      <StockDetailsView
        stock={activeSelectedStock}
        onBack={() => setActiveSelectedStock(null)}
      />
    );
  }

  return (
    <div className="dashboard-container">
      {/* Left Navigation Sidebar */}
      <Sidebar activeTab={activeTab} onSelectTab={setActiveTab} />

      <div className="dashboard-body-content">
        {/* ═══ TOP HEADER & MARKET INDICES TICKER CARD (EXACT MATCH) ═══ */}
        <ExactMarketHeader
          activeTab="Stocks"
          onSelectIndex={(idx) => setSelectedIndex(idx)}
        />

        {/* ═══ MAIN DASHBOARD LAYOUT (FULL SPACE UTILIZATION) ═══ */}
        <main className="dashboard-main-layout">
          <div className="dashboard-grid-layout">
            {/* ═══ LEFT COLUMN ═══ */}
            <div className="grid-left-col">
              {/* Portfolio Overview Chart */}
              <PortfolioHero />

              {/* SECTION 1: Most bought on RiseUp */}
              <section className="db-card-section-plain">
                <div className="db-section-header">
                  <h3 className="db-section-title">Most bought on RiseUp</h3>
                  <a href="#" className="db-link-btn">
                    See more
                  </a>
                </div>
                <div className="exact-cards-grid">
                  {mostBoughtData.map((stock, i) => (
                    <ExactStockCard
                      stock={stock}
                      key={i}
                      onClick={(st) => setActiveSelectedStock(st)}
                    />
                  ))}
                </div>
              </section>

              {/* SECTION 2: Top intraday stocks */}
              <section className="db-card-section-plain">
                <div className="db-section-header">
                  <h3 className="db-section-title">Top intraday stocks</h3>
                </div>
                <div className="exact-cards-grid">
                  {topIntradayData.map((stock, i) => (
                    <TopIntradayStocksCard
                      stock={stock}
                      key={i}
                      onClick={(st) => setActiveSelectedStock(st)}
                    />
                  ))}
                </div>
                <a href="#" className="intraday-screener-link">
                  Intraday screener <ChevronRight size={16} />
                </a>
              </section>

              {/* SECTION 3: Top Movers Today Table */}
              <TopMoversTable />

              {/* SECTION 4: Recently Listed IPOs */}
              <RecentIposSection />

              {/* SECTION 5: Investment Products & Tools */}
              <InvestmentToolsSection />

              {/* SECTION 6: Stocks in News Today */}
              <StocksInNewsSection />
            </div>

            {/* ═══ RIGHT COLUMN (BALANCED SIDEBAR) ═══ */}
            <div className="grid-right-col">
              {/* Portfolio Summary Card */}
              <div className="db-card-section summary-card">
                <div className="summary-header">
                  <h3 className="db-section-title">Portfolio Summary</h3>
                  <span className="secure-badge">
                    <ShieldCheck size={14} />
                    Verified
                  </span>
                </div>

                <div className="summary-main-val">
                  <span className="summary-label">Total Portfolio Value</span>
                  <span className="summary-amount">₹3,40,496.00</span>
                </div>

                <div className="summary-divider" />

                <div className="summary-stats-grid">
                  <div className="summary-stat-box">
                    <span className="stat-label">Total Invested</span>
                    <span className="stat-value">₹2,84,850.00</span>
                  </div>
                  <div className="summary-stat-box">
                    <span className="stat-label">Total Returns</span>
                    <span className="stat-value green">+₹5,646.00 (+1.98%)</span>
                  </div>
                </div>

                <div className="today-pnl-box">
                  <div className="today-pnl-header">
                    <span className="pnl-label">Today's Profit & Loss</span>
                    <span className="pnl-badge green">+0.10%</span>
                  </div>
                  <div className="today-pnl-val-row">
                    <span className="pnl-val green">+₹282.30</span>
                  </div>
                  <div className="pnl-mini-chart">
                    <svg width="100%" height="24" viewBox="0 0 200 24" preserveAspectRatio="none">
                      <path d="M 0,18 Q 30,16 60,20 T 120,12 T 160,14 T 200,6" fill="none" stroke="#00C28E" strokeWidth="1.8" />
                    </svg>
                  </div>
                </div>
              </div>

              {/* Digital Wallet Card */}
              <div className="db-card-section wallet-card">
                <div className="wallet-dark-banner">
                  <div className="wallet-banner-top">
                    <div className="wallet-icon-title">
                      <Wallet size={16} />
                      <span>Digital Wallet</span>
                    </div>
                    <span className="wallet-verified">Verified</span>
                  </div>

                  <span className="wallet-cash-lbl">Available Cash</span>
                  <span className="wallet-cash-val">₹50,000.00</span>
                  <span className="wallet-sub-avail">Available (100%)</span>
                </div>

                <div className="wallet-metrics-row">
                  <div className="wallet-metric-box">
                    <span className="wm-lbl">Blocked Margin</span>
                    <span className="wm-val">₹0.00</span>
                  </div>
                  <div className="wallet-metric-box">
                    <span className="wm-lbl">Total Balance</span>
                    <span className="wm-val">₹50,000.00</span>
                  </div>
                </div>

                <div className="wallet-action-body">
                  <span className="quick-add-lbl">Quick Add</span>
                  <div className="quick-add-buttons">
                    {["+₹1,000", "+₹5,000", "+₹10,000"].map((amt) => (
                      <button
                        key={amt}
                        className="qa-chip"
                        onClick={() =>
                          setWalletAmount(amt.replace("+₹", "").replace(",", ""))
                        }
                      >
                        {amt}
                      </button>
                    ))}
                  </div>

                  <input
                    type="number"
                    className="wallet-input"
                    placeholder="Enter amount..."
                    value={walletAmount}
                    onChange={(e) => setWalletAmount(e.target.value)}
                  />

                  <div className="wallet-btn-row">
                    <button className="wallet-dep-btn">Deposit</button>
                    <button className="wallet-wdr-btn">Withdraw</button>
                  </div>

                  <div className="wallet-tx-footer">
                    <span className="tx-title">Recent Transactions</span>
                    <span className="tx-none">No transactions yet</span>
                    <a href="#" className="tx-link">View all</a>
                  </div>
                </div>
              </div>

              {/* Instant Quick Order Widget */}
              <div className="db-card-section order-widget-card">
                <div className="order-widget-header">
                  <h3 className="db-section-title">Place Order</h3>
                  <div className="order-intraday-select">
                    <span>Intraday</span>
                    <ChevronDown size={14} />
                  </div>
                </div>

                <div className="order-side-toggle">
                  <button
                    className={`order-side-btn buy ${orderSide === "BUY" ? "active" : ""}`}
                    onClick={() => setOrderSide("BUY")}
                  >
                    BUY
                  </button>
                  <button
                    className={`order-side-btn sell ${orderSide === "SELL" ? "active" : ""}`}
                    onClick={() => setOrderSide("SELL")}
                  >
                    SELL
                  </button>
                </div>

                <div className="order-form-group">
                  <label className="order-label">Stock</label>
                  <select
                    className="order-select"
                    value={orderStock}
                    onChange={(e) => setOrderStock(e.target.value)}
                  >
                    <option value="">Select stock</option>
                    <option value="BLUESTONE">Bluestone Jewellery (₹820.75)</option>
                    <option value="RATNAVEER">Ratnaveer Precision (₹199.61)</option>
                    <option value="CALIBER">Caliber Mining & Log (₹570.55)</option>
                    <option value="TMB">Tamilnad Mercantile (₹893.65)</option>
                    <option value="VEDL">Vedanta Iron & Steel (₹30.88)</option>
                  </select>
                </div>
              </div>

              {/* Watchlist Section */}
              <section className="db-card-section watchlist-card-wrapper">
                <div className="db-section-header">
                  <div className="db-header-with-icon">
                    <Star size={18} className="star-icon-gold" stroke="#F59E0B" fill="#F59E0B" />
                    <h3 className="db-section-title">Watchlist</h3>
                  </div>
                  <a href="#" className="db-link-btn">
                    See all
                  </a>
                </div>

                <div className="watchlist-list">
                  {watchlistData.map((stock, i) => (
                    <div
                      className="watchlist-row-item"
                      key={i}
                      style={{ cursor: "pointer" }}
                      onClick={() =>
                        setActiveSelectedStock({
                          name: stock.fullName,
                          ticker: stock.name,
                          exchange: "NSE",
                          price: stock.price,
                          change: stock.price * (stock.changePercent / 100),
                          changePercent: stock.changePercent,
                        })
                      }
                    >
                      <div className="mover-info-left">
                        <div
                          className="watchlist-avatar-rich"
                          style={{ background: stock.avatarBg }}
                        >
                          {stock.avatarText}
                        </div>
                        <div>
                          <div className="mover-ticker-name">{stock.name}</div>
                          <div className="mover-sub-name">{stock.fullName}</div>
                        </div>
                      </div>

                      <div className="watchlist-spark-center">
                        <svg width="68" height="24" viewBox="0 0 68 24">
                          <path
                            d={stock.sparkCurve}
                            fill="none"
                            stroke={stock.up ? "#00C28E" : "#EB5757"}
                            strokeWidth="2.2"
                            strokeLinecap="round"
                          />
                        </svg>
                      </div>

                      <div className="mover-price-right">
                        <span className="mover-price-val">
                          ₹{stock.price.toFixed(2)}
                        </span>
                        <span className={`mover-chg-pill ${stock.up ? "green" : "red"}`}>
                          {stock.up ? "+" : ""}
                          {stock.changePercent.toFixed(2)}%
                        </span>
                      </div>
                    </div>
                  ))}
                </div>
              </section>

              {/* Trading Screens */}
              <TradingScreensSection />

              {/* Upcoming Corporate Actions */}
              <CorporateActionsSection />

              {/* Sector Performance Widget */}
              <div className="db-card-section sector-performance-card">
                <div className="db-section-header">
                  <div className="db-header-with-icon">
                    <PieChart size={16} style={{ color: "#00C28E" }} />
                    <h3 className="db-section-title">Top Sectors Today</h3>
                  </div>
                </div>
                <div className="sector-grid">
                  {sectorData.map((sec, idx) => (
                    <div className="sector-chip-item" key={idx} style={{ cursor: "pointer" }} onClick={() => setSelectedIndex({ name: sec.name, val: 23995.95, change: 228.5, changePercent: 0.96 })}>
                      <span className="sector-name">{sec.name}</span>
                      <span className={`sector-chg ${sec.up ? "green" : "red"}`}>
                        {sec.change}
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  );
}

export default Dashboard;
