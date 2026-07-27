import React from "react";
import { ChevronRight, Award } from "lucide-react";
import "./RecentIposSection.css";

const ipoData = [
  {
    name: "Bajaj Housing Fin.",
    listingPrice: 150.0,
    issuePrice: 70.0,
    gainPercent: 114.28,
    up: true,
    logoBg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
    logoText: "BH",
  },
  {
    name: "Swiggy Ltd",
    listingPrice: 420.0,
    issuePrice: 390.0,
    gainPercent: 7.69,
    up: true,
    logoBg: "linear-gradient(135deg, #ea580c 0%, #c2410c 100%)",
    logoText: "SW",
  },
  {
    name: "Hyundai Motor India",
    listingPrice: 1930.0,
    issuePrice: 1960.0,
    gainPercent: -1.53,
    up: false,
    logoBg: "linear-gradient(135deg, #0f172a 0%, #334155 100%)",
    logoText: "HY",
  },
  {
    name: "Premier Energies",
    listingPrice: 990.0,
    issuePrice: 450.0,
    gainPercent: 120.0,
    up: true,
    logoBg: "linear-gradient(135deg, #059669 0%, #047857 100%)",
    logoText: "PE",
  },
];

const RecentIposSection = () => {
  return (
    <div className="recent-ipos-container">
      <div className="db-section-header">
        <h3 className="recent-ipos-title">Recently listed IPOs</h3>
        <a href="/ipo-dashboard" className="db-link-btn">
          View all IPOs <ChevronRight size={16} />
        </a>
      </div>

      <div className="ipo-cards-grid">
        {ipoData.map((item, idx) => (
          <div className="ipo-card-item" key={idx}>
            <div className="ipo-card-top">
              <div className="ipo-avatar" style={{ background: item.logoBg }}>
                {item.logoText}
              </div>
              <span className={`ipo-gain-badge ${item.up ? "green" : "red"}`}>
                {item.up ? "+" : ""}{item.gainPercent.toFixed(2)}% Listing
              </span>
            </div>

            <h4 className="ipo-company-name">{item.name}</h4>

            <div className="ipo-prices-row">
              <div className="ipo-price-box">
                <span className="ipo-lbl">Listing Price</span>
                <span className="ipo-val">₹{item.listingPrice.toFixed(2)}</span>
              </div>
              <div className="ipo-price-box right">
                <span className="ipo-lbl">Issue Price</span>
                <span className="ipo-val sub">₹{item.issuePrice.toFixed(2)}</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default RecentIposSection;
