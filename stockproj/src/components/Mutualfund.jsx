import React, { useState, useEffect } from "react";
import "./Mutualfund.css";
import Navbar from "./Navbar";
import MtfPromoSection from "./MtfPromoSection";

// hero image on the right side
import mfPhones from "../assets/mf1.png";

// --- static data ---

const snapshotData = {
  invested: 180000,
  currentValue: 205500,
  returnAmount: 25500,
  returnPercent: 14.2,
};

const watchlistFunds = [
  {
    id: 1,
    name: "Axis Bluechip Fund – Direct Plan – Growth",
    category: "Large Cap",
    oneY: 13.4,
    threeY: 17.2,
    fiveY: 15.8,
    risk: "Moderate",
    expenseRatio: 0.55,
    minSip: 500,
  },
  {
    id: 2,
    name: "Mirae Asset Emerging Bluechip Fund – Direct Plan",
    category: "Large & Mid Cap",
    oneY: 15.1,
    threeY: 21.3,
    fiveY: 18.9,
    risk: "High",
    expenseRatio: 0.67,
    minSip: 1000,
  },
  {
    id: 3,
    name: "Parag Parikh Flexi Cap Fund – Direct Plan",
    category: "Flexi Cap",
    oneY: 12.5,
    threeY: 19.7,
    fiveY: 20.2,
    risk: "Moderate",
    expenseRatio: 0.78,
    minSip: 1000,
  },
];

const ideasTabs = [
  "Top SIP picks",
  "Tax-saving (ELSS)",
  "High return (5Y+)",
  "Low risk / Debt",
  "Beginners’ pack",
];

const ideasData = {
  "Top SIP picks": [
    {
      id: "sip1",
      name: "SBI Small Cap Fund – Direct Plan",
      category: "Equity",
      threeY: 23.4,
      fiveY: 28.9,
      risk: "High",
      minSip: 500,
      badge: "Popular with SIP investors",
    },
    {
      id: "sip2",
      name: "HDFC Flexi Cap Fund – Direct Plan",
      category: "Equity",
      threeY: 17.8,
      fiveY: 19.1,
      risk: "Moderate",
      minSip: 1000,
      badge: "Consistent performer",
    },
  ],
  "Tax-saving (ELSS)": [
    {
      id: "elss1",
      name: "Mirae Asset Tax Saver Fund – Direct Plan",
      category: "ELSS",
      threeY: 16.9,
      fiveY: 18.4,
      risk: "Moderate",
      minSip: 500,
      badge: "Tax saving",
    },
  ],
  "High return (5Y+)": [
    {
      id: "high1",
      name: "Kotak Emerging Equity Fund – Direct Plan",
      category: "Equity",
      threeY: 19.5,
      fiveY: 22.7,
      risk: "High",
      minSip: 1000,
      badge: "High return",
    },
  ],
  "Low risk / Debt": [
    {
      id: "debt1",
      name: "ICICI Prudential Corporate Bond Fund – Direct Plan",
      category: "Debt",
      threeY: 7.1,
      fiveY: 7.6,
      risk: "Low",
      minSip: 1000,
      badge: "Low risk",
    },
  ],
  "Beginners’ pack": [
    {
      id: "beg1",
      name: "Nippon India Index Fund – Nifty 50 Plan",
      category: "Index",
      threeY: 13.2,
      fiveY: 14.9,
      risk: "Moderate",
      minSip: 500,
      badge: "Low cost index",
    },
  ],
};

