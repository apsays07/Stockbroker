import React, { useState, useEffect } from "react";
import Navbar from "./Navbar";
import "./IpoDashboard.css";

const OPEN_IPOS = [
  {
    id: 1,
    name: "SMR Jewels",
    category: "SME",
    closingDate: "29 May",
    subscription: "0.30x",
    status: "Open",
    priceRange: "₹65 - ₹70",
    lotSize: 2000,
    minInv: 140000,
    issueSize: "₹18.4 Cr",
    openDate: "27 May",
  },
  {
    id: 2,
    name: "Rajnandini Fashion",
    category: "SME",
    closingDate: "29 May",
    subscription: "6.55x",
    status: "Open",
    priceRange: "₹30 - ₹32",
    lotSize: 4000,
    minInv: 128000,
    issueSize: "₹12.8 Cr",
    openDate: "27 May",
  },
  {
    id: 3,
    name: "Aureate Tradde",
    category: "SME",
    closingDate: "02 Jun",
    subscription: "--",
    status: "Pre-apply",
    priceRange: "₹45 - ₹48",
    lotSize: 3000,
    minInv: 144000,
    issueSize: "₹24.0 Cr",
    openDate: "30 May",
  },
  {
    id: 4,
    name: "Indegene Limited",
    category: "Mainboard",
    closingDate: "30 May",
    subscription: "12.42x",
    status: "Open",
    priceRange: "₹430 - ₹452",
    lotSize: 33,
    minInv: 14916,
    issueSize: "₹1,840 Cr",
    openDate: "26 May",
  }
];

const CLOSED_IPOS = [
  {
    id: 5,
    name: "Yaashvi Jewellers",
    category: "SME",
    listingDate: "02 Jun",
    returns: "+45.20%",
    subscription: "5.35x",
  },
  {
    id: 6,
    name: "Harikanta Overseas",
    category: "SME",
    listingDate: "01 Jun",
    returns: "+12.10%",
    subscription: "1.11x",
  },
  {
    id: 7,
    name: "M R Maniveni Foods",
    category: "SME",
    listingDate: "01 Jun",
    returns: "-3.40%",
    subscription: "1.67x",
  },
  {
    id: 8,
    name: "Autofurnish",
    category: "SME",
    listingDate: "29 May",
    returns: "--",
    subscription: "--",
  },
  {
    id: 9,
    name: "Q-Line Biotech",
    category: "SME",
    listingDate: "29 May",
    returns: "+120.00%",
    subscription: "88.28x",
  },
  {
    id: 10,
    name: "Bio Medica Laboratories",
    category: "SME",
    listingDate: "29 May",
    returns: "+5.50%",
    subscription: "2.19x",
  }
];

const UPCOMING_IPOS = [
  {
    id: 11,
    name: "Merritronix",
    category: "SME",
    openingDate: "01 Jun",
  },
  {
    id: 12,
    name: "Truhome Finance",
    category: "Mainboard",
    openingDate: "To be announced",
  },
  {
    id: 13,
    name: "Marri Retail",
    category: "SME",
    openingDate: "To be announced",
  },
  {
    id: 14,
    name: "Moneyview",
    category: "Mainboard",
    openingDate: "To be announced",
  },
  {
    id: 15,
    name: "Rentomojo",
    category: "Mainboard",
    openingDate: "To be announced",
  },
  {
    id: 16,
    name: "Manipal Health",
    category: "Mainboard",
    openingDate: "To be announced",
  }
];

