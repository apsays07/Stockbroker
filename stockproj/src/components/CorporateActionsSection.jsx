import React from "react";
import { Calendar, Gift, DollarSign, RefreshCw, ChevronRight } from "lucide-react";
import "./CorporateActionsSection.css";

const eventsData = [
  {
    company: "Reliance Industries",
    ticker: "RELIANCE",
    event: "Q1 FY26 Financial Earnings",
    date: "Jul 29, 2026",
    type: "EARNINGS",
    icon: Calendar,
    color: "#0284C7",
    bg: "#e0f2fe",
  },
  {
    company: "Tata Consultancy Services",
    ticker: "TCS",
    event: "Interim Dividend ₹10.00 / share",
    date: "Aug 02, 2026",
    type: "DIVIDEND",
    icon: DollarSign,
    color: "#00C28E",
    bg: "#e6f9f3",
  },
  {
    company: "Infosys Ltd",
    ticker: "INFY",
    event: "Share Buyback & Board Meeting",
    date: "Aug 05, 2026",
    type: "BUYBACK",
    icon: RefreshCw,
    color: "#8B5CF6",
    bg: "#f3e8ff",
  },
];

const CorporateActionsSection = () => {
  return (
    <div className="corporate-events-container">
      <h3 className="corporate-events-title">Upcoming corporate actions & events</h3>

      <div className="corporate-events-card">
        {eventsData.map((ev, idx) => {
          const IconComp = ev.icon;
          return (
            <div className="corporate-event-row" key={idx}>
              <div className="event-icon-box" style={{ backgroundColor: ev.bg, color: ev.color }}>
                <IconComp size={18} />
              </div>
              <div className="event-info-main">
                <span className="event-company">{ev.company}</span>
                <span className="event-details">{ev.event}</span>
              </div>
              <div className="event-date-col">
                <span className="event-badge" style={{ color: ev.color, backgroundColor: ev.bg }}>
                  {ev.type}
                </span>
                <span className="event-date-str">{ev.date}</span>
              </div>
            </div>
          );
        })}

        <div className="corporate-events-footer">
          <a href="#" className="events-footer-link">
            View events calendar <ChevronRight size={16} />
          </a>
        </div>
      </div>
    </div>
  );
};

export default CorporateActionsSection;
