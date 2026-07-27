import React from "react";
import { motion } from "framer-motion";
import AnimatedCounter from "./AnimatedCounter";

function PortfolioMetricCard({ title, value, change, percent, isPos = true, subtext, icon, children }) {
  return (
    <motion.div
      whileHover={{ y: -3, transition: { duration: 0.2 } }}
      className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 p-5 rounded-[20px] shadow-sm hover:shadow-md transition-all relative overflow-hidden"
    >
      <div className="flex items-center justify-between mb-2">
        <span className="text-xs font-bold text-slate-500 uppercase tracking-wider">{title}</span>
        {icon && <span className="text-slate-400 text-lg">{icon}</span>}
      </div>

      <div className="flex items-baseline gap-2 mb-1">
        <h3 className="text-2xl font-black text-slate-900 dark:text-white tracking-tight">
          <AnimatedCounter value={value} prefix="₹" />
        </h3>
        {percent !== undefined && (
          <span className={`text-xs font-bold px-2 py-0.5 rounded-md ${isPos ? "bg-emerald-100 dark:bg-emerald-500/10 text-emerald-600 dark:text-emerald-400" : "bg-rose-100 dark:bg-rose-500/10 text-rose-600 dark:text-rose-400"}`}>
            {isPos ? "+" : ""}{percent.toFixed(2)}%
          </span>
        )}
      </div>

      {change !== undefined && (
        <div className="text-xs font-semibold text-slate-500 mb-2">
          <span className={isPos ? "text-emerald-600 dark:text-emerald-400 font-bold" : "text-rose-600 dark:text-rose-400 font-bold"}>
            {isPos ? "+" : ""}₹{change.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
          </span>{" "}
          today
        </div>
      )}

      {subtext && <p className="text-[11px] text-slate-400">{subtext}</p>}
      {children}
    </motion.div>
  );
}

export default PortfolioMetricCard;
