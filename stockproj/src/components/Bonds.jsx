import React, { useState, useEffect } from "react";
import Navbar from "./Navbar";
import "./Bonds.css";

const POPULAR_BONDS = [
  {
    id: "p1",
    company: "Akara Capital Advisors",
    maturity: "Jan '27",
    interest: "14.90%",
    tenure: "7 months",
    rating: "BBB",
    ratingColor: "orange",
    logoText: "AC",
    logoBg: "linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)",
  },
  {
    id: "p2",
    company: "Keertana Finserv",
    maturity: "Oct '27",
    interest: "13.70%",
    tenure: "16 months",
    rating: "BBB+",
    ratingColor: "orange",
    logoText: "KF",
    logoBg: "linear-gradient(135deg, #f6d365 0%, #fda085 100%)",
  },
  {
    id: "p3",
    company: "Oxyzo Financial Services",
    maturity: "Mar '27",
    interest: "9.65%",
    tenure: "9 months",
    rating: "A+",
    ratingColor: "green",
    logoText: "OF",
    logoBg: "linear-gradient(135deg, #5ee7df 0%, #b490ca 100%)",
  },
  {
    id: "p4",
    company: "IIFL Samasta Finance",
    maturity: "Jun '27",
    interest: "10.70%",
    tenure: "12 months",
    rating: "AA-",
    ratingColor: "green",
    logoText: "IS",
    logoBg: "linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%)",
  },
  {
    id: "p5",
    company: "Krazybee Services",
    maturity: "Mar '27",
    interest: "10.75%",
    tenure: "9 months",
    rating: "A",
    ratingColor: "green",
    logoText: "KS",
    logoBg: "linear-gradient(135deg, #d4fc79 0%, #96e6a1 100%)",
  },
  {
    id: "p6",
    company: "Navi Finserv",
    maturity: "Mar '27",
    interest: "10.50%",
    tenure: "9 months",
    rating: "A",
    ratingColor: "green",
    logoText: "NF",
    logoBg: "linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%)",
  },
  {
    id: "p7",
    company: "Muthoot Mini Revenue",
    maturity: "Dec '27",
    interest: "11.20%",
    tenure: "18 months",
    rating: "BBB",
    ratingColor: "orange",
    logoText: "MM",
    logoBg: "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
  },
  {
    id: "p8",
    company: "InCred Financial Services",
    maturity: "May '27",
    interest: "10.10%",
    tenure: "12 months",
    rating: "A+",
    ratingColor: "green",
    logoText: "IF",
    logoBg: "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
  },
];

const OPEN_BONDS = [
  {
    id: "o1",
    company: "Muthoot Mercantile Limited Jun '28",
    closes: "Closes on 11 Jun",
    interest: "11.36%",
    tenure: "24 months",
    rating: "BBB+",
    ratingColor: "orange",
    payout: "Cumulative",
    faceValue: 1000,
    minUnits: 10,
    logoText: "MM",
    logoBg: "#b91c1c",
  },
  {
    id: "o2",
    company: "Muthoot Mercantile Limited Jul '27",
    closes: "Closes on 11 Jun",
    interest: "10.94%",
    tenure: "13 months",
    rating: "BBB+",
    ratingColor: "orange",
    payout: "Cumulative",
    faceValue: 1000,
    minUnits: 10,
    logoText: "MM",
    logoBg: "#b91c1c",
  },
  {
    id: "o3",
    company: "Muthoot Mercantile Limited Jun '28",
    closes: "Closes on 11 Jun",
    interest: "10.75%",
    tenure: "24 months",
    rating: "BBB+",
    ratingColor: "orange",
    payout: "Monthly",
    faceValue: 1000,
    minUnits: 10,
    logoText: "MM",
    logoBg: "#b91c1c",
  },
  {
    id: "o4",
    company: "Muthoot Mercantile Limited Jul '27",
    closes: "Closes on 11 Jun",
    interest: "10.50%",
    tenure: "13 months",
    rating: "BBB+",
    ratingColor: "orange",
    payout: "Monthly",
    faceValue: 1000,
    minUnits: 10,
    logoText: "MM",
    logoBg: "#b91c1c",
  },
  {
    id: "o5",
    company: "Muthoot Mercantile Limited Jun '29",
    closes: "Closes on 11 Jun",
    interest: "11.60%",
    tenure: "36 months",
    rating: "BBB+",
    ratingColor: "orange",
    payout: "Cumulative",
    faceValue: 1000,
    minUnits: 10,
    logoText: "MM",
    logoBg: "#b91c1c",
  },
  {
    id: "o6",
    company: "Muthoot Mercantile Limited Jun '29",
    closes: "Closes on 11 Jun",
    interest: "11.00%",
    tenure: "36 months",
    rating: "BBB+",
    ratingColor: "orange",
    payout: "Monthly",
    faceValue: 1000,
    minUnits: 10,
    logoText: "MM",
    logoBg: "#b91c1c",
  },
];

