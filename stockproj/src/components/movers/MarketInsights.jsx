import React from "react";

function MarketInsights() {
  return (
    <div className="bg-slate-900/60 border border-slate-800 p-3.5 rounded-2xl mb-4 flex flex-wrap items-center justify-between gap-3 text-xs">
      <div className="flex items-center gap-2">
        <span className="bg-emerald-500/10 text-emerald-400 font-bold px-2.5 py-1 rounded-lg border border-emerald-500/20">
          Momentum: Bullish (+1.4%)
        </span>
        <span className="text-slate-300">
          Strongest: <strong className="text-emerald-400">Banking (+2.4%)</strong> | Weakest: <strong className="text-rose-400">IT (-1.2%)</strong>
        </span>
      </div>

      <div className="text-slate-400 flex items-center gap-2">
        <span>Market Breadth: 68% Advances</span>
        <div className="w-20 bg-slate-800 h-2 rounded-full overflow-hidden flex">
          <div className="bg-emerald-500 h-full" style={{ width: "68%" }}></div>
          <div className="bg-rose-500 h-full" style={{ width: "32%" }}></div>
        </div>
      </div>
    </div>
  );
}

export default MarketInsights;
