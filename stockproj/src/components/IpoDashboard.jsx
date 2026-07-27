import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import {
  ChevronDown,
  CheckCircle2,
  TrendingUp,
  Calendar,
  Layers,
  Zap,
  Minus,
  Plus,
} from "lucide-react";
import "./IpoDashboard.css";

const ipoList = [
  {
    id: 1,
    name: "Manipal Health",
    ticker: "MANIPAL",
    category: "Mainboard",
    closingDate: "31 Jul",
    openDate: "29 Jul",
    isLastDay: false,
    subscription: null,
    status: "Pre-apply",
    priceRange: "₹340 – ₹360",
    minInv: "₹14,400",
    lotSize: 40,
    issueSize: "₹4,200 Cr",
    logoBg: "linear-gradient(135deg, #ef4444 0%, #dc2626 100%)",
    logoText: "MH",
  },
  {
    id: 2,
    name: "Juniper Green Energy",
    ticker: "JUNIPER",
    category: "Mainboard",
    closingDate: "03 Aug",
    openDate: "01 Aug",
    isLastDay: false,
    subscription: null,
    status: "Pre-apply",
    priceRange: "₹210 – ₹225",
    minInv: "₹14,625",
    lotSize: 65,
    issueSize: "₹2,800 Cr",
    logoBg: "linear-gradient(135deg, #059669 0%, #047857 100%)",
    logoText: "JG",
  },
  {
    id: 3,
    name: "Silverstrom Parks & Resorts",
    ticker: "SILVERSTROM",
    category: "SME",
    closingDate: "28 Jul",
    openDate: "26 Jul",
    isLastDay: true,
    subscription: 0.96,
    status: "Apply",
    priceRange: "₹120 – ₹128",
    minInv: "₹1,28,000",
    lotSize: 1000,
    issueSize: "₹28.4 Cr",
    logoBg: "linear-gradient(135deg, #f59e0b 0%, #d97706 100%)",
    logoText: "SS",
  },
  {
    id: 4,
    name: "Advance Technoforge",
    ticker: "ADVANCE",
    category: "SME",
    closingDate: "29 Jul",
    openDate: "27 Jul",
    isLastDay: false,
    subscription: null,
    status: "Apply",
    priceRange: "₹85 – ₹92",
    minInv: "₹1,10,400",
    lotSize: 1200,
    issueSize: "₹16.2 Cr",
    logoBg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
    logoText: "AT",
  },
  {
    id: 5,
    name: "Propshop Events & Exhibitions",
    ticker: "PROPSHOP",
    category: "SME",
    closingDate: "29 Jul",
    openDate: "27 Jul",
    isLastDay: false,
    subscription: 0.03,
    status: "Apply",
    priceRange: "₹55 – ₹60",
    minInv: "₹1,20,000",
    lotSize: 2000,
    issueSize: "₹14.0 Cr",
    logoBg: "linear-gradient(135deg, #334155 0%, #1e293b 100%)",
    logoText: "PE",
  },
  {
    id: 6,
    name: "Poojaa Precision Engineering",
    ticker: "POOJAA",
    category: "SME",
    closingDate: "30 Jul",
    openDate: "28 Jul",
    isLastDay: false,
    subscription: null,
    status: "Pre-apply",
    priceRange: "₹140 – ₹150",
    minInv: "₹1,20,000",
    lotSize: 800,
    issueSize: "₹22.5 Cr",
    logoBg: "linear-gradient(135deg, #7c3aed 0%, #6d28d9 100%)",
    logoText: "PP",
  },
];

const IpoDashboard = () => {
  const [activeFilter, setActiveFilter] = useState("Open");
  const [typeFilter, setTypeFilter] = useState("All");
  const [selectedIpo, setSelectedIpo] = useState(null);
  const [upiId, setUpiId] = useState("");
  const [lots, setLots] = useState(1);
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
      setLots(1);
    }, 4500);
  };

  const handleSelectIpo = (ipo) => {
    setSelectedIpo(ipo);
    setAppliedSuccess(false);
    setUpiId("");
    setLots(1);
  };

  const tabFilters = ["Open", "Closed", "Upcoming", "Applied"];

  /* Derived investment amount from lot stepper */
  const investmentAmount = selectedIpo
    ? `₹${(
        parseInt(selectedIpo.minInv.replace(/[^0-9]/g, "")) * lots
      ).toLocaleString("en-IN")}`
    : "";

