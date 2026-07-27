import React from "react";

function MarketTags({ tag }) {
  if (!tag) return null;

  const tagStyles = {
    "High Volume": "bg-indigo-500/10 text-indigo-400 border-indigo-500/20",
    "Breaking Out": "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
    "AI Pick": "bg-cyan-500/10 text-cyan-400 border-cyan-500/20",
    "Hot": "bg-amber-500/10 text-amber-400 border-amber-500/20",
    "Bullish": "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
  };

  const style = tagStyles[tag] || "bg-slate-800 text-slate-300 border-slate-700";

  return (
    <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${style}`}>
      {tag}
    </span>
  );
}

export default MarketTags;
