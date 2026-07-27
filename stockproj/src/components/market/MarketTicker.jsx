import React from "react";

const tickerItems = [
  { symbol: "RELIANCE", price: "₹2,850.50", change: "+1.2%", isPos: true },
  { symbol: "INFY", price: "₹1,820.40", change: "-0.4%", isPos: false },
  { symbol: "TCS", price: "₹4,120.10", change: "+0.8%", isPos: true },
  { symbol: "SBIN", price: "₹785.40", change: "+2.1%", isPos: true },
  { symbol: "HDFCBANK", price: "₹1,612.40", change: "-0.5%", isPos: false },
  { symbol: "MARUTI", price: "₹12,450.00", change: "+0.7%", isPos: true },
  { symbol: "TATAMOTORS", price: "₹928.10", change: "+2.0%", isPos: true },
  { symbol: "ICICIBANK", price: "₹1,110.25", change: "-0.3%", isPos: false },
];

function MarketTicker() {
  return (
    <div className="w-full bg-slate-950/80 border-y border-slate-800/60 overflow-hidden py-1.5 px-4">
      <div className="flex items-center space-x-8 animate-marquee whitespace-nowrap hover:[animation-play-state:paused]">
        {tickerItems.concat(tickerItems).map((item, idx) => (
          <div key={idx} className="inline-flex items-center gap-2 text-xs font-medium cursor-pointer hover:opacity-80">
            <span className="text-slate-300 font-bold">{item.symbol}</span>
            <span className="text-slate-400">{item.price}</span>
            <span className={item.isPos ? "text-emerald-400 font-semibold" : "text-rose-400 font-semibold"}>
              {item.change}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}

export default MarketTicker;
