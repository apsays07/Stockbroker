import React from "react";

const popularStocks = [
  { name: "TCS", price: 4120.10, change: -1.09 },
  { name: "RELIANCE", price: 2850.50, change: 1.21 },
  { name: "SBIN", price: 785.40, change: 1.59 },
  { name: "HDFCBANK", price: 1612.40, change: 0.53 },
];

function StockSearch({ onSelectStock }) {
  return (
    <div className="space-y-2">
      <span className="text-[11px] font-bold text-slate-400 uppercase tracking-wider block">Quick Select Stock</span>
      <div className="flex flex-wrap items-center gap-2">
        {popularStocks.map((s) => (
          <button
            key={s.name}
            onClick={() => onSelectStock({ name: s.name, price: s.price, change: s.change, percent: s.change })}
            className="bg-slate-900 border border-slate-800 hover:border-slate-700 px-3 py-1.5 rounded-xl text-xs flex items-center gap-2 transition"
          >
            <span className="font-bold text-white">{s.name}</span>
            <span className={s.change >= 0 ? "text-emerald-400 font-semibold text-[11px]" : "text-rose-400 font-semibold text-[11px]"}>
              ₹{s.price}
            </span>
          </button>
        ))}
      </div>
    </div>
  );
}

export default StockSearch;
