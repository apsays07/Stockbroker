import React from "react";
import { motion } from "framer-motion";

const timeFilters = ["1D", "1W", "1M", "3M", "6M", "1Y", "ALL"];

function TimeFilter({ selectedFilter, onSelectFilter }) {
  return (
    <div className="flex items-center bg-slate-900/90 p-1 rounded-xl border border-slate-800 text-xs">
      {timeFilters.map((tf) => {
        const isSelected = selectedFilter === tf;
        return (
          <button
            key={tf}
            onClick={() => onSelectFilter(tf)}
            className={`relative px-3 py-1 rounded-lg font-bold transition-colors ${
              isSelected ? "text-slate-950" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            {isSelected && (
              <motion.div
                layoutId="activeFilterBg"
                className="absolute inset-0 bg-emerald-400 rounded-lg"
                transition={{ type: "spring", stiffness: 500, damping: 35 }}
              />
            )}
            <span className="relative z-10">{tf}</span>
          </button>
        );
      })}
    </div>
  );
}

export default TimeFilter;
