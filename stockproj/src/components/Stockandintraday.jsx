// src/components/Stockandintraday.jsx
import React, { useState, useEffect } from "react";
import "./Mainpage.css";
import "./Stockandintraday.css";

import PhoneLeft from "../assets/si2.png";
import PhoneRight from "../assets/si1.png";

import Navbar from "../components/Navbar";

function StocksIntradayPage() {
  // ====== DUMMY DATA ======
  const indexSnapshot = [
    { name: "NIFTY 50", value: "22,450.35", change: "+0.82%", isUp: true },
    { name: "SENSEX", value: "74,210.10", change: "-0.24%", isUp: false },
    { name: "BANK NIFTY", value: "47,120.80", change: "+1.12%", isUp: true },
  ];

  const watchlistInitial = [
    {
      name: "Tata Consultancy Services",
      symbol: "TCS",
      ltp: "3,905.60",
      change: "+1.20%",
      changeAbs: "+46.35",
      volume: "18.2L",
    },
    {
      name: "Infosys",
      symbol: "INFY",
      ltp: "1,520.40",
      change: "-0.85%",
      changeAbs: "-13.10",
      volume: "25.4L",
    },
    {
      name: "Reliance Industries",
      symbol: "RELIANCE",
      ltp: "2,780.15",
      change: "+0.34%",
      changeAbs: "+9.30",
      volume: "32.1L",
    },
  ];

  const intradayDataByTab = {
    gainers: [
      {
        name: "Adani Ports",
        symbol: "ADANIPORTS",
        price: "1,420.50",
        change: "+6.32%",
        highLow: "1,432.00 / 1,325.10",
        tag: "High Volume",
      },
      {
        name: "Tata Steel",
        symbol: "TATASTEEL",
        price: "164.30",
        change: "+5.18%",
        highLow: "165.40 / 156.80",
        tag: "Near Day High",
      },
    ],
    losers: [
      {
        name: "Wipro",
        symbol: "WIPRO",
        price: "466.10",
        change: "-3.45%",
        highLow: "484.30 / 462.20",
        tag: "Breakout",
      },
    ],
    active: [
      {
        name: "ICICI Bank",
        symbol: "ICICIBANK",
        price: "1,045.70",
        change: "+1.15%",
        highLow: "1,052.40 / 1,022.35",
        tag: "High Volume",
      },
    ],
    highlow: [
      {
        name: "Maruti Suzuki",
        symbol: "MARUTI",
        price: "12,420.00",
        change: "+2.40%",
        highLow: "12,480.00 / 11,960.00",
        tag: "52W High",
      },
    ],
  };

  // ====== STATE ======
  const [watchlist, setWatchlist] = useState(watchlistInitial);
  const [starred, setStarred] = useState(
    () => new Set(watchlistInitial.map((s) => s.symbol))
  );
  const [activeTab, setActiveTab] = useState("gainers");

  // ====== SCROLL ANIMATIONS (for all major blocks) ======
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("stocks-show");
          }
        });
      },
      { threshold: 0.2 }
    );

    const animated = document.querySelectorAll(".stocks-animate");
    animated.forEach((el) => observer.observe(el));

    return () => {
      animated.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  // ====== HANDLERS ======
  const toggleStar = (symbol) => {
    setStarred((prev) => {
      const copy = new Set(prev);
      if (copy.has(symbol)) copy.delete(symbol);
      else copy.add(symbol);
      return copy;
    });
  };

  const handleAddToWatchlistClick = () => {
    alert("In real app this would open a stock search modal.");
  };

  return (
    <div className="app">
      <Navbar />

      {/* ========= HERO ========= */}
      <main className="stocks-hero stocks-animate">
        <div className="stocks-hero-left">
          <div className="stocks-hero-tag">
            <span className="stocks-hero-tag-dot" />
            Live market view
          </div>

          <h1 className="stocks-hero-title">
            <span>Markets in a</span>
            <span>snapshot</span>
          </h1>

          <p className="stocks-hero-subtitle">
            Simplified enough for beginners. Detailed enough for experts – all
            your intraday data on a single, clean screen.
          </p>

          <ul className="stocks-hero-points">
            <li>Track Nifty, Sensex and Bank Nifty in one place.</li>
            <li>Pin your favourite stocks to a live watchlist.</li>
            <li>Spot intraday movers with ready-made scanners.</li>
          </ul>

          <div className="stocks-hero-cta">
            <button
              className="stocks-primary-btn"
              onClick={() => (window.location.href = "/dashboard")}
            >
              Try it out
            </button>
            <span className="stocks-secondary-link">
              See live market demo
            </span>
          </div>
        </div>

        <div className="stocks-hero-right">
          <img
            src={PhoneLeft}
            alt="Watchlist and market overview"
            className="phone-image phone-left"
          />
          <img
            src={PhoneRight}
            alt="Intraday chart and buy/sell panel"
            className="phone-image phone-right"
          />
        </div>
      </main>

      {/* ========= BEAUTIFUL HEADING (like screenshot) ========= */}
      <section className="stocks-heading stocks-animate">
        <div className="stocks-heading-icon">
          ✨
        </div>
        <h2 className="stocks-heading-title">
          Power-packed with everything you need.
        </h2>
      </section>

      {/* ========= 1. QUICK MARKET SNAPSHOT ========= */}
      <section className="stocks-section snapshot-section stocks-animate">
        <div className="section-header">
          <div>
            <h2>Quick market snapshot</h2>
            <p>See how the market feels in under 2 seconds.</p>
          </div>

          <div className="market-status">
            <span className="status-pill status-open">
              ⏱ Market open · closes in 3h 25m
            </span>
            <span className="snapshot-delay-text">
              Data delayed by 15 mins
            </span>
          </div>
        </div>

        <div className="snapshot-cards-row">
          {indexSnapshot.map((index) => (
            <article key={index.name} className="snapshot-card">
              <header className="snapshot-card-header">
                <span className="snapshot-name">{index.name}</span>
              </header>
              <div className="snapshot-main">
                <div className="snapshot-value">{index.value}</div>
                <span
                  className={`change-pill ${
                    index.isUp ? "change-up" : "change-down"
                  }`}
                >
                  {index.change}
                </span>
              </div>

              <svg
                className="snapshot-sparkline"
                viewBox="0 0 100 30"
                preserveAspectRatio="none"
              >
                <polyline
                  className={`sparkline-path ${
                    index.isUp ? "sparkline-up" : "sparkline-down"
                  }`}
                  points={
                    index.isUp
                      ? "0,25 20,20 40,18 60,12 80,10 100,5"
                      : "0,5 20,8 40,12 60,18 80,22 100,25"
                  }
                  fill="none"
                  strokeWidth="2"
                  strokeLinecap="round"
                />
              </svg>
            </article>
          ))}
        </div>
      </section>

      {/* ========= 2. WATCHLIST ========= */}
      <section className="stocks-section watchlist-section stocks-animate">
        <div className="section-header">
          <div>
            <h2>Your watchlist</h2>
            <p>Keep your most important stocks in one place.</p>
          </div>
          <button
            className="watchlist-add-btn"
            onClick={handleAddToWatchlistClick}
          >
            + Add stocks to watchlist
          </button>
        </div>

        <div className="stocks-card">
          <table className="stocks-table">
            <thead>
              <tr>
                <th>Star</th>
                <th>Stock</th>
                <th className="has-tooltip" title="Last traded price">
                  LTP
                </th>
                <th>Change</th>
                <th className="has-tooltip" title="Total shares traded today">
                  Volume
                </th>
              </tr>
            </thead>
            <tbody>
              {watchlist.map((s) => {
                const isUp = s.change.startsWith("+");
                return (
                  <tr key={s.symbol} className="stocks-row-clickable">
                    <td
                      onClick={(e) => {
                        e.stopPropagation();
                        toggleStar(s.symbol);
                      }}
                    >
                      <button
                        className={`star-btn ${
                          starred.has(s.symbol) ? "starred" : ""
                        }`}
                        aria-label="Toggle watchlist star"
                      >
                        ★
                      </button>
                    </td>
                    <td>
                      <div className="stock-name-cell">
                        <span className="stock-symbol">{s.symbol}</span>
                        <span className="stock-name">{s.name}</span>
                      </div>
                    </td>
                    <td>{s.ltp}</td>
                    <td>
                      <span
                        className={`change-pill ${
                          isUp ? "change-up" : "change-down"
                        }`}
                      >
                        {s.change} ({s.changeAbs})
                      </span>
                    </td>
                    <td>{s.volume}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>

      {/* ========= 3. INTRADAY MOVERS ========= */}
      <section className="stocks-section movers-section stocks-animate">
        <div className="section-header">
          <div>
            <h2>Intraday movers today</h2>
            <p>Spot opportunities quickly with ready-made views.</p>
          </div>
        </div>

        <div className="movers-tabs-row">
          {[
            { id: "gainers", label: "Top Gainers" },
            { id: "losers", label: "Top Losers" },
            { id: "active", label: "Most Active" },
            { id: "highlow", label: "52W High / Low" },
          ].map((tab) => (
            <button
              key={tab.id}
              className={`movers-tab ${
                activeTab === tab.id ? "movers-tab-active" : ""
              }`}
              onClick={() => setActiveTab(tab.id)}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="stocks-card">
          <table className="stocks-table">
            <thead>
              <tr>
                <th>Stock</th>
                <th>Price</th>
                <th>% Change</th>
                <th>Day High / Low</th>
                <th>Tag</th>
              </tr>
            </thead>
            <tbody>
              {intradayDataByTab[activeTab].map((s) => {
                const isUp = s.change.startsWith("+");
                return (
                  <tr key={s.symbol} className="stocks-row-clickable">
                    <td>
                      <div className="stock-name-cell">
                        <span className="stock-symbol">{s.symbol}</span>
                        <span className="stock-name">{s.name}</span>
                      </div>
                    </td>
                    <td>{s.price}</td>
                    <td>
                      <span
                        className={`change-pill ${
                          isUp ? "change-up" : "change-down"
                        }`}
                      >
                        {s.change}
                      </span>
                    </td>
                    <td>{s.highLow}</td>
                    <td>
                      {s.tag && (
                        <span className="tag-pill tag-highlight">
                          {s.tag}
                        </span>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>

      {/* ========= 5. TOOLS ========= */}
      <section className="stocks-section tools-section stocks-animate">
        <h2 className="section-title">Intraday tools that help you decide</h2>

        <div className="tools-row">
          <div className="tool-card">
            <div className="tool-icon">⏰</div>
            <h3>Price alerts</h3>
            <p>Get notified when a stock crosses your desired price.</p>
            <button className="tool-link">Try now →</button>
          </div>

          <div className="tool-card">
            <div className="tool-icon">🛡</div>
            <h3>Bracket &amp; cover orders</h3>
            <p>Limit risk with target and stop-loss in one order.</p>
            <button className="tool-link">Try now →</button>
          </div>

          <div className="tool-card">
            <div className="tool-icon">📊</div>
            <h3>Option chain</h3>
            <p>See calls and puts in one clean options ladder.</p>
            <button className="tool-link">Try now →</button>
          </div>

          <div className="tool-card">
            <div className="tool-icon">🔍</div>
            <h3>Predefined screeners</h3>
            <p>Scan for high volume breakouts, gap-ups and more.</p>
            <button className="tool-link">Try now →</button>
          </div>
        </div>
      </section>

      {/* ========= 6. EDUCATION ========= */}
      <section className="stocks-section education-section stocks-animate">
        <div className="education-card">
          <div>
            <h2>New to intraday trading?</h2>
            <p>
              Learn the basics before you place your first trade. Intraday can
              be powerful – and risky.
            </p>

            <ul className="education-links">
              <li>What is intraday trading?</li>
              <li>Basic risk management rules</li>
              <li>How to use stop-loss effectively</li>
            </ul>
          </div>

          <div className="education-disclaimer">
            <strong>Disclaimer:</strong> Intraday trading involves higher risk.
            Please trade only with money you can afford to lose.
          </div>
        </div>
      </section>

      {/* ========= 7. CTA BANNER ========= */}
      <section className="stocks-cta-banner stocks-animate">
        <div className="stocks-cta-text">
          <h3>Ready to place your first intraday trade?</h3>
          <p>Open your account in 5 minutes with full digital KYC.</p>
        </div>
        <button
          className="stocks-cta-btn"
          onClick={() => (window.location.href = "/dashboard")}
        >
          Open Demat &amp; Trading Account
        </button>
      </section>
           
    </div>
  );
}

export default StocksIntradayPage;
