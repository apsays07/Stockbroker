// src/components/Dashboard.jsx
import React, { useState, useMemo } from "react";
import { useUser } from "@clerk/clerk-react";
import { Link } from "react-router-dom";
import Navbar from "./Navbar";
import "./Dashboard.css";

// Mock Data matching Groww layout and reference screenshots
const indicesData = [
  { name: "NIFTY", value: 26142.10, change: -35.05, percent: -0.13 },
  { name: "SENSEX", value: 85408.70, change: -116.14, percent: -0.14 },
  { name: "BANKNIFTY", value: 59183.60, change: -115.95, percent: -0.20 },
  { name: "FINNIFTY", value: 27565.00, change: 84.40, percent: 0.31 },
  { name: "MIDCPNIFTY", value: 13813.10, change: -133.25, percent: -0.96 },
];

const mostTradedData = [
  {
    ticker: "Kirloskar Oil",
    fullName: "Kirloskar Oil Engines",
    price: 2504.40,
    change: 114.60,
    percent: 4.80,
    logoBg: "#0f172a",
    logoText: "K",
  },
  {
    ticker: "Meesho",
    fullName: "Meesho Ltd",
    price: 186.78,
    change: 14.57,
    percent: 8.46,
    logoBg: "#701a75",
    logoText: "m",
  },
  {
    ticker: "MTAR Tech",
    fullName: "MTAR Technologies",
    price: 8122.00,
    change: -172.50,
    percent: -2.08,
    logoBg: "#1e3a8a",
    logoText: "MTAR",
  },
  {
    ticker: "EMS",
    fullName: "EMS Limited",
    price: 445.60,
    change: 37.45,
    percent: 9.18,
    logoBg: "#065f46",
    logoText: "EMS",
  },
];

const topMoversData = {
  gainers: [
    { name: "Zydus Lifesciences", price: 1112.20, change: 26.70, percent: 2.46, volume: "24,29,505", spark: [1085, 1092, 1088, 1100, 1112.20] },
    { name: "Avenue Supermarts", price: 4392.90, change: 62.30, percent: 1.44, volume: "1,23,28,516", spark: [4330, 4350, 4342, 4370, 4392.90] },
    { name: "Torrent Pharma", price: 4514.10, change: 57.10, percent: 1.28, volume: "5,18,244", spark: [4450, 4480, 4465, 4495, 4514.10] },
    { name: "Cipla Limited", price: 1433.10, change: 17.40, percent: 1.23, volume: "49,58,067", spark: [1415, 1422, 1418, 1428, 1433.10] },
    { name: "Dr Reddy's Labs", price: 1301.30, change: 10.60, percent: 0.82, volume: "28,78,800", spark: [1290, 1295, 1292, 1298, 1301.30] },
  ],
  losers: [
    { name: "Infosys Limited", price: 1820.40, change: -35.20, percent: -1.90, volume: "52,14,250", spark: [1855, 1842, 1845, 1830, 1820.40] },
    { name: "Tata Consultancy", price: 4120.10, change: -45.30, percent: -1.09, volume: "18,92,400", spark: [4165, 4150, 4155, 4135, 4120.10] },
    { name: "Wipro Limited", price: 480.30, change: -8.20, percent: -1.68, volume: "89,12,000", spark: [488, 485, 486, 482, 480.30] },
    { name: "HCL Technologies", price: 1298.50, change: -15.40, percent: -1.17, volume: "14,50,200", spark: [1313, 1308, 1312, 1302, 1298.50] },
    { name: "Tech Mahindra", price: 1210.60, change: -9.80, percent: -0.80, volume: "21,30,800", spark: [1220, 1218, 1222, 1214, 1210.60] },
  ],
  volume: [
    { name: "Power Grid Corp", price: 291.95, change: 4.80, percent: 1.67, volume: "1,23,28,516", spark: [287, 289, 288, 290, 291.95] },
    { name: "State Bank of India", price: 785.40, change: 12.30, percent: 1.59, volume: "98,12,450", spark: [773, 778, 775, 782, 785.40] },
    { name: "Tata Motors", price: 928.10, change: 18.20, percent: 2.00, volume: "85,60,200", spark: [910, 915, 912, 922, 928.10] },
    { name: "ICICI Bank", price: 1110.25, change: -5.45, percent: -0.49, volume: "74,20,300", spark: [1115, 1112, 1116, 1108, 1110.25] },
    { name: "HDFC Bank", price: 1612.40, change: 8.50, percent: 0.53, volume: "68,14,000", spark: [1604, 1608, 1605, 1610, 1612.40] },
  ]
};

