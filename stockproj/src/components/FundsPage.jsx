import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { Wallet, ShieldCheck, ArrowUpRight, ArrowDownLeft, CheckCircle2 } from "lucide-react";
import "./HoldingsPage.css";

const FundsPage = () => {
  const [amount, setAmount] = useState("");
  const [msg, setMsg] = useState(false);

  const handleDeposit = () => {
    setMsg("Deposit request initiated via UPI / Netbanking!");
    setTimeout(() => setMsg(false), 3500);
  };

  return (
    <div className="page-container">
      <Sidebar activeTab="Funds" />
      <div className="page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="page-main-layout">
          <div className="page-header-row">
            <div>
              <h1 className="page-title">Funds & Digital Wallet</h1>
              <p className="page-subtitle">Deposit cash, withdraw funds, and manage trading margins</p>
            </div>
          </div>

          <div className="holdings-summary-grid" style={{ gridTemplateColumns: "repeat(3, 1fr)" }}>
            <div className="summary-stat-card">
              <span className="summary-stat-label">Available Trading Margin</span>
              <span className="summary-stat-val">₹50,000.00</span>
            </div>
            <div className="summary-stat-card">
              <span className="summary-stat-label">Used Margin</span>
              <span className="summary-stat-val">₹0.00</span>
            </div>
            <div className="summary-stat-card">
              <span className="summary-stat-label">Total Balance</span>
              <span className="summary-stat-val green">₹50,000.00</span>
            </div>
          </div>

          {/* Add Funds Box */}
          <div className="holdings-table-card" style={{ padding: "24px", marginBottom: "24px" }}>
            <h3 style={{ margin: "0 0 16px 0", fontSize: "18px", fontWeight: 700 }}>Add Funds via Instant UPI</h3>
            <div style={{ display: "flex", gap: "16px", alignItems: "center" }}>
              <input
                type="number"
                placeholder="Enter amount (e.g. 5000)"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                style={{
                  padding: "12px 16px",
                  border: "1.5px solid #e2e8f0",
                  borderRadius: "10px",
                  fontSize: "14px",
                  outline: "none",
                  flex: 1,
                }}
              />
              <button className="add-investment-btn" onClick={handleDeposit} style={{ padding: "12px 24px" }}>
                <ArrowUpRight size={18} />
                <span>Add Funds</span>
              </button>
            </div>
            {msg && (
              <div style={{ marginTop: "14px", color: "#00c28e", fontWeight: 600, display: "flex", alignItems: "center", gap: "6px" }}>
                <CheckCircle2 size={16} />
                <span>{msg}</span>
              </div>
            )}
          </div>
        </main>
      </div>
    </div>
  );
};

export default FundsPage;
