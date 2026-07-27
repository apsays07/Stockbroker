import React, { useEffect, useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import IndexOptionsView from "./IndexOptionsView";
import useMarketData from "../hooks/useMarketData";
import {
  Sparkles,
  ChevronRight,
  ChevronDown,
  Link as LinkIcon,
  TrendingUp,
  Activity,
  Zap,
  Shield,
  Layers,
  BarChart2,
  CheckCircle,
  X,
  Plus,
  Minus,
  Sliders,
  Flame,
} from "lucide-react";
import "./Futureandoption.css";

// Index F&O Data
const fnoIndexCards = [
  {
    id: "nifty",
    name: "NIFTY 50",
    priceKey: "NIFTY50",
    basePrice: 24225.50,
    baseChange: 142.50,
    basePct: 0.61,
    pcr: 1.24,
    maxPain: 24200,
  },
  {
    id: "banknifty",
    name: "BANK NIFTY",
    priceKey: "BANKNIFTY",
    basePrice: 51864.35,
    baseChange: -120.40,
    basePct: -0.23,
    pcr: 0.88,
    maxPain: 51800,
  },
  {
    id: "finnifty",
    name: "FIN NIFTY",
    priceKey: "FINNIFTY",
    basePrice: 26705.80,
    baseChange: 182.30,
    basePct: 0.69,
    pcr: 1.15,
    maxPain: 26700,
  },
  {
    id: "midcpnifty",
    name: "MIDCAP NIFTY",
    priceKey: "MIDCPNIFTY",
    basePrice: 14731.60,
    baseChange: 95.10,
    basePct: 0.65,
    pcr: 1.08,
    maxPain: 14700,
  },
];

// Top Traded Data
const topTradedData = {
  Equity: [
    { name: "NIFTY 50", price: 23995.95, changeAbs: 228.50, changePct: 0.96, isRupee: false },
    { name: "SENSEX", price: 76835.78, changeAbs: 776.01, changePct: 1.02, isRupee: false },
    { name: "BANK NIFTY", price: 57087.20, changeAbs: 393.70, changePct: 0.69, isRupee: false },
    { name: "Infosys", price: 1079.20, changeAbs: 38.30, changePct: 3.68, isRupee: true },
    { name: "Maruti Suzuki India", price: 13730.00, changeAbs: 288.00, changePct: 2.14, isRupee: true },
    { name: "Nifty Midcap Select", price: 14572.90, changeAbs: 136.85, changePct: 0.95, isRupee: false },
  ],
  Commodities: [
    { name: "GOLD 05 AUG FUT", price: 72450.00, changeAbs: 420.00, changePct: 0.58, isRupee: true },
    { name: "SILVER 05 SEP FUT", price: 88200.00, changeAbs: 910.00, changePct: 1.04, isRupee: true },
    { name: "CRUDEOIL 19 JUL FUT", price: 6840.00, changeAbs: 65.00, changePct: 0.96, isRupee: true },
    { name: "NATURALGAS 26 JUL FUT", price: 215.40, changeAbs: 4.20, changePct: 1.99, isRupee: true },
    { name: "COPPER 31 JUL FUT", price: 845.60, changeAbs: 8.40, changePct: 1.00, isRupee: true },
    { name: "ZINC 31 JUL FUT", price: 262.30, changeAbs: 2.10, changePct: 0.81, isRupee: true },
  ],
};

// F&O Stocks Data
const foStocksData = {
  Gainers: [
    { symbol: "KFIN", name: "KFin Technologies", price: 949.25, changeAbs: 91.50, changePct: 10.67, volume: "1,06,20,157", up: true },
    { symbol: "LAURUS", name: "Laurus Labs", price: 1713.40, changeAbs: 112.20, changePct: 7.01, volume: "79,89,771", up: true },
    { symbol: "CONCOR", name: "Container Corporat.", price: 510.50, changeAbs: 32.95, changePct: 6.90, volume: "1,32,27,175", up: true },
    { symbol: "ETERNAL", name: "Eternal (Zomato)", price: 295.85, changeAbs: 15.85, changePct: 5.66, volume: "4,80,12,383", up: true },
    { symbol: "LODHA", name: "Lodha Developers", price: 1198.70, changeAbs: 54.60, changePct: 4.77, volume: "49,71,286", up: true },
  ],
  Losers: [
    { symbol: "WIPRO", name: "Wipro Ltd", price: 542.10, changeAbs: -28.40, changePct: -4.98, volume: "88,40,120", up: false },
    { symbol: "TECHM", name: "Tech Mahindra", price: 1620.50, changeAbs: -64.20, changePct: -3.81, volume: "45,12,900", up: false },
    { symbol: "HCLTECH", name: "HCL Technologies", price: 1900.00, changeAbs: -58.30, changePct: -2.98, volume: "62,30,450", up: false },
    { symbol: "APOLLOHOSP", name: "Apollo Hospitals", price: 7200.00, changeAbs: -185.00, changePct: -2.51, volume: "18,90,210", up: false },
    { symbol: "SIEMENS", name: "Siemens Ltd", price: 3880.00, changeAbs: -84.50, changePct: -2.13, volume: "24,50,890", up: false },
  ],
};

// Most Active Stock Options
const activeStockOptionsData = [
  { contract: "RELIANCE 2900 CE", price: 48.50, change: 12.4, up: true, oi: "14.2L", vol: "3.8L" },
  { contract: "TATASTEEL 165 PE", price: 4.20, change: -14.2, up: false, oi: "22.6L", vol: "5.1L" },
  { contract: "HDFCBANK 1700 CE", price: 32.10, change: 8.7, up: true, oi: "18.9L", vol: "4.2L" },
  { contract: "INFOSYS 1650 CE", price: 28.40, change: 6.3, up: true, oi: "9.4L", vol: "2.1L" },
  { contract: "SUZLON 60 CE", price: 3.80, change: 18.7, up: true, oi: "45.1L", vol: "12.4L" },
  { contract: "TATAMOTORS 1000 CE", price: 42.15, change: 9.8, up: true, oi: "11.3L", vol: "3.2L" },
];

// Open Interest (OI) Built-up Data
const oiBuildupCategories = {
  "Long Buildup": [
    { stock: "TATAMOTORS", priceChg: 2.8, oiChg: 14.5, bias: "Bullish" },
    { stock: "SBIN", priceChg: 1.9, oiChg: 11.2, bias: "Bullish" },
    { stock: "ADANIENT", priceChg: 3.4, oiChg: 18.6, bias: "Bullish" },
    { stock: "RELIANCE", priceChg: 1.5, oiChg: 8.9, bias: "Bullish" },
  ],
  "Short Buildup": [
    { stock: "WIPRO", priceChg: -2.4, oiChg: 15.1, bias: "Bearish" },
    { stock: "TECHM", priceChg: -1.8, oiChg: 9.4, bias: "Bearish" },
    { stock: "HCLTECH", priceChg: -2.1, oiChg: 12.8, bias: "Bearish" },
    { stock: "ONGC", priceChg: -1.2, oiChg: 7.6, bias: "Bearish" },
  ],
  "Short Covering": [
    { stock: "ICICIBANK", priceChg: 1.6, oiChg: -8.4, bias: "Bullish Reversal" },
    { stock: "TATASTEEL", priceChg: 2.1, oiChg: -11.3, bias: "Bullish Reversal" },
    { stock: "L&T", priceChg: 1.4, oiChg: -6.9, bias: "Bullish Reversal" },
    { stock: "NTPC", priceChg: 0.9, oiChg: -5.2, bias: "Bullish Reversal" },
  ],
  "Long Unwinding": [
    { stock: "POWERGRID", priceChg: -1.5, oiChg: -9.8, bias: "Bearish Reversal" },
    { stock: "APOLLOHOSP", priceChg: -2.2, oiChg: -12.4, bias: "Bearish Reversal" },
    { stock: "ABB", priceChg: -1.1, oiChg: -7.1, bias: "Bearish Reversal" },
    { stock: "SIEMENS", priceChg: -1.8, oiChg: -8.6, bias: "Bearish Reversal" },
  ],
};

// Option Strategies Playbook Data
const strategyPlaybooks = {
  "High Probability Spreads": [
    { name: "NIFTY Bull Call Spread", bias: "Bullish", maxLoss: "₹5,000", maxProfit: "₹12,000", pop: "68%", capital: "₹45,000", timeframe: "2-3 weeks", badge: "Hedged Debit" },
    { name: "BANKNIFTY Bull Put Spread", bias: "Bullish", maxLoss: "₹6,500", maxProfit: "₹14,500", pop: "71%", capital: "₹52,000", timeframe: "Weekly", badge: "Credit Spread" },
  ],
  "Bank Nifty Intraday": [
    { name: "BANKNIFTY ATM Straddle", bias: "Volatility", maxLoss: "₹25,000", maxProfit: "Unlimited", pop: "45%", capital: "₹1,20,000", timeframe: "Intraday", badge: "High Gamma" },
  ],
  "Weekly Expiry Plays": [
    { name: "NIFTY Iron Condor", bias: "Range-bound", maxLoss: "₹8,000", maxProfit: "₹7,000", pop: "74%", capital: "₹60,000", timeframe: "This Expiry", badge: "Low Risk" },
  ],
  "Hedging Ideas": [
    { name: "Index Put Protection", bias: "Hedge", maxLoss: "₹3,500", maxProfit: "Uncapped", pop: "100%", capital: "₹15,000", timeframe: "1 Month", badge: "Portfolio Shield" },
  ],
  "Beginner Friendly": [
    { name: "Covered Call on Reliance", bias: "Mildly Bullish", maxLoss: "Stock Risk", maxProfit: "₹9,500", pop: "65%", capital: "₹2,50,000", timeframe: "Positional", badge: "Income Generator" },
  ],
};

// Groww Option Chain Sample
const sampleOptionChain = [
  { callOi: "12.4L", callLtp: 184.20, strike: 24100, putLtp: 42.10, putOi: "5.8L", isAtm: false },
  { callOi: "18.9L", callLtp: 142.50, strike: 24150, putLtp: 61.80, putOi: "8.2L", isAtm: false },
  { callOi: "28.6L", callLtp: 108.00, strike: 24200, putLtp: 89.40, putOi: "14.1L", isAtm: true },
  { callOi: "22.1L", callLtp: 76.05, strike: 24250, putLtp: 124.60, putOi: "19.5L", isAtm: false },
  { callOi: "15.4L", callLtp: 52.30, strike: 24300, putLtp: 168.90, putOi: "24.8L", isAtm: false },
];

// Mini Candlestick Sparkline Component
function MiniCandlestickChart({ indexKey }) {
  const presetPatterns = [
    [
      { open: 18, close: 10, high: 6, low: 22, green: false },
      { open: 12, close: 16, high: 8, low: 18, green: true },
      { open: 16, close: 11, high: 9, low: 20, green: false },
      { open: 12, close: 15, high: 8, low: 18, green: true },
      { open: 14, close: 9, high: 5, low: 18, green: false },
      { open: 10, close: 17, high: 7, low: 20, green: true },
      { open: 16, close: 12, high: 8, low: 21, green: false },
      { open: 11, close: 16, high: 7, low: 19, green: true },
      { open: 15, close: 19, high: 10, low: 22, green: true },
      { open: 18, close: 13, high: 9, low: 21, green: false },
      { open: 13, close: 22, high: 8, low: 25, green: true },
      { open: 21, close: 26, high: 14, low: 28, green: true },
    ],
    [
      { open: 10, close: 15, high: 6, low: 18, green: true },
      { open: 14, close: 18, high: 10, low: 20, green: true },
      { open: 17, close: 21, high: 14, low: 24, green: true },
      { open: 20, close: 16, high: 12, low: 22, green: false },
      { open: 15, close: 22, high: 12, low: 25, green: true },
      { open: 21, close: 25, high: 18, low: 28, green: true },
      { open: 24, close: 22, high: 19, low: 26, green: false },
      { open: 21, close: 27, high: 18, low: 30, green: true },
      { open: 26, close: 24, high: 20, low: 28, green: false },
      { open: 23, close: 29, high: 20, low: 32, green: true },
    ]
  ];

  const bars = presetPatterns[indexKey % presetPatterns.length];

  return (
    <svg width="180" height="44" viewBox="0 0 180 44" fill="none">
      {bars.map((b, i) => {
        const x = 10 + i * 14;
        const color = b.green ? "#00c28e" : "#eb5757";
        const topY = 38 - b.high;
        const bottomY = 38 - b.low;
        const bodyTop = 38 - Math.max(b.open, b.close);
        const bodyHeight = Math.max(Math.abs(b.close - b.open), 2);

        return (
          <g key={i}>
            <line x1={x + 3} y1={topY} x2={x + 3} y2={bottomY} stroke={color} strokeWidth="1.5" strokeLinecap="round" />
            <rect x={x} y={bodyTop} width="6" height={bodyHeight} fill={color} rx="1" />
          </g>
        );
      })}
    </svg>
  );
}

// Logo SVG Renderer
function renderFoStockLogo(name) {
  if (name.includes("KFin")) {
    return (
      <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
        <path d="M6 26 L16 6 L26 26 M10 20 L22 20" stroke="#0284c7" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    );
  }
  if (name.includes("Laurus")) {
    return (
      <svg width="26" height="26" viewBox="0 0 32 32" fill="none">
        <circle cx="12" cy="14" r="6" stroke="#00c28e" strokeWidth="3" />
        <circle cx="20" cy="18" r="6" stroke="#6d28d9" strokeWidth="3" />
        <circle cx="16" cy="10" r="4" stroke="#0284c7" strokeWidth="3" />
      </svg>
    );
  }
  if (name.includes("Container") || name.includes("CONCOR")) {
    return (
      <svg width="26" height="26" viewBox="0 0 32 32" fill="none">
        <rect x="4" y="8" width="24" height="4" fill="#0284c7" rx="1" />
        <rect x="4" y="14" width="24" height="4" fill="#0284c7" rx="1" />
        <rect x="4" y="20" width="24" height="4" fill="#0284c7" rx="1" />
        <path d="M20 6 L28 16 L20 26" stroke="#dc2626" strokeWidth="3" strokeLinecap="round" />
      </svg>
    );
  }
  if (name.includes("Eternal") || name.includes("Zomato")) {
    return (
      <svg width="26" height="26" viewBox="0 0 32 32" fill="none">
        <circle cx="16" cy="16" r="12" stroke="#1e293b" strokeWidth="2.5" />
        <path d="M10 16 C12 10 20 10 22 16 C20 22 12 22 10 16 Z" stroke="#1e293b" strokeWidth="2.5" fill="none" />
      </svg>
    );
  }
  if (name.includes("Lodha")) {
    return (
      <svg width="26" height="14" viewBox="0 0 40 20" fill="none">
        <text x="2" y="15" fontFamily="Geist, sans-serif" fontSize="12" fontWeight="800" fill="#64748b" letterSpacing="0.8">LODHA</text>
      </svg>
    );
  }
  if (name.includes("Wipro")) {
    return (
      <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
        <circle cx="10" cy="12" r="5" fill="#f59e0b" />
        <circle cx="22" cy="12" r="5" fill="#0284c7" />
        <circle cx="16" cy="22" r="5" fill="#059669" />
      </svg>
    );
  }
  if (name.includes("Tech Mahindra")) {
    return (
      <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
        <path d="M6 10 L16 22 L26 10" stroke="#dc2626" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    );
  }
  if (name.includes("HCL")) {
    return (
      <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
        <path d="M6 8 V24 M6 16 H18 M18 8 V24 M24 8 V24" stroke="#0284c7" strokeWidth="3" strokeLinecap="round" />
      </svg>
    );
  }
  if (name.includes("Apollo")) {
    return (
      <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
        <path d="M16 6 V26 M6 16 H26" stroke="#059669" strokeWidth="4" strokeLinecap="round" />
      </svg>
    );
  }
  return (
    <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
      <rect x="6" y="6" width="20" height="20" rx="4" fill="#e2e8f0" />
      <text x="16" y="21" textAnchor="middle" fontFamily="Geist, sans-serif" fontSize="12" fontWeight="700" fill="#475569">{name.charAt(0)}</text>
    </svg>
  );
}

function Futureandoption() {
  const { prices } = useMarketData();
  const [selectedIndex, setSelectedIndex] = useState(null);
  const [activeOiCategory, setActiveOiCategory] = useState("Long Buildup");
  const [activeExpiry, setActiveExpiry] = useState("25 APR");
  const [foStockTab, setFoStockTab] = useState("Gainers");
  const [topTradedTab, setTopTradedTab] = useState("Equity");
  const [activeStrategyCategory, setActiveStrategyCategory] = useState("High Probability Spreads");
  const [timeframe, setTimeframe] = useState("1 day");
  
  // Interactive Order Execution Drawer Modal State
  const [orderModalContract, setOrderModalContract] = useState(null);
  const [orderSide, setOrderSide] = useState("BUY");
  const [lotCount, setLotCount] = useState(1);
  const [orderSuccessMsg, setOrderSuccessMsg] = useState("");

  // Scroll animations
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("fo-show");
          }
        });
      },
      { threshold: 0.15 }
    );

    const els = document.querySelectorAll(".fo-animate");
    els.forEach((el) => observer.observe(el));

    return () => {
      els.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  const handleOpenOrderModal = (contractObj, side = "BUY") => {
    setOrderModalContract(contractObj);
    setOrderSide(side);
    setLotCount(1);
    setOrderSuccessMsg("");
  };

  const handleConfirmOrder = () => {
    const totalQty = lotCount * 75;
    setOrderSuccessMsg(`Successfully executed ${orderSide} order for ${orderModalContract.contract || orderModalContract.name} (${lotCount} Lot / ${totalQty} Qty)!`);
    setTimeout(() => {
      setOrderModalContract(null);
      setOrderSuccessMsg("");
    }, 2000);
  };

  // If user clicked on Index or Option Chain, render IndexOptionsView!
  if (selectedIndex) {
    return (
      <IndexOptionsView
        indexItem={selectedIndex}
        onBack={() => setSelectedIndex(null)}
      />
    );
  }

  return (
    <div className="groww-fo-page-layout">
      {/* ── LEFT SIDEBAR (LIGHT MODE) ── */}
      <Sidebar activeTab="F&O" />

      {/* ── MAIN BODY CONTENT ── */}
      <div className="groww-fo-page-body">
        <ExactMarketHeader activeTab="F&O" />

        {/* ── LIVE MARKET METRICS FLOATING STRIP ── */}
        <div className="groww-live-ticker-strip">
          <div className="groww-ticker-item">
            <span className="lbl">NIFTY PCR:</span>
            <span className="val pos">1.24 (Bullish)</span>
          </div>
          <div className="groww-ticker-sep" />
          <div className="groww-ticker-item">
            <span className="lbl">MAX PAIN:</span>
            <span className="val">24,200</span>
          </div>
          <div className="groww-ticker-sep" />
          <div className="groww-ticker-item">
            <span className="lbl">INDIA VIX:</span>
            <span className="val neg">13.52 (-1.10%)</span>
          </div>
          <div className="groww-ticker-sep" />
          <div className="groww-ticker-item">
            <span className="lbl">ATM STRADDLE:</span>
            <span className="val">₹197.40</span>
          </div>
          <div className="groww-ticker-sep" />
          <div className="groww-ticker-item">
            <span className="lbl">MARKET STANCE:</span>
            <span className="val-badge green">Strong Bullish</span>
          </div>
        </div>

        <main className="groww-fo-main">
          {/* ── ULTRA-PREMIUM LIGHT MODE HERO CARD ── */}
          <div className="groww-fo-header-card fo-animate">
            <div className="groww-fo-header-left">
              <div className="groww-fo-eyebrow-row">
                <span className="groww-fo-eyebrow">
                  <Sparkles size={14} className="groww-icon-emerald" />
                  INSTITUTIONAL F&amp;O PLATFORM
                </span>
                <span className="groww-live-pill">
                  <span className="groww-pulse-dot" /> Live 1s Feed
                </span>
              </div>

              <h1 className="groww-fo-heading">F&amp;O Trading &amp; Analytics</h1>
              <p className="groww-fo-subtext">
                Trade index &amp; stock derivatives with live Option Chains, Greeks &amp; Strategy Builders
              </p>
            </div>

            {/* Rich Metric Cards */}
            <div className="groww-fo-stats-bar-light">
              <div className="groww-stat-card-box">
                <div className="groww-stat-top">
                  <span className="groww-stat-label">Open P&amp;L</span>
                  <span className="groww-micro-badge pos">+7.2k Today</span>
                </div>
                <span className="groww-stat-val pos">+₹7,250.00</span>
              </div>

              <div className="groww-stat-divider" />

              <div className="groww-stat-card-box">
                <div className="groww-stat-top">
                  <span className="groww-stat-label">Today MTM</span>
                  <span className="groww-micro-badge pos">Realtime</span>
                </div>
                <span className="groww-stat-val pos">+₹3,400.00</span>
              </div>

              <div className="groww-stat-divider" />

              <div className="groww-stat-card-box">
                <div className="groww-stat-top">
                  <span className="groww-stat-label">Available Margin</span>
                  <span className="groww-micro-badge neutral">100% Ready</span>
                </div>
                <span className="groww-stat-val">₹80,000.00</span>
              </div>
            </div>
          </div>

          {/* ── 1. ULTRA-PREMIUM INDEX F&O CARDS GRID ── */}
          <div className="groww-indices-grid fo-animate">
            {fnoIndexCards.map((idx, i) => {
              const p = prices[idx.priceKey];
              const ltp = p?.ltp ?? idx.basePrice;
              const change = p?.change ?? idx.baseChange;
              const pct = p?.pct ?? idx.basePct;
              const isUp = change >= 0;

              return (
                <div className="groww-index-card" key={idx.id}>
                  {/* Subtle top accent border line */}
                  <div className={`groww-index-accent-bar ${isUp ? "green" : "red"}`} />

                  <div className="groww-index-card-header">
                    <div className="groww-index-title-group">
                      <span className="groww-index-name">{idx.name}</span>
                      <span className="groww-pulse-wrapper" title="Live ticking quote">
                        <span className="groww-pulse-dot" />
                      </span>
                    </div>
                    <span className={`groww-index-chg-badge ${isUp ? "green" : "red"}`}>
                      {isUp ? "+" : ""}{pct.toFixed(2)}%
                    </span>
                  </div>

                  <div className="groww-index-card-price-row">
                    <span className="groww-index-price">
                      ₹{ltp.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </span>
                    <span className={`groww-index-abs ${isUp ? "green" : "red"}`}>
                      {isUp ? "+" : ""}{change.toFixed(2)}
                    </span>
                  </div>

                  {/* Sparkline mini chart preview */}
                  <div className="groww-index-mini-chart">
                    <MiniCandlestickChart indexKey={i} />
                  </div>

                  {/* PCR & Max Pain Meta Strip */}
                  <div className="groww-index-meta-strip">
                    <span>PCR: <strong>{idx.pcr}</strong></span>
                    <span>• Max Pain: <strong>{idx.maxPain}</strong></span>
                  </div>

                  <div className="groww-index-card-actions">
                    <button
                      className="groww-btn-chain"
                      onClick={() =>
                        setSelectedIndex({
                          name: idx.name,
                          val: ltp,
                          change,
                          changePercent: pct,
                        })
                      }
                    >
                      Option Chain <ChevronRight size={14} />
                    </button>
                    <button
                      className="groww-btn-fut"
                      onClick={() =>
                        setSelectedIndex({
                          name: `${idx.name} FUT`,
                          val: ltp * 1.002,
                          change: change * 1.1,
                          changePercent: pct,
                        })
                      }
                    >
                      Futures
                    </button>
                  </div>
                </div>
              );
            })}
          </div>

          {/* ── 2. TOP TRADED SECTION ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-top-traded-header">
              <div className="groww-top-traded-left">
                <h2 className="groww-top-traded-title">Top traded</h2>

                <div className="groww-top-traded-pills">
                  <button
                    className={`groww-tt-pill-btn ${topTradedTab === "Equity" ? "active" : ""}`}
                    onClick={() => setTopTradedTab("Equity")}
                  >
                    Equity
                  </button>
                  <button
                    className={`groww-tt-pill-btn ${topTradedTab === "Commodities" ? "active" : ""}`}
                    onClick={() => setTopTradedTab("Commodities")}
                  >
                    Commodities
                  </button>
                </div>
              </div>

              <button className="groww-fo-see-more-link">
                See more
              </button>
            </div>

            {/* 3-Column Grid of Top Traded Cards */}
            <div className="groww-top-traded-grid">
              {topTradedData[topTradedTab].map((item, idx) => (
                <div
                  className="groww-top-traded-card"
                  key={idx}
                  onClick={() =>
                    setSelectedIndex({
                      name: item.name,
                      val: item.price,
                      change: item.changeAbs,
                      changePercent: item.changePct,
                    })
                  }
                >
                  <span className="groww-tt-card-title">{item.name}</span>

                  <div className="groww-tt-chart-wrap">
                    <MiniCandlestickChart indexKey={idx} />
                  </div>

                  <div className="groww-tt-card-bottom">
                    <div className="groww-tt-price-group">
                      <span className="groww-tt-price">
                        {item.isRupee ? "₹" : ""}
                        {item.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                      </span>
                      <span className="groww-tt-chg green">
                        {item.changeAbs.toFixed(2)} (+{item.changePct.toFixed(2)}%)
                      </span>
                    </div>

                    <button
                      className="groww-chain-icon-btn"
                      title="Open Option Chain"
                      onClick={(e) => {
                        e.stopPropagation();
                        setSelectedIndex({
                          name: item.name,
                          val: item.price,
                          change: item.changeAbs,
                          changePercent: item.changePct,
                        });
                      }}
                    >
                      <LinkIcon size={14} />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ── 3. F&O STOCKS SECTION ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-fo-stocks-header">
              <div className="groww-fo-stocks-title-group">
                <h2 className="groww-fo-stocks-main-title">F&amp;O Stocks</h2>

                <div className="groww-fo-stocks-controls">
                  {/* Timeframe Dropdown */}
                  <div className="groww-fo-tf-dropdown">
                    <span>{timeframe}</span>
                    <ChevronDown size={14} className="groww-tf-arrow" />
                  </div>

                  <span className="groww-fo-controls-divider" />

                  {/* Gainers / Losers Pills */}
                  <div className="groww-fo-pills-group">
                    <button
                      className={`groww-fo-pill-btn ${foStockTab === "Gainers" ? "active" : ""}`}
                      onClick={() => setFoStockTab("Gainers")}
                    >
                      Gainers
                    </button>
                    <button
                      className={`groww-fo-pill-btn ${foStockTab === "Losers" ? "active" : ""}`}
                      onClick={() => setFoStockTab("Losers")}
                    >
                      Losers
                    </button>
                  </div>
                </div>
              </div>

              {/* See More Link */}
              <button className="groww-fo-see-more-link">
                See more
              </button>
            </div>

            {/* Table Card */}
            <div className="groww-fo-stocks-table-card">
              <div className="groww-fo-table-head">
                <div className="col-stock-name">Stocks</div>
                <div className="col-stock-price">Price</div>
                <div className="col-stock-chg">1D Change</div>
                <div className="col-stock-vol">Volume</div>
              </div>

              <div className="groww-fo-table-body">
                {foStocksData[foStockTab].map((st, i) => (
                  <div className="groww-fo-table-row" key={i}>
                    {/* Stock Name with Logo Box */}
                    <div className="col-stock-name">
                      <div className="groww-fo-logo-card">
                        {renderFoStockLogo(st.name)}
                      </div>
                      <span className="groww-fo-stock-title">{st.name}</span>
                    </div>

                    {/* Price */}
                    <div className="col-stock-price">
                      ₹{st.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </div>

                    {/* 1D Change */}
                    <div className={`col-stock-chg ${st.up ? "green" : "red"}`}>
                      {st.up ? "+" : ""}{st.changeAbs.toFixed(2)} ({st.up ? "+" : ""}{st.changePct.toFixed(2)}%)
                    </div>

                    {/* Volume */}
                    <div className="col-stock-vol">{st.volume}</div>
                  </div>
                ))}
              </div>
            </div>
          </section>

          {/* ── 4. MOST ACTIVE STOCK OPTIONS ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-section-header">
              <div>
                <h2 className="groww-section-title">Most Active Stock Options</h2>
                <p className="groww-section-subtitle">Highest volume option contracts in today&apos;s market</p>
              </div>
              <button className="groww-view-all-btn">
                View all contracts <ChevronRight size={16} />
              </button>
            </div>

            <div className="groww-active-options-grid">
              {activeStockOptionsData.map((item, i) => (
                <div className="groww-active-option-card" key={i}>
                  <div className="groww-opt-card-top">
                    <span className="groww-opt-contract">{item.contract}</span>
                    <span className={`groww-opt-badge ${item.up ? "green" : "red"}`}>
                      {item.up ? "+" : ""}{item.change}%
                    </span>
                  </div>

                  <div className="groww-opt-card-mid">
                    <span className="groww-opt-price">₹{item.price.toFixed(2)}</span>
                    <div className="groww-opt-meta">
                      <span>OI: {item.oi}</span>
                      <span>• Vol: {item.vol}</span>
                    </div>
                  </div>

                  <div className="groww-opt-card-btn-row">
                    <button
                      className="groww-opt-buy-btn"
                      onClick={() => handleOpenOrderModal(item, "BUY")}
                    >
                      BUY
                    </button>
                    <button
                      className="groww-opt-sell-btn"
                      onClick={() => handleOpenOrderModal(item, "SELL")}
                    >
                      SELL
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ── 5. OPEN INTEREST (OI) BUILT-UP ANALYTICS ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-section-header">
              <div>
                <h2 className="groww-section-title">Open Interest (OI) Built-up</h2>
                <p className="groww-section-subtitle">Track market momentum and institutional position trends</p>
              </div>
            </div>

            {/* Category Tabs */}
            <div className="groww-oi-category-tabs">
              {Object.keys(oiBuildupCategories).map((cat) => (
                <button
                  key={cat}
                  className={`groww-oi-tab-btn ${activeOiCategory === cat ? "active" : ""}`}
                  onClick={() => setActiveOiCategory(cat)}
                >
                  {cat}
                </button>
              ))}
            </div>

            {/* Cards Grid */}
            <div className="groww-oi-cards-grid">
              {oiBuildupCategories[activeOiCategory].map((st, idx) => (
                <div className="groww-oi-card" key={idx}>
                  <div className="groww-oi-card-top">
                    <span className="groww-oi-stock-name">{st.stock}</span>
                    <span className={`groww-oi-bias-pill ${st.bias.includes("Bullish") ? "green" : "red"}`}>
                      {st.bias}
                    </span>
                  </div>
                  <div className="groww-oi-card-body">
                    <div className="groww-oi-metric">
                      <span className="lbl">Price Change</span>
                      <span className={`val ${st.priceChg >= 0 ? "green" : "red"}`}>
                        {st.priceChg >= 0 ? "+" : ""}{st.priceChg}%
                      </span>
                    </div>
                    <div className="groww-oi-metric">
                      <span className="lbl">OI Change</span>
                      <span className="val bold">{st.oiChg}%</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ── 6. OPTIONS STRATEGY PLAYBOOKS SECTION ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-section-header">
              <div>
                <h2 className="groww-section-title">Pre-Built Strategy Playbooks</h2>
                <p className="groww-section-subtitle">One-click deployment of hedged spreads and income plays</p>
              </div>
            </div>

            <div className="groww-oi-category-tabs">
              {Object.keys(strategyPlaybooks).map((cat) => (
                <button
                  key={cat}
                  className={`groww-oi-tab-btn ${activeStrategyCategory === cat ? "active" : ""}`}
                  onClick={() => setActiveStrategyCategory(cat)}
                >
                  {cat}
                </button>
              ))}
            </div>

            <div className="groww-strategy-grid">
              {strategyPlaybooks[activeStrategyCategory].map((stg, i) => (
                <div className="groww-strategy-card" key={i}>
                  <div className="groww-strategy-top">
                    <div className="groww-stg-title-block">
                      <span className="groww-stg-name">{stg.name}</span>
                      <span className="groww-stg-badge">{stg.badge}</span>
                    </div>
                    <span className="groww-stg-bias green">{stg.bias}</span>
                  </div>

                  <div className="groww-stg-specs">
                    <div className="spec">
                      <span className="lbl">Max Profit</span>
                      <span className="val pos">{stg.maxProfit}</span>
                    </div>
                    <div className="spec">
                      <span className="lbl">Max Loss</span>
                      <span className="val neg">{stg.maxLoss}</span>
                    </div>
                    <div className="spec">
                      <span className="lbl">POP</span>
                      <span className="val bold">{stg.pop}</span>
                    </div>
                    <div className="spec">
                      <span className="lbl">Capital</span>
                      <span className="val">{stg.capital}</span>
                    </div>
                  </div>

                  <button
                    className="groww-stg-apply-btn"
                    onClick={() => handleOpenOrderModal({ contract: stg.name, price: 140 }, "BUY")}
                  >
                    Execute Strategy <ChevronRight size={14} />
                  </button>
                </div>
              ))}
            </div>
          </section>

          {/* ── 7. OPTION CHAIN TABLE ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-section-header">
              <div>
                <h2 className="groww-section-title">NIFTY Option Chain</h2>
                <p className="groww-section-subtitle">Real-time Call/Put Open Interest &amp; LTP across Strike Prices</p>
              </div>

              <div className="groww-expiry-pills">
                {["25 APR", "02 MAY", "09 MAY", "30 MAY"].map((exp) => (
                  <button
                    key={exp}
                    className={`groww-expiry-btn ${activeExpiry === exp ? "active" : ""}`}
                    onClick={() => setActiveExpiry(exp)}
                  >
                    {exp}
                  </button>
                ))}
              </div>
            </div>

            <div className="groww-chain-table-card">
              <div className="groww-chain-header">
                <div className="col-call-oi">CALL OI</div>
                <div className="col-call-ltp">CALL LTP</div>
                <div className="col-strike">STRIKE PRICE</div>
                <div className="col-put-ltp">PUT LTP</div>
                <div className="col-put-oi">PUT OI</div>
              </div>

              <div className="groww-chain-body">
                {sampleOptionChain.map((row, idx) => (
                  <div
                    key={idx}
                    className={`groww-chain-row ${row.isAtm ? "atm-highlight" : ""}`}
                  >
                    <div className="col-call-oi text-muted">{row.callOi}</div>
                    <div className="col-call-ltp text-green">₹{row.callLtp.toFixed(2)}</div>
                    <div className="col-strike font-bold">
                      {row.strike}
                      {row.isAtm && <span className="atm-tag">ATM</span>}
                    </div>
                    <div className="col-put-ltp text-red">₹{row.putLtp.toFixed(2)}</div>
                    <div className="col-put-oi text-muted">{row.putOi}</div>
                  </div>
                ))}
              </div>

              <div className="groww-chain-footer">
                <button
                  className="groww-full-chain-btn"
                  onClick={() =>
                    setSelectedIndex({
                      name: "NIFTY 50",
                      val: 24225.50,
                      change: 142.50,
                      changePercent: 0.61,
                    })
                  }
                >
                  Open Full Interactive Option Chain Matrix <ChevronRight size={16} />
                </button>
              </div>
            </div>
          </section>

          {/* ── 8. TOOLS GRID ── */}
          <section className="groww-fo-section fo-animate">
            <div className="groww-section-header">
              <div>
                <h2 className="groww-section-title">Popular F&amp;O Trading Tools</h2>
                <p className="groww-section-subtitle">Boost your trading performance with built-in analytics</p>
              </div>
            </div>

            <div className="groww-tools-grid">
              <div
                className="groww-tool-card"
                onClick={() =>
                  setSelectedIndex({
                    name: "NIFTY 50",
                    val: 24225.50,
                    change: 142.50,
                    changePercent: 0.61,
                  })
                }
              >
                <div className="groww-tool-icon emerald">🔗</div>
                <h3 className="groww-tool-title">Option Chain</h3>
                <p className="groww-tool-desc">Full index &amp; stock option matrix with real-time Greeks</p>
                <span className="groww-tool-link">Explore chain →</span>
              </div>

              <div className="groww-tool-card" onClick={() => alert("Strategy Builder tool coming soon 🚀")}>
                <div className="groww-tool-icon indigo">📊</div>
                <h3 className="groww-tool-title">Strategy Builder</h3>
                <p className="groww-tool-desc">Build multi-leg spreads, straddles &amp; iron condors easily</p>
                <span className="groww-tool-link">Build strategy →</span>
              </div>

              <div className="groww-tool-card" onClick={() => alert("OI Analyzer coming soon 🚀")}>
                <div className="groww-tool-icon amber">📈</div>
                <h3 className="groww-tool-title">OI &amp; PCR Analyzer</h3>
                <p className="groww-tool-desc">Put-Call Ratio, Max Pain &amp; Open Interest trends</p>
                <span className="groww-tool-link">Analyze OI →</span>
              </div>

              <div className="groww-tool-card" onClick={() => alert("Basket Orders coming soon 🚀")}>
                <div className="groww-tool-icon rose">📦</div>
                <h3 className="groww-tool-title">Basket Orders</h3>
                <p className="groww-tool-desc">Execute multi-leg options strategies in a single click</p>
                <span className="groww-tool-link">Create basket →</span>
              </div>
            </div>
          </section>
        </main>
      </div>

      {/* ── 9. INTERACTIVE ORDER EXECUTION DRAWER MODAL ── */}
      {orderModalContract && (
        <div className="groww-modal-overlay" onClick={() => setOrderModalContract(null)}>
          <div className="groww-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="groww-modal-header">
              <div className="groww-modal-title-group">
                <span className={`groww-side-badge ${orderSide.toLowerCase()}`}>{orderSide}</span>
                <h3>{orderModalContract.contract || orderModalContract.name}</h3>
              </div>
              <button className="groww-modal-close-btn" onClick={() => setOrderModalContract(null)}>
                <X size={18} />
              </button>
            </div>

            {orderSuccessMsg ? (
              <div className="groww-modal-success-box">
                <CheckCircle size={44} className="groww-icon-success" />
                <h4>Order Executed!</h4>
                <p>{orderSuccessMsg}</p>
              </div>
            ) : (
              <div className="groww-modal-body">
                <div className="groww-modal-price-row">
                  <span className="lbl">LTP Price:</span>
                  <span className="val">₹{(orderModalContract.price || 140).toFixed(2)}</span>
                </div>

                <div className="groww-lot-stepper-box">
                  <span className="lbl">Number of Lots (75 Qty / Lot):</span>
                  <div className="stepper-controls">
                    <button
                      className="stepper-btn"
                      onClick={() => setLotCount(Math.max(1, lotCount - 1))}
                    >
                      <Minus size={14} />
                    </button>
                    <span className="lot-count-num">{lotCount}</span>
                    <button
                      className="stepper-btn"
                      onClick={() => setLotCount(lotCount + 1)}
                    >
                      <Plus size={14} />
                    </button>
                  </div>
                </div>

                <div className="groww-margin-calc-row">
                  <span>Required Margin: <strong>₹{((orderModalContract.price || 140) * 75 * lotCount).toLocaleString("en-IN")}</strong></span>
                  <span>Available: <strong>₹80,000.00</strong></span>
                </div>

                <button className="groww-confirm-order-btn" onClick={handleConfirmOrder}>
                  Confirm &amp; Execute {orderSide} Order
                </button>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default Futureandoption;
