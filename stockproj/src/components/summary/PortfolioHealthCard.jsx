import React from "react";
import ProgressRing from "./ProgressRing";

function PortfolioHealthCard() {
  return (
    <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 p-5 rounded-[20px] shadow-sm flex flex-col justify-between">
      <div className="flex items-center justify-between mb-3">
        <div>
          <span className="text-xs font-bold text-slate-500 uppercase tracking-wider">Portfolio Health</span>
          <h4 className="text-sm font-extrabold text-slate-900 dark:text-white mt-0.5">Optimized & Diversified</h4>
        </div>
        <ProgressRing percentage={84} size={54} strokeWidth={5} color="#10b981" />
      </div>

      <div className="grid grid-cols-2 gap-2 text-xs pt-2 border-t border-slate-100 dark:border-slate-800/80">
        <div>
          <span className="text-slate-400 block text-[10px]">Risk Profile</span>
          <span className="font-bold text-amber-500">Medium Risk</span>
        </div>
        <div>
          <span className="text-slate-400 block text-[10px]">Asset Mix</span>
          <span className="font-bold text-slate-700 dark:text-slate-200">85% Eq / 15% Cash</span>
        </div>
      </div>
    </div>
  );
}

export default PortfolioHealthCard;
