import React, { useState } from "react";
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  ResponsiveContainer,
} from "recharts";
import { Info, ChevronDown, TrendingUp } from "lucide-react";
import "./PortfolioHero.css";

/* ── Generate Realistic 100-Point High-Frequency Market Ticks ── */
function generateMarketTicks(baseValue, seed) {
  const times = ["09:15", "10:00", "10:45", "11:30", "12:15", "13:00", "13:45", "14:30", "15:15", "15:30"];
  
  // Real high-frequency market pattern offsets matching reference image
  const patternMultipliers = [
    0.0, 0.3, 0.8, 1.4, 2.5, 2.9, 1.8, 1.2, 1.5, 1.0, 1.4, 0.8, 1.9, 2.4, 2.8, 2.2,
    1.6, 1.8, 1.4, 1.2, 1.5, 1.1, 0.9, 1.3, 2.0, 1.8, 1.6, 2.2, 2.7, 2.5, 2.4, 2.6,
    2.3, 2.1, 2.2, 2.4, 2.3, 2.1, 1.9, 1.7, 2.0, 2.1, 2.3, 2.2, 2.4, 2.3, 2.2, 2.1,
    2.3, 2.2, 2.1, 2.0, 2.2, 2.1, 2.0, 1.9, 1.8, 1.6, 1.4, 1.5, 2.2, 3.1, 3.5, 3.0,
    2.7, 2.8, 2.5, 2.4, 2.5, 2.6, 2.5, 2.8, 2.7, 2.6, 2.5, 2.7, 2.6, 2.5, 2.4, 2.6,
    2.7, 2.8, 2.7, 2.5, 2.6, 2.7, 2.8, 2.7, 2.5, 2.6, 2.4, 2.5, 2.6, 2.7, 2.5, 2.3,
    2.5, 2.8, 2.6, 3.2, 3.8
  ];

  const totalPoints = patternMultipliers.length;
  const data = [];

  for (let i = 0; i < totalPoints; i++) {
    // Micro market noise
    const noise = Math.sin(i * 14.5 + seed) * 160 + Math.cos(i * 8.3 + seed) * 110;
    const trend = patternMultipliers[i] * 1900;
    const value = Math.round(baseValue + trend + noise);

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

  // Force exact current closing value
  data[data.length - 1].value = 340496;
  data[data.length - 1].date = "15:30";
  return data;
}

const chartDataSets = {
  "1D": generateMarketTicks(327000, 1),
  "1W": generateMarketTicks(326500, 2),
  "1M": generateMarketTicks(325800, 3),
  "3M": generateMarketTicks(320000, 4),
  "1Y": generateMarketTicks(284850, 5),
  ALL: generateMarketTicks(250000, 6),
};

const timeFilters = ["1D", "1W", "1M", "3M", "1Y", "ALL"];

/* ── Custom Glassmorphism Tooltip ── */
function ChartTooltip({ active, payload, label }) {
  if (!active || !payload || !payload.length) return null;
  return (
    <div className="po-tooltip-glass">
      <div className="po-tooltip-header">
        <span className="po-tooltip-dot" />
        <span className="po-tooltip-date">{label || "Live Tick"}</span>
      </div>
      <div className="po-tooltip-val">
        ₹{payload[0].value.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
      </div>
    </div>
  );
}

/* ── Glowing End Dot ── */
function RenderDot(props) {
  const { cx, cy, index } = props;
  const data = props.data || [];
  if (index === data.length - 1) {
    return (
      <g key={index}>
        <circle cx={cx} cy={cy} r={8} fill="#00C28E" opacity={0.25} />
        <circle
          cx={cx}
          cy={cy}
          r={4.5}
          fill="#00C28E"
          stroke="#ffffff"
          strokeWidth={2.5}
        />
      </g>
    );
  }
  return null;
}

function PortfolioHero() {
  const [activeFilter, setActiveFilter] = useState("1M");
  const chartData = chartDataSets[activeFilter] || chartDataSets["1M"];

  const portfolioValue = 340496.0;
  const totalChange = 5646.0;
  const totalChangePercent = 1.98;

  return (
    <div className="po-hero-card">
      {/* ── Header Row ── */}
      <div className="po-hero-header">
        <div className="po-hero-title-group">
          <h3 className="po-hero-title">Portfolio Overview</h3>
          <Info size={15} className="po-info-icon" />
        </div>

        <div className="po-hero-filters">
          {timeFilters.map((f) => (
            <button
              key={f}
              className={`po-hero-filter-btn ${activeFilter === f ? "active" : ""}`}
              onClick={() => setActiveFilter(f)}
            >
              {f}
            </button>
          ))}
        </div>
      </div>

      {/* ── Value Display ── */}
      <div className="po-hero-val-section">
        <div className="po-hero-val-label">TOTAL PORTFOLIO VALUE</div>
        <div className="po-hero-val-row">
          <span className="po-hero-amount">
            ₹{portfolioValue.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
          </span>
          <div className="po-hero-badge green">
            <TrendingUp size={14} />
            +₹{totalChange.toLocaleString("en-IN", { minimumFractionDigits: 2 })} (+{totalChangePercent}%)
          </div>
          <button className="po-time-dropdown">
            All time <ChevronDown size={14} />
          </button>
        </div>
      </div>

      {/* ── Ultra-Realistic High-Frequency Market Chart ── */}
      <div className="po-hero-chart">
        <ResponsiveContainer width="100%" height={210}>
          <AreaChart
            data={chartData}
            margin={{ top: 15, right: 15, left: 10, bottom: 0 }}
          >
            <defs>
              <linearGradient id="realisticGreenGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stopColor="#00C28E" stopOpacity={0.28} />
                <stop offset="50%" stopColor="#00C28E" stopOpacity={0.06} />
                <stop offset="100%" stopColor="#00C28E" stopOpacity={0.0} />
              </linearGradient>
              <filter id="neonTickGlow" x="-20%" y="-20%" width="140%" height="140%">
                <feDropShadow dx="0" dy="3" stdDeviation="3" floodColor="#00C28E" floodOpacity="0.3" />
              </filter>
            </defs>

            <CartesianGrid strokeDasharray="4 4" vertical={false} stroke="#f1f5f9" />

            <XAxis
              dataKey="date"
              axisLine={false}
              tickLine={false}
              tick={{ fontSize: 11, fill: "#94A3B8", fontWeight: 500 }}
              dy={8}
              interval="preserveStartEnd"
            />
            <YAxis
              axisLine={false}
              tickLine={false}
              tick={{ fontSize: 11, fill: "#94A3B8", fontWeight: 500 }}
              tickFormatter={(v) => `₹${Math.round(v).toLocaleString("en-IN")}`}
              domain={["dataMin - 1000", "dataMax + 1000"]}
              tickCount={5}
              width={75}
            />
            <Tooltip content={<ChartTooltip />} />
            <Area
              type="linear"
              dataKey="value"
              stroke="#00C28E"
              strokeWidth={2}
              filter="url(#neonTickGlow)"
              fill="url(#realisticGreenGrad)"
              dot={(dotProps) => (
                <RenderDot {...dotProps} data={chartData} />
              )}
              activeDot={{
                r: 6,
                fill: "#00C28E",
                stroke: "#ffffff",
                strokeWidth: 2.5,
              }}
            />
          </AreaChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}

export default PortfolioHero;
