import React, { useState } from "react";
import MarketStatus from "./MarketStatus";
import MarketSummary from "./MarketSummary";
import MarketCard from "./MarketCard";
import MarketTicker from "./MarketTicker";

const marketCategories = {
  India: [
    { name: "NIFTY 50", value: 26142.10, change: -35.05, percent: -0.13, spark: [26180, 26190, 26150, 26160, 26142] },
    { name: "SENSEX", value: 85408.70, change: -116.14, percent: -0.14, spark: [85550, 85600, 85480, 85520, 85408] },
    { name: "BANKNIFTY", value: 59183.60, change: -115.95, percent: -0.20, spark: [59300, 59280, 59200, 59183] },
    { name: "INDIA VIX", value: 12.85, change: -0.45, percent: -3.38, spark: [13.4, 13.2, 13.0, 12.85] },
    { name: "FINNIFTY", value: 27565.00, change: 84.40, percent: 0.31, spark: [27480, 27510, 27540, 27565] },
    { name: "MIDCAP 100", value: 13813.10, change: -133.25, percent: -0.96, spark: [13950, 13920, 13880, 13813] },
  ],
  US: [
    { name: "S&P 500", value: 5648.40, change: 24.50, percent: 0.44, spark: [5620, 5630, 5640, 5648] },
    { name: "NASDAQ 100", value: 19820.10, change: 112.30, percent: 0.57, spark: [19700, 19750, 19800, 19820] },
    { name: "DOW JONES", value: 41240.50, change: 65.20, percent: 0.16, spark: [41150, 41180, 41220, 41240] },
  ],
  Crypto: [
    { name: "BITCOIN", value: 64250.00, change: 1420.00, percent: 2.26, spark: [62800, 63100, 63900, 64250] },
    { name: "ETHEREUM", value: 3480.20, change: 85.40, percent: 2.52, spark: [3390, 3420, 3450, 3480] },
  ],
  Commodities: [
    { name: "GOLD (MCX)", value: 72450.00, change: 320.00, percent: 0.44, spark: [72100, 72250, 72380, 72450] },
    { name: "CRUDE OIL", value: 6540.00, change: -85.00, percent: -1.28, spark: [6650, 6610, 6580, 6540] },
    { name: "USD/INR", value: 83.72, change: 0.05, percent: 0.06, spark: [83.65, 83.68, 83.70, 83.72] },
  ]
};

function MarketOverview() {
  const [activeCategory, setActiveCategory] = useState("India");
  const categories = ["India", "US", "Crypto", "Commodities"];

  const currentCards = marketCategories[activeCategory] || marketCategories.India;

  return (
    <div className="w-full bg-slate-950/60 border-b border-slate-800/80 pt-3 pb-2">
      {/* Top Header Bar */}
      <div className="max-w-7xl mx-auto px-4 flex flex-wrap items-center justify-between gap-3 mb-3">
        <div className="flex items-center gap-4">
          <MarketStatus />
          {/* Category Tabs */}
          <div className="flex items-center bg-slate-900/90 p-1 rounded-xl border border-slate-800 text-xs">
            {categories.map((cat) => (
              <button
                key={cat}
                onClick={() => setActiveCategory(cat)}
                className={`px-3 py-1 rounded-lg font-medium transition-all ${
                  activeCategory === cat
                    ? "bg-emerald-500 text-slate-950 font-bold shadow-sm"
                    : "text-slate-400 hover:text-slate-200"
                }`}
              >
                {cat}
              </button>
            ))}
          </div>
        </div>

        <MarketSummary />
      </div>

      {/* Cards Scroll Row */}
      <div className="max-w-7xl mx-auto px-4 overflow-x-auto no-scrollbar pb-2">
        <div className="flex items-center gap-3">
          {currentCards.map((card) => (
            <MarketCard key={card.name} data={card} />
          ))}
        </div>
      </div>

      {/* Auto Scrolling Ticker */}
      <MarketTicker />
    </div>
  );
}

export default MarketOverview;
