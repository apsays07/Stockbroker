import React from "react";
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";

const chartDatasets = {
  "1D": [
    { time: "09:15", value: 92800 },
    { time: "10:30", value: 93100 },
    { time: "11:45", value: 92950 },
    { time: "13:00", value: 93250 },
    { time: "14:15", value: 93180 },
    { time: "15:30", value: 93364 },
  ],
  "1W": [
    { time: "Mon", value: 90200 },
    { time: "Tue", value: 91100 },
    { time: "Wed", value: 90800 },
    { time: "Thu", value: 92400 },
    { time: "Fri", value: 93364 },
  ],
  "1M": [
    { time: "Week 1", value: 85000 },
    { time: "Week 2", value: 87400 },
    { time: "Week 3", value: 90100 },
    { time: "Week 4", value: 93364 },
  ],
  "3M": [
    { time: "May", value: 78000 },
    { time: "Jun", value: 82500 },
    { time: "Jul", value: 93364 },
  ],
  "6M": [
    { time: "Feb", value: 74500 },
    { time: "Apr", value: 81000 },
    { time: "Jun", value: 88500 },
    { time: "Jul", value: 93364 },
  ],
  "1Y": [
    { time: "Q1", value: 74500 },
    { time: "Q2", value: 80200 },
    { time: "Q3", value: 86900 },
    { time: "Q4", value: 93364 },
  ],
  "ALL": [
    { time: "2023", value: 50000 },
    { time: "2024", value: 65000 },
    { time: "2025", value: 78000 },
    { time: "2026", value: 93364 },
  ]
};

function CustomTooltip({ active, payload }) {
  if (active && payload && payload.length) {
    return (
      <div className="bg-slate-900 border border-slate-700 p-2.5 rounded-xl shadow-xl text-xs">
        <span className="text-slate-400 block mb-0.5">{payload[0].payload.time}</span>
        <span className="text-emerald-400 font-extrabold text-sm">
          ₹{payload[0].value.toLocaleString("en-IN")}
        </span>
      </div>
    );
  }
  return null;
}

function PortfolioChart({ selectedFilter = "1D" }) {
  const data = chartDatasets[selectedFilter] || chartDatasets["1D"];

  return (
    <div className="w-full h-64 mt-2">
      <ResponsiveContainer width="100%" height="100%">
        <AreaChart data={data} margin={{ top: 10, right: 10, left: 0, bottom: 0 }}>
          <defs>
            <linearGradient id="portfolioGradient" x1="0" y1="0" x2="0" y2="1">
              <stop offset="5%" stopColor="#10b981" stopOpacity={0.4} />
              <stop offset="95%" stopColor="#10b981" stopOpacity={0.0} />
            </linearGradient>
          </defs>
          <XAxis dataKey="time" stroke="#64748b" fontSize={11} tickLine={false} axisLine={false} />
          <YAxis
            stroke="#64748b"
            fontSize={11}
            tickLine={false}
            axisLine={false}
            tickFormatter={(v) => `₹${(v / 1000).toFixed(0)}k`}
            domain={["auto", "auto"]}
          />
          <Tooltip content={<CustomTooltip />} />
          <Area
            type="monotone"
            dataKey="value"
            stroke="#10b981"
            strokeWidth={3}
            fillOpacity={1}
            fill="url(#portfolioGradient)"
          />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}

export default PortfolioChart;