// Helper function to render company logos matching target design
const renderCompanyLogo = (id) => {
  switch (id) {
    case 1:
      // Manipal Health
      return (
        <div className="ipodash-target-logo-card">
          <svg viewBox="0 0 120 50" width="100%" height="100%">
            <path d="M 22 12 Q 26 6 30 12 L 30 24 Q 26 30 22 24 Z" fill="#e05638" />
            <circle cx="26" cy="18" r="3.5" fill="#ffffff" />
            <path d="M 16 25 C 20 21, 32 21, 36 25 L 33 27 C 30 24, 22 24, 19 27 Z" fill="#f2994a" />
            <text x="42" y="23" fontSize="12" fontWeight="800" fill="#333333" fontFamily="sans-serif">Manipal</text>
            <text x="42" y="33" fontSize="7.5" fontWeight="600" fill="#e05638" fontFamily="sans-serif">Hospitals</text>
          </svg>
        </div>
      );
    case 2:
      // Juniper Green Energy
      return (
        <div className="ipodash-target-logo-card">
          <svg viewBox="0 0 120 50" width="100%" height="100%">
            <path d="M 12 18 C 16 10, 24 10, 28 18 C 24 26, 16 26, 12 18 Z" fill="#27ae60" />
            <path d="M 20 22 C 24 14, 32 14, 36 22 C 32 30, 24 30, 20 22 Z" fill="#2d9cdb" opacity="0.85" />
            <text x="40" y="24" fontSize="12" fontWeight="900" fill="#1b4d3e" fontFamily="sans-serif">JUNIPER</text>
            <text x="40" y="33" fontSize="7" fontWeight="700" fill="#27ae60" fontFamily="sans-serif">Green Energy</text>
          </svg>
        </div>
      );
    case 3:
      // Silverstrom Parks & Resorts
      return (
        <div className="ipodash-target-logo-card">
          <svg viewBox="0 0 120 50" width="100%" height="100%">
            <circle cx="20" cy="20" r="11" fill="#eb5757" />
            <path d="M 14 25 L 26 25 L 20 12 Z" fill="#f2c94c" />
            <circle cx="27" cy="16" r="5.5" fill="#2f80ed" />
            <text x="40" y="21" fontSize="10" fontWeight="900" fill="#2f80ed" fontFamily="sans-serif">SILVER</text>
            <text x="40" y="31" fontSize="10" fontWeight="900" fill="#eb5757" fontFamily="sans-serif">STROM</text>
          </svg>
        </div>
      );
    case 4:
      // Advance Technoforge
      return (
        <div className="ipodash-target-logo-card">
          <svg viewBox="0 0 120 50" width="100%" height="100%">
            <circle cx="22" cy="25" r="11" fill="none" stroke="#2b4c7e" strokeWidth="2.5" />
            <path d="M 16 25 L 28 25 M 22 19 L 22 31" stroke="#2b4c7e" strokeWidth="2" />
            <text x="38" y="29" fontSize="13" fontWeight="800" fill="#2b4c7e" fontFamily="sans-serif">Advance</text>
          </svg>
        </div>
      );
    case 5:
      // Propshop Events & Exhibitions (Black box logo)
      return (
        <div className="ipodash-target-logo-card dark">
          <svg viewBox="0 0 120 50" width="100%" height="100%">
            <rect width="120" height="50" fill="#0c0d11" rx="6" />
            <text x="14" y="29" fontSize="13.5" fontWeight="900" fill="#e63946" letterSpacing="0.5" fontFamily="sans-serif">Propshop</text>
          </svg>
        </div>
      );
    case 6:
      // Poojaa Precision Engineering
      return (
        <div className="ipodash-target-logo-card">
          <svg viewBox="0 0 120 50" width="100%" height="100%">
            <circle cx="22" cy="25" r="12" fill="none" stroke="#1d4ed8" strokeWidth="1.8" strokeDasharray="3 2" />
            <text x="16" y="28" fontSize="8.5" fontWeight="900" fill="#1d4ed8" fontFamily="sans-serif">PPE</text>
            <text x="38" y="24" fontSize="10.5" fontWeight="800" fill="#1d4ed8" fontFamily="sans-serif">POOJAA</text>
            <text x="38" y="33" fontSize="6.5" fontWeight="600" fill="#64748b" fontFamily="sans-serif">PRECISION</text>
          </svg>
        </div>
      );
    default:
      return null;
  }
};

  return (
    <div className="ipodash-page-layout">
      <Sidebar activeTab="Explore" />

      <div className="ipodash-page-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="ipodash-page-main">
          {/* ── CLEAN MINIMAL PAGE HEADER ── */}
          <div className="ipodash-minimal-header">
            <div className="ipodash-title-block">
              <h1 className="ipodash-clean-title">IPO Dashboard</h1>
              <p className="ipodash-clean-subtitle">
                Discover, track & apply for public offerings
              </p>
            </div>

            <div className="ipodash-filter-controls-group">
              {/* Status Filter Pills */}
              <div className="ipodash-clean-tabs-container">
                {tabFilters.map((tab) => (
                  <button
                    key={tab}
                    className={`ipodash-clean-tab-btn ${activeFilter === tab ? "active" : ""}`}
                    onClick={() => setActiveFilter(tab)}
                  >
                    {tab}
                  </button>
                ))}
              </div>

              {/* Type Dropdown */}
              <div className="ipodash-type-dropdown-box">
                <span className="ipodash-type-label">Type:</span>
                <select
                  value={typeFilter}
                  onChange={(e) => setTypeFilter(e.target.value)}
                >
                  <option value="All">All</option>
                  <option value="Mainboard">Mainboard</option>
                  <option value="SME">SME</option>
                </select>
                <ChevronDown size={14} className="ipodash-dropdown-arrow" />
              </div>
            </div>
          </div>

          {/* ── MAIN 2-COLUMN GRID ── */}
          <div className="ipodash-grid-split">
            {/* Left: Table */}
            <div className="ipodash-table-card">
              <div className="ipodash-table-header">
                <div className="ipodash-col-company">Company</div>
                <div className="ipodash-col-date">Closing date</div>
                <div className="ipodash-col-sub">Overall subscription</div>
                <div className="ipodash-col-action"></div>
              </div>

              <div className="ipodash-table-body">
                {filteredIpos.map((ipo) => (
                  <div
                    key={ipo.id}
                    className={`ipodash-row-item ${selectedIpo?.id === ipo.id ? "selected" : ""}`}
                    onClick={() => handleSelectIpo(ipo)}
                  >
                    {/* Logo + Company Title & SME Tag */}
                    <div className="ipodash-col-company">
                      {renderCompanyLogo(ipo.id)}
                      <div className="ipodash-company-text-group">
                        {ipo.category === "SME" && (
                          <span className="ipodash-sme-text">SME</span>
                        )}
                        <span className="ipodash-company-title-target">{ipo.name}</span>
                      </div>
                    </div>

                    {/* Closing Date */}
                    <div className="ipodash-col-date">
                      <span className="ipodash-date-val">{ipo.closingDate}</span>
                      {ipo.isLastDay && (
                        <span className="ipodash-last-day-pill">Last day</span>
                      )}
                    </div>

                    {/* Overall Subscription */}
                    <div className="ipodash-col-sub">
                      <span className="ipodash-sub-text">
                        {ipo.subscription != null ? `${ipo.subscription}x` : "--"}
                      </span>
                    </div>

                    {/* Action Button */}
                    <div className="ipodash-col-action">
                      <button
                        className="ipodash-target-btn"
                        onClick={(e) => {
                          e.stopPropagation();
                          handleSelectIpo(ipo);
                        }}
                      >
                        {ipo.status}
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Right: Details / Application Drawer */}
            <div className="ipodash-details-card">
              {selectedIpo ? (
                <div className="ipodash-apply-ticket-body">
                  {/* Ticket Header */}
                  <div className="ipodash-ticket-header">
                    <div className="ipodash-ticket-logo-wrapper">
                      {renderCompanyLogo(selectedIpo.id)}
                    </div>
                    <div className="ipodash-ticket-info">
                      <div className="ipodash-ticket-title-row">
                        <h3 className="ipodash-ticket-title">{selectedIpo.name}</h3>
                        {selectedIpo.category === "SME" ? (
                          <span className="ipodash-badge sme">SME</span>
                        ) : (
                          <span className="ipodash-badge mainboard">Mainboard</span>
                        )}
                      </div>
                      <div className="ipodash-ticket-sub">
                        <span className="ipodash-live-dot" />
                        Bidding Window Open
                      </div>
                    </div>
                  </div>

                  {/* Spec Grid */}
                  <div className="ipodash-specs-grid">
                    <div className="ipodash-spec-box">
                      <span className="ipodash-spec-label">Price Band</span>
                      <span className="ipodash-spec-val">{selectedIpo.priceRange}</span>
                    </div>
                    <div className="ipodash-spec-box">
                      <span className="ipodash-spec-label">Min Investment</span>
                      <span className="ipodash-spec-val">{selectedIpo.minInv}</span>
                    </div>
                    <div className="ipodash-spec-box">
                      <span className="ipodash-spec-label">Lot Size</span>
                      <span className="ipodash-spec-val">
                        {selectedIpo.lotSize} shares
                      </span>
                    </div>
                    <div className="ipodash-spec-box">
                      <span className="ipodash-spec-label">Issue Size</span>
                      <span className="ipodash-spec-val">{selectedIpo.issueSize}</span>
                    </div>
                  </div>

                  {/* Lot Stepper */}
                  <div className="ipodash-lot-stepper-row">
                    <div>
                      <div className="ipodash-lot-label">Number of Lots</div>
                      <div className="ipodash-lot-total">{investmentAmount} total</div>
                    </div>
                    <div className="ipodash-lot-controls">
                      <button
                        type="button"
                        className="ipodash-lot-btn"
                        onClick={() => setLots((l) => Math.max(1, l - 1))}
                      >
                        <Minus size={14} />
                      </button>
                      <span className="ipodash-lot-count">{lots}</span>
                      <button
                        type="button"
                        className="ipodash-lot-btn"
                        onClick={() => setLots((l) => l + 1)}
                      >
                        <Plus size={14} />
                      </button>
                    </div>
                  </div>

                  {/* UPI Form / Success */}
                  {appliedSuccess ? (
                    <div className="ipodash-applied-success-box">
                      <CheckCircle2 size={44} color="#00c28e" />
                      <h4>Application Submitted!</h4>
                      <p>
                        UPI mandate sent to <strong>{upiId}</strong>. Please
                        approve before <strong>5:00 PM</strong>.
                      </p>
                    </div>
                  ) : (
                    <form
                      onSubmit={handleApplySubmit}
                      className="ipodash-ticket-form"
                    >
                      <div className="ipodash-form-group">
                        <label>UPI ID for Mandate</label>
                        <input
                          type="text"
                          placeholder="mobilenumber@upi / name@okhdfcbank"
                          value={upiId}
                          onChange={(e) => setUpiId(e.target.value)}
                          required
                        />
                        <span className="ipodash-upi-hint">
                          A mandate request will be sent to your UPI app for approval
                        </span>
                      </div>

                      <button type="submit" className="ipodash-ticket-submit-btn">
                        {selectedIpo.status === "Pre-apply"
                          ? "Submit Pre-Application"
                          : "Apply for IPO"}
                      </button>
                    </form>
                  )}
                </div>
              ) : (
                /* Empty Placeholder */
                <div className="ipodash-empty-state">
                  <div className="ipodash-empty-illus">📋</div>
                  <h4 className="ipodash-empty-title">Select an IPO</h4>
                  <p className="ipodash-empty-text">
                    Click on any company row or the{" "}
                    <strong>Apply / Pre-apply</strong> button to view details
                    and place your bid.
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

