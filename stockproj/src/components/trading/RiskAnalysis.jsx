import React from "react";

function RiskAnalysis({ quantity, price }) {
  const totalVal = quantity * price;
  const potLoss = totalVal * 0.02;
  const potGain = totalVal * 0.05;

  return (
    <div className="bg-slate-900/60 border border-slate-800 p-3 rounded-xl text-xs space-y-1.5">
      <div className="flex items-center justify-between">
        <span className="text-slate-400 font-medium">Risk / Reward Ratio</span>
        <span className="text-emerald-400 font-bold">1 : 2.5 (Favorable)</span>
      </div>
      <div className="flex items-center justify-between text-slate-400">
        <span>Est. Stop Loss Target</span>
        <span className="text-rose-400 font-semibold">-₹{potLoss.toFixed(2)} (2%)</span>
      </div>
      <div className="flex items-center justify-between text-slate-400">
        <span>Est. Profit Target</span>
        <span className="text-emerald-400 font-semibold">+₹{potGain.toFixed(2)} (5%)</span>
      </div>
    </div>
  );
}

export default RiskAnalysis;
