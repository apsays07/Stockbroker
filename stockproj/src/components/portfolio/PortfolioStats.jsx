import React from "react";

const stats = [
  { label: "Highest Gain", value: "+46.8% (TCS)", color: "text-emerald-400" },
  { label: "Largest Loss", value: "-1.09% (INFY)", color: "text-rose-400" },
  { label: "Win Rate", value: "75.0%", color: "text-indigo-400" },
  { label: "Average Return", value: "+18.5%", color: "text-emerald-400" },
  { label: "Dividend Earned", value: "₹4,250", color: "text-amber-400" },
];

function PortfolioStats() {
  return (
    <div className="grid grid-cols-2 sm:grid-cols-5 gap-3 mt-4">
      {stats.map((s, idx) => (
        <div key={idx} className="bg-slate-900/60 border border-slate-800 p-3 rounded-xl">
          <span className="text-[10px] text-slate-400 block mb-0.5">{s.label}</span>
          <span className={`text-xs font-extrabold ${s.color}`}>{s.value}</span>
        </div>
      ))}
    </div>
  );
}

export default PortfolioStats;
