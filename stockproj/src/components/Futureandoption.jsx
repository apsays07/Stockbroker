import React, { useEffect, useState } from "react";
import "./Futureandoption.css";
import Navbar from "./Navbar";

// ✅ NEW: option chain image on right side of new section
import optionChainImg from "../assets/fno1.png";

const foSnapshot = {
  openPnl: 7250,
  todayMtm: 3400,
  marginUsed: 120000,
  marginAvailable: 80000,
};

// Sample positions data
const foPositions = [
  {
    id: 1,
    contract: "NIFTY 24 APR 22500 CE",
    type: "Option",
    optionType: "CE",
    expiry: "Weekly",
    side: "Buy",
    qty: 75,
    avgPrice: 120.5,
    ltp: 132.0,
    todayPnl: 950,
    overallPnl: 2150,
    margin: 35000,
    delta: 0.54,
    theta: -3.1,
    vega: 2.2,
  },
  {
    id: 2,
    contract: "BANKNIFTY 24 APR FUT",
    type: "Future",
    side: "Sell",
    qty: 25,
    avgPrice: 48250,
    ltp: 47680,
    todayPnl: 3250,
    overallPnl: 5200,
    margin: 85000,
    delta: 1.0,
    theta: -0.5,
    vega: 0.2,
  },
];

const foWatchlist = [
  {
    id: "w1",
    contract: "NIFTY 24 APR 23000 CE",
    type: "Option",
    optionType: "CE",
    expiry: "Weekly",
    ltp: 65.4,
    change: 8.2,
    iv: 14.8,
    oi: "3.2L",
    volume: "1.4L",
    delta: 0.34,
  },
  {
    id: "w2",
    contract: "NIFTY 24 APR 22500 PE",
    type: "Option",
    optionType: "PE",
    expiry: "Weekly",
    ltp: 72.1,
    change: -5.4,
    iv: 16.2,
    oi: "2.7L",
    volume: "1.0L",
    delta: -0.42,
  },
];

const strategyTabs = [
  "High probability spreads",
  "Bank Nifty intraday",
  "Weekly expiry plays",
  "Hedging ideas",
  "Beginner friendly",
];

const strategyData = {
  "High probability spreads": [
    {
      id: "s1",
      name: "NIFTY Bull Call Spread",
      bias: "Bullish",
      riskType: "Hedged debit",
      maxLoss: 5000,
      maxProfit: 12000,
      pop: 68,
      capital: 45000,
      timeframe: "Positional (2–3 weeks)",
      legs: 2,
      badge: "Hedged",
    },
  ],
  "Bank Nifty intraday": [
    {
      id: "s2",
      name: "BANKNIFTY ATM Straddle",
      bias: "Volatility",
      riskType: "Unhedged",
      maxLoss: 25000,
      maxProfit: "Unlimited",
      pop: 45,
      capital: 120000,
      timeframe: "Intraday",
      legs: 2,
      badge: "Advanced",
    },
  ],
  "Weekly expiry plays": [
    {
      id: "s3",
      name: "NIFTY Iron Condor (Weekly)",
      bias: "Range-bound",
      riskType: "Hedged credit",
      maxLoss: 8000,
      maxProfit: 7000,
      pop: 72,
      capital: 60000,
      timeframe: "This expiry",
      legs: 4,
      badge: "Low margin",
    },
  ],
  "Hedging ideas": [
    {
      id: "s4",
      name: "Index Put Hedge",
      bias: "Protection",
      riskType: "Hedge",
      maxLoss: 0,
      maxProfit: "Limited",
      pop: 100,
      capital: 10000,
      timeframe: "1–2 months",
      legs: 1,
      badge: "Beginner",
    },
  ],
  "Beginner friendly": [
    {
      id: "s5",
      name: "Covered Call on NIFTY",
      bias: "Mildly bullish",
      riskType: "Hedged",
      maxLoss: "Stock risk",
      maxProfit: 9000,
      pop: 65,
      capital: 250000,
      timeframe: "1–3 months",
      legs: 2,
      badge: "Beginner",
    },
  ],
};