const CLOSED_BONDS = [
  {
    id: "c1",
    company: "Navi Finserv Limited Sep '26",
    interest: "10.15%",
    tenure: "12 months",
    rating: "A",
    ratingColor: "green",
    payout: "Monthly",
    logoText: "NF",
    logoBg: "#0f766e",
    faceValue: 1000,
  },
  {
    id: "c2",
    company: "IIFL Samasta Finance Mar '26",
    interest: "10.30%",
    tenure: "18 months",
    rating: "AA-",
    ratingColor: "green",
    payout: "Cumulative",
    logoText: "IS",
    logoBg: "#1e3a8a",
    faceValue: 1000,
  },
  {
    id: "c3",
    company: "Krazybee Services Limited Dec '25",
    interest: "10.45%",
    tenure: "15 months",
    rating: "A",
    ratingColor: "green",
    payout: "Cumulative",
    logoText: "KS",
    logoBg: "#065f46",
    faceValue: 1000,
  },
];

const FAQS = [
  {
    q: "What are Bonds?",
    a: "Bonds are a way of lending money to a company. In return, the company pays you interest regularly and repays your money on maturity.",
  },
  {
    q: "What types of bonds can I invest in on RiseUp?",
    a: "• **Bond IPOs**: Newly issued bonds in the primary market.\n• **Listed Bonds**: Bonds already trading in the secondary market.",
  },
  {
    q: "How do I invest in bonds on RiseUp?",
    a: "Select the bond you want, review details like interest returns and maturity tenure, enter your investment quantity, and complete the payment using your margin balance.",
  },
  {
    q: "What is the minimum amount required to invest?",
    a: "The minimum investment amount depends on the specific bond. You can check this on the bond details page (typically around ₹10,000 for corporate bonds or ₹1,00,000 for IPOs).",
  },
  {
    q: "Is my money safe in bonds?",
    a: "Bonds are generally less risky than stocks, but they are not risk-free. There is a possibility that the company may delay or fail to repay principal/interest (default risk). Checking the credit rating is crucial.",
  },
  {
    q: "What does a bond's credit rating mean?",
    a: "A credit rating (by agencies like CRISIL, ICRA, etc.) shows the company's ability to repay its debt. Higher ratings (AAA, AA, A) indicate lower default risk, while lower ratings (BBB, BB, C) indicate higher risk but often offer higher interest rates.",
  },
  {
    q: "What is the difference between interest rate and YTM?",
    a: "• **Interest rate (Coupon rate)** is the fixed annual percentage the company pays on the bond's face value. This does not change.\n• **YTM (Yield to Maturity)** shows the total expected annual return if you hold the bond till maturity. It considers the purchase price, interest received, and maturity value.",
  },
];

// Helper to Enrich Bond Details with Detailed Specs
const getEnrichedBondDetails = (bond) => {
  if (!bond) return null;
  
  const defaultDetails = {
    series: "Series 4",
    closesDate: "Closes on 11 Jun",
    ipoOpenDate: "29 May, 2026",
    ipoCloseDate: "11 Jun, 2026",
    allotmentDate: "15 Jun, 2026",
    listingDate: "16 Jun, 2026",
    ipoSize: "₹75.00 Crores",
    instrumentNature: "Secured redeemable non-convertible debentures (NCD)",
    placementType: "Public Issue",
    seniority: "Senior Secured",
    trustee: "Mitcon Credentia Trusteeship Services Ltd.",
    aboutText: `${bond.company} is a premier financial solutions provider registered as an NBFC with the Reserve Bank of India (RBI). The company delivers high-quality financial loan offerings across the retail space. It prioritizes capital preservation, high liquidity cushions, and asset-backed debt security structures to offer maximum safety parameters.`,
    pros: [
      "Higher yields than standard bank deposits",
      "Regular interest payout options (monthly or cumulative)",
      "Senior debt backing (higher claim on company assets in liquidation)",
    ],
    cons: [
      "Low secondary market trading volumes (limited exit liquidity)",
      "Vulnerable to long-term credit rating downgrades",
    ],
  };

  // Specific overrides based on company name
  if (bond.company.includes("Muthoot")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 4",
      ipoSize: "₹75.00 Crores",
      aboutText: "Muthoot Mercantile Limited is a non-deposit-taking non-banking financial company - middle layer (NBFC-ML) registered with the Reserve Bank of India (RBI) under Section 45-IA of the RBI Act, 1934. The company primarily provides gold loan services, personal loans, and business loans to underbanked retail populations, backed by solid collateral assets. The company's NCD is secured, offering high security to bondholders.",
    };
  } else if (bond.company.includes("Akara")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 1",
      ipoSize: "₹35.00 Crores",
      aboutText: "Akara Capital Advisors (operating under Stashfin brand) is a digital lending platform and tech-led NBFC providing short-term loans, credit lines, and personal finances. The company uses advanced credit underwriting models to serve small businesses and salaried professionals.",
    };
  } else if (bond.company.includes("Keertana")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 2",
      ipoSize: "₹50.00 Crores",
      aboutText: "Keertana Finserv Limited is an NBFC focused on women entrepreneur loans, microloans, gold loans, and enterprise loans. It aims to empower retail micro-businesses in rural areas and small towns by offering affordable credit.",
    };
  } else if (bond.company.includes("Oxyzo")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 3",
      ipoSize: "₹150.00 Crores",
      aboutText: "Oxyzo Financial Services is a technology-enabled SME financing platform offering purchase finance, cash flow loans, and structured debt to businesses in manufacturing, infrastructure, and supply chains. Backed by marquee investors, it holds a strong credit profile.",
    };
  } else if (bond.company.includes("IIFL")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 5",
      ipoSize: "₹250.00 Crores",
      aboutText: "IIFL Samasta Finance Limited is a leading microfinance institution (MFI) in India. It is a subsidiary of IIFL Finance Limited and offers micro-enterprises loans, dairy cattle loans, and gold loans to rural and semi-urban populations.",
    };
  } else if (bond.company.includes("Krazybee")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 1",
      ipoSize: "₹100.00 Crores",
      aboutText: "KrazyBee Services Private Limited is the NBFC arm of KreditBee, one of India's largest digital consumer credit platforms. It offers instant consumer loans, salary advances, and e-commerce financing to young professionals.",
    };
  } else if (bond.company.includes("Navi")) {
    return {
      ...bond,
      ...defaultDetails,
      series: "Series 2",
      ipoSize: "₹300.00 Crores",
      aboutText: "Navi Finserv Limited is a technology-driven NBFC providing digital personal loans, home loans, and microfinance loans. Co-founded by Sachin Bansal, it focuses on customer-centric financial services via an integrated app-based model.",
    };
  }

  return {
    ...bond,
    ...defaultDetails,
  };
};

