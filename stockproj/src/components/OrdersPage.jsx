import React from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import { ClipboardList, CheckCircle2, Clock } from "lucide-react";
import "./HoldingsPage.css";

const ordersList = [
  {
    time: "14:32:05",
    type: "BUY",
    name: "Ratnaveer Precision",
    product: "DELIVERY",
    qty: "50 / 50",
    price: 199.61,
    status: "Executed",
    up: true,
  },
  {
    time: "11:15:42",
    type: "BUY",
    name: "Bluestone Jewellery",
    product: "INTRADAY",
    qty: "100 / 100",
    price: 820.75,
    status: "Executed",
    up: true,
  },
  {
    time: "09:45:18",
    type: "SELL",
    name: "Vedanta Iron & Steel",
    product: "DELIVERY",
    qty: "100 / 100",
    price: 30.88,
    status: "Executed",
    up: false,
  },
];

const OrdersPage = () => {
  return (
    <div className="page-container">
      <Sidebar activeTab="Orders" />
      <div className="page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="page-main-layout">
          <div className="page-header-row">
            <div>
              <h1 className="page-title">Orders</h1>
              <p className="page-subtitle">Today's Executed & Pending Orders</p>
            </div>
          </div>

          <div className="holdings-table-card">
            <div className="holdings-table-header">
              <span className="h-col-qty" style={{ textAlign: "left" }}>Time</span>
              <span className="h-col-qty" style={{ textAlign: "left" }}>Side</span>
              <span className="h-col-stock">Stock / Instrument</span>
              <span className="h-col-qty">Product</span>
              <span className="h-col-qty">Executed Qty</span>
              <span className="h-col-avg">Order Price</span>
              <span className="h-col-pnl">Status</span>
            </div>

            <div className="holdings-table-body">
              {ordersList.map((item, idx) => (
                <div className="holdings-row" key={idx}>
                  <div className="h-col-qty val" style={{ textAlign: "left", fontSize: "12.5px", color: "#64748b" }}>
                    {item.time}
                  </div>
                  <div className="h-col-qty val" style={{ textAlign: "left" }}>
                    <span className={`mover-chg-pill ${item.type === "BUY" ? "green" : "red"}`}>
                      {item.type}
                    </span>
                  </div>
                  <div className="h-col-stock info">
                    <span className="stock-title-main">{item.name}</span>
                    <span className="stock-ticker-sub">NSE</span>
                  </div>
                  <div className="h-col-qty val">{item.product}</div>
                  <div className="h-col-qty val">{item.qty}</div>
                  <div className="h-col-avg val">₹{item.price.toFixed(2)}</div>
                  <div className="h-col-pnl val green" style={{ display: "flex", alignItems: "center", justifyContent: "flex-end", gap: "4px" }}>
                    <CheckCircle2 size={14} />
                    <span>{item.status}</span>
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

export default OrdersPage;
