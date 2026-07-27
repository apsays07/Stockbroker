import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { SignedIn, SignedOut, SignInButton, UserButton } from "@clerk/clerk-react";
import "./ExactMarketHeader.css";

const ExactMarketHeader = ({ activeTab = "Stocks", onSelectIndex }) => {
  const navigate = useNavigate();
  const [currentTab, setCurrentTab] = useState(activeTab);

  const handleTabClick = (tab) => {
    setCurrentTab(tab);
    if (tab === "Stocks") navigate("/dashboard");
    else if (tab === "F&O") navigate("/Futureandoption");
    else if (tab === "Mutual Funds") navigate("/mutual-funds");
  };

  return (
    <div className="exact-header-wrapper">
      {/* ===== TOP NAVBAR ===== */}
      <header className="exact-navbar">
        {/* Left Nav Tabs */}
        <div className="exact-nav-tabs">
          {["Stocks", "F&O", "Mutual Funds"].map((tab) => (
            <button
              key={tab}
              className={`exact-tab-btn ${currentTab === tab ? "active" : ""}`}
              onClick={() => handleTabClick(tab)}
            >
              {tab}
              {currentTab === tab && <div className="exact-tab-indicator" />}
            </button>
          ))}
        </div>

        {/* Middle Search Bar */}
        <div className="exact-search-container">
          <svg className="exact-search-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#94A3B8" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <circle cx="11" cy="11" r="8" />
            <line x1="21" y1="21" x2="16.65" y2="16.65" />
          </svg>
          <input
            type="text"
            className="exact-search-input"
            placeholder="Search for stocks, mutual funds, ETFs..."
          />
          <span className="exact-kbd-badge">Ctrl + K</span>
        </div>

        {/* Right Action Icons & Profile */}
        <div className="exact-header-actions">
          <button className="exact-deposit-btn">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2.5" />
              <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
            </svg>
            Deposit
          </button>

          <button className="exact-bell-btn" title="Notifications">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#334155" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" />
              <path d="M10.3 21a1.94 1.94 0 0 0 3.4 0" />
            </svg>
            <span className="exact-bell-dot" />
          </button>

          <SignedOut>
            <SignInButton mode="modal">
              <div className="exact-avatar-circle" title="Account">A</div>
            </SignInButton>
          </SignedOut>
          <SignedIn>
            <UserButton afterSignOutUrl="/" />
          </SignedIn>
        </div>
      </header>

      {/* ===== MARKET INDICES CARD BAR ===== */}
      <div className="exact-indices-card">
        <div className="exact-indices-flex">
          {/* Index 1: NIFTY 50 */}
          <div className="exact-index-item">
            <div className="exact-index-top">
              <span className="exact-index-label">NIFTY 50</span>
            </div>
            <div className="exact-index-bottom">
              <span className="exact-index-price">23,502.05</span>
              <div className="exact-index-change-col green">
                <span className="exact-pct-badge">+0.61%</span>
                <span className="exact-abs-val">+142.50</span>
              </div>
              <div className="exact-sparkline-wrap">
                <svg width="85" height="34" viewBox="0 0 85 34">
                  <defs>
                    <linearGradient id="grad-green-nifty" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="#00C28E" stopOpacity="0.3" />
                      <stop offset="100%" stopColor="#00C28E" stopOpacity="0.0" />
                    </linearGradient>
                  </defs>
                  <path
                    d="M 0,26 C 15,24 25,20 35,16 C 45,18 55,10 65,8 C 75,9 80,4 85,3 L 85,34 L 0,34 Z"
                    fill="url(#grad-green-nifty)"
                  />
                  <path
                    d="M 0,26 C 15,24 25,20 35,16 C 45,18 55,10 65,8 C 75,9 80,4 85,3"
                    fill="none"
                    stroke="#00C28E"
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              </div>
            </div>
          </div>

          <div className="exact-divider" />

          {/* Index 2: SENSEX */}
          <div className="exact-index-item">
            <div className="exact-index-top">
              <span className="exact-index-label">SENSEX</span>
            </div>
            <div className="exact-index-bottom">
              <span className="exact-index-price">77,232.12</span>
              <div className="exact-index-change-col green">
                <span className="exact-pct-badge">+0.64%</span>
                <span className="exact-abs-val">+490.80</span>
              </div>
              <div className="exact-sparkline-wrap">
                <svg width="85" height="34" viewBox="0 0 85 34">
                  <defs>
                    <linearGradient id="grad-green-sensex" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="#00C28E" stopOpacity="0.3" />
                      <stop offset="100%" stopColor="#00C28E" stopOpacity="0.0" />
                    </linearGradient>
                  </defs>
                  <path
                    d="M 0,25 C 15,22 28,26 40,15 C 52,18 64,8 75,6 C 80,7 82,4 85,3 L 85,34 L 0,34 Z"
                    fill="url(#grad-green-sensex)"
                  />
                  <path
                    d="M 0,25 C 15,22 28,26 40,15 C 52,18 64,8 75,6 C 80,7 82,4 85,3"
                    fill="none"
                    stroke="#00C28E"
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              </div>
            </div>
          </div>

          <div className="exact-divider" />

          {/* Index 3: NIFTY BANK */}
          <div className="exact-index-item">
            <div className="exact-index-top">
              <span className="exact-index-label">NIFTY BANK</span>
            </div>
            <div className="exact-index-bottom">
              <span className="exact-index-price">51,647.23</span>
              <div className="exact-index-change-col red">
                <span className="exact-pct-badge">-0.23%</span>
                <span className="exact-abs-val">-120.40</span>
              </div>
              <div className="exact-sparkline-wrap">
                <svg width="85" height="34" viewBox="0 0 85 34">
                  <defs>
                    <linearGradient id="grad-red-bank" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="#EB5757" stopOpacity="0.3" />
                      <stop offset="100%" stopColor="#EB5757" stopOpacity="0.0" />
                    </linearGradient>
                  </defs>
                  <path
                    d="M 0,4 C 15,7 25,12 38,18 C 50,14 62,22 72,25 C 78,24 82,28 85,30 L 85,34 L 0,34 Z"
                    fill="url(#grad-red-bank)"
                  />
                  <path
                    d="M 0,4 C 15,7 25,12 38,18 C 50,14 62,22 72,25 C 78,24 82,28 85,30"
                    fill="none"
                    stroke="#EB5757"
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              </div>
            </div>
          </div>

          <div className="exact-divider" />

          {/* Index 4: INDIA VIX */}
          <div className="exact-index-item">
            <div className="exact-index-top">
              <span className="exact-index-label">INDIA VIX</span>
            </div>
            <div className="exact-index-bottom">
              <span className="exact-index-price">13.52</span>
              <div className="exact-index-change-col red">
                <span className="exact-pct-badge">-1.10%</span>
                <span className="exact-abs-val">-0.15</span>
              </div>
              <div className="exact-sparkline-wrap">
                <svg width="85" height="34" viewBox="0 0 85 34">
                  <defs>
                    <linearGradient id="grad-red-vix" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="#EB5757" stopOpacity="0.3" />
                      <stop offset="100%" stopColor="#EB5757" stopOpacity="0.0" />
                    </linearGradient>
                  </defs>
                  <path
                    d="M 0,6 C 15,4 28,15 C 40,12 55,20 C 65,24 75,22 85,28 L 85,34 L 0,34 Z"
                    fill="url(#grad-red-vix)"
                  />
                  <path
                    d="M 0,6 C 15,4 28,15 C 40,12 55,20 C 65,24 75,22 85,28"
                    fill="none"
                    stroke="#EB5757"
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              </div>
            </div>
          </div>

          <div className="exact-divider" />

          {/* Far Right: Market Status */}
          <div className="exact-market-status">
            <span className="exact-market-text">Market is</span>
            <span className="exact-status-badge open">Open</span>
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#64748B" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="m6 9 6 6 6-6" />
            </svg>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ExactMarketHeader;
