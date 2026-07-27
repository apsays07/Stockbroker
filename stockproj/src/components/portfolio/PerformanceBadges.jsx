import React from "react";

function PerformanceBadges() {
  return (
    <div className="flex flex-wrap items-center gap-2 mt-4 pt-3 border-t border-slate-800 text-xs">
      <div className="flex items-center gap-1.5 bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 px-3 py-1 rounded-full font-medium">
        <span>🏆</span>
        <span>Beating NIFTY 50 by +4.2%</span>
      </div>
      <div className="flex items-center gap-1.5 bg-indigo-500/10 text-indigo-400 border border-indigo-500/20 px-3 py-1 rounded-full font-medium">
        <span>🎯</span>
        <span>Diversification: 84%</span>
      </div>
      <div className="flex items-center gap-1.5 bg-amber-500/10 text-amber-400 border border-amber-500/20 px-3 py-1 rounded-full font-medium">
        <span>⚠️</span>
        <span>Risk Level: Medium</span>
      </div>
      <div className="flex items-center gap-1.5 bg-cyan-500/10 text-cyan-400 border border-cyan-500/20 px-3 py-1 rounded-full font-medium">
        <span>💰</span>
        <span>Cash Reserve: 15%</span>
      </div>
    </div>
  );
}

export default PerformanceBadges;
