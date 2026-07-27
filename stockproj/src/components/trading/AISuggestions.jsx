import React from "react";

function AISuggestions({ stockName }) {
  return (
    <div className="bg-emerald-500/10 border border-emerald-500/20 p-3 rounded-xl text-xs text-emerald-300 space-y-1">
      <div className="flex items-center gap-1.5 font-bold">
        <span>🤖 AI Order Assistant:</span>
      </div>
      <p className="text-[11px] text-slate-300">
        {stockName} is trading near support zone with high momentum. Recommended limit order price: <strong>₹{(stockName === "TCS" ? 4115 : 2845)}</strong>.
      </p>
    </div>
  );
}

export default AISuggestions;
