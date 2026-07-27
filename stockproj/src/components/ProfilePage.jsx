import React from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { User, ShieldCheck, CheckCircle2 } from "lucide-react";
import "./HoldingsPage.css";

const ProfilePage = () => {
  return (
    <div className="page-container">
      <Sidebar activeTab="Profile" />
      <div className="page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="page-main-layout">
          <div className="page-header-row">
            <div>
              <h1 className="page-title">User Account & Profile</h1>
              <p className="page-subtitle">Your registered demat details, KYC status, and trading segments</p>
            </div>
          </div>

          <div className="holdings-table-card" style={{ padding: "28px", marginBottom: "24px" }}>
            <div style={{ display: "flex", alignItems: "center", gap: "20px", marginBottom: "24px" }}>
              <div style={{ width: "64px", height: "64px", borderRadius: "50%", background: "linear-gradient(135deg, #00C28E, #0284C7)", color: "#fff", display: "flex", alignItems: "center", justifyContent: "center", fontSize: "24px", fontWeight: "700" }}>
                RU
              </div>
              <div>
                <h2 style={{ margin: "0 0 4px 0", fontSize: "20px", fontWeight: "700" }}>RiseUp User Account</h2>
                <span style={{ fontSize: "13px", color: "#00C28E", fontWeight: "600", display: "flex", alignItems: "center", gap: "4px" }}>
                  <ShieldCheck size={16} /> KYC Verified Investor
                </span>
              </div>
            </div>

            <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "20px" }}>
              <div style={{ background: "#f8fafc", padding: "16px", borderRadius: "12px" }}>
                <span style={{ fontSize: "12px", color: "#64748b", fontWeight: "600" }}>UCC / CLIENT ID</span>
                <p style={{ margin: "4px 0 0 0", fontSize: "15px", fontWeight: "700" }}>RU84920419</p>
              </div>
              <div style={{ background: "#f8fafc", padding: "16px", borderRadius: "12px" }}>
                <span style={{ fontSize: "12px", color: "#64748b", fontWeight: "600" }}>DEMAT ACCOUNT (BO ID)</span>
                <p style={{ margin: "4px 0 0 0", fontSize: "15px", fontWeight: "700" }}>1208160009482710</p>
              </div>
              <div style={{ background: "#f8fafc", padding: "16px", borderRadius: "12px" }}>
                <span style={{ fontSize: "12px", color: "#64748b", fontWeight: "600" }}>ENABLED SEGMENTS</span>
                <p style={{ margin: "4px 0 0 0", fontSize: "15px", fontWeight: "700", color: "#00C28E" }}>NSE Equity, BSE Equity, NFO Futures & Options, Mutual Funds</p>
              </div>
              <div style={{ background: "#f8fafc", padding: "16px", borderRadius: "12px" }}>
                <span style={{ fontSize: "12px", color: "#64748b", fontWeight: "600" }}>LINKED BANK</span>
                <p style={{ margin: "4px 0 0 0", fontSize: "15px", fontWeight: "700" }}>HDFC Bank •••• 4920</p>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  );
};

export default ProfilePage;