const trendingSectors = [
  { name: "Water Distribution", gainers: 9, losers: 0, change: 2.41 },
  { name: "Ceramic Products", gainers: 5, losers: 4, change: 1.81 },
  { name: "Education", gainers: 17, losers: 18, change: 1.60 },
  { name: "Information Technology", gainers: 68, losers: 166, change: -2.19 },
  { name: "Distributors", gainers: 83, losers: 82, change: -2.86 },
  { name: "Metals & Mining", gainers: 61, losers: 119, change: -2.97 },
];

const stocksNews = [
  {
    company: "NLC India",
    headline: "NLC stock surged 236% in 3 years; announces joint venture with Rajasthan government for power plant.",
    time: "12 minutes ago",
    change: -0.14
  },
  {
    company: "Axis Bank",
    headline: "Axis Bank issued USD 500M AT1 Notes at 6.9% fixed coupon. USD 300M Senior Notes at 5.3% fixed coupon registered at GIFT City.",
    time: "35 minutes ago",
    change: 0.36
  },
];

const mostBoughtEtfsData = [
  {
    category: "GOLD",
    name: "Tata Gold Exchange Traded Fund",
    price: 13.97,
    change: -0.25,
    percent: -1.76,
    logoBg: "#0f172a",
    logoText: "Tata",
  },
  {
    category: "SILVER",
    name: "Nippon India Silver ETF",
    price: 215.06,
    change: -10.08,
    percent: -4.48,
    logoBg: "#cbd5e1",
    logoText: "Nippon",
  },
  {
    category: "INTERNATIONAL",
    name: "Motilal Oswal MOSt Shares Nasdaq 100",
    price: 333.50,
    change: -2.44,
    percent: -0.73,
    logoBg: "#e9d5ff",
    logoText: "MO",
  },
  {
    category: "NIFTY 50",
    name: "Groww Nifty 50 ETF",
    price: 9.61,
    change: -0.10,
    percent: -1.03,
    logoBg: "#bfdbfe",
    logoText: "Groww",
  },
];

const productsTools = [
  { name: "IPO", status: "6 open", icon: "📢" },
  { name: "Bonds", status: "12 open", icon: "📜" },
  { name: "ETFs", status: "", icon: "📊" },
  { name: "Intraday Screener", status: "", icon: "⏳" },
  { name: "Stocks SIP", status: "", icon: "📈" },
  { name: "MTF Stocks", status: "", icon: "💼" },
  { name: "Events Calendar", status: "", icon: "📅" },
  { name: "All Stocks Screener", status: "", icon: "🔍" },
];

const tradingScreens = [
  { title: "Resistance breakouts", trend: "Bullish", type: "up" },
  { title: "MACD above signal line", trend: "Bullish", type: "up" },
  { title: "RSI overbought", trend: "Bearish", type: "down" },
  { title: "RSI oversold", trend: "Bullish", type: "up" },
];

