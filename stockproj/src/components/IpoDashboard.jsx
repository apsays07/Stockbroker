import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import CompanyLogo from "./CompanyLogo";
import {
  ChevronDown,
  CheckCircle2,
  AlertCircle,
  Clock,
  ArrowRight,
  ShieldCheck,
  Zap,
} from "lucide-react";
import "./IpoDashboard.css";

const ipoList = [
  {
    id: 1,
    name: "Manipal Health",
    ticker: "MANIPAL",
    category: "Mainboard",
    closingDate: "31 Jul",
    isLastDay: false,
    subscription: "--",
    status: "Pre-apply",
    priceRange: "₹340 - ₹360",
    minInv: "₹14,400",
    lotSize: 40,
    issueSize: "₹4,200 Cr",
    openDate: "29 Jul",
    logoBg: "linear-gradient(135deg, #ef4444 0%, #dc2626 100%)",
    logoText: "MH",
  },
  {
    id: 2,
    name: "Juniper Green Energy",
    ticker: "JUNIPER",
    category: "Mainboard",
    closingDate: "03 Aug",
    isLastDay: false,
    subscription: "--",
    status: "Pre-apply",
    priceRange: "₹210 - ₹225",
    minInv: "₹14,625",
    lotSize: 65,
    issueSize: "₹2,800 Cr",
    openDate: "01 Aug",
    logoBg: "linear-gradient(135deg, #059669 0%, #047857 100%)",
    logoText: "JG",
  },
  {
    id: 3,
    name: "Silverstrom Parks & Resorts",
    ticker: "SILVERSTORM",
    category: "SME",
    closingDate: "28 Jul",
    isLastDay: true,
    subscription: "0.96x",
    status: "Apply",
    priceRange: "₹120 - ₹128",
    minInv: "₹1,28,000",
    lotSize: 1000,
    issueSize: "₹28.4 Cr",
    openDate: "26 Jul",
    logoBg: "linear-gradient(135deg, #f59e0b 0%, #d97706 100%)",
    logoText: "SS",
  },
  {
    id: 4,
    name: "Advance Technoforge",
    ticker: "ADVANCE",
    category: "SME",
    closingDate: "29 Jul",
    isLastDay: false,
    subscription: "--",
    status: "Apply",
    priceRange: "₹85 - ₹92",
    minInv: "₹1,10,400",
    lotSize: 1200,
    issueSize: "₹16.2 Cr",
    openDate: "27 Jul",
    logoBg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
    logoText: "AT",
  },
  {
    id: 5,
    name: "Propshop Events & Exhibitions",
    ticker: "PROPSHOP",
    category: "SME",
    closingDate: "29 Jul",
    isLastDay: false,
    subscription: "0.03x",
    status: "Apply",
    priceRange: "₹55 - ₹60",
    minInv: "₹1,20,000",
    lotSize: 2000,
    issueSize: "₹14.0 Cr",
    openDate: "27 Jul",
    logoBg: "linear-gradient(135deg, #0f172a 0%, #1e293b 100%)",
    logoText: "PE",
  },
  {
    id: 6,
    name: "Poojaa Precision Engineering",
    ticker: "POOJAA",
    category: "SME",
    closingDate: "30 Jul",
    isLastDay: false,
    subscription: "--",
    status: "Pre-apply",
    priceRange: "₹140 - ₹150",
    minInv: "₹1,20,000",
    lotSize: 800,
    issueSize: "₹22.5 Cr",
    openDate: "28 Jul",
    logoBg: "linear-gradient(135deg, #7c3aed 0%, #6d28d9 100%)",
    logoText: "PP",
  },
];