function Futureandoption() {
  const [positionTab, setPositionTab] = useState("Positions");
  const [activeStrategyTab, setActiveStrategyTab] = useState(
    strategyTabs[0]
  );
  const [selectedItem, setSelectedItem] = useState(null); // position or strategy

  // scroll-in animations (same idea as MF page)
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("fo-show");
          }
        });
      },
      { threshold: 0.2 }
    );

    const els = document.querySelectorAll(".fo-animate");
    els.forEach((el) => observer.observe(el));

    return () => {
      els.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  const formatCurrency = (num) =>
    "₹" + Number(num).toLocaleString("en-IN");

  // Choose preview data type
  const openPreviewFromPosition = (pos) =>
    setSelectedItem({ ...pos, itemType: "position" });

  const openPreviewFromStrategy = (stg) =>
    setSelectedItem({ ...stg, itemType: "strategy" });

  return (
    <div className="app">
      <Navbar />

      {/* HERO */}
      <main className="fo-hero">
        <div className="fo-hero-inner fo-animate">
          <div className="fo-hero-left">
            <div className="fo-hero-icon">⚡</div>
            <h1 className="fo-hero-heading">
              Smart F&amp;O trading, simplified.
            </h1>
            <p className="fo-hero-text">
              Trade futures &amp; options with clean analytics, risk
              controls and powerful strategy tools.
            </p>
            <button
              className="fo-hero-cta"
              onClick={() => (window.location.href = "/dashboard")}
            >
              Activate F&amp;O{" "}
              <span className="fo-hero-cta-arrow">→</span>
            </button>
          </div>

          <div className="fo-hero-right">
            <div className="fo-hero-mock">
              <div className="fo-hero-mock-pill">Today’s MTM +₹3,400</div>
              <div className="fo-hero-mock-box">
                <span className="fo-hero-mock-label">Open positions</span>
                <span className="fo-hero-mock-value">+₹7,250</span>
              </div>
              <div className="fo-hero-mock-bar" />
              <div className="fo-hero-mock-badge">
                Hedged strategies • Live Greeks
              </div>
            </div>
          </div>
        </div>
      </main>

      <div className="fo-page-wrapper">
        {/* ===== NEW: OPTION CHAINS IN A GLANCE (below hero) ===== */}
        <section className="fo-option-chain fo-animate">
          <div className="fo-option-chain-inner">
            {/* LEFT: text */}
            <div className="fo-option-chain-left">
              <div className="fo-option-chain-icon">🔗</div>
              <h2 className="fo-option-chain-title">
                Option chains in a glance
              </h2>
              <p className="fo-option-chain-text">
                Get a birds-eye view of all index and stock options in one
                place.
              </p>
              <button
                className="fo-option-chain-cta"
                onClick={() => alert("Option chain tool coming soon 🚀")}
              >
                Try it out{" "}
                <span className="fo-option-chain-cta-arrow">→</span>
              </button>
            </div>

            {/* RIGHT: image */}
            <div className="fo-option-chain-right">
              <img
                src={optionChainImg}
                alt="Option chain view"
                className="fo-option-chain-image"
              />
            </div>
          </div>
        </section>

        {/* 1. Quick F&O Snapshot */}
        <section className="fo-section fo-snapshot fo-animate">
          <div className="fo-section-header">
            <div>
              <h2>Quick F&amp;O snapshot</h2>
              <p>See your P&amp;L, MTM and margin health at a glance.</p>
            </div>
            <div className="fo-status-wrap">
              <span className="fo-status-pill">Prices: Live ⏱</span>
              <span className="fo-status-sub">
                F&amp;O quotes may be delayed by up to 1 minute.
              </span>
            </div>
          </div>

          <div className="fo-snapshot-cards">
            <div className="fo-snap-card fo-hover">
              <span className="fo-snap-label">Open positions P&amp;L</span>
              <span
                className={`fo-snap-value ${
                  foSnapshot.openPnl >= 0 ? "pos" : "neg"
                }`}
              >
                {foSnapshot.openPnl >= 0 ? "+" : ""}
                {formatCurrency(Math.abs(foSnapshot.openPnl))}
              </span>
              <span className="fo-snap-sub">
                Across all F&amp;O contracts
              </span>
            </div>

            <div className="fo-snap-card fo-hover">
              <span className="fo-snap-label">Today&apos;s MTM</span>
              <span
                className={`fo-snap-value ${
                  foSnapshot.todayMtm >= 0 ? "pos" : "neg"
                }`}
              >
                {foSnapshot.todayMtm >= 0 ? "+" : ""}
                {formatCurrency(Math.abs(foSnapshot.todayMtm))}
              </span>
              <span className="fo-snap-sub">
                Real-time mark-to-market
              </span>
            </div>

            <div className="fo-snap-card fo-hover">
              <span className="fo-snap-label">Margin summary</span>
              <span className="fo-snap-value">
                {formatCurrency(foSnapshot.marginUsed)}
              </span>
              <span className="fo-snap-sub">
                Margin used • Available:{" "}
                <strong>
                  {formatCurrency(foSnapshot.marginAvailable)}
                </strong>
              </span>
            </div>
          </div>

          {/* ✅ colourful sparkline removed as requested */}
        </section>

        {/* 2. Positions & Watchlist */}
        <section className="fo-section fo-animate">
          <div className="fo-section-header">
            <div>
              <h2>Your F&amp;O positions &amp; watchlist</h2>
              <p>Track open contracts, P&amp;L and margin in one place.</p>
            </div>
            <div className="fo-pos-tabs">
              <button
                className={`fo-pos-tab ${
                  positionTab === "Positions" ? "active" : ""
                }`}
                onClick={() => setPositionTab("Positions")}
              >
                Positions
              </button>
              <button
                className={`fo-pos-tab ${
                  positionTab === "Watchlist" ? "active" : ""
                }`}
                onClick={() => setPositionTab("Watchlist")}
              >
                Watchlist
              </button>
            </div>
          </div>

          {positionTab === "Positions" ? (
            <div className="fo-table-wrapper fo-hover">
              <table className="fo-table">
                <thead>
                  <tr>
                    <th>Contract</th>
                    <th>Qty / Side</th>
                    <th>Avg / LTP</th>
                    <th>Today P&amp;L</th>
                    <th>Overall P&amp;L</th>
                    <th>Margin</th>
                    <th>Greeks (Δ / Θ / Vega)</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {foPositions.map((p) => (
                    <tr
                      key={p.id}
                      className="fo-row-clickable"
                      onClick={() => openPreviewFromPosition(p)}
                    >
                      <td>
                        <div className="fo-contract-main">
                          <span className="fo-contract-name">
                            {p.contract}
                          </span>
                          <span className="fo-chip">
                            {p.type} • {p.optionType || "FUT"}{" "}
                            {p.expiry && `• ${p.expiry}`}
                          </span>
                        </div>
                      </td>
                      <td>
                        <span className="fo-qty-chip">
                          {p.side === "Buy" ? "+" : "-"}
                          {p.qty}
                        </span>
                      </td>
                      <td>
                        <div className="fo-two-text">
                          <span>Avg: {p.avgPrice.toFixed(2)}</span>
                          <span>LTP: {p.ltp.toFixed(2)}</span>
                        </div>
                      </td>
                      <td>
                        <span
                          className={`fo-pill ${
                            p.todayPnl >= 0
                              ? "fo-pill-pos"
                              : "fo-pill-neg"
                          }`}
                        >
                          {p.todayPnl >= 0 ? "+" : "-"}
                          {formatCurrency(Math.abs(p.todayPnl))}
                        </span>
                      </td>
                      <td>
                        <span
                          className={`fo-pill ${
                            p.overallPnl >= 0
                              ? "fo-pill-pos"
                              : "fo-pill-neg"
                          }`}
                        >
                          {p.overallPnl >= 0 ? "+" : "-"}
                          {formatCurrency(Math.abs(p.overallPnl))}
                        </span>
                      </td>
                      <td>{formatCurrency(p.margin)}</td>
                      <td>
                        <span className="fo-mini-greeks">
                          Δ {p.delta.toFixed(2)} • Θ {p.theta.toFixed(1)} • V{" "}
                          {p.vega.toFixed(1)}
                        </span>
                      </td>
                      <td>
                        <button
                          className="fo-outline-small"
                          onClick={(e) => {
                            e.stopPropagation();
                            alert("Exit order flow coming soon 🚀");
                          }}
                        >
                          Exit
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="fo-table-wrapper fo-hover">
              <table className="fo-table">
                <thead>
                  <tr>
                    <th>Contract</th>
                    <th>LTP / % chg</th>
                    <th>IV</th>
                    <th>OI / Volume</th>
                    <th>Delta</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {foWatchlist.map((w) => (
                    <tr
                      key={w.id}
                      className="fo-row-clickable"
                      onClick={() => openPreviewFromPosition(w)}
                    >
                      <td>
                        <div className="fo-contract-main">
                          <span className="fo-contract-name">
                            {w.contract}
                          </span>
                          <span className="fo-chip">
                            {w.type} • {w.optionType} • {w.expiry}
                          </span>
                        </div>
                      </td>
                      <td>
                        <div className="fo-two-text">
                          <span>{w.ltp.toFixed(2)}</span>
                          <span
                            className={
                              w.change >= 0
                                ? "fo-text-pos"
                                : "fo-text-neg"
                            }
                          >
                            {w.change >= 0 ? "+" : ""}
                            {w.change.toFixed(2)}%
                          </span>
                        </div>
                      </td>
                      <td>{w.iv.toFixed(1)}%</td>
                      <td>
                        <div className="fo-two-text">
                          <span>OI: {w.oi}</span>
                          <span>Vol: {w.volume}</span>
                        </div>
                      </td>
                      <td>{w.delta.toFixed(2)}</td>
                      <td>
                        <button
                          className="fo-star-btn"
                          onClick={(e) => {
                            e.stopPropagation();
                            alert("Watchlist toggle coming soon ⭐");
                          }}
                        >
                          ☆
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <button
            className="fo-secondary-btn"
            onClick={() =>
              alert("F&O contract search with filters coming soon 😊")
            }
          >
            + Add contracts to watchlist
          </button>
        </section>

        {/* 3. Strategy ideas */}
        <section className="fo-section fo-animate">
          <div className="fo-section-header">
            <div>
              <h2>F&amp;O strategy ideas for you</h2>
              <p>Discover hedged spreads, weekly plays and hedging ideas.</p>
            </div>
          </div>

          <div className="fo-tabs">
            {strategyTabs.map((tab) => (
              <button
                key={tab}
                className={`fo-tab-btn ${
                  tab === activeStrategyTab ? "active" : ""
                }`}
                onClick={() => setActiveStrategyTab(tab)}
              >
                {tab}
              </button>
            ))}
          </div>

          <div className="fo-table-wrapper fo-hover">
            <table className="fo-table">
              <thead>
                <tr>
                  <th>Strategy</th>
                  <th>Bias / Type</th>
                  <th>Max loss</th>
                  <th>Max profit</th>
                  <th>POP</th>
                  <th>Capital</th>
                  <th>Time frame</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {strategyData[activeStrategyTab].map((s) => (
                  <tr
                    key={s.id}
                    className="fo-row-clickable"
                    onClick={() => openPreviewFromStrategy(s)}
                  >
                    <td>
                      <div className="fo-contract-main">
                        <span className="fo-contract-name">{s.name}</span>
                        <span className="fo-chip">
                          {s.legs} legs • {s.riskType}
                        </span>
                      </div>
                    </td>
                    <td>
                      <div className="fo-two-text">
                        <span>{s.bias}</span>
                        <span className="fo-mini-label">{s.riskType}</span>
                      </div>
                    </td>
                    <td>
                      {typeof s.maxLoss === "number"
                        ? formatCurrency(s.maxLoss)
                        : s.maxLoss}
                    </td>
                    <td>
                      {typeof s.maxProfit === "number"
                        ? formatCurrency(s.maxProfit)
                        : s.maxProfit}
                    </td>
                    <td>
                      <span
                        className={`fo-pill ${
                          s.pop >= 60 ? "fo-pill-pos" : ""
                        }`}
                      >
                        {s.pop}%
                      </span>
                    </td>
                    <td>{formatCurrency(s.capital)}</td>
                    <td>{s.timeframe}</td>
                    <td>
                      {s.badge && (
                        <span className="fo-badge">{s.badge}</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        {/* 4. Detail preview panel */}
        {selectedItem && (
          <section className="fo-section fo-detail-panel fo-animate">
            <div className="fo-detail-header">
              <div>
                <span className="fo-detail-logo">F&amp;O</span>
                <div>
                  <h3>{selectedItem.contract || selectedItem.name}</h3>
                  <div className="fo-detail-chips">
                    {selectedItem.itemType === "position" && (
                      <>
                        <span className="fo-chip fo-detail-chip">
                          {selectedItem.type || "Option"}
                        </span>
                        {selectedItem.optionType && (
                          <span className="fo-chip fo-detail-chip">
                            {selectedItem.optionType}
                          </span>
                        )}
                        {selectedItem.expiry && (
                          <span className="fo-chip fo-detail-chip">
                            {selectedItem.expiry}
                          </span>
                        )}
                      </>
                    )}
                    {selectedItem.itemType === "strategy" && (
                      <>
                        <span className="fo-chip fo-detail-chip">
                          {selectedItem.bias}
                        </span>
                        <span className="fo-chip fo-detail-chip">
                          {selectedItem.riskType}
                        </span>
                      </>
                    )}
                  </div>
                </div>
              </div>
              <div className="fo-detail-rating">Risk: High ⚠️</div>
            </div>

            <div className="fo-detail-body">
              {/* Left: chart area */}
              <div className="fo-detail-chart-block">
                <div className="fo-detail-chart-tabs">
                  <button className="active">1D</button>
                  <button>5D</button>
                  <button>1M</button>
                </div>
                <div className="fo-detail-chart" />
                <span className="fo-detail-chart-caption">
                  Price &amp; payoff preview – connect to real F&amp;O data
                  later.
                </span>
              </div>

              {/* Right: metrics grid */}
              <div className="fo-detail-grid">
                <div>
                  <span className="fo-detail-label">Lot size</span>
                  <span className="fo-detail-value">
                    50 units (example)
                  </span>
                </div>
                <div>
                  <span className="fo-detail-label">
                    Margin required
                  </span>
                  <span className="fo-detail-value">
                    {selectedItem.itemType === "position"
                      ? formatCurrency(selectedItem.margin || 60000)
                      : formatCurrency(selectedItem.capital || 60000)}
                  </span>
                </div>
                <div>
                  <span className="fo-detail-label">Max profit</span>
                  <span className="fo-detail-value">
                    {selectedItem.maxProfit
                      ? typeof selectedItem.maxProfit === "number"
                        ? formatCurrency(selectedItem.maxProfit)
                        : selectedItem.maxProfit
                      : "Variable"}
                  </span>
                </div>
                <div>
                  <span className="fo-detail-label">Max loss</span>
                  <span className="fo-detail-value">
                    {selectedItem.maxLoss
                      ? typeof selectedItem.maxLoss === "number"
                        ? formatCurrency(selectedItem.maxLoss)
                        : selectedItem.maxLoss
                      : "Varies"}
                  </span>
                </div>
                <div>
                  <span className="fo-detail-label">
                    POP (prob. of profit)
                  </span>
                  <span className="fo-detail-value">
                    {selectedItem.pop ? `${selectedItem.pop}%` : "—"}
                  </span>
                </div>
                <div>
                  <span className="fo-detail-label">
                    Underlying spot
                  </span>
                  <span className="fo-detail-value">
                    ₹22,450 (sample)
                  </span>
                </div>
              </div>

              <div className="fo-detail-note">
                Futures &amp; Options are leveraged products and can be very
                risky. Trade only if you understand the risks.
              </div>
            </div>

            <div className="fo-detail-actions">
              <button className="fo-primary-btn">Place order</button>
              <button className="fo-outline-btn">
                Add to watchlist
              </button>
              <button className="fo-link-btn">
                See full option chain →
              </button>
            </div>
          </section>
        )}

        {/* 5. Tools strip */}
        <section className="fo-section fo-animate">
          <div className="fo-section-header">
            <div>
              <h2>Tools to trade F&amp;O smarter</h2>
              <p>
                View option chains, build strategies, simulate payoffs and
                check margin before you trade.
              </p>
            </div>
          </div>

          <div className="fo-tools-grid">
            <div className="fo-tool-card fo-hover">
              <div className="fo-tool-icon">📊</div>
              <h3>Option Chain</h3>
              <p>View calls &amp; puts with strikes, IV and OI.</p>
              <button className="fo-link-btn">
                Open option chain →
              </button>
            </div>
            <div className="fo-tool-card fo-hover">
              <div className="fo-tool-icon">🧩</div>
              <h3>Strategy Builder</h3>
              <p>Combine multiple legs and see margin &amp; payoff.</p>
              <button className="fo-link-btn">
                Build a strategy →
              </button>
            </div>
            <div className="fo-tool-card fo-hover">
              <div className="fo-tool-icon">📈</div>
              <h3>Payoff Simulator</h3>
              <p>Simulate profit/loss at different expiry prices.</p>
              <button className="fo-link-btn">
                Try payoff simulator →
              </button>
            </div>
            <div className="fo-tool-card fo-hover">
              <div className="fo-tool-icon">💰</div>
              <h3>Margin Calculator</h3>
              <p>Know margin requirement before placing orders.</p>
              <button className="fo-link-btn">
                Check margin →
              </button>
            </div>
          </div>
        </section>

        {/* 6. Education block */}
        <section className="fo-section fo-education fo-animate">
          <div className="fo-section-header">
            <div>
              <h2>New to Futures &amp; Options?</h2>
              <p>Understand leverage, margin and risk before you begin.</p>
            </div>
          </div>

          <div className="fo-edu-content fo-hover">
            <div className="fo-edu-left">
              <span className="fo-edu-icon">ℹ️</span>
              <ul>
                <li>
                  What are futures &amp; options and how do they work?
                </li>
                <li>
                  Understanding leverage, margin and mark-to-market
                </li>
                <li>
                  How to manage risk with hedging &amp; position sizing
                </li>
              </ul>
            </div>
            <div className="fo-edu-right">
              <p className="fo-disclaimer">
                F&amp;O are complex, leveraged products and can be very
                risky. You may lose more than your initial investment in
                certain cases.
              </p>
              <p className="fo-horizon-hint">
                Trade F&amp;O only if you understand the risks and product
                features. Use hedged strategies where possible.
              </p>
            </div>
          </div>
        </section>

        {/* 7. CTA banner */}
        <section className="fo-section fo-cta fo-animate">
          <div className="fo-cta-inner">
            <div>
              <h2>Start trading F&amp;O with smarter tools.</h2>
              <p>
                Low brokerage, fast execution and a powerful strategy
                builder.
              </p>
            </div>
            <div className="fo-cta-actions">
              <button
                className="fo-cta-btn"
                onClick={() => (window.location.href = "/dashboard")}
              >
                Activate F&amp;O now
              </button>
              <button className="fo-link-btn fo-cta-link">
                Explore F&amp;O strategies →
              </button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}

export default Futureandoption;
