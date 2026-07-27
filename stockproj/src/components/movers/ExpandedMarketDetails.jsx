import React from "react";

function ExpandedMarketDetails({ stock }) {
  return (
    <div className="bg-slate-900/90 border-t border-b border-slate-800 p-4 grid grid-cols-2 md:grid-cols-4 gap-4 text-xs text-slate-300">
      <div>
        <span className="text-slate-500 block text-[10px]">Open / High / Low</span>
        <span className="font-bold text-white">
          ₹{(stock.price * 0.99).toFixed(2)} / ₹{(stock.price * 1.02).toFixed(2)} / ₹{(stock.price * 0.98).toFixed(2)}
        </span>
      </div>

      <div>
        <span className="text-slate-500 block text-[10px]">P/E Ratio & Dividend Yield</span>
        <span className="font-bold text-white">24.5x | 1.2%</span>
      </div>

      <div>
        <span className="text-slate-500 block text-[10px]">52W Range</span>
        <div className="flex items-center gap-2 mt-1">
          <span className="text-[10px] text-slate-400">₹{(stock.price * 0.7).toFixed(0)}</span>
          <div className="flex-1 bg-slate-800 h-1.5 rounded-full overflow-hidden">
            <div className="bg-emerald-400 h-full" style={{ width: "78%" }}></div>
          </div>
          <span className="text-[10px] text-slate-400">₹{(stock.price * 1.15).toFixed(0)}</span>
        </div>
      </div>

      <div>
        <span className="text-slate-500 block text-[10px]">AI Signal Summary</span>
        <span className="text-emerald-400 font-bold">Strong Buy (Score 92/100)</span>
      </div>
    </div>
  );
}

export default ExpandedMarketDetails;
