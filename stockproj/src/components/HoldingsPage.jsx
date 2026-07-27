import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { ChevronDown, BarChart2, Eye, EyeOff, MoreVertical } from "lucide-react";
import StockDetailsView from "./StockDetailsView";
import "./HoldingsPage.css";

const holdingsList = [
  {
    name: "JUNIORBEES",
    shares: 10,
    avgPrice: 761.97,
    ltp: 783.45,
    dayChange: 7.15,
    dayChangePercent: 0.92,
    returns: 214.8,
    returnsPercent: 2.82,
    currentValue: 7834.5,
    investedValue: 7619.7,
    up: true,
    dayUp: true,
    sparkCurve: "M 2,14 L 12,12 L 22,15 L 32,8 L 42,12 L 52,6 L 66,2",
  },
  {
    name: "HDFCSML250",
    shares: 26,
    avgPrice: 174.27,
    ltp: 179.94,
    dayChange: 2.36,
    dayChangePercent: 1.33,
    returns: 147.42,
    returnsPercent: 3.25,
    currentValue: 4678.44,
    investedValue: 4531.02,
    up: true,
    dayUp: true,
    sparkCurve: "M 2,16 L 14,12 L 24,14 L 34,9 L 44,11 L 54,5 L 66,2",
  },
  {
    name: "TATSILV",
    shares: 210,
    avgPrice: 24.77,
    ltp: 21.63,
    dayChange: 0.22,
    dayChangePercent: 1.03,
    returns: -659.4,
    returnsPercent: 12.68,
    currentValue: 4542.3,
    investedValue: 5201.7,
    up: false,
    dayUp: true,
    sparkCurve: "M 2,12 L 14,8 L 24,10 L 34,14 L 44,11 L 54,15 L 66,6",
  },
  {
    name: "IRFC",
    shares: 36,
    avgPrice: 122.05,
    ltp: 88.13,
    dayChange: 0.51,
    dayChangePercent: 0.58,
    returns: -1221.12,
    returnsPercent: 27.79,
    currentValue: 3172.68,
    investedValue: 4393.8,
    up: false,
    dayUp: true,
    sparkCurve: "M 2,10 L 14,12 L 24,8 L 34,14 L 44,12 L 54,16 L 66,8",
  },
];

const HoldingsPage = () => {
  const [showValues, setShowValues] = useState(true);
  const [selectedStock, setSelectedStock] = useState(null);

  if (selectedStock) {
    return (
      <StockDetailsView
        stock={{
          name: selectedStock.name,
          ticker: selectedStock.name,
          exchange: "NSE",
          price: selectedStock.ltp,
          change: selectedStock.dayChange,
          changePercent: selectedStock.dayChangePercent,
        }}
        onBack={() => setSelectedStock(null)}
      />
    );
  }

  return (
    <div className="holdings-exact-page">
      <Sidebar activeTab="Holdings" />

      <div className="holdings-exact-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="holdings-exact-main">
          {/* ═══ TOP HOLDINGS SUMMARY CARD (EXACT MATCH) ═══ */}
          <div className="holdings-exact-summary-card">
            {/* Header Row */}
            <div className="summary-card-top-row">
              <div className="summary-title-dropdown">
                <span>HOLDINGS ({holdingsList.length})</span>
                <ChevronDown size={16} />
              </div>

              <div className="summary-actions-right">
                <button className="summary-action-btn">
                  <BarChart2 size={16} />
                  <span>Analyse</span>
                </button>

                <button
                  className="summary-icon-btn"
                  onClick={() => setShowValues(!showValues)}
                  title={showValues ? "Hide values" : "Show values"}
                >
                  {showValues ? <Eye size={18} /> : <EyeOff size={18} />}
                </button>

                <button className="summary-icon-btn">
                  <MoreVertical size={18} />
                </button>
              </div>
            </div>

            {/* Main Total Amount */}
            <h1 className="summary-total-amount">
              {showValues ? "₹34,675" : "••••••"}
            </h1>

            {/* Dashed Separator */}
            <div className="summary-dashed-line" />

            {/* Bottom 3 Metrics Row */}
            <div className="summary-metrics-three-col">
              <div className="metric-box left">
                <span className="metric-lbl">Invested value</span>
                <span className="metric-val dark">
                  {showValues ? "₹38,237" : "••••••"}
                </span>
              </div>

              <div className="metric-box center">
                <span className="metric-lbl">1D returns</span>
                <span className="metric-val green">
                  {showValues ? "+₹370.08 (1.08%)" : "••••••"}
                </span>
              </div>

              <div className="metric-box right">
                <span className="metric-lbl">Total returns</span>
                <span className="metric-val red">
                  {showValues ? "-₹3,562.24 (9.32%)" : "••••••"}
                </span>
              </div>
            </div>
          </div>

          {/* ═══ HOLDINGS TABLE CARD (EXACT MATCH) ═══ */}
          <div className="holdings-exact-table-card">
            {/* Header Row */}
            <div className="table-exact-header">
              <div className="col-company dropdown">
                <span>Company</span>
                <ChevronDown size={14} />
              </div>
              <div className="col-spark" />
              <div className="col-price dropdown">
                <span>Market price (1D%)</span>
                <ChevronDown size={14} />
              </div>
              <div className="col-returns dropdown">
                <span>Returns (%)</span>
                <ChevronDown size={14} />
              </div>
              <div className="col-current dropdown green">
                <span>Current (Invested)</span>
                <ChevronDown size={14} />
              </div>
            </div>

            {/* Table Rows */}
            <div className="table-exact-body">
              {holdingsList.map((item, idx) => (
                <div
                  className="table-exact-row"
                  key={idx}
                  onClick={() => setSelectedStock(item)}
                >
                  {/* Col 1: Company & Shares */}
                  <div className="col-company">
                    <span className="stock-symbol-title">{item.name}</span>
                    <span className="stock-shares-info">
                      {item.shares} shares • Avg. ₹{item.avgPrice.toFixed(2)}
                    </span>
                  </div>

                  {/* Col 2: Sparkline Chart */}
                  <div className="col-spark">
                    <svg width="74" height="20" viewBox="0 0 74 20">
                      <line
                        x1="0"
                        y1="16"
                        x2="74"
                        y2="16"
                        stroke="#cbd5e1"
                        strokeDasharray="2 2"
                        strokeWidth="1"
                      />
                      <path
                        d={item.sparkCurve}
                        fill="none"
                        stroke="#00C28E"
                        strokeWidth="1.8"
                        strokeLinecap="round"
                      />
                    </svg>
                  </div>

                  {/* Col 3: Market Price & Day % */}
                  <div className="col-price">
                    <span className="price-top">
                      ₹{item.ltp.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </span>
                    <span className="price-sub green">
                      +{item.dayChange.toFixed(2)} ({item.dayChangePercent.toFixed(2)}%)
                    </span>
                  </div>

                  {/* Col 4: Total Returns */}
                  <div className="col-returns">
                    <span className={`returns-top ${item.up ? "green" : "red"}`}>
                      {item.up ? "+" : "-"}₹{Math.abs(item.returns).toFixed(2)}
                    </span>
                    <span className={`returns-sub ${item.up ? "green" : "red"}`}>
                      {item.returnsPercent.toFixed(2)}%
                    </span>
                  </div>

                  {/* Col 5: Current (Invested) */}
                  <div className="col-current">
                    <span className="current-top">
                      ₹{item.currentValue.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </span>
                    <span className="invested-sub">
                      ₹{item.investedValue.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </main>
      </div>
    </div>
  );
};

export default HoldingsPage;
