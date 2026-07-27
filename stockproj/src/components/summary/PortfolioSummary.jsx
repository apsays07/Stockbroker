import React from "react";
import PortfolioMetricCard from "./PortfolioMetricCard";
import PortfolioHealthCard from "./PortfolioHealthCard";
import InsightStrip from "./InsightStrip";
import MiniSparkline from "./MiniSparkline";

function PortfolioSummary({ stats = { current: 93364.30, dailyGain: 359.55, dailyReturnPercent: 0.39, invested: 74500.00, totalReturn: 18864.30, totalReturnPercent: 25.32 } }) {
  return (
    <div className="w-full mb-6">
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
        {/* Card 1: Portfolio Value */}
        <PortfolioMetricCard
          title="Portfolio Value"
          value={stats.current}
          change={stats.dailyGain}
          percent={stats.dailyReturnPercent}
          isPos={stats.dailyGain >= 0}
          icon="💼"
        />

        {/* Card 2: Today's P&L */}
        <PortfolioMetricCard
          title="Today's P&L"
          value={stats.dailyGain}
          percent={stats.dailyReturnPercent}
          isPos={stats.dailyGain >= 0}
          icon="📈"
        >
          <div className="mt-2 pt-2 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between">
            <span className="text-[10px] text-slate-400">Intraday Trend</span>
            <MiniSparkline points={[320, 335, 310, 340, 359.55]} isPos={stats.dailyGain >= 0} />
          </div>
        </PortfolioMetricCard>

        {/* Card 3: Invested Amount */}
        <PortfolioMetricCard
          title="Invested Amount"
          value={stats.invested}
          subtext="Cost basis across 4 equity holdings"
          icon="🏦"
        />

        {/* Card 4: Available Cash */}
        <PortfolioMetricCard
          title="Available Cash"
          value={16500.00}
          subtext="Ready for instant order placement"
          icon="💵"
        >
          <div className="flex items-center gap-2 mt-3">
            <button className="flex-1 bg-emerald-500 hover:bg-emerald-600 text-slate-950 font-bold py-1 px-2 rounded-lg text-xs transition">
              + Add
            </button>
            <button className="flex-1 bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold py-1 px-2 rounded-lg text-xs transition">
              Withdraw
            </button>
          </div>
        </PortfolioMetricCard>

        {/* Card 5: Total Returns */}
        <PortfolioMetricCard
          title="Total Returns"
          value={stats.totalReturn}
          percent={stats.totalReturnPercent}
          isPos={stats.totalReturn >= 0}
          subtext="All-time realized & unrealized gain"
          icon="🚀"
        />

        {/* Card 6: Portfolio Health */}
        <PortfolioHealthCard />
      </div>

      <InsightStrip />
    </div>
  );
}

export default PortfolioSummary;
