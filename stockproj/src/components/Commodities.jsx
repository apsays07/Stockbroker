import React, { useEffect, useState } from "react";
import "./Commodities.css";
import Navbar from "./Navbar";

// ===== SAMPLE STATIC DATA =====

const coSnapshot = {
  openPnl: 5840,
  todayMtm: 1950,
  marginUsed: 95000,
  marginAvailable: 45000,
  marginHealth: "OK", // or "LOW"
};
const commodityTicker = [
  {
    id: "crude-mini",
    name: "Crude Oil Mini",
    price: "₹5,243.00",
    icon: "🛢️",
  },
  {
    id: "gold-mini",
    name: "Gold Mini",
    price: "₹1,33,532.00",
    icon: "🪙",
  },
  {
    id: "silver-mini",
    name: "Silver Mini",
    price: "₹1,98,354.00",
    icon: "🥈",
  },
  {
    id: "natgas-mini",
    name: "Natural Gas Mini",
    price: "₹377.00",
    icon: "💧",
  },
  {
    id: "copper-mini", // 🆕 NEW
    name: "Copper Mini",
    price: "₹812.00",
    icon: "🔩",
  },
];


const coPositions = [
  {
    id: 1,
    contract: "GOLD 05 JUN FUT",
    assetClass: "Bullion",
    side: "Buy",
    qtyLots: 1,
    lotSize: "1 kg",
    avgPrice: 72450,
    ltp: 73120,
    todayPnl: 2450,
    overallPnl: 3840,
    margin: 55000,
    tickSize: "₹100",
  },
  {
    id: 2,
    contract: "CRUDEOIL 19 APR FUT",
    assetClass: "Energy",
    side: "Sell",
    qtyLots: 2,
    lotSize: "100 barrels",
    avgPrice: 6850,
    ltp: 6780,
    todayPnl: 1400,
    overallPnl: 2000,
    margin: 40000,
    tickSize: "₹10",
  },
];

const coWatchlist = [
  {
    id: "cw1",
    contract: "SILVERMIC 05 MAY FUT",
    assetClass: "Bullion",
    ltp: 93550,
    changePct: 1.25,
    volume: "1.2L",
    oi: "85K",
    dayLow: 92100,
    dayHigh: 93880,
    lotSize: "1 kg",
    tickSize: "₹1",
  },
  {
    id: "cw2",
    contract: "CRUDEOILM 19 APR FUT",
    assetClass: "Energy",
    ltp: 6780,
    changePct: -0.75,
    volume: "2.4L",
    oi: "1.1L",
    dayLow: 6710,
    dayHigh: 6840,
    lotSize: "10 barrels",
    tickSize: "₹1",
  },
];

const ideaTabs = [
  "Gold & Silver swings",
  "Crude & Natural Gas moves",
  "Base metals momentum",
  "Agri hedging ideas",
  "Beginner-friendly contracts",
];

const ideasData = {
  "Gold & Silver swings": [
    {
      id: "i1",
      name: "Gold intraday breakout",
      type: "Bullion",
      riskLabel: "Momentum",
      maxLoss: 6000,
      maxProfit: 12000,
      capital: 55000,
      timeframe: "Intraday",
      badge: "High volatility",
    },
    {
      id: "i2",
      name: "Silver mini swing trade",
      type: "Bullion",
      riskLabel: "Swing",
      maxLoss: 8000,
      maxProfit: 18000,
      capital: 65000,
      timeframe: "2–5 days",
      badge: "Hedged",
    },
  ],
  "Crude & Natural Gas moves": [
    {
      id: "i3",
      name: "Crude oil intraday scalp",
      type: "Energy",
      riskLabel: "Intraday",
      maxLoss: 5000,
      maxProfit: 9000,
      capital: 45000,
      timeframe: "Intraday",
      badge: "News driven",
    },
  ],
  "Base metals momentum": [
    {
      id: "i4",
      name: "Copper short-term breakout",
      type: "Base metal",
      riskLabel: "Momentum",
      maxLoss: 7000,
      maxProfit: 15000,
      capital: 50000,
      timeframe: "3–7 days",
      badge: "Trend",
    },
  ],
  "Agri hedging ideas": [
    {
      id: "i5",
      name: "Soybean harvest hedge",
      type: "Agri",
      riskLabel: "Hedge",
      maxLoss: 0,
      maxProfit: "Limited",
      capital: 35000,
      timeframe: "1–3 months",
      badge: "Hedge",
    },
  ],
  "Beginner-friendly contracts": [
    {
      id: "i6",
      name: "Gold mini starter",
      type: "Bullion",
      riskLabel: "Beginner",
      maxLoss: 4000,
      maxProfit: 9000,
      capital: 40000,
      timeframe: "Positional (1–2 weeks)",
      badge: "Beginner",
    },
  ],
};

