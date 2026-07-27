import React, { useState } from "react";
import {
  ArrowLeft,
  Bell,
  Bookmark,
  Link,
  BarChart2,
  TrendingUp,
  ChevronRight,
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
import "./IndexOptionsView.css";

/* ── 120-Point Tick Data Generator ── */
function generateIndexTicks(baseVal) {
  const data = [];
  const times = ["09:15", "10:00", "10:45", "11:35", "12:15", "13:00", "13:45", "14:30", "15:15", "15:30"];
  const multipliers = [
    0.0, 0.5, 1.2, 2.1, 1.8, 1.1, 1.6, 2.4, 3.1, 2.8, 2.5, 2.9, 3.2, 3.8, 4.2, 3.9,
    3.5, 3.8, 4.1, 3.7, 3.4, 3.9, 4.5, 4.2, 3.8, 4.4, 5.0, 4.6, 4.2, 4.5, 4.3, 4.1,
    4.4, 4.2, 4.6, 4.3, 4.1, 3.9, 4.2, 4.5, 4.3, 4.7, 4.5, 4.2, 4.4, 4.6, 4.3, 4.1,
    3.9, 3.7, 4.0, 4.4, 4.2, 4.6, 4.3, 4.0, 4.2, 4.6, 4.4, 4.9, 5.6, 6.2, 5.5, 5.2,
    5.5, 5.1, 4.9, 5.2, 5.4, 5.2, 5.7, 5.5, 5.3, 5.1, 5.4, 5.3, 5.1, 4.9, 5.2, 5.1,
    5.5, 5.3, 5.7, 5.5, 5.3, 5.7, 5.5, 5.3, 5.7, 6.0, 5.6, 5.8, 6.1, 5.8, 5.5, 5.9,
    6.4, 6.1, 6.8, 7.5
  ];

  const totalPoints = multipliers.length;
  for (let i = 0; i < totalPoints; i++) {
    const noise = Math.sin(i * 11.2) * (baseVal * 0.0008);
    const val = parseFloat((baseVal * 0.99 + (multipliers[i] / 7.5) * (baseVal * 0.0096) + noise).toFixed(2));
    
    let timeLabel = "";
    const step = Math.floor(totalPoints / (times.length - 1));
    if (i % step === 0 && Math.floor(i / step) < times.length) {
      timeLabel = times[Math.floor(i / step)];
    }

    data.push({ date: timeLabel, value: val });
  }

  data[data.length - 1].value = baseVal;
  data[data.length - 1].date = "15:30";
  return data;
}

/* ── Top Options Data for Index ── */
const optionsList = [
  { name: "NIFTY 24000 Call", price: 76.05, changePercent: 78.73, up: true },
  { name: "NIFTY 23900 Put", price: 20.6, changePercent: -87.69, up: false },
  { name: "NIFTY 23950 Put", price: 32.45, changePercent: -83.83, up: false },
  { name: "NIFTY 23950 Call", price: 108.0, changePercent: 92.17, up: true },
  { name: "NIFTY 24000 Put", price: 49.85, changePercent: -78.98, up: false },
  { name: "NIFTY 23900 Call", price: 146.05, changePercent: 100.76, up: true },
  { name: "NIFTY 24100 Call", price: 32.95, changePercent: 38.16, up: true },
];

const IndexOptionsView = ({ indexItem, onBack }) => {
  const [activeTf, setActiveTf] = useState("1D");
  const [isBookmarked, setIsBookmarked] = useState(false);

  const currentIndex = indexItem || {
    name: "NIFTY 50",
    val: 23995.95,
    change: 228.5,
    changePercent: 0.96,
  };

  const chartData = generateIndexTicks(currentIndex.val);

  return (
    <div className="index-view-page">
      <Sidebar activeTab="Stocks" />

      <div className="index-view-body">
        <ExactMarketHeader activeTab="Stocks" />

        {/* ── TOP BACK NAVIGATION BAR ── */}
        <div className="index-view-top-bar">
          <button className="index-back-btn" onClick={onBack}>
            <ArrowLeft size={18} />
            <span>Back to Dashboard</span>
          </button>
        </div>

        <main className="index-view-main">
          <div className="index-view-grid">
            {/* ═══ LEFT COLUMN (70%): LARGE CHART & CONTROLS ═══ */}
            <div className="index-left-col">
              {/* Header Info */}
              <div className="index-header-card">
                <div className="index-header-left">
                  {/* Four Petal Orange/Yellow Icon */}
                  <div className="index-logo-box">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
                      <path d="M12 2L15 9L22 12L15 15L12 22L9 15L2 12L9 9L12 2Z" fill="#F59E0B" />
                      <circle cx="12" cy="12" r="3" fill="#EA580C" />
                    </svg>
                  </div>
                  <div>
                    <h1 className="index-title">{currentIndex.name}</h1>
                    <div className="index-price-row">
                      <span className="index-price-main">
                        {currentIndex.val.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                      </span>
                      <span className="index-price-chg green">
                        +{currentIndex.change ? currentIndex.change.toFixed(2) : "228.50"} (+{currentIndex.changePercent.toFixed(2)}%) 1D
                      </span>
                    </div>
                  </div>
                </div>

                <div className="index-header-actions">
                  <button className="btn-pill-icon">
                    <Bell size={15} />
                    <span>Create Alert</span>
                  </button>
                  <button
                    className={`btn-pill-icon ${isBookmarked ? "active" : ""}`}
                    onClick={() => setIsBookmarked(!isBookmarked)}
                  >
                    <Bookmark size={15} fill={isBookmarked ? "#00C28E" : "none"} />
                    <span>Watchlist</span>
                  </button>
                </div>
              </div>

              {/* Option Chain Link */}
              <div className="option-chain-row">
                <a href="#" className="option-chain-link">
                  <Link size={14} />
                  <span>Option Chain</span>
                </a>
              </div>

              {/* ── LARGE INTERACTIVE CHART ── */}
              <div className="index-chart-card">
                <ResponsiveContainer width="100%" height={380}>
                  <AreaChart data={chartData} margin={{ top: 20, right: 10, left: 0, bottom: 0 }}>
                    <defs>
                      <linearGradient id="indexGreenGrad" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="#00C28E" stopOpacity={0.22} />
                        <stop offset="100%" stopColor="#00C28E" stopOpacity={0.0} />
                      </linearGradient>
                    </defs>

                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                    <XAxis dataKey="date" axisLine={false} tickLine={false} tick={{ fontSize: 11, fill: "#94A3B8" }} dy={6} />
                    <YAxis
                      axisLine={false}
                      tickLine={false}
                      tick={{ fontSize: 11, fill: "#94A3B8" }}
                      domain={["dataMin - 10", "dataMax + 10"]}
                      width={65}
                      tickFormatter={(v) => v.toFixed(0)}
                    />
                    <Tooltip
                      content={({ active, payload, label }) => {
                        if (!active || !payload || !payload.length) return null;
                        return (
                          <div className="index-tooltip-box">
                            <span>{payload[0].value.toFixed(2)}</span>
                            <span className="tooltip-sep">|</span>
                            <span>{label || "11:35 AM"}</span>
                          </div>
                        );
                      }}
                    />
                    <Area
                      type="linear"
                      dataKey="value"
                      stroke="#00C28E"
                      strokeWidth={2.2}
                      fill="url(#indexGreenGrad)"
                      activeDot={{ r: 5, fill: "#00C28E", stroke: "#ffffff", strokeWidth: 2 }}
                    />
                  </AreaChart>
                </ResponsiveContainer>

                {/* Bottom Timeframes & Tools Bar */}
                <div className="index-chart-bottom-bar">
                  <div className="tf-pills-group">
                    {["1D", "1W", "1M", "3M", "6M", "1Y", "3Y", "5Y", "All"].map((tf) => (
                      <button
                        key={tf}
                        className={`tf-btn ${activeTf === tf ? "active" : ""}`}
                        onClick={() => setActiveTf(tf)}
                      >
                        {tf}
                      </button>
                    ))}
                    <button className="tf-btn icon">
                      <BarChart2 size={15} />
                    </button>
                  </div>

                  <div className="terminal-badges-group">
                    <button className="terminal-btn">
                      <span>Terminal</span>
                      <TrendingUp size={14} />
                    </button>
                    <span className="count-badge">915</span>
                  </div>
                </div>
              </div>
            </div>

            {/* ═══ RIGHT COLUMN (30%): TOP NIFTY 50 OPTIONS ═══ */}
            <div className="index-right-col">
              <div className="top-options-card">
                <h3 className="options-card-title">Top {currentIndex.name} Options</h3>

                <div className="options-list">
                  {optionsList.map((opt, idx) => (
                    <div className="option-row-item" key={idx}>
                      <span className="option-name">{opt.name}</span>
                      <div className="option-price-col">
                        <span className="option-price-val">₹{opt.price.toFixed(2)}</span>
                        <span className={`option-chg-val ${opt.up ? "green" : "red"}`}>
                          {opt.up ? "" : ""}{opt.changePercent.toFixed(2)}%
                        </span>
                      </div>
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
};

export default IndexOptionsView;
