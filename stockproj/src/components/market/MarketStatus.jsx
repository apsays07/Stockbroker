import React from "react";

function MarketStatus() {
  return (
    <div className="flex items-center gap-3 bg-slate-900/60 backdrop-blur-sm px-3.5 py-1.5 rounded-full border border-slate-800 text-xs font-medium text-slate-300">
      <span className="flex items-center gap-1.5 text-emerald-400 font-semibold">
        <span className="relative flex h-2 w-2">
          <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
          <span className="relative inline-flex rounded-full h-2 w-2 bg-emerald-500"></span>
        </span>
        LIVE MARKET
      </span>
      <span className="text-slate-600">|</span>
      <span className="text-slate-400">Closes in <strong className="text-white">3h 14m</strong></span>
      <span className="text-slate-600">|</span>
      <span className="text-slate-400">NSE / BSE</span>
    </div>
  );
}

export default MarketStatus;
