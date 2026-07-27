import React from "react";

function MarketSummary() {
  return (
    <div className="flex items-center gap-2 text-xs bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 px-3.5 py-1.5 rounded-full">
      <span className="font-semibold">AI Sentiment:</span>
      <span className="text-slate-200">Markets trading higher (+0.42%) led by Banking & IT momentum. Volatility index down 2.1%.</span>
    </div>
  );
}

export default MarketSummary;