const investedStocks = [
  { ticker: "TCS", name: "Tata Consultancy Services", qty: 10, avgPrice: 3200.00, ltp: 4120.10, todayChangePercent: -1.09 },
  { ticker: "RELIANCE", name: "Reliance Industries", qty: 5, avgPrice: 2500.00, ltp: 2850.50, todayChangePercent: 2.50 },
  { ticker: "TATAMOTORS", name: "Tata Motors Limited", qty: 20, avgPrice: 600.00, ltp: 928.10, todayChangePercent: 2.00 },
  { ticker: "HDFCBANK", name: "HDFC Bank Limited", qty: 12, avgPrice: 1500.00, ltp: 1612.40, todayChangePercent: 0.53 },
];

function Dashboard() {
  const { user } = useUser();
  const [activeTab, setActiveTab] = useState("Explore");
  const [moversTab, setMoversTab] = useState("gainers");

  const tabs = ["Explore", "Holdings", "Positions", "Orders", "Watchlist"];

  // Calculate Investment Statistics
  const stats = useMemo(() => {
    let invested = 0;
    let current = 0;
    let dailyGain = 0;

    investedStocks.forEach(s => {
      const invVal = s.qty * s.avgPrice;
      const curVal = s.qty * s.ltp;
      invested += invVal;
      current += curVal;
      // Estimate daily change amount based on todayChangePercent
      const preLtp = s.ltp / (1 + s.todayChangePercent / 100);
      dailyGain += s.qty * (s.ltp - preLtp);
    });

    const totalReturn = current - invested;
    const totalReturnPercent = (totalReturn / invested) * 100;
    const dailyReturnPercent = (dailyGain / (current - dailyGain)) * 100;

    return {
      invested,
      current,
      totalReturn,
      totalReturnPercent,
      dailyGain,
      dailyReturnPercent,
    };
  }, []);

  return (
    <div className="dashboard-container">
      <Navbar />

      {/* ===== MARKET INDICES TICKER BAR ===== */}
      <div className="indices-ticker-bar">
        <div className="indices-ticker-container">
          {indicesData.map(idx => {
            const isPos = idx.change >= 0;
            return (
              <div key={idx.name} className="indices-ticker-card">
                <span className="idx-name">{idx.name}</span>
                <span className="idx-val">{idx.value.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                <span className={`idx-chg ${isPos ? "up" : "down"}`}>
                  {isPos ? "+" : ""}{idx.change.toFixed(2)} ({isPos ? "+" : ""}{idx.percent.toFixed(2)}%)
                </span>
              </div>
            );
          })}
        </div>
      </div>

      <div className="dashboard-main-layout">
        {/* ===== HEADER & TABS BAR ===== */}
        <div className="dashboard-header-row">
          <div className="groww-tabs-container">
            {tabs.map(tab => (
              <button
                key={tab}
                className={`groww-tab-btn ${activeTab === tab ? "active" : ""}`}
                onClick={() => setActiveTab(tab)}
              >
                {tab}
              </button>
            ))}
          </div>
        </div>

        {/* ===== DYNAMIC TAB CONTENT ===== */}
        {activeTab === "Explore" && (
          <div className="dashboard-grid-layout">
            
            {/* Left Side (70%) */}
            <div className="grid-left-col">
              
              {/* SECTION 1: Most Traded Stocks */}
              <div className="dashboard-section">
                <h3 className="section-title">Most traded stocks on RiseUp</h3>
                <div className="most-traded-grid">
                  {mostTradedData.map(stock => {
                    const isPos = stock.change >= 0;
                    return (
                      <div key={stock.ticker} className="most-traded-card">
                        <div className="stock-logo-row">
                          <div className="stock-logo-circle" style={{ background: stock.logoBg }}>
                            {stock.logoText}
                          </div>
                        </div>
                        <span className="stock-full-name">{stock.fullName}</span>
                        <div className="stock-prices-row">
                          <span className="stock-price">₹{stock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                          <span className={`stock-change ${isPos ? "up" : "down"}`}>
                            {isPos ? "+" : ""}{stock.change.toFixed(2)} ({stock.percent.toFixed(2)}%)
                          </span>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* SECTION 2: Top Movers Today */}
              <div className="dashboard-section">
                <div className="section-header-tabbed">
                  <h3 className="section-title">Top movers today</h3>
                  <div className="movers-filter-chips">
                    <button
                      className={`mover-chip ${moversTab === "gainers" ? "active" : ""}`}
                      onClick={() => setMoversTab("gainers")}
                    >
                      Gainers
                    </button>
                    <button
                      className={`mover-chip ${moversTab === "losers" ? "active" : ""}`}
                      onClick={() => setMoversTab("losers")}
                    >
                      Losers
                    </button>
                    <button
                      className={`mover-chip ${moversTab === "volume" ? "active" : ""}`}
                      onClick={() => setMoversTab("volume")}
                    >
                      Volume shockers
                    </button>
                  </div>
                </div>

                <div className="movers-table-card">
                  <div className="groww-table">
                    <div className="top-movers-header">
                      <div>Company</div>
                      <div className="text-center">Trend (1D)</div>
                      <div className="text-right">Market Price</div>
                      <div className="text-right">Volume</div>
                    </div>
                    <div className="top-movers-body">
                      {topMoversData[moversTab].map(stock => {
                        const isPos = stock.change >= 0;
                        return (
                          <div key={stock.name} className="top-movers-row">
                            <div className="tbl-company-name">{stock.name}</div>
                            <div className="tbl-trend-cell">
                              <svg className="tbl-mini-spark" viewBox="0 0 100 24">
                                <polyline
                                  fill="none"
                                  stroke={isPos ? "#00b386" : "#ef4444"}
                                  strokeWidth="2"
                                  points={stock.spark
                                    .map((pt, i) => `${(i / (stock.spark.length - 1)) * 100},${24 - ((pt - Math.min(...stock.spark)) / (Math.max(...stock.spark) - Math.min(...stock.spark) || 1)) * 20 - 2}`)
                                    .join(" ")}
                                />
                              </svg>
                            </div>
                            <div className="tbl-price-cell text-right">
                              <span className="price-val">₹{stock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                              <span className={`change-val ${isPos ? "up" : "down"}`}>
                                {isPos ? "+" : ""}{stock.change.toFixed(2)} ({stock.percent.toFixed(2)}%)
                              </span>
                            </div>
                            <div className="tbl-volume-cell text-right">{stock.volume}</div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>
              </div>

              {/* SECTION 3: Most Bought ETFs */}
              <div className="dashboard-section">
                <h3 className="section-title">Most bought ETFs</h3>
                <div className="etf-grid">
                  {mostBoughtEtfsData.map(etf => {
                    const isPos = etf.change >= 0;
                    return (
                      <div key={etf.name} className="etf-card">
                        <div className="etf-category">{etf.category}</div>
                        <div className="etf-name-row">
                          <span className="etf-full-name">{etf.name}</span>
                          <div className="etf-logo-circle" style={{ background: etf.logoBg }}>
                            {etf.logoText}
                          </div>
                        </div>
                        <div className="etf-prices-row">
                          <span className="etf-price">₹{etf.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                          <span className={`etf-change ${isPos ? "up" : "down"}`}>
                            {isPos ? "+" : ""}{etf.change.toFixed(2)} ({Math.abs(etf.percent).toFixed(2)}%)
                          </span>
                        </div>
                      </div>
                    );
                  })}
                </div>
                <div className="section-footer-link">
                  <Link to="/etfs" className="see-all-link">See all ETFs <span className="arrow">›</span></Link>
                </div>
              </div>

              {/* SECTION 4: Sectors Trending Today */}
              <div className="dashboard-section">
                <h3 className="section-title">Sectors trending today</h3>
                <div className="sectors-table-card">
                  <table className="groww-table">
                    <thead>
                      <tr>
                        <th>Sector</th>
                        <th>Gainers/Losers</th>
                        <th className="text-right">1D price change</th>
                      </tr>
                    </thead>
                    <tbody>
                      {trendingSectors.map(sec => {
                        const total = sec.gainers + sec.losers;
                        const gPercent = total > 0 ? (sec.gainers / total) * 100 : 0;
                        const isPos = sec.change >= 0;
                        return (
                          <tr key={sec.name}>
                            <td className="tbl-sector-name">{sec.name}</td>
                            <td className="tbl-bar-cell">
                              <div className="gain-loss-bar-container">
                                <span className="bar-count-lbl text-success">{sec.gainers}</span>
                                <div className="progress-bar-wrapper">
                                  <div className="progress-g" style={{ width: `${gPercent}%` }} />
                                  <div className="progress-l" style={{ width: `${100 - gPercent}%` }} />
                                </div>
                                <span className="bar-count-lbl text-danger">{sec.losers}</span>
                              </div>
                            </td>
                            <td className={`tbl-price-cell text-right ${isPos ? "text-success" : "text-danger"}`}>
                              {isPos ? "+" : ""}{sec.change.toFixed(2)}%
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* SECTION 5: Stocks In News */}
              <div className="dashboard-section">
                <h3 className="section-title">Stocks in news today</h3>
                <div className="news-cards-grid">
                  {stocksNews.map(news => {
                    const isPos = news.change >= 0;
                    return (
                      <div key={news.company} className="news-card">
                        <div className="news-card-header">
                          <span className="news-company">{news.company}</span>
                          <span className={`news-badge ${isPos ? "up" : "down"}`}>
                            {isPos ? "+" : ""}{news.change.toFixed(2)}%
                          </span>
                        </div>
                        <p className="news-headline">{news.headline}</p>
                        <span className="news-timestamp">{news.time}</span>
                      </div>
                    );
                  })}
                </div>
              </div>

            </div>

            {/* Right Side (30%) */}
            <div className="grid-right-col">
              
              {/* Investments Card */}
              <div className="investments-card">
                <h3 className="sidebar-title">Your investments</h3>
                <div className="investments-summary-card">
                  <div className="summary-block">
                    <span className="summary-lbl">Current</span>
                    <h4 className="summary-val">₹{stats.current.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</h4>
                  </div>
                  <div className="summary-metric-row">
                    <span className="metric-lbl">1D returns</span>
                    <span className={`metric-val ${stats.dailyGain >= 0 ? "up" : "down"}`}>
                      {stats.dailyGain >= 0 ? "+" : ""}₹{stats.dailyGain.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })} ({stats.dailyReturnPercent.toFixed(2)}%)
                    </span>
                  </div>
                  <div className="summary-metric-row">
                    <span className="metric-lbl">Total returns</span>
                    <span className={`metric-val ${stats.totalReturn >= 0 ? "up" : "down"}`}>
                      {stats.totalReturn >= 0 ? "+" : ""}₹{stats.totalReturn.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })} ({stats.totalReturnPercent.toFixed(2)}%)
                    </span>
                  </div>
                  <div className="summary-metric-row border-top">
                    <span className="metric-lbl">Invested</span>
                    <span className="metric-val-neutral">₹{stats.invested.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</span>
                  </div>
                </div>
              </div>

              {/* Products & Tools Card */}
              <div className="products-card">
                <h3 className="sidebar-title">Products & Tools</h3>
                <div className="products-tools-card">
                  {productsTools.map(tool => (
                    <div key={tool.name} className="product-row-item">
                      <span className="product-icon">{tool.icon}</span>
                      <span className="product-name">{tool.name}</span>
                      {tool.status && <span className="product-status-badge">{tool.status}</span>}
                    </div>
                  ))}
                </div>
              </div>

              {/* Trading Screens Card */}
              <div className="trading-screens-card">
                <h3 className="sidebar-title">Trading screens</h3>
                <div className="trading-screens-list">
                  {tradingScreens.map(scr => (
                    <div key={scr.title} className="trading-screen-card">
                      <div className="screen-info">
                        <span className={`screen-badge ${scr.type}`}>{scr.trend}</span>
                        <span className="screen-title">{scr.title}</span>
                      </div>
                      <div className="screen-visual-icon">
                        <svg viewBox="0 0 40 24" width="40" height="24">
                          <polyline
                            fill="none"
                            stroke={scr.type === "up" ? "#00b386" : "#ef4444"}
                            strokeWidth="2"
                            points="0,18 10,12 20,15 30,6 40,9"
                          />
                        </svg>
                      </div>
                    </div>
                  ))}
                </div>
              </div>

            </div>
          </div>
        )}

        {activeTab === "Holdings" && (
          <div className="holdings-view-layout">
            <div className="holdings-left-panel">
              <h3 className="section-title">Your Stock Holdings</h3>
              <div className="movers-table-card">
                <table className="groww-table">
                  <thead>
                    <tr>
                      <th>Company</th>
                      <th className="text-right">Qty</th>
                      <th className="text-right">Avg Price</th>
                      <th className="text-right">LTP</th>
                      <th className="text-right">Current Value</th>
                      <th className="text-right">Returns</th>
                    </tr>
                  </thead>
                  <tbody>
                    {investedStocks.map(stock => {
                      const value = stock.qty * stock.ltp;
                      const cost = stock.qty * stock.avgPrice;
                      const profit = value - cost;
                      const profitPercent = (profit / cost) * 100;
                      const isPos = profit >= 0;
                      return (
                        <tr key={stock.ticker}>
                          <td className="tbl-company-name">
                            <span className="stock-symbol-badge">{stock.ticker}</span>
                            <span className="stock-subname-text">{stock.name}</span>
                          </td>
                          <td className="text-right">{stock.qty}</td>
                          <td className="text-right">₹{stock.avgPrice.toFixed(2)}</td>
                          <td className="text-right">₹{stock.ltp.toFixed(2)}</td>
                          <td className="text-right">₹{value.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</td>
                          <td className={`text-right ${isPos ? "text-success" : "text-danger"}`}>
                            <div>{isPos ? "+" : ""}₹{profit.toFixed(2)}</div>
                            <div className="small-text">{isPos ? "+" : ""}{profitPercent.toFixed(2)}%</div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>
            
            <div className="holdings-right-panel">
              <h3 className="sidebar-title">Summary</h3>
              <div className="investments-summary-card">
                <div className="summary-block">
                  <span className="summary-lbl">Current Value</span>
                  <h4 className="summary-val">₹{stats.current.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</h4>
                </div>
                <div className="summary-metric-row">
                  <span className="metric-lbl">Total returns</span>
                  <span className={`metric-val ${stats.totalReturn >= 0 ? "up" : "down"}`}>
                    {stats.totalReturn >= 0 ? "+" : ""}₹{stats.totalReturn.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })} ({stats.totalReturnPercent.toFixed(2)}%)
                  </span>
                </div>
                <div className="summary-metric-row border-top">
                  <span className="metric-lbl">Invested Amount</span>
                  <span className="metric-val-neutral">₹{stats.invested.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</span>
                </div>
              </div>
            </div>
          </div>
        )}

        {(activeTab === "Positions" || activeTab === "Orders" || activeTab === "Watchlist") && (
          <div className="placeholder-tab-container">
            <div className="placeholder-tab-card">
              <h3>{activeTab} Screen</h3>
              <p>Your active trading {activeTab.toLowerCase()} entries will appear here. Business logic and broker accounts are fully synced.</p>
              <div className="placeholder-empty-state">
                <span className="empty-state-icon">💼</span>
                <span>No active entries found in {activeTab.toLowerCase()}</span>
              </div>
            </div>
          </div>
        )}

      </div>
    </div>
  );
}

export default Dashboard;