const getCalculatedReturns = (faceValue, quantity, interestStr, tenureStr, payout) => {
  const invested = faceValue * quantity;
  const rate = parseFloat(interestStr) / 100;
  let years = 1;
  if (tenureStr.includes("month")) {
    years = parseFloat(tenureStr) / 12;
  } else if (tenureStr.includes("y") || tenureStr.includes("Y")) {
    years = parseFloat(tenureStr);
  }
  
  let total = invested;
  if (payout === "Cumulative") {
    total = invested * Math.pow(1 + rate, years);
  } else {
    // Simple Interest payouts over years
    total = invested * (1 + rate * years);
  }
  return {
    invested,
    returns: Math.round(total),
    interestGain: Math.round(total) - invested,
  };
};

function Bonds() {
  const [activeTab, setActiveTab] = useState("Open");
  const [expandedFaq, setExpandedFaq] = useState(null);
  const [isSeeMoreOpen, setIsSeeMoreOpen] = useState(false);
  
  // Margin and Applications State
  const [margin, setMargin] = useState(() => {
    return parseFloat(localStorage.getItem("riseup_margin") || "1000000.0");
  });
  
  const [appliedBonds, setAppliedBonds] = useState(() => {
    return JSON.parse(localStorage.getItem("riseup_applied_bonds") || "[]");
  });

  // Modal / Selection State
  const [isApplyModalOpen, setIsApplyModalOpen] = useState(false);
  const [selectedBond, setSelectedBond] = useState(null);
  const [upiId, setUpiId] = useState("");
  const [quantity, setQuantity] = useState(1);

  // Sub-page Bond Detail View State
  const [selectedBondDetails, setSelectedBondDetails] = useState(null);
  const [calcUnits, setCalcUnits] = useState(10);

  // Sync state to LocalStorage
  useEffect(() => {
    localStorage.setItem("riseup_margin", margin.toString());
  }, [margin]);

  useEffect(() => {
    localStorage.setItem("riseup_applied_bonds", JSON.stringify(appliedBonds));
  }, [appliedBonds]);

  // Adjust calculator units range based on bond details faceValue
  useEffect(() => {
    if (selectedBondDetails) {
      setCalcUnits(selectedBondDetails.faceValue === 1000 ? 10 : 1);
    }
  }, [selectedBondDetails]);

  const handleFaqToggle = (index) => {
    setExpandedFaq(expandedFaq === index ? null : index);
  };

  const openApplyModal = (bond) => {
    if (appliedBonds.some((app) => app.company === bond.company)) {
      alert(`You have already applied for the ${bond.company} bond.`);
      return;
    }
    setSelectedBond(bond);
    setQuantity(bond.faceValue === 1000 ? 10 : 1);
    setUpiId("");
    setIsApplyModalOpen(true);
  };

  const handleDetailApplyClick = () => {
    if (appliedBonds.some((app) => app.company === selectedBondDetails.company)) {
      alert(`You have already applied for the ${selectedBondDetails.company} bond.`);
      return;
    }
    setSelectedBond(selectedBondDetails);
    setQuantity(calcUnits);
    setUpiId("");
    setIsApplyModalOpen(true);
  };

  const handleApplySubmit = (e) => {
    e.preventDefault();

    if (!upiId.trim() || !upiId.includes("@")) {
      alert("Please enter a valid UPI ID (e.g. user@bank)");
      return;
    }

    const totalCost = selectedBond.faceValue * quantity;
    if (margin < totalCost) {
      alert("Insufficient margin balance to complete this bond application.");
      return;
    }

    // Deduct margin
    setMargin((prev) => prev - totalCost);

    // Save Application
    const newApplication = {
      id: Date.now(),
      company: selectedBond.company,
      interest: selectedBond.interest,
      tenure: selectedBond.tenure,
      rating: selectedBond.rating,
      ratingColor: selectedBond.ratingColor,
      payout: selectedBond.payout,
      quantity: quantity,
      totalBlocked: totalCost,
      upiId: upiId,
      date: new Date().toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric",
      }),
      status: "Applied (UPI Mandate Initiated)",
    };

    setAppliedBonds((prev) => [newApplication, ...prev]);
    setIsApplyModalOpen(false);
    setSelectedBondDetails(null); // Return to list view
    setActiveTab("Applied");
    alert(`Successfully applied for ${selectedBond.company}! ₹${totalCost.toLocaleString("en-IN")} has been blocked from your margin.`);
  };

  const renderRatingDot = (color) => {
    const colorCode = color === "green" ? "#10b981" : "#f59e0b";
    return (
      <span
        style={{
          display: "inline-block",
          width: "8px",
          height: "8px",
          borderRadius: "50%",
          backgroundColor: colorCode,
          marginLeft: "6px",
        }}
      />
    );
  };

  // Render detail view layout helper
  const renderDetailView = () => {
    const enriched = getEnrichedBondDetails(selectedBondDetails);
    const calc = getCalculatedReturns(
      enriched.faceValue,
      calcUnits,
      enriched.interest,
      enriched.tenure,
      enriched.payout
    );

    return (
      <div className="bond-detail-view">
        {/* Back Button */}
        <div
          className="detail-back-header"
          onClick={() => setSelectedBondDetails(null)}
        >
          <svg
            width="18"
            height="18"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2.5"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <line x1="19" y1="12" x2="5" y2="12"></line>
            <polyline points="12 19 5 12 12 5"></polyline>
          </svg>
          <span>Back to Bonds</span>
        </div>

        {/* Two-Column Layout */}
        <div className="bond-detail-layout">
          
          {/* Left Scrollable Column */}
          <div className="bond-detail-left">
            
            {/* Main Info Card */}
            <div className="detail-info-card">
              <div className="detail-info-header">
                <div
                  className="table-logo"
                  style={{
                    backgroundColor: enriched.logoBg,
                    background: enriched.logoBg,
                    width: "48px",
                    height: "48px",
                    fontSize: "1.2rem",
                  }}
                >
                  {enriched.logoText}
                </div>
                <div className="detail-info-title">
                  <h2>{enriched.company}</h2>
                  <p>
                    {enriched.closesDate} &middot; {enriched.series}
                  </p>
                </div>
              </div>

              <div className="detail-info-metrics">
                <div className="metric-box">
                  <span className="lbl">Interest</span>
                  <span className="val">{enriched.interest}</span>
                </div>
                <div className="metric-box">
                  <span className="lbl">Tenure</span>
                  <span className="val">{enriched.tenure}</span>
                </div>
                <div className="metric-box">
                  <span className="lbl">Interest payout</span>
                  <span className="val">{enriched.payout}</span>
                </div>
              </div>
              <p className="detail-info-footnote">
                Interest rates, tenure, and payout vary by series
              </p>
            </div>

            {/* Bonds IPO Details */}
            <div className="detail-info-card">
              <h3 className="detail-card-title">Bonds IPO details</h3>
              <div className="detail-ipo-grid">
                <div>
                  <span className="lbl">IPO opening date</span>
                  <span className="val">{enriched.ipoOpenDate}</span>
                </div>
                <div>
                  <span className="lbl">IPO closing date</span>
                  <span className="val">{enriched.ipoCloseDate}</span>
                </div>
                <div>
                  <span className="lbl">Allotment date</span>
                  <span className="val">{enriched.allotmentDate}</span>
                </div>
                <div>
                  <span className="lbl">Listing date</span>
                  <span className="val">{enriched.listingDate}</span>
                </div>
                <div>
                  <span className="lbl">Face value</span>
                  <span className="val">
                    ₹{enriched.faceValue.toLocaleString("en-IN")}.00/unit
                  </span>
                </div>
                <div>
                  <span className="lbl">Minimum investment</span>
                  <span className="val">
                    ₹{(enriched.faceValue * enriched.minUnits).toLocaleString("en-IN")}.00
                  </span>
                </div>
                <div>
                  <span className="lbl">IPO size</span>
                  <span className="val">{enriched.ipoSize}</span>
                </div>
                <div>
                  <span className="lbl">IPO document</span>
                  <span
                    className="val text-success link-style"
                    onClick={() => alert("Prospectus PDF loading...")}
                  >
                    Prospectus{" "}
                    <svg
                      width="12"
                      height="12"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="2.5"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    >
                      <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"></path>
                      <polyline points="15 3 21 3 21 9"></polyline>
                      <line x1="10" y1="14" x2="21" y2="3"></line>
                    </svg>
                  </span>
                </div>
              </div>
            </div>

            {/* Rating & Payout Calculation Card Row */}
            <div className="detail-row">
              {/* Rating Card */}
              <div className="detail-info-card half-card">
                <h3 className="detail-card-title">Rating</h3>
                <div className="gauge-container">
                  <svg width="160" height="90" viewBox="0 0 160 90">
                    {/* Background Arc */}
                    <path
                      d="M15,80 A65,65 0 0,1 145,80"
                      fill="none"
                      stroke="#f1f5f9"
                      strokeWidth="12"
                      strokeLinecap="round"
                    />
                    {/* Foreground Arc */}
                    <path
                      d="M15,80 A65,65 0 0,1 145,80"
                      fill="none"
                      stroke={enriched.ratingColor === "green" ? "#10b981" : "#f59e0b"}
                      strokeWidth="12"
                      strokeLinecap="round"
                      strokeDasharray="204"
                      strokeDashoffset={enriched.ratingColor === "green" ? "40" : "90"}
                    />
                  </svg>
                  <div className="gauge-rating-value">{enriched.rating}</div>
                </div>
                <div className="gauge-footer">
                  <span className="gauge-help-text">What does rating mean?</span>
                  <button
                    type="button"
                    className="btn-gauge-learn"
                    onClick={() =>
                      alert(
                        `A credit rating of ${enriched.rating} indicates ${
                          enriched.ratingColor === "green"
                            ? "high safety with relatively low credit risk"
                            : "moderate safety with moderate credit risk"
                        }. It is issued by SEBI-registered rating agencies like CRISIL/ICRA.`
                      )
                    }
                  >
                    Learn more
                  </button>
                </div>
              </div>

              {/* Payout Calculator Card */}
              <div className="detail-info-card half-card">
                <h3 className="detail-card-title">Calculate your payout</h3>
                <div className="calc-unit-display">
                  <span className="lbl">Units</span>
                  <span className="val">{calcUnits}</span>
                </div>
                <div className="calc-slider-container">
                  <input
                    type="range"
                    min={enriched.faceValue === 1000 ? 10 : 1}
                    max={enriched.faceValue === 1000 ? 200 : 50}
                    step={enriched.faceValue === 1000 ? 10 : 1}
                    value={calcUnits}
                    onChange={(e) =>
                      setCalcUnits(parseInt(e.target.value) || (enriched.faceValue === 1000 ? 10 : 1))
                    }
                    className="calc-range-slider"
                  />
                </div>
                <div className="calc-money-flow">
                  <div className="flow-box">
                    <span className="lbl">You invest</span>
                    <span className="val">₹{calc.invested.toLocaleString("en-IN")}</span>
                  </div>
                  <div className="flow-box text-right">
                    <span className="lbl">You get</span>
                    <span className="val success-text">₹{calc.returns.toLocaleString("en-IN")}</span>
                  </div>
                </div>
                <div className="calc-footer">
                  <span className="calc-desc">
                    You'll receive {enriched.payout === "Cumulative" ? "a cumulative" : "a monthly"}{" "}
                    interest of <strong>₹{calc.interestGain.toLocaleString("en-IN")}</strong>
                  </span>
                  <button
                    type="button"
                    className="btn-calc-payout"
                    onClick={() =>
                      alert(
                        `Detailed payout schedule:\nInvestment: ₹${calc.invested.toLocaleString(
                          "en-IN"
                        )}\nInterest rate: ${enriched.interest} p.a.\nTenure: ${
                          enriched.tenure
                        }\nPayout: ${enriched.payout}\nTotal Returns: ₹${calc.returns.toLocaleString(
                          "en-IN"
                        )}`
                      )
                    }
                  >
                    View payout
                  </button>
                </div>
              </div>
            </div>

            {/* About & Pros/Cons */}
            <div className="detail-info-card">
              <h3 className="detail-card-title">About</h3>
              <p className="detail-about-text">{enriched.aboutText}</p>

              <h4 className="detail-list-title">Pros and Cons</h4>
              <div className="pros-cons-container">
                <div className="pros-column">
                  <h5>Pros</h5>
                  <ul>
                    {enriched.pros.map((pro, i) => (
                      <li key={i} className="pro-item">
                        {pro}
                      </li>
                    ))}
                  </ul>
                </div>
                <div className="cons-column">
                  <h5>Cons</h5>
                  <ul>
                    {enriched.cons.map((con, i) => (
                      <li key={i} className="con-item">
                        {con}
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>

            {/* Other Details Spec Table */}
            <div className="detail-info-card">
              <h3 className="detail-card-title">Other details</h3>
              <div className="detail-specs-grid">
                <div className="spec-box">
                  <span className="lbl">Nature of instrument</span>
                  <span className="val truncate-text" title={enriched.instrumentNature}>
                    {enriched.instrumentNature}
                  </span>
                </div>
                <div className="spec-box">
                  <span className="lbl">Yield</span>
                  <span className="val">{enriched.interest}</span>
                </div>
                <div className="spec-box">
                  <span className="lbl">Placement type</span>
                  <span className="val">{enriched.placementType}</span>
                </div>
                <div className="spec-box">
                  <span className="lbl">Coupon type</span>
                  <span className="val">--</span>
                </div>
                <div className="spec-box">
                  <span className="lbl">Seniority</span>
                  <span className="val">{enriched.seniority}</span>
                </div>
                <div className="spec-box">
                  <span className="lbl">Name of debenture trustee</span>
                  <span className="val truncate-text" title={enriched.trustee}>
                    {enriched.trustee}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Right Static Sticky Sidebar Column */}
          <div className="bond-detail-right">
            <div className="sticky-order-card">
              <div className="order-header">
                <span className="order-series">{enriched.series} &rsaquo;</span>
                <span className="order-price">
                  Price: ₹{enriched.faceValue.toLocaleString("en-IN")}/qty
                </span>
              </div>

              <div className="order-qty-section">
                <span className="lbl">Enter qty</span>
                <div className="order-qty-value">{calcUnits}</div>
                <span className="order-min-help">
                  Minimum {enriched.faceValue === 1000 ? 10 : 1} qty
                </span>

                <div className="order-quick-adds">
                  <button
                    type="button"
                    onClick={() =>
                      setCalcUnits((prev) =>
                        Math.min(
                          enriched.faceValue === 1000 ? 200 : 50,
                          prev + 10
                        )
                      )
                    }
                  >
                    +10
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      setCalcUnits((prev) =>
                        Math.min(
                          enriched.faceValue === 1000 ? 200 : 50,
                          prev + 50
                        )
                      )
                    }
                  >
                    +50
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      setCalcUnits((prev) =>
                        Math.min(
                          enriched.faceValue === 1000 ? 200 : 50,
                          prev + 100
                        )
                      )
                    }
                  >
                    +100
                  </button>
                </div>
              </div>

              <div className="order-slider-section">
                <input
                  type="range"
                  min={enriched.faceValue === 1000 ? 10 : 1}
                  max={enriched.faceValue === 1000 ? 200 : 50}
                  step={enriched.faceValue === 1000 ? 10 : 1}
                  value={calcUnits}
                  onChange={(e) =>
                    setCalcUnits(parseInt(e.target.value) || (enriched.faceValue === 1000 ? 10 : 1))
                  }
                  className="calc-range-slider"
                />
              </div>

              <div className="order-summary-row border-top">
                <span>Invested Amount</span>
                <strong>₹{calc.invested.toLocaleString("en-IN")}</strong>
              </div>

              <div className="order-action-button-box">
                {appliedBonds.some((app) => app.company === enriched.company) ? (
                  <button type="button" className="btn-order-apply applied-disabled" disabled>
                    Applied
                  </button>
                ) : (
                  <button
                    type="button"
                    className="btn-order-apply"
                    onClick={handleDetailApplyClick}
                  >
                    Apply
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  };

  return (
    <div className="app">
      <Navbar />

      <main className="bonds-container">
        {selectedBondDetails ? (
          renderDetailView()
        ) : (
          <>
            {/* Popular Bonds Section */}
            <section className="popular-bonds-section">
              <div className="bonds-section-header">
                <h2>Popular Bonds</h2>
                <span className="see-more-link" onClick={() => setIsSeeMoreOpen(true)}>
                  See more
                </span>
              </div>

              <div className="popular-bonds-grid">
                {POPULAR_BONDS.slice(0, 5).map((bond) => (
                  <div
                    className="popular-bond-card"
                    key={bond.id}
                    onClick={() =>
                      setSelectedBondDetails({
                        ...bond,
                        faceValue: 10000,
                        payout: "Monthly",
                      })
                    }
                  >
                    <div className="popular-bond-card-header">
                      <div className="bond-logo" style={{ background: bond.logoBg }}>
                        {bond.logoText}
                      </div>
                      <span className="popular-bond-rating">
                        {bond.rating}
                        {renderRatingDot(bond.ratingColor)}
                      </span>
                    </div>
                    <div className="popular-bond-details">
                      <h3 className="popular-bond-name">{bond.company}</h3>
                      <span className="popular-bond-maturity">{bond.maturity}</span>
                    </div>
                    <div className="popular-bond-financials">
                      <div className="fin-metric">
                        <span className="metric-val">{bond.interest}</span>
                        <span className="metric-label">Interest</span>
                      </div>
                      <div className="fin-metric right-align">
                        <span className="metric-val">{bond.tenure}</span>
                        <span className="metric-label">Tenure</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </section>

            {/* Corporate Bonds IPOs Section */}
            <section className="corporate-bonds-section">
              <div className="bonds-section-header">
                <h2>Corporate Bonds IPOs</h2>
                {activeTab !== "Applied" && (
                  <span className="past-apps-link" onClick={() => setActiveTab("Applied")}>
                    View past applications
                  </span>
                )}
              </div>

              {/* Section Tabs */}
              <div className="bonds-tabs-row">
                <div className="bonds-tabs">
                  {["Open", "Closed", "Applied"].map((tab) => (
                    <button
                      key={tab}
                      className={`bonds-tab-btn ${activeTab === tab ? "active" : ""}`}
                      onClick={() => setActiveTab(tab)}
                    >
                      {tab}
                    </button>
                  ))}
                </div>
                <div className="margin-indicator">
                  Available Margin:{" "}
                  <strong>
                    ₹{margin.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                  </strong>
                </div>
              </div>

              {/* Tab Contents */}
              <div className="bonds-tab-content">
                {activeTab === "Open" && (
                  <div className="bonds-table-wrapper">
                    <table className="bonds-table">
                      <thead>
                        <tr>
                          <th>Company</th>
                          <th style={{ textAlign: "right" }}>Interest</th>
                          <th style={{ textAlign: "right" }}>Tenure</th>
                          <th>Rating</th>
                          <th>Payout</th>
                          <th style={{ textAlign: "center" }}>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {OPEN_BONDS.map((bond) => (
                          <tr
                            key={bond.id}
                            onClick={() => setSelectedBondDetails(bond)}
                            style={{ cursor: "pointer" }}
                          >
                            <td>
                              <div className="table-company-cell">
                                <div
                                  className="table-logo"
                                  style={{ backgroundColor: bond.logoBg }}
                                >
                                  {bond.logoText}
                                </div>
                                <div className="company-info">
                                  <span className="company-name">{bond.company}</span>
                                  <span className="closing-tag">{bond.closes}</span>
                                </div>
                              </div>
                            </td>
                            <td
                              style={{ textAlign: "right", fontWeight: 700 }}
                              className="text-highlight"
                            >
                              {bond.interest}
                            </td>
                            <td style={{ textAlign: "right", fontWeight: 600 }}>{bond.tenure}</td>
                            <td>
                              <span className="rating-badge">
                                {bond.rating} {renderRatingDot(bond.ratingColor)}
                              </span>
                            </td>
                            <td>{bond.payout}</td>
                            <td style={{ textAlign: "center" }}>
                              <button
                                className="btn-apply-bond"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  openApplyModal(bond);
                                }}
                              >
                                Apply
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}

                {activeTab === "Closed" && (
                  <div className="bonds-table-wrapper">
                    <table className="bonds-table">
                      <thead>
                        <tr>
                          <th>Company</th>
                          <th style={{ textAlign: "right" }}>Interest</th>
                          <th style={{ textAlign: "right" }}>Tenure</th>
                          <th>Rating</th>
                          <th>Payout</th>
                          <th style={{ textAlign: "center" }}>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {CLOSED_BONDS.map((bond) => (
                          <tr
                            key={bond.id}
                            onClick={() => setSelectedBondDetails(bond)}
                            style={{ cursor: "pointer" }}
                          >
                            <td>
                              <div className="table-company-cell">
                                <div
                                  className="table-logo"
                                  style={{ backgroundColor: bond.logoBg }}
                                >
                                  {bond.logoText}
                                </div>
                                <div className="company-info">
                                  <span className="company-name">{bond.company}</span>
                                  <span className="closing-tag closed">Closed</span>
                                </div>
                              </div>
                            </td>
                            <td style={{ textAlign: "right", fontWeight: 700 }}>{bond.interest}</td>
                            <td style={{ textAlign: "right", fontWeight: 600 }}>{bond.tenure}</td>
                            <td>
                              <span className="rating-badge">
                                {bond.rating} {renderRatingDot(bond.ratingColor)}
                              </span>
                            </td>
                            <td>{bond.payout}</td>
                            <td style={{ textAlign: "center" }}>
                              <button className="btn-apply-bond closed-btn" disabled>
                                Closed
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}

                {activeTab === "Applied" && (
                  <div className="bonds-table-wrapper">
                    {appliedBonds.length > 0 ? (
                      <table className="bonds-table">
                        <thead>
                          <tr>
                            <th>Company</th>
                            <th style={{ textAlign: "right" }}>Blocked Amt</th>
                            <th>Qty (Units)</th>
                            <th>Interest</th>
                            <th>Payout</th>
                            <th>Applied Date</th>
                            <th style={{ textAlign: "center" }}>Status</th>
                          </tr>
                        </thead>
                        <tbody>
                          {appliedBonds.map((app) => (
                            <tr key={app.id}>
                              <td>
                                <div className="table-company-cell">
                                  <div
                                    className="table-logo"
                                    style={{ backgroundColor: "#0284c7" }}
                                  >
                                    {app.company.slice(0, 2).toUpperCase()}
                                  </div>
                                  <div className="company-info">
                                    <span className="company-name">{app.company}</span>
                                    <span className="rating-badge font-small">
                                      Rating: {app.rating}
                                    </span>
                                  </div>
                                </div>
                              </td>
                              <td
                                style={{ textAlign: "right", fontWeight: 700 }}
                                className="text-highlight"
                              >
                                ₹{app.totalBlocked.toLocaleString("en-IN")}
                              </td>
                              <td style={{ fontWeight: 600 }}>{app.quantity}</td>
                              <td>{app.interest}</td>
                              <td>{app.payout}</td>
                              <td>{app.date}</td>
                              <td style={{ textAlign: "center" }}>
                                <span className="badge-applied-status">{app.status}</span>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    ) : (
                      <div className="no-applications">
                        <div className="no-apps-icon">📋</div>
                        <h3>No Active Applications</h3>
                        <p>
                          You haven't applied for any corporate bonds yet. Go to the "Open" tab
                          to see ongoing offers.
                        </p>
                      </div>
                    )}
                  </div>
                )}
              </div>
            </section>

            {/* FAQs Section */}
            <section className="bonds-faq-section">
              <h2>Frequently Asked Questions</h2>
              <div className="faq-accordion">
                {FAQS.map((faq, index) => (
                  <div
                    className={`faq-item ${expandedFaq === index ? "expanded" : ""}`}
                    key={index}
                  >
                    <div className="faq-question" onClick={() => handleFaqToggle(index)}>
                      <h3>{faq.q}</h3>
                      <span className="faq-icon">
                        <svg
                          width="14"
                          height="8"
                          viewBox="0 0 14 8"
                          fill="none"
                          stroke="currentColor"
                          strokeWidth="2.5"
                          strokeLinecap="round"
                          strokeLinejoin="round"
                        >
                          <polyline points="1 1 7 7 13 1" />
                        </svg>
                      </span>
                    </div>
                    <div className="faq-answer">
                      <p>{faq.a}</p>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          </>
        )}
      </main>

      {/* Interactive Application Modal */}
      {isApplyModalOpen && selectedBond && (
        <div className="modal-overlay" onClick={() => setIsApplyModalOpen(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Apply for Corporate Bond</h2>
              <button className="btn-modal-close" onClick={() => setIsApplyModalOpen(false)}>
                &times;
              </button>
            </div>

            <form onSubmit={handleApplySubmit}>
              <div className="modal-body">
                <div className="bond-summary-card">
                  <h4>{selectedBond.company}</h4>
                  <div className="bond-summary-grid">
                    <div>
                      <span className="lbl">Interest Rate</span>
                      <span className="val">{selectedBond.interest}</span>
                    </div>
                    <div>
                      <span className="lbl">Tenure</span>
                      <span className="val">{selectedBond.tenure}</span>
                    </div>
                    <div>
                      <span className="lbl">Credit Rating</span>
                      <span className="val">
                        {selectedBond.rating}
                        {renderRatingDot(selectedBond.ratingColor)}
                      </span>
                    </div>
                    <div>
                      <span className="lbl">Payout Frequency</span>
                      <span className="val">{selectedBond.payout}</span>
                    </div>
                  </div>
                </div>

                <div className="form-group">
                  <label>Price per Unit (Face Value)</label>
                  <input
                    type="text"
                    disabled
                    value={`₹${selectedBond.faceValue.toLocaleString("en-IN")}`}
                    className="form-control"
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="bond-qty">Investment Quantity (Units)</label>
                  <input
                    id="bond-qty"
                    type="number"
                    min={selectedBond.faceValue === 1000 ? 10 : 1}
                    required
                    value={quantity}
                    onChange={(e) =>
                      setQuantity(
                        Math.max(selectedBond.faceValue === 1000 ? 10 : 1, parseInt(e.target.value) || 1)
                      )
                    }
                    className="form-control"
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="bond-upi">Enter UPI ID</label>
                  <input
                    id="bond-upi"
                    type="text"
                    required
                    placeholder="username@bank"
                    value={upiId}
                    onChange={(e) => setUpiId(e.target.value)}
                    className="form-control"
                  />
                  <small className="form-help">
                    A mandate request will be sent to your UPI app to block the funds.
                  </small>
                </div>

                <div className="calc-summary">
                  <div className="calc-row">
                    <span>Subtotal</span>
                    <span>₹{(selectedBond.faceValue * quantity).toLocaleString("en-IN")}</span>
                  </div>
                  <div className="calc-row total border-top">
                    <span>Total Blocked Amount</span>
                    <strong>₹{(selectedBond.faceValue * quantity).toLocaleString("en-IN")}</strong>
                  </div>
                  <div className="calc-row margin-check">
                    <span>Available Margin</span>
                    <span
                      className={
                        margin >= selectedBond.faceValue * quantity ? "success-text" : "danger-text"
                      }
                    >
                      ₹{margin.toLocaleString("en-IN")}
                    </span>
                  </div>
                </div>
              </div>

              <div className="modal-footer">
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => setIsApplyModalOpen(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn-primary"
                  disabled={margin < selectedBond.faceValue * quantity}
                >
                  {margin >= selectedBond.faceValue * quantity
                    ? "Verify & Apply"
                    : "Insufficient Margin"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* See More Popup Modal */}
      {isSeeMoreOpen && (
        <div className="modal-overlay" onClick={() => setIsSeeMoreOpen(false)}>
          <div className="modal-content see-more-modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>All Popular Bonds</h2>
              <button className="btn-modal-close" onClick={() => setIsSeeMoreOpen(false)}>
                &times;
              </button>
            </div>
            <div className="modal-body">
              <div className="popup-bonds-grid">
                {POPULAR_BONDS.map((bond) => (
                  <div
                    className="popular-bond-card popup-card"
                    key={bond.id}
                    onClick={() => {
                      setIsSeeMoreOpen(false);
                      setSelectedBondDetails({
                        ...bond,
                        faceValue: 10000,
                        payout: "Monthly",
                      });
                    }}
                  >
                    <div className="popular-bond-card-header">
                      <div className="bond-logo" style={{ background: bond.logoBg }}>
                        {bond.logoText}
                      </div>
                      <span className="popular-bond-rating">
                        {bond.rating}
                        {renderRatingDot(bond.ratingColor)}
                      </span>
                    </div>
                    <div className="popular-bond-details">
                      <h3 className="popular-bond-name">{bond.company}</h3>
                      <span className="popular-bond-maturity">{bond.maturity}</span>
                    </div>
                    <div className="popular-bond-financials">
                      <div className="fin-metric">
                        <span className="metric-val">{bond.interest}</span>
                        <span className="metric-label">Interest</span>
                      </div>
                      <div className="fin-metric right-align">
                        <span className="metric-val">{bond.tenure}</span>
                        <span className="metric-label">Tenure</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default Bonds;
