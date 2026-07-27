import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { Settings, Shield, Bell, Lock } from "lucide-react";
import "./HoldingsPage.css";

const SettingsPage = () => {
  const [orderConfirm, setOrderConfirm] = useState(true);
  const [instantAlerts, setInstantAlerts] = useState(true);

  return (
    <div className="page-container">
      <Sidebar activeTab="Settings" />
      <div className="page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="page-main-layout">
          <div className="page-header-row">
            <div>
              <h1 className="page-title">Platform Settings</h1>
              <p className="page-subtitle">Configure security, trading alerts, and order confirmations</p>
            </div>
          </div>

          <div className="holdings-table-card" style={{ padding: "24px", marginBottom: "24px" }}>
            <h3 style={{ margin: "0 0 20px 0", fontSize: "18px", fontWeight: 700 }}>Trading Preferences</h3>

            <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", padding: "16px 0", borderBottom: "1px solid #f1f5f9" }}>
              <div>
                <span style={{ fontSize: "15px", fontWeight: "700", display: "block" }}>Order Confirmation Dialog</span>
                <span style={{ fontSize: "12.5px", color: "#64748b" }}>Show modal popup before submitting high-value stock orders</span>
              </div>
              <input
                type="checkbox"
                checked={orderConfirm}
                onChange={() => setOrderConfirm(!orderConfirm)}
                style={{ width: "20px", height: "20px", accentColor: "#00C28E" }}
              />
            </div>

            <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", padding: "16px 0", borderBottom: "1px solid #f1f5f9" }}>
              <div>
                <span style={{ fontSize: "15px", fontWeight: "700", display: "block" }}>Push & Price Alerts</span>
                <span style={{ fontSize: "12.5px", color: "#64748b" }}>Receive instant price spike and order status notifications</span>
              </div>
              <input
                type="checkbox"
                checked={instantAlerts}
                onChange={() => setInstantAlerts(!instantAlerts)}
                style={{ width: "20px", height: "20px", accentColor: "#00C28E" }}
              />
            </div>
          </div>
        </main>
      </div>
    </div>
  );
};

export default SettingsPage;
