import React, { useState } from "react";
import MarketSparkline from "./MarketSparkline";
import MarketTags from "./MarketTags";
import ExpandedMarketDetails from "./ExpandedMarketDetails";

function MarketRow({ stock, onSelectStock }) {
  const [expanded, setExpanded] = useState(false);
  const isPos = stock.change >= 0;

  return (
    <>
      <tr
        onClick={() => setExpanded(!expanded)}
        className="hover:bg-slate-900/60 border-b border-slate-800/60 transition-colors cursor-pointer group"
      >
        <td className="py-3 px-4">
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-slate-800 flex items-center justify-center font-bold text-xs text-white">
              {stock.name.charAt(0)}
            </div>
            <div>
              <span className="font-extrabold text-white text-sm block group-hover:text-emerald-400 transition-colors">
                {stock.name}
              </span>
              <span className="text-[11px] text-slate-400">{stock.ticker || stock.name.substring(0, 6)}</span>
            </div>
          </div>
        </td>

        <td className="py-3 px-4">
          <MarketTags tag={stock.tag || (isPos ? "Bullish" : "High Volume")} />
        </td>

        <td className="py-3 px-4 text-center">
          <MarketSparkline points={stock.spark || [10, 12, 11, 15, 14, 18]} isPos={isPos} />
        </td>

        <td className="py-3 px-4 text-right">
          <span className="font-extrabold text-white block text-sm">
            ₹{stock.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
          </span>
          <span className={`text-xs font-semibold ${isPos ? "text-emerald-400" : "text-rose-400"}`}>
            {isPos ? "+" : ""}{stock.change.toFixed(2)} ({isPos ? "+" : ""}{stock.percent.toFixed(2)}%)
          </span>
        </td>

        <td className="py-3 px-4 text-right text-xs text-slate-300 font-medium">
          {stock.volume || "24,29,505"}
        </td>

        <td className="py-3 px-4 text-right">
          <div className="flex items-center justify-end gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
            <button
              onClick={(e) => {
                e.stopPropagation();
                if (onSelectStock) onSelectStock(stock);
              }}
              className="bg-emerald-500 hover:bg-emerald-600 text-slate-950 font-bold px-2.5 py-1 rounded-lg text-xs"
            >
              Trade
            </button>
            <button
              onClick={(e) => {
                e.stopPropagation();
                alert(`Added ${stock.name} to Watchlist`);
              }}
              className="bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold px-2 py-1 rounded-lg text-xs"
            >
              ⭐
            </button>
          </div>
        </td>
      </tr>

      {expanded && (
        <tr>
          <td colSpan={6} className="p-0">
            <ExpandedMarketDetails stock={stock} />
          </td>
        </tr>
      )}
    </>
  );
}

export default MarketRow;
