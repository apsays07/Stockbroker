import React from "react";

const insights = [
  { text: "Outperforming NIFTY 50 benchmark by +4.2%", icon: "⚡", type: "positive" },
  { text: "Healthy cash reserve maintained at 15%", icon: "🛡️", type: "neutral" },
  { text: "Banking sector overweight (34.2% allocation)", icon: "📊", type: "info" },
  { text: "High tech momentum exposure", icon: "🚀", type: "positive" },
];

function InsightStrip() {
  return (
    <div className="w-full bg-slate-900/60 border border-slate-800 rounded-xl p-3 flex flex-wrap items-center justify-between gap-3 mt-4 text-xs">
      <div className="flex items-center gap-2 text-emerald-400 font-bold">
        <span>🤖 AI Insights:</span>
      </div>
      <div className="flex flex-wrap items-center gap-3">
        {insights.map((item, idx) => (
          <div key={idx} className="flex items-center gap-1.5 bg-slate-800/60 border border-slate-700/60 px-3 py-1 rounded-lg text-slate-300">
            <span>{item.icon}</span>
            <span>{item.text}</span>
          </div>
        ))}
      </div>
    </div>
  );
}

export default InsightStrip;
