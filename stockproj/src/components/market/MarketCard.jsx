import React from "react";
import { motion } from "framer-motion";

function MarketCard({ data }) {
  const isPos = data.change >= 0;
  
  // Calculate SVG sparkline points
  const points = data.spark || [100, 102, 101, 104, 103, 107];
  const min = Math.min(...points);
  const max = Math.max(...points) || 1;
  const svgPath = points
    .map((pt, i) => {
      const x = (i / (points.length - 1)) * 100;
      const y = 30 - ((pt - min) / (max - min || 1)) * 24;
      return `${x},${y}`;
    })
    .join(" ");

  return (
    <motion.div
      whileHover={{ y: -2, transition: { duration: 0.15 } }}
      className="flex-shrink-0 w-56 bg-slate-900/80 border border-slate-800 hover:border-slate-700 p-3.5 rounded-2xl cursor-pointer transition-colors shadow-sm"
    >
      <div className="flex items-center justify-between mb-1.5">
        <span className="text-xs font-bold text-slate-300 tracking-wide uppercase">{data.name}</span>
        <span className={`text-[10px] font-semibold px-2 py-0.5 rounded-full ${isPos ? "bg-emerald-500/10 text-emerald-400 border border-emerald-500/20" : "bg-rose-500/10 text-rose-400 border border-rose-500/20"}`}>
          {isPos ? "+" : ""}{data.percent.toFixed(2)}%
        </span>
      </div>

      <div className="flex items-baseline gap-2 mb-2">
        <span className="text-lg font-extrabold text-white tracking-tight">
          ₹{data.value.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
        </span>
        <span className={`text-xs font-semibold ${isPos ? "text-emerald-400" : "text-rose-400"}`}>
          {isPos ? "+" : ""}{data.change.toFixed(2)}
        </span>
      </div>

      {/* Mini SVG Sparkline */}
      <div className="h-8 w-full">
        <svg className="w-full h-full overflow-visible" viewBox="0 0 100 30">
          <polyline
            fill="none"
            stroke={isPos ? "#10b981" : "#f43f5e"}
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
            points={svgPath}
          />
        </svg>
      </div>

      <div className="flex items-center justify-between text-[10px] text-slate-500 mt-1.5 pt-1.5 border-t border-slate-800/60">
        <span>H: {data.high || (data.value * 1.005).toFixed(2)}</span>
        <span>L: {data.low || (data.value * 0.992).toFixed(2)}</span>
      </div>
    </motion.div>
  );
}

export default MarketCard;