const getEnrichedIpoDetails = (ipo) => {
  if (!ipo) return null;
  
  const baseDetails = {
    minInvShares: ipo.lotSize ? ipo.lotSize * 2 : 2000,
    faceValue: 10,
    qib: "2.35x",
    nii: "0.15x",
    rii: "0.21x",
    totalSub: ipo.subscription || "0.38x",
    openDate: ipo.openDate || "26 May 2026",
    allotmentDate: "01 Jun 2026",
    unblockDate: "01 Jun 2026",
    listingDate: ipo.listingDate || "03 Jun 2026",
    aboutText: `${ipo.name} Limited is a leading enterprise in its sector, incorporated to deliver premium services and products to clients across India. The company focuses on sustainable growth, operational excellence, and customer-first values.`,
    founded: "2018",
    ceo: "Mr Vismay Manojkumar Soni",
    parentOrg: `${ipo.name} Ltd`,
    financials: {
      years: ["2023", "2024", "2025"],
      Revenue: [67.53, 125.00, 263.00],
      Assets: [80.50, 110.20, 195.40],
      Profit: [5.20, 11.45, 24.80]
    }
  };

  if (ipo.name.includes("SMR Jewels")) {
    return {
      ...ipo,
      priceRange: "₹128 - ₹135",
      lotSize: 1000,
      minInv: 256000,
      minInvShares: 2000,
      issueSize: "67.23 Cr",
      faceValue: 10,
      qib: "2.35x",
      nii: "0.15x",
      rii: "0.21x",
      totalSub: "0.38x",
      openDate: "26 May 2026",
      closingDate: "29 May 2026",
      allotmentDate: "01 Jun 2026",
      unblockDate: "01 Jun 2026",
      listingDate: "03 Jun 2026",
      aboutText: "SMR Jewels Limited is a Gujarat-based jewellery company incorporated in 2018. The company deals in designer, traditional, and everyday jewellery and also offers customisation services to customers. The company's product portfolio covers several designs of gold, silver, and diamond ornaments.",
      founded: "2018",
      ceo: "Mr Vismay Manojkumar Soni",
      parentOrg: "SMR Jewels Ltd",
      financials: {
        years: ["2023", "2024", "2025"],
        Revenue: [67.53, 125.00, 263.00],
        Assets: [80.50, 110.20, 195.40],
        Profit: [5.20, 11.45, 24.80]
      }
    };
  }

  return {
    ...ipo,
    minInvShares: baseDetails.minInvShares,
    faceValue: baseDetails.faceValue,
    qib: baseDetails.qib,
    nii: baseDetails.nii,
    rii: baseDetails.rii,
    totalSub: baseDetails.totalSub,
    openDate: baseDetails.openDate,
    allotmentDate: baseDetails.allotmentDate,
    unblockDate: baseDetails.unblockDate,
    listingDate: baseDetails.listingDate,
    aboutText: baseDetails.aboutText,
    founded: baseDetails.founded,
    ceo: baseDetails.ceo,
    parentOrg: baseDetails.parentOrg,
    financials: baseDetails.financials,
    priceRange: ipo.priceRange || "₹100 - ₹105",
    lotSize: ipo.lotSize || 1000,
    minInv: ipo.minInv || 100000,
    issueSize: ipo.issueSize || "50.0 Cr",
    closingDate: ipo.closingDate || "29 May 2026",
  };
};