function Commodities() {
  const [tab, setTab] = useState("Positions");
  const [activeIdeaTab, setActiveIdeaTab] = useState(ideaTabs[0]);
  const [selectedItem, setSelectedItem] = useState(null); // position or idea

  // ========== SCROLL-IN ANIMATIONS ==========
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("co-show");
          }
        });
      },
      { threshold: 0.2 }
    );

    const els = document.querySelectorAll(".co-animate");
    els.forEach((el) => observer.observe(el));

    return () => {
      els.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  const formatCurrency = (num) =>
    "₹" + Number(num).toLocaleString("en-IN", { maximumFractionDigits: 0 });

  const openFromPosition = (pos) =>
    setSelectedItem({ ...pos, itemType: "position" });

  const openFromIdea = (idea) =>
    setSelectedItem({ ...idea, itemType: "idea" });

  const marginStatusClass =
    coSnapshot.marginHealth === "LOW" ? "co-margin-pill-low" : "co-margin-pill-ok";

  return (
    <div className="app">
      <Navbar />
     {/* ===== AUTO MOVING COMMODITY TICKER ===== */}
<section className="co-ticker co-animate">
  <div className="co-ticker-track">
    {/* duplicate list to make seamless infinite scroll */}
    {[...commodityTicker, ...commodityTicker].map(item => (
      <div key={item.id + Math.random()} className="co-ticker-card">
        <div className="co-ticker-icon">{item.icon}</div>
        <div className="co-ticker-content">
          <span className="co-ticker-name">{item.name}</span>
          <span className="co-ticker-price">{item.price}</span>
        </div>
      </div>
    ))}
  </div>
</section>

      {/* ===== HERO ===== */}
      <main className="co-hero">
        <div className="co-hero-inner co-animate">
          {/* LEFT */}
          <div className="co-hero-left">
            <div className="co-hero-icon">🛢️</div>
            <h1 className="co-hero-heading">
              Trade commodities with confidence.
            </h1>
            <p className="co-hero-text">
              Gold, silver, crude, base metals and more – trade global
              commodities with transparent margins and clear risk.
            </p>
            <button
              className="co-hero-cta"
              onClick={() => (window.location.href = "/dashboard")}
            >
              Activate commodities segment
              <span className="co-hero-cta-arrow">→</span>
            </button>
          </div>

          {/* RIGHT – sample mock */}
          <div className="co-hero-right">
            <div className="co-hero-mock">
              <div className="co-hero-mock-pill">Gold FUT P&amp;L +₹2,450</div>
              <div className="co-hero-mock-box">
                <span className="co-hero-mock-label">Today&apos;s MTM</span>
                <span className="co-hero-mock-value">
                  +{formatCurrency(coSnapshot.todayMtm)}
                </span>
              </div>
              <div className="co-hero-mock-bar" />
              <div className="co-hero-mock-badge">
                Bullion • Energy • Base metals • Agri
              </div>
            </div>
          </div>
        </div>
      </main>

      <div className="co-page-wrapper">
        {/* 1. Quick Commodities Snapshot */}
        <section className="co-section co-snapshot co-animate">
          <div className="co-section-header">
            <div>
              <h2>Quick commodities snapshot</h2>
              <p>
                In 2 seconds, see how your commodities trading is doing
                today.
              </p>
            </div>
            <div className="co-status-wrap">
              <span className="co-status-pill">Prices: Live / Delayed ⏱</span>
              <span className="co-status-sub">
                Commodity prices may be delayed by up to 1 minute. Check
                exchange for latest quotes.
              </span>
            </div>
          </div>

          <div className="co-snapshot-cards">
            <div className="co-snap-card co-hover">
              <span className="co-snap-label">
                Open positions P&amp;L
              </span>
              <span
                className={`co-snap-value ${
                  coSnapshot.openPnl >= 0 ? "pos" : "neg"
                }`}
              >
                {coSnapshot.openPnl >= 0 ? "+" : "-"}
                {formatCurrency(Math.abs(coSnapshot.openPnl))}
              </span>
              <span className="co-snap-sub">
                Across all commodity positions
              </span>
            </div>

            <div className="co-snap-card co-hover">
              <span className="co-snap-label">Today&apos;s MTM</span>
              <span
                className={`co-snap-value ${
                  coSnapshot.todayMtm >= 0 ? "pos" : "neg"
                }`}
              >
                {coSnapshot.todayMtm >= 0 ? "+" : "-"}
                {formatCurrency(Math.abs(coSnapshot.todayMtm))}
              </span>
              <span className="co-snap-sub">
                Real-time mark-to-market
              </span>
            </div>

            <div className="co-snap-card co-hover">
              <span className="co-snap-label">Margin used</span>
              <span className="co-snap-value">
                {formatCurrency(coSnapshot.marginUsed)}
              </span>
              <span className="co-snap-sub">
                Available margin:{" "}
                <strong>{formatCurrency(coSnapshot.marginAvailable)}</strong>
              </span>
              <span className={`co-margin-pill ${marginStatusClass}`}>
                {coSnapshot.marginHealth === "LOW"
                  ? "Low margin: Add funds"
                  : "Margin: OK"}
              </span>
            </div>
          </div>

          <div className="co-sparkline-wrap">
            <div className="co-sparkline" />
            <span className="co-sparkline-label">
              Intraday commodities P&amp;L trend
            </span>
          </div>
        </section>

        {/* 2. Positions & Watchlist */}
        <section className="co-section co-animate">
          <div className="co-section-header">
            <div>
              <h2>Your commodities positions &amp; watchlist</h2>
              <p>
                Track open contracts, P&amp;L, margins and watchlist in one
                place.
              </p>
            </div>
            <div className="co-pos-tabs">
              <button
                className={`co-pos-tab ${
                  tab === "Positions" ? "active" : ""
                }`}
                onClick={() => setTab("Positions")}
              >
                Positions
              </button>
              <button
                className={`co-pos-tab ${
                  tab === "Watchlist" ? "active" : ""
                }`}
                onClick={() => setTab("Watchlist")}
              >
                Watchlist
              </button>
            </div>
          </div>

          {tab === "Positions" ? (
            <div className="co-table-wrapper co-hover">
              <table className="co-table">
                <thead>
                  <tr>
                    <th>Contract</th>
                    <th>Qty / Side</th>
                    <th>Avg / LTP</th>
                    <th>Today P&amp;L</th>
                    <th>Overall P&amp;L</th>
                    <th>Contract specs</th>
                    <th>Margin</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {coPositions.map((p) => (
                    <tr
                      key={p.id}
                      className="co-row-clickable"
                      onClick={() => openFromPosition(p)}
                    >
                      <td>
                        <div className="co-contract-main">
                          <span className="co-contract-name">
                            {p.contract}
                          </span>
                          <span className="co-chip">
                            {p.assetClass} • FUT
                          </span>
                        </div>
                      </td>
                      <td>
                        <span className="co-qty-chip">
                          {p.side === "Buy" ? "+" : "-"}
                          {p.qtyLots} lot
                          {p.qtyLots > 1 ? "s" : ""}
                        </span>
                      </td>
                      <td>
                        <div className="co-two-text">
                          <span>Avg: {p.avgPrice.toFixed(0)}</span>
                          <span>LTP: {p.ltp.toFixed(0)}</span>
                        </div>
                      </td>
                      <td>
                        <span
                          className={`co-pill ${
                            p.todayPnl >= 0
                              ? "co-pill-pos"
                              : "co-pill-neg"
                          }`}
                        >
                          {p.todayPnl >= 0 ? "+" : "-"}
                          {formatCurrency(Math.abs(p.todayPnl))}
                        </span>
                      </td>
                      <td>
                        <span
                          className={`co-pill ${
                            p.overallPnl >= 0
                              ? "co-pill-pos"
                              : "co-pill-neg"
                          }`}
                        >
                          {p.overallPnl >= 0 ? "+" : "-"}
                          {formatCurrency(Math.abs(p.overallPnl))}
                        </span>
                      </td>
                      <td>
                        <div className="co-two-text">
                          <span>Lot: {p.lotSize}</span>
                          <span>Tick: {p.tickSize}</span>
                        </div>
                      </td>
                      <td>{formatCurrency(p.margin)}</td>
                      <td>
                        <button
                          className="co-outline-small"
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
            <div className="co-table-wrapper co-hover">
              <table className="co-table">
                <thead>
                  <tr>
                    <th>Contract</th>
                    <th>LTP / % chg</th>
                    <th>Volume / OI</th>
                    <th>Day range</th>
                    <th>Specs</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {coWatchlist.map((w) => (
                    <tr
                      key={w.id}
                      className="co-row-clickable"
                      onClick={() => openFromPosition(w)}
                    >
                      <td>
                        <div className="co-contract-main">
                          <span className="co-contract-name">
                            {w.contract}
                          </span>
                          <span className="co-chip">
                            {w.assetClass} • FUT
                          </span>
                        </div>
                      </td>
                      <td>
                        <div className="co-two-text">
                          <span>{w.ltp.toFixed(0)}</span>
                          <span
                            className={
                              w.changePct >= 0
                                ? "co-text-pos"
                                : "co-text-neg"
                            }
                          >
                            {w.changePct >= 0 ? "+" : ""}
                            {w.changePct.toFixed(2)}%
                          </span>
                        </div>
                      </td>
                      <td>
                        <div className="co-two-text">
                          <span>Vol: {w.volume}</span>
                          <span>OI: {w.oi}</span>
                        </div>
                      </td>
                      <td>
                        <div className="co-two-text">
                          <span>Low: {w.dayLow}</span>
                          <span>High: {w.dayHigh}</span>
                        </div>
                      </td>
                      <td>
                        <div className="co-two-text">
                          <span>Lot: {w.lotSize}</span>
                          <span>Tick: {w.tickSize}</span>
                        </div>
                      </td>
                      <td>
                        <button
                          className="co-star-btn"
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
            className="co-secondary-btn"
            onClick={() =>
              alert("Commodity contract search with filters coming soon 😊")
            }
          >
            + Add commodity contracts to watchlist
          </button>
        </section>

        {/* 3. Commodity ideas */}
        <section className="co-section co-animate">
          <div className="co-section-header">
            <div>
              <h2>Commodity ideas for you</h2>
              <p>
                Discover bullion, energy, metals and agri ideas with clear
                risk and capital required.
              </p>
            </div>
          </div>

          <div className="co-tabs">
            {ideaTabs.map((t) => (
              <button
                key={t}
                className={`co-tab-btn ${
                  t === activeIdeaTab ? "active" : ""
                }`}
                onClick={() => setActiveIdeaTab(t)}
              >
                {t}
              </button>
            ))}
          </div>

          <div className="co-table-wrapper co-hover">
            <table className="co-table">
              <thead>
                <tr>
                  <th>Idea</th>
                  <th>Type</th>
                  <th>Max loss</th>
                  <th>Max profit</th>
                  <th>Capital</th>
                  <th>Time frame</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {ideasData[activeIdeaTab].map((s) => (
                  <tr
                    key={s.id}
                    className="co-row-clickable"
                    onClick={() => openFromIdea(s)}
                  >
                    <td>
                      <div className="co-contract-main">
                        <span className="co-contract-name">{s.name}</span>
                        <span className="co-chip">{s.riskLabel}</span>
                      </div>
                    </td>
                    <td>{s.type}</td>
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
                    <td>{formatCurrency(s.capital)}</td>
                    <td>{s.timeframe}</td>
                    <td>
                      {s.badge && (
                        <span className="co-badge">{s.badge}</span>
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
          <section className="co-section co-detail-panel co-animate">
            <div className="co-detail-header">
              <div>
                <span className="co-detail-logo">COM</span>
                <div>
                  <h3>
                    {selectedItem.contract || selectedItem.name}
                  </h3>
                  <div className="co-detail-chips">
                    {selectedItem.assetClass && (
                      <span className="co-chip co-detail-chip">
                        {selectedItem.assetClass}
                      </span>
                    )}
                    {selectedItem.itemType === "position" && (
                      <span className="co-chip co-detail-chip">
                        FUT • Intraday / Positional
                      </span>
                    )}
                    {selectedItem.itemType === "idea" && (
                      <span className="co-chip co-detail-chip">
                        {selectedItem.riskLabel}
                      </span>
                    )}
                  </div>
                </div>
              </div>
              <div className="co-detail-rating">
                Leverage: High • Risk: Medium / High
              </div>
            </div>

            <div className="co-detail-body">
              {/* left: chart */}
              <div className="co-detail-chart-block">
                <div className="co-detail-chart-tabs">
                  <button className="active">1D</button>
                  <button>5D</button>
                  <button>1M</button>
                  <button>6M</button>
                </div>
                <div className="co-detail-chart" />
                <span className="co-detail-chart-caption">
                  Price preview – connect to live commodity charts later.
                </span>
              </div>

              {/* right: metrics */}
              <div className="co-detail-grid">
                <div>
                  <span className="co-detail-label">Lot size</span>
                  <span className="co-detail-value">
                    {selectedItem.lotSize || "Varies by contract"}
                  </span>
                </div>
                <div>
                  <span className="co-detail-label">Tick size</span>
                  <span className="co-detail-value">
                    {selectedItem.tickSize || "₹1 (example)"}
                  </span>
                </div>
                <div>
                  <span className="co-detail-label">Margin required</span>
                  <span className="co-detail-value">
                    {selectedItem.margin || selectedItem.capital
                      ? formatCurrency(
                          selectedItem.margin || selectedItem.capital
                        )
                      : "Depends on contract"}
                  </span>
                </div>
                <div>
                  <span className="co-detail-label">Max profit</span>
                  <span className="co-detail-value">
                    {selectedItem.maxProfit
                      ? typeof selectedItem.maxProfit === "number"
                        ? formatCurrency(selectedItem.maxProfit)
                        : selectedItem.maxProfit
                      : "Variable"}
                  </span>
                </div>
                <div>
                  <span className="co-detail-label">Max loss</span>
                  <span className="co-detail-value">
                    {selectedItem.maxLoss
                      ? typeof selectedItem.maxLoss === "number"
                        ? formatCurrency(selectedItem.maxLoss)
                        : selectedItem.maxLoss
                      : "Varies"}
                  </span>
                </div>
                <div>
                  <span className="co-detail-label">
                    Underlying spot (sample)
                  </span>
                  <span className="co-detail-value">
                    ₹72,800 for GOLD (example)
                  </span>
                </div>
              </div>

              <div className="co-detail-note">
                Commodity futures &amp; options are leveraged and can be
                very risky. Prices are impacted by global events and
                overnight gaps. Trade only if you understand the risks and
                contract specs.
              </div>
            </div>

            <div className="co-detail-actions">
              <button className="co-primary-btn">Place order</button>
              <button className="co-outline-btn">
                Add to watchlist
              </button>
              <button className="co-link-btn">
                View full contract specs →
              </button>
            </div>
          </section>
        )}

        {/* 5. Tools strip */}
        <section className="co-section co-animate">
          <div className="co-section-header">
            <div>
              <h2>Tools to trade commodities smarter</h2>
              <p>
                Check margins, screen contracts, set alerts and plan
                hedges – all in one place.
              </p>
            </div>
          </div>

          <div className="co-tools-grid">
            <div className="co-tool-card co-hover">
              <div className="co-tool-icon">📄</div>
              <h3>Contract specs &amp; margin</h3>
              <p>See lot size, tick value and margin for each contract.</p>
              <button className="co-link-btn">
                View contract specs →
              </button>
            </div>
            <div className="co-tool-card co-hover">
              <div className="co-tool-icon">🔍</div>
              <h3>Commodity screener</h3>
              <p>Filter contracts by volume, volatility and trend.</p>
              <button className="co-link-btn">
                Open screener →
              </button>
            </div>
            <div className="co-tool-card co-hover">
              <div className="co-tool-icon">⏰</div>
              <h3>Price &amp; volatility alerts</h3>
              <p>
                Get alerts when gold, silver or crude moves sharply.
              </p>
              <button className="co-link-btn">
                Create an alert →
              </button>
            </div>
            <div className="co-tool-card co-hover">
              <div className="co-tool-icon">🛡️</div>
              <h3>Hedge planner</h3>
              <p>
                Plan hedges against physical or business exposure using
                futures.
              </p>
              <button className="co-link-btn">
                Plan a hedge →
              </button>
            </div>
          </div>
        </section>

        {/* 6. Education block */}
        <section className="co-section co-education co-animate">
          <div className="co-section-header">
            <div>
              <h2>New to commodities trading?</h2>
              <p>
                Understand contracts, margin and risk before you begin.
              </p>
            </div>
          </div>

          <div className="co-edu-content co-hover">
            <div className="co-edu-left">
              <span className="co-edu-icon">ℹ️</span>
              <ul>
                <li>
                  What are commodity futures &amp; options and how
                  deliveries work?
                </li>
                <li>
                  Understanding lot size, tick value and contract value
                </li>
                <li>
                  How margin, MTM and daily settlement work
                </li>
                <li>
                  How to use commodities for hedging your business or
                  portfolio
                </li>
              </ul>
            </div>
            <div className="co-edu-right">
              <p className="co-disclaimer">
                Commodity derivatives are leveraged products and can be
                very risky. Prices can move sharply due to global events,
                currency moves and overnight gaps.
              </p>
              <p className="co-horizon-hint">
                Trade only if you understand the risks, contract
                specifications and settlement rules. Use strict stop loss
                and maintain extra margin.
              </p>
            </div>
          </div>
        </section>

        {/* 7. CTA banner */}
        <section className="co-section co-cta co-animate">
          <div className="co-cta-inner">
            <div>
              <h2>Trade commodities with smarter tools.</h2>
              <p>
                Low brokerage, deep liquidity and analytics for gold,
                silver, crude and more.
              </p>
            </div>
            <div className="co-cta-actions">
              <button
                className="co-cta-btn"
                onClick={() => (window.location.href = "/dashboard")}
              >
                Activate commodities segment
              </button>
              <button className="co-link-btn co-cta-link">
                Explore commodity ideas →
              </button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}

export default Commodities;
