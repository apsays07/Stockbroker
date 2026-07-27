import React from "react";

function MarketMoversHeader({ searchTerm, onSearchChange, onRefresh }) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
      <div className="flex items-center gap-3">
        <h3 className="text-xl font-extrabold text-white tracking-tight">Market Movers Scanner</h3>
        <span className="flex items-center gap-1.5 text-xs text-emerald-400 bg-emerald-500/10 border border-emerald-500/20 px-2.5 py-0.5 rounded-full font-bold">
          <span className="h-1.5 w-1.5 rounded-full bg-emerald-400 animate-pulse"></span>
          REAL-TIME
        </span>
      </div>

      <div className="flex items-center gap-2">
        <div className="relative">
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Filter stocks..."
            className="bg-slate-900 border border-slate-800 text-xs text-slate-200 px-3 py-1.5 rounded-xl outline-none focus:border-emerald-500 w-44"
          />
        </div>
        <button
          onClick={onRefresh}
          className="bg-slate-900 border border-slate-800 text-slate-300 hover:text-white px-3 py-1.5 rounded-xl text-xs font-semibold flex items-center gap-1 transition"
        >
          🔄 Refresh
        </button>
      </div>
    </div>
  );
}

export default MarketMoversHeader;
