import React from "react";

function OrderHeader({ selectedStock, isBuy }) {
  const isPos = selectedStock.change >= 0;

  return (
    <div className="flex items-center justify-between p-4 bg-slate-900/80 border-b border-slate-800 rounded-t-[24px]">
      <div>
        <div className="flex items-center gap-2">
          <span className="font-black text-white text-base tracking-tight">{selectedStock.name}</span>
          <span className="text-[10px] font-bold text-slate-400 bg-slate-800 px-2 py-0.5 rounded-md">NSE</span>
        </div>
        <div className="flex items-baseline gap-2 mt-0.5">
          <span className="text-xl font-extrabold text-white">
            ₹{selectedStock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
          </span>
          <span className={`text-xs font-bold ${isPos ? "text-emerald-400" : "text-rose-400"}`}>
            {isPos ? "+" : ""}{selectedStock.change} ({selectedStock.percent}%)
          </span>
        </div>
      </div>

      <div className="text-right">
        <span className={`text-[10px] font-extrabold px-2.5 py-1 rounded-full uppercase ${isBuy ? "bg-emerald-500/10 text-emerald-400 border border-emerald-500/20" : "bg-rose-500/10 text-rose-400 border border-rose-500/20"}`}>
          {isBuy ? "BUY ORDER" : "SELL ORDER"}
        </span>
        <span className="text-[10px] text-slate-400 block mt-1">Live Execution</span>
      </div>
    </div>
  );
}

export default OrderHeader;