const IpoDashboard = () => {
  const [activeFilter, setActiveFilter] = useState("Open");
  const [typeFilter, setTypeFilter] = useState("All");
  const [selectedIpo, setSelectedIpo] = useState(null);
  const [upiId, setUpiId] = useState("");
  const [appliedSuccess, setAppliedSuccess] = useState(false);

  const filteredIpos = ipoList.filter((ipo) => {
    if (typeFilter === "Mainboard" && ipo.category !== "Mainboard") return false;
    if (typeFilter === "SME" && ipo.category !== "SME") return false;
    return true;
  });

  const handleApplySubmit = (e) => {
    e.preventDefault();
    setAppliedSuccess(true);
    setTimeout(() => {
      setAppliedSuccess(false);
      setSelectedIpo(null);
      setUpiId("");
    }, 4000);
  };

  return (
    <div className="ipo-page-layout">
      <Sidebar activeTab="Explore" />

      <div className="ipo-page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="ipo-page-main">
          {/* Page Title */}
          <h1 className="ipo-main-title">IPO Dashboard</h1>

          {/* Filter Pills */}
          <div className="ipo-filter-pills-row">
            {["Open", "Closed", "Upcoming", "Applied"].map((tab) => (
              <button
                key={tab}
                className={`ipo-pill-btn ${activeFilter === tab ? "active" : ""}`}
                onClick={() => setActiveFilter(tab)}
              >
                {tab}
              </button>
            ))}
          </div>

          {/* Sub-filter Dropdown */}
          <div className="ipo-type-filter-row">
            <span className="type-label">IPO type:</span>
            <div className="type-dropdown-box">
              <select
                value={typeFilter}
                onChange={(e) => setTypeFilter(e.target.value)}
              >
                <option value="All">All</option>
                <option value="Mainboard">Mainboard</option>
                <option value="SME">SME</option>
              </select>
              <ChevronDown size={14} className="dropdown-arrow" />
            </div>
          </div>

          {/* ═══ MAIN 2-COLUMN SPLIT GRID ═══ */}
          <div className="ipo-grid-split">
            {/* Left Column: IPO Table */}
            <div className="ipo-table-card">
              <div className="ipo-table-header">
                <span className="col-company">Company</span>
                <span className="col-date">Closing date</span>
                <span className="col-sub">Overall subscription</span>
                <span className="col-action">Action</span>
              </div>

              <div className="ipo-table-body">
                {filteredIpos.map((ipo) => (
                  <div
                    className={`ipo-row-item ${selectedIpo?.id === ipo.id ? "selected" : ""}`}
                    key={ipo.id}
                    onClick={() => setSelectedIpo(ipo)}
                  >
                    {/* Col 1: Logo & Company Name */}
                    <div className="col-company info">
                      <div className="ipo-logo-avatar" style={{ background: ipo.logoBg }}>
                        {ipo.logoText}
                      </div>
                      <div>
                        {ipo.category === "SME" && <span className="sme-badge">SME</span>}
                        <span className="ipo-company-name">{ipo.name}</span>
                      </div>
                    </div>

                    {/* Col 2: Closing Date */}
                    <div className="col-date val">
                      <span>{ipo.closingDate}</span>
                      {ipo.isLastDay && <span className="last-day-tag">Last day</span>}
                    </div>

                    {/* Col 3: Overall Subscription */}
                    <div className="col-sub val">{ipo.subscription}</div>

                    {/* Col 4: Action Button */}
                    <div className="col-action">
                      <button
                        className={`ipo-action-btn ${ipo.status === "Pre-apply" ? "pre-apply" : "apply"}`}
                        onClick={(e) => {
                          e.stopPropagation();
                          setSelectedIpo(ipo);
                        }}
                      >
                        {ipo.status}
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Right Column: Selected IPO Details / Application Drawer */}
            <div className="ipo-details-card">
              {selectedIpo ? (
                <div className="ipo-apply-ticket-body">
                  <div className="ticket-header">
                    <div className="ticket-logo" style={{ background: selectedIpo.logoBg }}>
                      {selectedIpo.logoText}
                    </div>
                    <div>
                      {selectedIpo.category === "SME" && <span className="sme-badge">SME</span>}
                      <h3 className="ticket-title">{selectedIpo.name}</h3>
                      <span className="ticket-sub">Bidding Window Open</span>
                    </div>
                  </div>

                  <div className="ticket-specs-grid">
                    <div className="spec-box">
                      <span className="spec-label">Issue Price</span>
                      <span className="spec-val">{selectedIpo.priceRange}</span>
                    </div>
                    <div className="spec-box">
                      <span className="spec-label">Min Investment</span>
                      <span className="spec-val">{selectedIpo.minInv}</span>
                    </div>
                    <div className="spec-box">
                      <span className="spec-label">Lot Quantity</span>
                      <span className="spec-val">{selectedIpo.lotSize} shares</span>
                    </div>
                    <div className="spec-box">
                      <span className="spec-label">Issue Size</span>
                      <span className="spec-val">{selectedIpo.issueSize}</span>
                    </div>
                  </div>

                  {appliedSuccess ? (
                    <div className="applied-success-box">
                      <CheckCircle2 size={36} color="#00C28E" />
                      <h4>Application Submitted!</h4>
                      <p>
                        UPI mandate request has been sent to <strong>{upiId}</strong>.
                        Please approve before 5:00 PM.
                      </p>
                    </div>
                  ) : (
                    <form onSubmit={handleApplySubmit} className="ticket-form">
                      <div className="form-group">
                        <label>Enter UPI ID for Mandate</label>
                        <input
                          type="text"
                          placeholder="e.g. mobileNumber@upi / username@okhdfcbank"
                          value={upiId}
                          onChange={(e) => setUpiId(e.target.value)}
                          required
                        />
                      </div>

                      <button type="submit" className="ticket-submit-btn">
                        Submit {selectedIpo.status === "Pre-apply" ? "Pre-Application" : "IPO Application"}
                      </button>
                    </form>
                  )}
                </div>
              ) : (
                /* Empty Placeholder State matching reference screenshot */
                <div className="ipo-empty-state">
                  <div className="placeholder-illus-box">
                    <div className="illus-row-top" />
                    <div className="illus-row-mid" />
                    <div className="illus-row-bot" />
                    <div className="illus-pointer-arrow">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="#60A5FA">
                        <path d="M3 3L10.07 19.97L12.58 12.58L19.97 10.07L3 3Z" />
                      </svg>
                    </div>
                  </div>
                  <p className="empty-state-text">
                    Select an IPO to view details or click on "Apply" to apply for IPO
                  </p>
                </div>
              )}
            </div>
          </div>
        </main>
      </div>
    </div>
  );
};

export default IpoDashboard;
