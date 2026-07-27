import React from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { FileText, Download } from "lucide-react";
import "./HoldingsPage.css";

const reportsList = [
  { name: "Tax P&L Statement (FY 2025-26)", type: "Tax Report", date: "Jul 2026", format: "PDF / Excel" },
  { name: "Annual Equity Statement", type: "Ledger", date: "Jun 2026", format: "PDF" },
  { name: "Contract Notes (Q1 FY26)", type: "Contract Note", date: "Jun 2026", format: "PDF" },
  { name: "Dividend Income Report", type: "Income", date: "May 2026", format: "Excel" },
];

const ReportsPage = () => {
  return (
    <div className="page-container">
      <Sidebar activeTab="Reports" />
      <div className="page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="page-main-layout">
          <div className="page-header-row">
            <div>
              <h1 className="page-title">Reports & Tax Statements</h1>
              <p className="page-subtitle">Download official P&L ledgers, tradebooks, and contract notes</p>
            </div>
          </div>

          <div className="holdings-table-card">
            <div className="holdings-table-header">
              <span className="h-col-stock">Report Title</span>
              <span className="h-col-qty">Category</span>
              <span className="h-col-avg">Period</span>
              <span className="h-col-pnl">Download</span>
            </div>

            <div className="holdings-table-body">
              {reportsList.map((item, idx) => (
                <div className="holdings-row" key={idx}>
                  <div className="h-col-stock info">
                    <span className="stock-title-main">{item.name}</span>
                    <span className="stock-ticker-sub">{item.format}</span>
                  </div>
                  <div className="h-col-qty val">{item.type}</div>
                  <div className="h-col-avg val">{item.date}</div>
                  <div className="h-col-pnl val" style={{ display: "flex", justifyContent: "flex-end" }}>
                    <button className="add-investment-btn" style={{ padding: "6px 14px", fontSize: "12.5px" }}>
                      <Download size={14} />
                      <span>Download</span>
                    </button>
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

export default ReportsPage;
