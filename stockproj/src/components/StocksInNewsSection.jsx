import React from "react";
import { ChevronRight } from "lucide-react";
import "./StocksInNewsSection.css";

const newsData = [
  {
    company: "Capri Global Capital",
    change: "+2.54%",
    up: true,
    time: "8 minutes ago",
    summary:
      "Capri Global Capital Q1 FY26 revenue rose to INR 15,812M from INR 10,050M YoY. Net income surged to...",
    logoType: "capri",
    logoBg: "#4a154b",
    logoText: "CÁPRI",
  },
  {
    company: "ICICI Lombard Gen.",
    change: "+1.16%",
    up: true,
    time: "18 minutes ago",
    summary:
      "ICICI Lombard reported a combined ratio of 107.2% and net profit of ₹403 crore, disappointing the market....",
    logoType: "icici",
    logoBg: "#ffffff",
    logoColor: "#c2410c",
  },
  {
    company: "Happiest Minds Tech.",
    change: "+4.07%",
    up: true,
    time: "33 minutes ago",
    summary:
      "Happiest Minds Q1 net profit rose 10.5% QoQ to ₹68 crore; revenue grew 14.3% YoY to ₹629 crore. Operating...",
    logoType: "happiest",
  },
  {
    company: "Kalpataru",
    change: "+0.24%",
    up: true,
    time: "40 minutes ago",
    summary:
      "Kalpataru Ltd's board meeting on Aug 3, 2026, will review Q1 FY26 financial results. Trading window closed from...",
    logoType: "kalpataru",
  },
];

const StocksInNewsSection = () => {
  return (
    <div className="stocks-in-news-container">
      <h3 className="news-section-title">Stocks in news today</h3>

      <div className="news-cards-grid">
        {newsData.map((item, index) => (
          <div className="news-card-item" key={index}>
            {/* Top Logo */}
            <div className="news-card-top">
              <div className="news-logo-box" style={{ background: item.logoBg || "#ffffff" }}>
                {item.logoType === "capri" && (
                  <span className="capri-logo-text">CÁPRI</span>
                )}
                {item.logoType === "icici" && (
                  <div className="icici-logo-symbol">i</div>
                )}
                {item.logoType === "happiest" && (
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <circle cx="12" cy="7" r="4" fill="#00C28E" />
                    <path d="M6 18c0-3.3 2.7-6 6-6s6 2.7 6 6" fill="#F59E0B" />
                  </svg>
                )}
                {item.logoType === "kalpataru" && (
                  <div className="kalpataru-logo-bg">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
                      <circle cx="12" cy="7" r="3" stroke="#0284C7" strokeWidth="2" />
                      <circle cx="7" cy="14" r="3" stroke="#0284C7" strokeWidth="2" />
                      <circle cx="17" cy="14" r="3" stroke="#0284C7" strokeWidth="2" />
                      <path d="M12 10v10" stroke="#0284C7" strokeWidth="2" />
                    </svg>
                  </div>
                )}
              </div>
            </div>

            {/* Company Name & Change Row */}
            <div className="news-header-row">
              <span className="news-company-name">{item.company}</span>
              <span className="news-chg-val">{item.change}</span>
            </div>

            {/* News Quote / Summary */}
            <div className="news-quote-box">
              <p className="news-summary-text">{item.summary}</p>
            </div>

            {/* Timestamp Footer */}
            <div className="news-time-footer">{item.time}</div>
          </div>
        ))}
      </div>

      {/* Bottom Link */}
      <a href="#" className="see-more-news-link">
        See more news <ChevronRight size={16} />
      </a>
    </div>
  );
};

export default StocksInNewsSection;