function Mutualfund() {
  const [starred, setStarred] = useState(() => new Set([1, 2]));
  const [activeTab, setActiveTab] = useState(ideasTabs[0]);
  const [selectedFund, setSelectedFund] = useState(null);

  // --- which calculator tab is active: SIP / Lumpsum ---
  const [calcTab, setCalcTab] = useState("SIP");

  // --- SIP CALCULATOR STATE ---
  const [sipMonthly, setSipMonthly] = useState(10000);
  const [sipRate, setSipRate] = useState(12);
  const [sipYears, setSipYears] = useState(10);

  // --- LUMPSUM CALCULATOR STATE ---
  const [lumpAmount, setLumpAmount] = useState(200000);
  const [lumpRate, setLumpRate] = useState(12);
  const [lumpYears, setLumpYears] = useState(10);

  // ===== SCROLL-IN ANIMATIONS =====
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("show");
          }
        });
      },
      { threshold: 0.2 }
    );

    const animatedEls = document.querySelectorAll(".mf-animate");
    animatedEls.forEach((el) => observer.observe(el));

    return () => {
      animatedEls.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  const toggleStar = (id) => {
    setStarred((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleFundClick = (fund) => {
    setSelectedFund(fund);
  };

  const formatCurrency = (num) =>
    "₹" + num.toLocaleString("en-IN", { maximumFractionDigits: 0 });

  // ========= SIP calculations =========
  const sipMonths = sipYears * 12;
  const sipR = sipRate / 12 / 100;

  let sipFutureValue;
  if (sipR === 0) {
    sipFutureValue = sipMonthly * sipMonths;
  } else {
    sipFutureValue =
      sipMonthly * (((1 + sipR) ** sipMonths - 1) / sipR) * (1 + sipR);
  }

  const sipInvested = sipMonthly * sipMonths;
  const sipReturns = Math.max(sipFutureValue - sipInvested, 0);
  const sipTotal = sipInvested + sipReturns;

  // ========= Lumpsum calculations =========
  const lumpR = lumpRate / 100;
  const lumpFutureValue = lumpAmount * (1 + lumpR) ** lumpYears;
  const lumpInvested = lumpAmount;
  const lumpReturns = Math.max(lumpFutureValue - lumpInvested, 0);
  const lumpTotal = lumpInvested + lumpReturns;

  // ========= Donut chart segments =========
  const radius = 80;
  const circumference = 2 * Math.PI * radius;

  const sipInvestedFraction = sipTotal > 0 ? sipInvested / sipTotal : 0;
  const sipReturnsFraction = sipTotal > 0 ? sipReturns / sipTotal : 0;
  const sipInvestedDash = sipInvestedFraction * circumference;
  const sipReturnsDash = sipReturnsFraction * circumference;

  const lumpInvestedFraction = lumpTotal > 0 ? lumpInvested / lumpTotal : 0;
  const lumpReturnsFraction = lumpTotal > 0 ? lumpReturns / lumpTotal : 0;
  const lumpInvestedDash = lumpInvestedFraction * circumference;
  const lumpReturnsDash = lumpReturnsFraction * circumference;

  // ========= slider track fill helper =========
  const sliderFill = (value, min, max) => {
    const percent = ((value - min) * 100) / (max - min || 1);
    return `linear-gradient(
      90deg,
      #00b894 0%,
      #00b894 ${percent}%,
      #e5e7eb ${percent}%,
      #e5e7eb 100%
    )`;
  };

  return (
    <div className="app">
      <Navbar />

      {/* ===== HERO – Zero commissions style ===== */}
      <main className="mf-hero">
        <div className="mf-hero-inner mf-animate">
          {/* LEFT */}
          <div className="mf-hero-left">
            <div className="mf-hero-icon">🏷️</div>

            <h1 className="mf-hero-heading">Zero commissions</h1>

            <p className="mf-hero-text">
              Invest in direct mutual funds.
              <br />
              No middlemen, no extra fees.
            </p>

            <button
              className="mf-hero-cta"
              onClick={() => (window.location.href = "/dashboard")}
            >
              View all AMCs <span className="mf-hero-cta-arrow">→</span>
            </button>
          </div>

          {/* RIGHT – one image, clean (no white box behind) */}
          <div className="mf-hero-right">
            <img
              src={mfPhones}
              alt="Mutual fund dashboard"
              className="mf-hero-image"
            />
          </div>
        </div>
      </main>

      {/* ===== REST OF PAGE ===== */}
      <div className="mf-page-wrapper">
        {/* 1. Snapshot */}
        <section className="mf-section mf-snapshot mf-animate">
          <div className="mf-section-header">
            <div>
              <h2>Quick mutual fund snapshot</h2>
              <p>Understand your MF portfolio in a glance.</p>
            </div>
            <div className="mf-status-wrap">
              <span className="mf-status-pill">NAV status: Latest ⏱</span>
              <span className="mf-status-sub">
                Mutual fund NAVs are updated with 1-day delay.
              </span>
            </div>
          </div>

          <div className="mf-snapshot-cards">
            <div className="mf-snap-card mf-hover">
              <span className="mf-snap-label">Invested</span>
              <span className="mf-snap-value">
                {formatCurrency(snapshotData.invested)}
              </span>
            </div>
            <div className="mf-snap-card mf-hover">
              <span className="mf-snap-label">Current value</span>
              <span className="mf-snap-value">
                {formatCurrency(snapshotData.currentValue)}
              </span>
            </div>
            <div className="mf-snap-card mf-hover">
              <span className="mf-snap-label">Return</span>
              <span className="mf-snap-value">
                +{formatCurrency(snapshotData.returnAmount)}
              </span>
              <span className="mf-return-pill">
                +{snapshotData.returnPercent.toFixed(1)}%
              </span>
            </div>
          </div>
        </section>

        {/* Power heading – NO box background now */}
        <section className="mf-section mf-power-heading mf-animate">
          <div className="mf-magic-icon">✨</div>
          <h2>Power-packed with everything you need.</h2>
        </section>

        {/* 2. Watchlist */}
        <section className="mf-section mf-watchlist mf-animate">
          <div className="mf-section-header">
            <div>
              <h2>Your mutual fund watchlist</h2>
              <p>
                Keep an eye on funds you’re tracking before you start investing.
              </p>
            </div>
          </div>

          <div className="mf-table-wrapper mf-hover">
            <table className="mf-table">
              <thead>
                <tr>
                  <th>Fund</th>
                  <th>Category</th>
                  <th title="1 year return">1Y</th>
                  <th title="3 year return">3Y</th>
                  <th title="5 year return">5Y</th>
                  <th title="Risk level">Risk</th>
                  <th title="Total expense ratio">TER</th>
                  <th title="Minimum SIP amount">Min SIP</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {watchlistFunds.map((f) => (
                  <tr
                    key={f.id}
                    className="mf-row-clickable"
                    onClick={() => handleFundClick(f)}
                  >
                    <td>
                      <div className="mf-fund-main">
                        <span className="mf-fund-name">{f.name}</span>
                        <span className="mf-chip">{f.category}</span>
                      </div>
                    </td>
                    <td>{f.category}</td>
                    <td>
                      <span
                        className={`mf-pill ${
                          f.oneY >= 0 ? "mf-pill-up" : "mf-pill-down"
                        }`}
                      >
                        {f.oneY.toFixed(1)}%
                      </span>
                    </td>
                    <td>
                      <span
                        className={`mf-pill ${
                          f.threeY >= 0 ? "mf-pill-up" : "mf-pill-down"
                        }`}
                      >
                        {f.threeY.toFixed(1)}%
                      </span>
                    </td>
                    <td>
                      <span
                        className={`mf-pill ${
                          f.fiveY >= 0 ? "mf-pill-up" : "mf-pill-down"
                        }`}
                      >
                        {f.fiveY.toFixed(1)}%
                      </span>
                    </td>
                    <td>
                      <span
                        className={`mf-chip mf-chip-risk mf-risk-${f.risk
                          .toLowerCase()
                          .replace(" ", "-")}`}
                      >
                        {f.risk}
                      </span>
                    </td>
                    <td>{f.expenseRatio.toFixed(2)}%</td>
                    <td>{formatCurrency(f.minSip)}</td>
                    <td
                      onClick={(e) => {
                        e.stopPropagation();
                        toggleStar(f.id);
                      }}
                    >
                      <button
                        className="mf-star-btn"
                        aria-label="Toggle watchlist"
                      >
                        {starred.has(f.id) ? "★" : "☆"}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <button
            className="mf-secondary-btn"
            onClick={() => alert("Fund search modal coming soon 😊")}
          >
            + Add funds to watchlist
          </button>
        </section>

        {/* 3. Investment ideas */}
        <section className="mf-section mf-ideas mf-animate">
          <div className="mf-section-header">
            <div>
              <h2>Investment ideas for you</h2>
              <p>
                Curated mutual fund ideas across categories and risk profiles.
              </p>
            </div>
          </div>

          <div className="mf-tabs">
            {ideasTabs.map((tab) => (
              <button
                key={tab}
                className={`mf-tab-btn ${
                  tab === activeTab ? "active" : ""
                }`}
                onClick={() => setActiveTab(tab)}
              >
                {tab}
              </button>
            ))}
          </div>

          <div className="mf-table-wrapper mf-hover">
            <table className="mf-table">
              <thead>
                <tr>
                  <th>Fund</th>
                  <th>Category</th>
                  <th>3Y CAGR</th>
                  <th>5Y CAGR</th>
                  <th>Risk</th>
                  <th>Min SIP</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {ideasData[activeTab].map((f) => (
                  <tr
                    key={f.id}
                    className="mf-row-clickable"
                    onClick={() => handleFundClick(f)}
                  >
                    <td>
                      <div className="mf-fund-main">
                        <span className="mf-fund-name">{f.name}</span>
                        <span className="mf-chip">{f.category}</span>
                      </div>
                    </td>
                    <td>{f.category}</td>
                    <td>
                      <span
                        className={`mf-pill ${
                          f.threeY >= 0 ? "mf-pill-up" : "mf-pill-down"
                        }`}
                      >
                        {f.threeY.toFixed(1)}%
                      </span>
                    </td>
                    <td>
                      <span
                        className={`mf-pill ${
                          f.fiveY >= 0 ? "mf-pill-up" : "mf-pill-down"
                        }`}
                      >
                        {f.fiveY.toFixed(1)}%
                      </span>
                    </td>
                    <td>
                      <span
                        className={`mf-chip mf-chip-risk mf-risk-${f.risk
                          .toLowerCase()
                          .replace(" ", "-")}`}
                      >
                        {f.risk}
                      </span>
                    </td>
                    <td>{formatCurrency(f.minSip)}</td>
                    <td>
                      {f.badge && <span className="mf-badge">{f.badge}</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        {/* 4. Detail preview panel */}
        {selectedFund && (
          <section className="mf-section mf-detail-panel mf-animate">
            <div className="mf-detail-header">
              <div>
                <span className="mf-detail-logo">MF</span>
                <div>
                  <h3>{selectedFund.name}</h3>
                  {selectedFund.category && (
                    <span className="mf-chip mf-detail-chip">
                      {selectedFund.category}
                    </span>
                  )}
                </div>
              </div>
              <div className="mf-detail-rating">⭐ 4.3/5</div>
            </div>

            <div className="mf-detail-body">
              <div className="mf-detail-chart-block">
                <div className="mf-detail-chart-tabs">
                  <button className="active">1Y</button>
                  <button>3Y</button>
                  <button>5Y</button>
                  <button>Since launch</button>
                </div>
                <div className="mf-detail-chart" />
                <span className="mf-detail-chart-caption">
                  Sample chart – connect to real MF NAV data later.
                </span>
              </div>

              <div className="mf-detail-grid">
                <div>
                  <span className="mf-detail-label">1Y CAGR</span>
                  <span className="mf-detail-value">
                    {(selectedFund.oneY ?? selectedFund.threeY ?? 0).toFixed(1)}%
                  </span>
                </div>
                <div>
                  <span className="mf-detail-label">3Y CAGR</span>
                  <span className="mf-detail-value">
                    {(selectedFund.threeY ?? 0).toFixed(1)}%
                  </span>
                </div>
                <div>
                  <span className="mf-detail-label">5Y CAGR</span>
                  <span className="mf-detail-value">
                    {(
                      selectedFund.fiveY ?? selectedFund.threeY ?? 0
                    ).toFixed(1)}
                    %
                  </span>
                </div>
                <div>
                  <span className="mf-detail-label">Benchmark return</span>
                  <span className="mf-detail-value">+12.3%</span>
                </div>
                <div>
                  <span className="mf-detail-label">Expense ratio (TER)</span>
                  <span className="mf-detail-value">
                    {(selectedFund.expenseRatio ?? 0.65).toFixed(2)}%
                  </span>
                </div>
                <div>
                  <span className="mf-detail-label">AUM</span>
                  <span className="mf-detail-value">₹12,500 Cr</span>
                </div>
                <div>
                  <span className="mf-detail-label">Min SIP</span>
                  <span className="mf-detail-value">
                    {formatCurrency(selectedFund.minSip ?? 500)}
                  </span>
                </div>
                <div>
                  <span className="mf-detail-label">Min lumpsum</span>
                  <span className="mf-detail-value">₹5,000</span>
                </div>
              </div>

              <div className="mf-allocation">
                <span className="mf-detail-label">Asset allocation</span>
                <div className="mf-allocation-bar">
                  <span className="eq" />
                  <span className="debt" />
                  <span className="other" />
                </div>
                <div className="mf-allocation-legend">
                  <span>Equity 70%</span>
                  <span>Debt 25%</span>
                  <span>Others 5%</span>
                </div>
              </div>
            </div>

            <div className="mf-detail-actions">
              <button className="mf-primary-btn">Start SIP</button>
              <button className="mf-outline-btn">Invest one-time</button>
              <button className="mf-outline-btn">Add to watchlist</button>
              <button className="mf-link-btn">View full fund details →</button>
            </div>
          </section>
        )}

        {/* 5. SIP / Lumpsum CALCULATOR */}
        <section className="mf-section mf-sip-section mf-animate">
          <div className="mf-section-header">
            <div>
              <h2>SIP Calculator</h2>
              <p>
                Play with the numbers and see how your investments can grow
                over time.
              </p>
            </div>
            <div className="mf-sip-tabs">
              <button
                className={`mf-sip-tab ${calcTab === "SIP" ? "active" : ""}`}
                onClick={() => setCalcTab("SIP")}
              >
                SIP
              </button>
              <button
                className={`mf-sip-tab ${
                  calcTab === "Lumpsum" ? "active" : ""
                }`}
                onClick={() => setCalcTab("Lumpsum")}
              >
                Lumpsum
              </button>
            </div>
          </div>

          <div className="mf-sip-grid">
            {calcTab === "SIP" ? (
              <>
                {/* LEFT – SIP controls */}
                <div className="mf-sip-left">
                  {/* Monthly investment */}
                  <div className="mf-sip-field">
                    <label className="mf-sip-label">Monthly investment</label>
                    <div className="mf-sip-control-row">
                      <input
                        type="range"
                        className="mf-sip-range"
                        min={1000}
                        max={200000}
                        step={500}
                        value={sipMonthly}
                        onChange={(e) => setSipMonthly(Number(e.target.value))}
                        style={{
                          "--track-fill": sliderFill(
                            sipMonthly,
                            1000,
                            200000
                          ),
                        }}
                      />
                      <div className="mf-sip-value-box">
                        <span>₹</span>
                        <span>{sipMonthly.toLocaleString("en-IN")}</span>
                      </div>
                    </div>
                  </div>

                  {/* Expected return */}
                  <div className="mf-sip-field">
                    <label className="mf-sip-label">
                      Expected return rate (p.a)
                    </label>
                    <div className="mf-sip-control-row">
                      <input
                        type="range"
                        className="mf-sip-range"
                        min={6}
                        max={20}
                        step={0.5}
                        value={sipRate}
                        onChange={(e) => setSipRate(Number(e.target.value))}
                        style={{
                          "--track-fill": sliderFill(sipRate, 6, 20),
                        }}
                      />
                      <div className="mf-sip-value-box">
                        <span>{sipRate.toFixed(1)}%</span>
                      </div>
                    </div>
                  </div>

                  {/* Time period */}
                  <div className="mf-sip-field">
                    <label className="mf-sip-label">Time period</label>
                    <div className="mf-sip-control-row">
                      <input
                        type="range"
                        className="mf-sip-range"
                        min={1}
                        max={30}
                        step={1}
                        value={sipYears}
                        onChange={(e) => setSipYears(Number(e.target.value))}
                        style={{
                          "--track-fill": sliderFill(sipYears, 1, 30),
                        }}
                      />
                      <div className="mf-sip-value-box">
                        <span>{sipYears} Yr</span>
                      </div>
                    </div>
                  </div>
                </div>

                {/* RIGHT – SIP chart + summary */}
                <div className="mf-sip-right">
                  <div className="mf-sip-chart-wrapper">
                    <svg
                      className="mf-sip-chart-svg"
                      viewBox="0 0 230 230"
                    >
                      <g transform="rotate(-90 115 115)">
                        <circle
                          className="mf-sip-circle-bg"
                          cx="115"
                          cy="115"
                          r={radius}
                        />
                        <circle
                          className="mf-sip-circle-invested"
                          cx="115"
                          cy="115"
                          r={radius}
                          strokeDasharray={`${sipInvestedDash} ${circumference}`}
                          strokeDashoffset={0}
                        />
                        <circle
                          className="mf-sip-circle-returns"
                          cx="115"
                          cy="115"
                          r={radius}
                          strokeDasharray={`${sipReturnsDash} ${circumference}`}
                          strokeDashoffset={-sipInvestedDash}
                        />
                      </g>
                      <text
                        x="50%"
                        y="50%"
                        textAnchor="middle"
                        className="mf-sip-chart-total-label"
                      >
                        Total value
                      </text>
                      <text
                        x="50%"
                        y="58%"
                        textAnchor="middle"
                        className="mf-sip-chart-total"
                      >
                        {formatCurrency(Math.round(sipTotal))}
                      </text>
                    </svg>

                    <div className="mf-sip-legend">
                      <div className="mf-sip-legend-item">
                        <span className="mf-sip-legend-dot invested" />
                        <span>Invested amount</span>
                      </div>
                      <div className="mf-sip-legend-item">
                        <span className="mf-sip-legend-dot returns" />
                        <span>Est. returns</span>
                      </div>
                    </div>
                  </div>

                  <div className="mf-sip-summary">
                    <div className="mf-sip-summary-row">
                      <span>Invested amount</span>
                      <span className="mf-sip-summary-value">
                        {formatCurrency(Math.round(sipInvested))}
                      </span>
                    </div>
                    <div className="mf-sip-summary-row">
                      <span>Est. returns</span>
                      <span className="mf-sip-summary-value">
                        {formatCurrency(Math.round(sipReturns))}
                      </span>
                    </div>
                    <div className="mf-sip-summary-row total">
                      <span>Total value</span>
                      <span className="mf-sip-summary-value">
                        {formatCurrency(Math.round(sipTotal))}
                      </span>
                    </div>

                    <button
                      className="mf-sip-invest-btn"
                      onClick={() => (window.location.href = "/dashboard")}
                    >
                      INVEST NOW
                    </button>
                  </div>
                </div>
              </>
            ) : (
              <>
                {/* LEFT – Lumpsum controls */}
                <div className="mf-sip-left">
                  <div className="mf-sip-field">
                    <label className="mf-sip-label">Investment amount</label>
                    <div className="mf-sip-control-row">
                      <input
                        type="range"
                        className="mf-sip-range"
                        min={10000}
                        max={5000000}
                        step={10000}
                        value={lumpAmount}
                        onChange={(e) =>
                          setLumpAmount(Number(e.target.value))
                        }
                        style={{
                          "--track-fill": sliderFill(
                            lumpAmount,
                            10000,
                            5000000
                          ),
                        }}
                      />
                      <div className="mf-sip-value-box">
                        <span>₹</span>
                        <span>{lumpAmount.toLocaleString("en-IN")}</span>
                      </div>
                    </div>
                  </div>

                  <div className="mf-sip-field">
                    <label className="mf-sip-label">
                      Expected return rate (p.a)
                    </label>
                    <div className="mf-sip-control-row">
                      <input
                        type="range"
                        className="mf-sip-range"
                        min={4}
                        max={20}
                        step={0.5}
                        value={lumpRate}
                        onChange={(e) =>
                          setLumpRate(Number(e.target.value))
                        }
                        style={{
                          "--track-fill": sliderFill(lumpRate, 4, 20),
                        }}
                      />
                      <div className="mf-sip-value-box">
                        <span>{lumpRate.toFixed(1)}%</span>
                      </div>
                    </div>
                  </div>

                  <div className="mf-sip-field">
                    <label className="mf-sip-label">Time period</label>
                    <div className="mf-sip-control-row">
                      <input
                        type="range"
                        className="mf-sip-range"
                        min={1}
                        max={40}
                        step={1}
                        value={lumpYears}
                        onChange={(e) =>
                          setLumpYears(Number(e.target.value))
                        }
                        style={{
                          "--track-fill": sliderFill(lumpYears, 1, 40),
                        }}
                      />
                      <div className="mf-sip-value-box">
                        <span>{lumpYears} Yr</span>
                      </div>
                    </div>
                  </div>
                </div>

                {/* RIGHT – Lumpsum chart + summary */}
                <div className="mf-sip-right">
                  <div className="mf-sip-chart-wrapper">
                    <svg
                      className="mf-sip-chart-svg"
                      viewBox="0 0 230 230"
                    >
                      <g transform="rotate(-90 115 115)">
                        <circle
                          className="mf-sip-circle-bg"
                          cx="115"
                          cy="115"
                          r={radius}
                        />
                        <circle
                          className="mf-sip-circle-invested"
                          cx="115"
                          cy="115"
                          r={radius}
                          strokeDasharray={`${lumpInvestedDash} ${circumference}`}
                          strokeDashoffset={0}
                        />
                        <circle
                          className="mf-sip-circle-returns"
                          cx="115"
                          cy="115"
                          r={radius}
                          strokeDasharray={`${lumpReturnsDash} ${circumference}`}
                          strokeDashoffset={-lumpInvestedDash}
                        />
                      </g>
                      <text
                        x="50%"
                        y="50%"
                        textAnchor="middle"
                        className="mf-sip-chart-total-label"
                      >
                        Total value
                      </text>
                      <text
                        x="50%"
                        y="58%"
                        textAnchor="middle"
                        className="mf-sip-chart-total"
                      >
                        {formatCurrency(Math.round(lumpTotal))}
                      </text>
                    </svg>

                    <div className="mf-sip-legend">
                      <div className="mf-sip-legend-item">
                        <span className="mf-sip-legend-dot invested" />
                        <span>Invested amount</span>
                      </div>
                      <div className="mf-sip-legend-item">
                        <span className="mf-sip-legend-dot returns" />
                        <span>Est. returns</span>
                      </div>
                    </div>
                  </div>

                  <div className="mf-sip-summary">
                    <div className="mf-sip-summary-row">
                      <span>Invested amount</span>
                      <span className="mf-sip-summary-value">
                        {formatCurrency(Math.round(lumpInvested))}
                      </span>
                    </div>
                    <div className="mf-sip-summary-row">
                      <span>Est. returns</span>
                      <span className="mf-sip-summary-value">
                        {formatCurrency(Math.round(lumpReturns))}
                      </span>
                    </div>
                    <div className="mf-sip-summary-row total">
                      <span>Total value</span>
                      <span className="mf-sip-summary-value">
                        {formatCurrency(Math.round(lumpTotal))}
                      </span>
                    </div>

                    <button
                      className="mf-sip-invest-btn"
                      onClick={() => (window.location.href = "/dashboard")}
                    >
                      INVEST NOW
                    </button>
                  </div>
                </div>
              </>
            )}
          </div>
        </section>

        {/* 5.5. Pay Later with MTF Promo Section */}
        <MtfPromoSection />

        {/* 6. CTA banner */}
        <section className="mf-section mf-cta mf-animate">
          <div className="mf-cta-inner">
            <div>
              <h2>Start your first SIP in 2 minutes.</h2>
              <p>Paperless KYC, zero account opening charges.</p>
            </div>
            <div className="mf-cta-actions">
              <button
                className="mf-cta-btn"
                onClick={() => (window.location.href = "/dashboard")}
              >
                Start SIP now
              </button>
              <button className="mf-link-btn mf-cta-link">
                Explore mutual fund ideas →
              </button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}

export default Mutualfund;
