import React from "react";
import { motion } from "framer-motion";

const tabs = ["Top Gainers", "Top Losers", "Most Active", "Trending", "52W High", "52W Low"];

function MarketTabs({ activeTab, onSelectTab }) {
  return (
    <div className="flex items-center gap-1 bg-slate-900/80 p-1 rounded-xl border border-slate-800 text-xs overflow-x-auto no-scrollbar mb-4">
      {tabs.map((t) => {
        const isSelected = activeTab === t;
        return (
          <button
            key={t}
            onClick={() => onSelectTab(t)}
            className={`relative px-3 py-1.5 rounded-lg font-bold whitespace-nowrap transition-colors ${
              isSelected ? "text-slate-950" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            {isSelected && (
              <motion.div
                layoutId="activeMoverTab"
                className="absolute inset-0 bg-emerald-400 rounded-lg"
                transition={{ type: "spring", stiffness: 500, damping: 35 }}
              />
            )}
            <span className="relative z-10">{t}</span>
          </button>
        );
      })}
    </div>
  );
}

export default MarketTabs;