function IpoDashboard() {
  const [activeTab, setActiveTab] = useState("Open");
  const [filterType, setFilterType] = useState("All");
  const [selectedIpo, setSelectedIpo] = useState(null);
  const [financialTab, setFinancialTab] = useState("Revenue"); // "Revenue" | "Total Assets" | "Profit"
  const enrichedIpo = getEnrichedIpoDetails(selectedIpo);
  
  // Apply Modal state
  const [applyModalOpen, setApplyModalOpen] = useState(false);
  const [targetIpo, setTargetIpo] = useState(null);
  const [upiId, setUpiId] = useState("");
  const [bidPrice, setBidPrice] = useState(0);
  const [bidQty, setBidQty] = useState(0);
  
  // Applied IPOs list synced with localStorage
  const [appliedIpos, setAppliedIpos] = useState(() => {
    return JSON.parse(localStorage.getItem("riseup_applied_ipos") || "[]");
  });

  const [margin, setMargin] = useState(() => {
    return parseFloat(localStorage.getItem("riseup_margin") || "1000000.0");
  });

  useEffect(() => {
    localStorage.setItem("riseup_margin", margin.toString());
  }, [margin]);

  useEffect(() => {
    localStorage.setItem("riseup_applied_ipos", JSON.stringify(appliedIpos));
  }, [appliedIpos]);

  useEffect(() => {
    setFinancialTab("Revenue");
  }, [selectedIpo]);

  const renderWarningIcon = (isSme) => (
    <div className="warning-document-icon">
      <svg viewBox="0 0 80 100" width="80" height="100">
        {/* Page shadow / 3D layer */}
        <path d="M15 15 L65 15 L65 85 L15 85 Z" fill={isSme ? "#ef4444" : "#3b82f6"} opacity="0.05" transform="translate(3, 3)" />
        
        {/* Main Page */}
        <path d="M10 10 L52 10 L70 28 L70 90 L10 90 Z" fill={isSme ? "#fee2e2" : "#dbeafe"} stroke={isSme ? "#f87171" : "#3b82f6"} strokeWidth="2.5" strokeLinejoin="round" />
        
        {/* Folded Corner */}
        <path d="M52 10 L52 28 L70 28 Z" fill={isSme ? "#fca5a5" : "#93c5fd"} stroke={isSme ? "#f87171" : "#3b82f6"} strokeWidth="2.5" strokeLinejoin="round" />
        
        {/* Exclamation Circle */}
        <circle cx="40" cy="56" r="14" fill={isSme ? "#ef4444" : "#3b82f6"} stroke="#ffffff" strokeWidth="2" />
        
        {/* White Exclamation mark / Info mark */}
        {isSme ? (
          <>
            <rect x="38.5" y="48" width="3" height="10" rx="1.5" fill="#ffffff" />
            <circle cx="40" cy="62" r="2" fill="#ffffff" />
          </>
        ) : (
          <>
            <rect x="38.5" y="52" width="3" height="10" rx="1.5" fill="#ffffff" />
            <circle cx="40" cy="48" r="2" fill="#ffffff" />
          </>
        )}
      </svg>
    </div>
  );

  const renderLogo = (name) => {
    if (name.includes("SMR Jewels")) {
      return (
        <div className="ipo-logo-badge smr-jewels-logo">
          <svg viewBox="0 0 100 100" width="100%" height="100%">
            {/* Background */}
            <rect width="100" height="100" rx="14" fill="#ffffff" />
            {/* Outer Gold ring */}
            <circle cx="50" cy="50" r="38" fill="none" stroke="#d4af37" strokeWidth="2.2" />
            {/* Inner Gold ring */}
            <circle cx="50" cy="50" r="32" fill="none" stroke="#d4af37" strokeWidth="1" strokeDasharray="3,2" />
            {/* Center Flower / Gem Emblem */}
            <path 
              d="M50 26 C46 36, 36 46, 26 50 C36 54, 46 64, 50 74 C54 64, 64 54, 74 50 C64 46, 54 36, 50 26 Z" 
              fill="#d4af37" 
              opacity="0.9"
            />
            <circle cx="50" cy="50" r="8" fill="#ffffff" stroke="#d4af37" strokeWidth="1.5" />
            <circle cx="50" cy="50" r="3.5" fill="#d4af37" />
            {/* Accent lines */}
            <line x1="50" y1="14" x2="50" y2="20" stroke="#d4af37" strokeWidth="1.5" />
            <line x1="50" y1="80" x2="50" y2="86" stroke="#d4af37" strokeWidth="1.5" />
            <line x1="14" y1="50" x2="20" y2="50" stroke="#d4af37" strokeWidth="1.5" />
            <line x1="80" y1="50" x2="86" y2="50" stroke="#d4af37" strokeWidth="1.5" />
          </svg>
        </div>
      );
    }

    const initials = name.split(" ").map(w => w[0]).join("").slice(0, 2).toUpperCase();
    let hash = 0;
    for (let i = 0; i < name.length; i++) {
      hash = name.charCodeAt(i) + ((hash << 5) - hash);
    }
    const colors = ["#eff6ff", "#f0fdf4", "#fdf2f8", "#fff7ed", "#f5f3ff", "#ecfeff"];
    const textColors = ["#1e40af", "#166534", "#9d174d", "#9a3412", "#5b21b6", "#075985"];
    const colorIndex = Math.abs(hash) % colors.length;
    return (
      <div className="ipo-logo-badge" style={{ backgroundColor: colors[colorIndex], color: textColors[colorIndex] }}>
        {initials}
      </div>
    );
  };

  const handleApplyClick = (ipo, e) => {
    if (e) e.stopPropagation();
    
    // Check if already applied
    if (appliedIpos.some(app => app.name === ipo.name)) {
      alert(`You have already applied for ${ipo.name} IPO!`);
      return;
    }

    // Set defaults for form
    const priceLimit = parseFloat(ipo.priceRange.split("-").pop().replace(/[^0-9]/g, ""));
    setTargetIpo(ipo);
    setBidPrice(priceLimit);
    setBidQty(ipo.lotSize);
    setUpiId("");
    setApplyModalOpen(true);
  };

  const submitApplication = (e) => {
    e.preventDefault();
    if (!upiId.trim() || !upiId.includes("@")) {
      alert("Please enter a valid UPI ID (e.g. username@bank)");
      return;
    }

    const cost = bidQty * bidPrice;
    if (margin < cost) {
      alert("Insufficient margin balance to block funds for this application!");
      return;
    }

    // Block funds
    setMargin(prev => prev - cost);

    // Save application
    const newApp = {
      id: Date.now(),
      name: targetIpo.name,
      category: targetIpo.category,
      appliedPrice: bidPrice,
      appliedQty: bidQty,
      totalBlocked: cost,
      upiId: upiId,
      status: targetIpo.status === "Pre-apply" ? "Pre-applied (UPI Mandate Pending)" : "Applied (UPI Mandate Pending)",
      date: new Date().toLocaleDateString("en-IN", { day: "numeric", month: "short" }),
    };

    // Add to state and redirect
    setAppliedIpos(prev => [...prev, newApp]);
    setApplyModalOpen(false);
    setActiveTab("Applied");
    setSelectedIpo(null);
    alert(`Successfully submitted application for ${targetIpo.name} IPO! UPI mandate request initiated.`);
  };

  // Filters mapping
  const filteredOpen = OPEN_IPOS.filter(ipo => filterType === "All" || ipo.category === filterType);
  const filteredClosed = CLOSED_IPOS.filter(ipo => filterType === "All" || ipo.category === filterType);
  const filteredUpcoming = UPCOMING_IPOS.filter(ipo => filterType === "All" || ipo.category === filterType);

  return (
    <div className="app">
      <Navbar />

      <main className="ipo-container">
        {selectedIpo ? (
          <div className="ipo-detail-view-container">
            {/* Back Button */}
            <div className="ipo-back-button" onClick={() => setSelectedIpo(null)}>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
                <line x1="19" y1="12" x2="5" y2="12"></line>
                <polyline points="12 19 5 12 12 5"></polyline>
              </svg>
              <span>Back to IPO list</span>
            </div>

            {/* Detailed layout grid */}
            <div className="ipo-detail-layout-grid">
              {/* Left Column: Detailed content */}
              <div className="ipo-detail-left-content">
                {/* Header Row */}
                <div className="ipo-detail-header-row">
                  <div className="ipo-detail-logo-info">
                    {renderLogo(enrichedIpo.name)}
                    <div className="ipo-detail-name-meta">
                      <h2>{enrichedIpo.name} Ltd IPO</h2>
                      <span className="ipo-detail-company">{enrichedIpo.name} Ltd</span>
                    </div>
                  </div>
                  <div className="ipo-detail-header-investment">
                    <div className="ipo-detail-inv-row">
                      <span className="ipo-detail-inv-value">₹{enrichedIpo.minInv.toLocaleString("en-IN")}</span>
                      <span className="ipo-detail-inv-shares">/{enrichedIpo.minInvShares} shares</span>
                    </div>
                    <span className="ipo-detail-inv-label">Minimum investment</span>
                  </div>
                </div>

                {/* IPO Details */}
                <div className="ipo-detail-box-card">
                  <h3 className="detail-section-title">IPO details</h3>
                  <div className="ipo-details-info-grid">
                    <div className="ipo-info-item">
                      <span className="label">Minimum investment</span>
                      <span className="value">₹{enrichedIpo.minInv.toLocaleString("en-IN")}</span>
                    </div>
                    <div className="ipo-info-item">
                      <span className="label">Price range</span>
                      <span className="value">{enrichedIpo.priceRange}</span>
                    </div>
                    <div className="ipo-info-item">
                      <span className="label">Lot size</span>
                      <span className="value">{enrichedIpo.lotSize.toLocaleString("en-IN")}</span>
                    </div>
                    <div className="ipo-info-item">
                      <span className="label">Issue size</span>
                      <span className="value">{enrichedIpo.issueSize}</span>
                    </div>
                    <div className="ipo-info-item">
                      <span className="label">Face value</span>
                      <span className="value">{enrichedIpo.faceValue}</span>
                    </div>
                    <div className="ipo-info-item">
                      <span className="label">IPO document</span>
                      <span className="value text-success link-style" onClick={() => alert("Prospectus PDF loading...")}>
                        RHP PDF <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"></path><polyline points="15 3 21 3 21 9"></polyline><line x1="10" y1="14" x2="21" y2="3"></line></svg>
                      </span>
                    </div>
                  </div>
                </div>

                {/* Subscription Rate */}
                <div className="ipo-detail-box-card">
                  <h3 className="detail-section-title">Subscription rate</h3>
                  <div className="subscription-rate-table-card">
                    <div className="sub-rate-row">
                      <span>Qualified Institutional Buyers</span>
                      <strong>{enrichedIpo.qib}</strong>
                    </div>
                    <div className="sub-rate-row">
                      <span>Non-Institutional Investor</span>
                      <strong>{enrichedIpo.nii}</strong>
                    </div>
                    <div className="sub-rate-row">
                      <span>Retail Individual Investor</span>
                      <strong>{enrichedIpo.rii}</strong>
                    </div>
                    <div className="sub-rate-row total-row">
                      <span>Total</span>
                      <strong>{enrichedIpo.totalSub}</strong>
                    </div>
                  </div>
                  <div className="sub-rate-asof">As of 29 May'26, 03:02 PM</div>
                </div>

                {/* Schedule */}
                <div className="ipo-detail-box-card">
                  <h3 className="detail-section-title">Schedule</h3>
                  <div className="ipo-schedule-timeline">
                    <div className="timeline-steps">
                      <div className="timeline-step completed">
                        <div className="step-circle">
                          <svg viewBox="0 0 24 24" width="10" height="10" fill="none" stroke="currentColor" strokeWidth="3">
                            <polyline points="20 6 9 17 4 12"></polyline>
                          </svg>
                        </div>
                        <span className="step-date">{enrichedIpo.openDate}</span>
                        <span className="step-label">IPO open date</span>
                      </div>
                      <div className="timeline-step active">
                        <div className="step-circle">
                          <div className="inner-dot"></div>
                        </div>
                        <span className="step-date">{enrichedIpo.closingDate}</span>
                        <span className="step-label">IPO close date</span>
                      </div>
                      <div className="timeline-step upcoming">
                        <div className="step-circle"></div>
                        <span className="step-date">{enrichedIpo.allotmentDate}</span>
                        <span className="step-label">Allotment date</span>
                      </div>
                      <div className="timeline-step upcoming">
                        <div className="step-circle"></div>
                        <span className="step-date">{enrichedIpo.unblockDate}</span>
                        <span className="step-label">
                          Funds unblock or debit 
                          <span className="info-icon-badge" title="Mandate funds will be unblocked if allotment fails, or debited if alloted">i</span>
                        </span>
                      </div>
                      <div className="timeline-step upcoming">
                        <div className="step-circle"></div>
                        <span className="step-date">{enrichedIpo.listingDate}</span>
                        <span className="step-label">Tentative listing date</span>
                      </div>
                    </div>
                  </div>
                </div>

                {/* About */}
                <div className="ipo-detail-box-card">
                  <h3 className="detail-section-title">About</h3>
                  <p className="ipo-about-desc">
                    {enrichedIpo.aboutText}
                    <span className="read-more-link" onClick={() => alert("Detailed prospectus about section contains full information.")}>...Read more</span>
                  </p>
                  <div className="ipo-about-meta-grid">
                    <div className="meta-item">
                      <span className="label">Founded in</span>
                      <span className="val">{enrichedIpo.founded}</span>
                    </div>
                    <div className="meta-item">
                      <span className="label">MD/CEO</span>
                      <span className="val">{enrichedIpo.ceo}</span>
                    </div>
                    <div className="meta-item">
                      <span className="label">Parent organisation</span>
                      <span className="val">{enrichedIpo.parentOrg}</span>
                    </div>
                  </div>
                </div>

                {/* Financials */}
                <div className="ipo-detail-box-card">
                  <h3 className="detail-section-title">{enrichedIpo.name} Financials</h3>
                  <div className="financial-tabs">
                    {["Revenue", "Total Assets", "Profit"].map(tab => (
                      <button 
                        key={tab} 
                        className={`financial-tab-btn ${financialTab === tab ? "active" : ""}`}
                        type="button"
                        onClick={() => setFinancialTab(tab)}
                      >
                        {tab}
                      </button>
                    ))}
                  </div>
                  <div className="financial-chart-card">
                    <span className="chart-subtitle">All values are in ₹ Cr</span>
                    <div className="bar-chart-container">
                      {enrichedIpo.financials[financialTab].map((val, index) => {
                        const maxVal = Math.max(...enrichedIpo.financials[financialTab]);
                        const percentHeight = maxVal > 0 ? (val / maxVal) * 80 : 0;
                        return (
                          <div className="chart-bar-wrapper" key={index}>
                            <span className="bar-value">{val}</span>
                            <div className="chart-bar" style={{ height: `${percentHeight}%` }}></div>
                            <span className="bar-label">{enrichedIpo.financials.years[index]}</span>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>

                {/* Application Details */}
                <div className="ipo-detail-box-card">
                  <h3 className="detail-section-title">Application details</h3>
                  <p className="app-details-desc">For {enrichedIpo.name} IPO, eligible investors can apply as Individual investor.</p>
                  <div className="app-details-table-card">
                    <table className="app-details-table">
                      <thead>
                        <tr>
                          <th>Apply as</th>
                          <th>Price band</th>
                          <th>Apply range</th>
                          <th>Lot size</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr>
                          <td>Individual investor</td>
                          <td>{enrichedIpo.priceRange}</td>
                          <td>₹2 - ₹5 Lakhs</td>
                          <td>{enrichedIpo.lotSize}</td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>

              {/* RIGHT SIDE: STICKY CONFIRM PANEL */}
              <div className="ipo-detail-right-sidebar">
                <div className="sticky-apply-panel">
                  <div className="apply-panel-header">
                    <h4>{enrichedIpo.name} Ltd</h4>
                  </div>
                  
                  {/* Warning message card */}
                  {enrichedIpo.category === "SME" && (
                    <div className="sme-warning-card">
                      {renderWarningIcon(true)}
                      <h5>SME IPOs can be risky</h5>
                      <p>Companies launching SME IPOs offer limited information, experience low trading volumes, face high price volatility, focus on small markets and more regulatory scrutiny</p>
                    </div>
                  )}

                  {/* Warning card for Mainboard is also good to have */}
                  {enrichedIpo.category !== "SME" && (
                    <div className="sme-warning-card mainboard-info">
                      {renderWarningIcon(false)}
                      <h5>Mainboard IPO Information</h5>
                      <p>Mainboard IPOs are registered with SEBI and listed on major stock exchanges (NSE and BSE) with standard disclosures.</p>
                    </div>
                  )}

                  {/* Apply action button */}
                  {appliedIpos.some(app => app.name === enrichedIpo.name) ? (
                    <button className="btn-confirm-apply applied-disabled" disabled type="button">
                      Applied
                    </button>
                  ) : (
                    <button 
                      className="btn-confirm-apply"
                      type="button"
                      onClick={(e) => handleApplyClick(enrichedIpo, e)}
                    >
                      Confirm and apply
                    </button>
                  )}
                </div>
              </div>
            </div>
          </div>
        ) : (
          <>
            <h1 className="ipo-title">{activeTab === "Closed" ? "Closed - IPOs" : activeTab === "Upcoming" ? "Upcoming - IPOs" : "IPO Dashboard"}</h1>
            <div className="ipo-tabs">
              {["Open", "Closed", "Upcoming", "Applied"].map((tab) => (
                <button
                  key={tab}
                  className={`ipo-tab-btn ${activeTab === tab ? "active" : ""}`}
                  onClick={() => {
                    setActiveTab(tab);
                    setSelectedIpo(null);
                  }}
                >
                  {tab}
                </button>
              ))}
            </div>

            {activeTab !== "Applied" && (
              <div className="ipo-filter-row">
                <span className="filter-label">IPO type:</span>
                <select
                  className="ipo-filter-select"
                  value={filterType}
                  onChange={(e) => {
                    setFilterType(e.target.value);
                    setSelectedIpo(null);
                  }}
                >
                  <option value="All">All</option>
                  <option value="Mainboard">Mainboard</option>
                  <option value="SME">SME</option>
                </select>
              </div>
            )}

            <div className="ipo-layout-grid full-width">
              {/* LEFT SIDE: LISTS */}
              <div className="ipo-list-side">
                {activeTab === "Open" && (
                  <div className="ipo-table-card">
                    <table className="ipo-table">
                      <thead>
                        <tr>
                          <th>Company</th>
                          <th>Closing date</th>
                          <th>Overall subscription</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filteredOpen.map((ipo) => (
                          <tr 
                            key={ipo.id} 
                            className={`ipo-row ${selectedIpo?.id === ipo.id ? "selected" : ""}`}
                            onClick={() => setSelectedIpo(ipo)}
                          >
                            <td>
                              <div className="ipo-company-cell">
                                {renderLogo(ipo.name)}
                                <div className="ipo-names">
                                  <span className="ipo-tag">{ipo.category}</span>
                                  <span className="ipo-name">{ipo.name}</span>
                                </div>
                              </div>
                            </td>
                            <td>{ipo.closingDate}</td>
                            <td>{ipo.subscription}</td>
                            <td>
                              <button 
                                className={`btn-ipo-apply ${ipo.status === "Pre-apply" ? "pre" : ""}`}
                                onClick={(e) => handleApplyClick(ipo, e)}
                              >
                                {ipo.status}
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}

                {activeTab === "Closed" && (
                  <div className="ipo-table-card">
                    <table className="ipo-table">
                      <thead>
                        <tr>
                          <th>Company</th>
                          <th>Listing date</th>
                          <th>Listing returns</th>
                          <th>Overall Subscription</th>
                          <th>Allotment Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filteredClosed.map((ipo) => (
                          <tr 
                            key={ipo.id} 
                            className={`ipo-row ${selectedIpo?.id === ipo.id ? "selected" : ""}`}
                            onClick={() => setSelectedIpo(ipo)}
                          >
                            <td>
                              <div className="ipo-company-cell">
                                {renderLogo(ipo.name)}
                                <div className="ipo-names">
                                  <span className="ipo-tag">{ipo.category}</span>
                                  <span className="ipo-name">{ipo.name}</span>
                                </div>
                              </div>
                            </td>
                            <td>{ipo.listingDate}</td>
                            <td className={ipo.returns.startsWith("+") ? "text-success" : ipo.returns.startsWith("-") ? "text-danger" : ""}>
                              {ipo.returns}
                            </td>
                            <td>{ipo.subscription}</td>
                            <td>
                              <span 
                                className="allotment-link"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  alert(`Checking allotment status for ${ipo.name}. Status: No allotment found.`);
                                }}
                              >
                                Check allotment status ↗
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}

                {activeTab === "Upcoming" && (
                  <div className="ipo-table-card">
                    <table className="ipo-table">
                      <thead>
                        <tr>
                          <th>Company</th>
                          <th>Opening date</th>
                          <th>IPO Doc</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filteredUpcoming.map((ipo) => (
                          <tr 
                            key={ipo.id} 
                            className={`ipo-row ${selectedIpo?.id === ipo.id ? "selected" : ""}`}
                            onClick={() => setSelectedIpo(ipo)}
                          >
                            <td>
                              <div className="ipo-company-cell">
                                {renderLogo(ipo.name)}
                                <div className="ipo-names">
                                  <span className="ipo-tag">{ipo.category}</span>
                                  <span className="ipo-name">{ipo.name}</span>
                                </div>
                              </div>
                            </td>
                            <td>{ipo.openingDate}</td>
                            <td>
                              <span 
                                className="doc-link"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  alert(`Opening red herring prospectus doc for ${ipo.name}.`);
                                }}
                              >
                                IPO Doc ↗
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}

                {activeTab === "Applied" && (
                  <div className="applied-tab-container">
                    {appliedIpos.length === 0 ? (
                      <div className="applied-empty-state">
                        <div className="empty-illustration">🔭</div>
                        <h3>Currently, you have no active applications</h3>
                        <button className="btn-explore-open-ipos" onClick={() => setActiveTab("Open")}>
                          Explore Open IPOs
                        </button>
                      </div>
                    ) : (
                      <div className="ipo-table-card">
                        <table className="ipo-table">
                          <thead>
                            <tr>
                              <th>Company</th>
                              <th>Application Details</th>
                              <th>Blocked Amount</th>
                              <th>Status</th>
                            </tr>
                          </thead>
                          <tbody>
                            {appliedIpos.map((app) => (
                              <tr key={app.id} className="ipo-row no-select">
                                <td>
                                  <div className="ipo-company-cell">
                                    {renderLogo(app.name)}
                                    <div className="ipo-names">
                                      <span className="ipo-tag">{app.category}</span>
                                      <span className="ipo-name">{app.name}</span>
                                    </div>
                                  </div>
                                </td>
                                <td>
                                  <div style={{ display: "flex", flexDirection: "column", gap: "2px" }}>
                                    <span style={{ fontWeight: 600, fontSize: "0.85rem" }}>{app.appliedQty} Shares @ ₹{app.appliedPrice}</span>
                                    <span style={{ fontSize: "0.72rem", color: "#64748b" }}>UPI: {app.upiId}</span>
                                  </div>
                                </td>
                                <td>₹{app.totalBlocked.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</td>
                                <td className="text-warning" style={{ fontWeight: 700, fontSize: "0.82rem" }}>
                                  {app.status}
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          </>
        )}
      </main>

      {/* ===== APPLY MODAL DIALOG ===== */}
      {applyModalOpen && targetIpo && (
        <div className="ipo-modal-overlay" onClick={() => setApplyModalOpen(false)}>
          <div className="ipo-modal-container" onClick={(e) => e.stopPropagation()}>
            <header className="ipo-modal-header">
              <div className="modal-title-box">
                <span className="modal-category">{targetIpo.category} IPO</span>
                <h2>Apply for {targetIpo.name}</h2>
              </div>
              <button className="ipo-modal-close" onClick={() => setApplyModalOpen(false)}>×</button>
            </header>

            <form className="ipo-modal-form" onSubmit={submitApplication}>
              <div className="form-summary-row">
                <div className="summary-col">
                  <span className="label">Lot Size</span>
                  <span className="val">{targetIpo.lotSize} Shares</span>
                </div>
                <div className="summary-col">
                  <span className="label">Cut-off Price</span>
                  <span className="val">₹{bidPrice}</span>
                </div>
              </div>

              <div className="ipo-form-field">
                <label htmlFor="upiId">Enter UPI ID</label>
                <input
                  id="upiId"
                  type="text"
                  className="ipo-form-input"
                  placeholder="e.g. username@okaxis"
                  required
                  value={upiId}
                  onChange={(e) => setUpiId(e.target.value)}
                />
                <p className="field-help">Funds will be blocked in this UPI account for allotment</p>
              </div>

              <div className="block-funds-summary">
                <span className="label">Amount to be blocked</span>
                <span className="amount">₹{(bidQty * bidPrice).toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
              </div>

              <button type="submit" className="btn-ipo-submit">
                Submit Application
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default IpoDashboard;
