import React, { useState } from "react";
import Sidebar from "./Sidebar";
import ExactMarketHeader from "./ExactMarketHeader";
import StockDetailsView from "./StockDetailsView";
import CompanyLogo from "./CompanyLogo";
import {
  Search,
  Plus,
  Edit2,
  ChevronDown,
  Globe,
  Star,
  Check,
  X,
  Sparkles,
  Layers,
  Zap,
} from "lucide-react";
import "./WatchlistPage.css";

const initialWatchlists = [
  "Aniket's Watchlist",
  "Zomato ltd",
  "SBI",
  "Jio fina Service",
  "Etf",
];

const watchlistItemsData = [
  {
    name: "Cupid",
    ticker: "CUPID",
    price: 221.46,
    change: 8.03,
    changePercent: 3.76,
    volume: "2,47,77,700",
    low52: 120.0,
    high52: 260.0,
    up: true,
    logoBg: "#dc2626",
    logoText: "CU",
    sparkCurve: "M 2,16 L 12,12 L 22,14 L 32,8 L 42,10 L 52,6 L 66,2",
  },
  {
    name: "SPEL Semiconductor",
    ticker: "SPEL",
    price: 158.6,
    change: 4.9,
    changePercent: 3.19,
    volume: "1,19,426",
    low52: 80.0,
    high52: 210.0,
    up: true,
    logoBg: "#0284c7",
    logoText: "SP",
    sparkCurve: "M 2,18 L 10,14 L 20,16 L 30,8 L 42,12 L 54,6 L 66,3",
  },
  {
    name: "Indian Renewable Energy D...",
    ticker: "IREDA",
    subText: "6 shares",
    price: 120.29,
    change: -0.19,
    changePercent: -0.16,
    volume: "41,98,411",
    low52: 60.0,
    high52: 215.0,
    up: false,
    logoBg: "#1e3a8a",
    logoText: "IR",
    sparkCurve: "M 2,4 L 12,8 L 22,6 L 32,14 L 42,11 L 52,16 L 66,20",
  },
  {
    name: "Coal India",
    ticker: "COALINDIA",
    price: 427.5,
    change: 0.1,
    changePercent: 0.02,
    volume: "52,41,433",
    low52: 320.0,
    high52: 520.0,
    up: true,
    logoBg: "#0f172a",
    logoText: "CI",
    sparkCurve: "M 2,15 L 12,11 L 22,13 L 32,7 L 42,9 L 52,6 L 66,4",
  },
  {
    name: "ICICI Prudential Nifty Midca...",
    ticker: "ICICINIFTY",
    price: 23.78,
    change: 0.26,
    changePercent: 1.11,
    volume: "11,68,042",
    low52: 15.0,
    high52: 28.0,
    up: true,
    logoBg: "#c2410c",
    logoText: "IC",
    sparkCurve: "M 2,14 L 12,12 L 22,13 L 32,9 L 42,11 L 52,7 L 66,5",
  },
];

const presetSuggestions = [
  "🚀 Tech Giants",
  "🏦 Banking Core",
  "⚡ EV & Green",
  "💎 High Dividend",
  "📈 High Alpha",
];

const WatchlistPage = () => {
  const [activeWatchlist, setActiveWatchlist] = useState("Aniket's Watchlist");
  const [watchlists, setWatchlists] = useState(initialWatchlists);
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedStock, setSelectedStock] = useState(null);

  // Custom Modal State
  const [showModal, setShowModal] = useState(false);
  const [newWatchlistName, setNewWatchlistName] = useState("");

  const handleCreateWatchlistSubmit = (e) => {
    e.preventDefault();
    if (newWatchlistName.trim() && !watchlists.includes(newWatchlistName.trim())) {
      setWatchlists([...watchlists, newWatchlistName.trim()]);
      setActiveWatchlist(newWatchlistName.trim());
      setNewWatchlistName("");
      setShowModal(false);
    }
  };

  const filteredItems = watchlistItemsData.filter((item) =>
    item.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
    item.ticker.toLowerCase().includes(searchQuery.toLowerCase())
  );

  if (selectedStock) {
    return (
      <StockDetailsView
        stock={selectedStock}
        onBack={() => setSelectedStock(null)}
      />
    );
  }

  return (
    <div className="watchlist-exact-page">
      <Sidebar activeTab="Watchlist" />

      <div className="watchlist-exact-body">
        <ExactMarketHeader activeTab="Stocks" />

        <main className="watchlist-exact-main">
          {/* ═══ WATCHLIST CARD CONTAINER ═══ */}
          <div className="watchlist-exact-card">
            {/* Custom Watchlists Tabs Row */}
            <div className="watchlist-tabs-row">
              {watchlists.map((wl) => (
                <button
                  key={wl}
                  className={`wl-tab-btn ${activeWatchlist === wl ? "active" : ""}`}
                  onClick={() => setActiveWatchlist(wl)}
                >
                  <span>{wl}</span>
                  {activeWatchlist === wl && <div className="wl-tab-indicator" />}
                </button>
              ))}

              <button className="wl-add-btn" onClick={() => setShowModal(true)}>
                <Plus size={16} />
                <span>Watchlist</span>
              </button>
            </div>

            {/* Sub-header Bar (Search & Actions) */}
            <div className="watchlist-subheader-bar">
              <div className="wl-search-input-box">
                <Search size={16} />
                <input
                  type="text"
                  placeholder="Search your watchlist"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
              </div>

              <div className="wl-actions-group">
                <button className="wl-action-btn">
                  <Plus size={14} />
                  <span>Add stocks</span>
                </button>
                <button className="wl-action-btn">
                  <Edit2 size={14} />
                  <span>Edit</span>
                </button>
              </div>
            </div>

            {/* Watchlist Table */}
            <div className="watchlist-table-wrapper">
              <div className="watchlist-table-header">
                <span className="wl-col-company dropdown">
                  Company ({filteredItems.length}) <ChevronDown size={14} />
                </span>
                <span className="wl-col-trend">Trend</span>
                <span className="wl-col-price dropdown">
                  Mkt price <ChevronDown size={14} />
                </span>
                <span className="wl-col-chg dropdown">
                  1D change <ChevronDown size={14} />
                </span>
                <span className="wl-col-vol dropdown">
                  1D vol <ChevronDown size={14} />
                </span>
                <span className="wl-col-range">52W perf</span>
              </div>

              <div className="watchlist-table-body">
                {filteredItems.map((item, idx) => (
                  <div
                    className="watchlist-row-exact"
                    key={idx}
                    onClick={() => setSelectedStock({ name: item.name, ticker: item.ticker, exchange: "NSE", price: item.price, change: item.change, changePercent: item.changePercent })}
                  >
                    {/* Col 1: Company Logo & Title */}
                    <div className="wl-col-company info">
                      <CompanyLogo ticker={item.ticker} name={item.name} size={36} />
                      <div style={{ marginLeft: "12px" }}>
                        <span className="wl-stock-title">{item.name}</span>
                        {item.subText && <span className="wl-stock-sub">{item.subText}</span>}
                      </div>
                    </div>

                    {/* Col 2: Trend Sparkline */}
                    <div className="wl-col-trend">
                      <svg width="74" height="22" viewBox="0 0 74 22">
                        <line x1="0" y1="18" x2="74" y2="18" stroke="#cbd5e1" strokeDasharray="2 2" strokeWidth="1" />
                        <path
                          d={item.sparkCurve}
                          fill="none"
                          stroke={item.up ? "#00C28E" : "#EB5757"}
                          strokeWidth="1.8"
                          strokeLinecap="round"
                        />
                      </svg>
                    </div>

                    {/* Col 3: Mkt Price */}
                    <div className="wl-col-price val">
                      ₹{item.price.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </div>

                    {/* Col 4: 1D Change */}
                    <div className={`wl-col-chg val ${item.up ? "green" : "red"}`}>
                      {item.up ? "+" : ""}₹{item.change.toFixed(2)} ({item.up ? "+" : ""}{item.changePercent.toFixed(2)}%)
                    </div>

                    {/* Col 5: 1D Vol */}
                    <div className="wl-col-vol val">{item.volume}</div>

                    {/* Col 6: 52W Perf Range */}
                    <div className="wl-col-range">
                      <span className="range-l">L</span>
                      <div className="range-slider-bg">
                        <div className="range-slider-thumb" style={{ left: "75%" }} />
                      </div>
                      <span className="range-h">H</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* ═══ STATE-OF-THE-ART ULTRA PREMIUM MODAL ═══ */}
          {showModal && (
            <div className="modal-backdrop-luxury" onClick={() => setShowModal(false)}>
              <div className="modal-card-luxury" onClick={(e) => e.stopPropagation()}>
                <button className="modal-close-btn-luxury" onClick={() => setShowModal(false)}>
                  <X size={18} />
                </button>

                <div className="modal-header-section">
                  <div className="modal-icon-badge-gradient">
                    <Sparkles size={24} />
                  </div>
                  <div>
                    <h3 className="modal-title-luxury">Create New Watchlist</h3>
                    <p className="modal-subtitle-luxury">
                      Organize your favourite stocks into custom high-performance buckets
                    </p>
                  </div>
                </div>

                <form onSubmit={handleCreateWatchlistSubmit} style={{ width: "100%" }}>
                  <div className="modal-form-group">
                    <label className="modal-label-luxury">Watchlist Name</label>
                    <input
                      type="text"
                      className="modal-input-luxury"
                      placeholder="e.g. Technology Leaders"
                      value={newWatchlistName}
                      onChange={(e) => setNewWatchlistName(e.target.value)}
                      autoFocus
                    />
                  </div>

                  {/* Preset Quick Chips */}
                  <div className="preset-chips-section">
                    <span className="preset-title">Quick Suggestions:</span>
                    <div className="preset-chips-flex">
                      {presetSuggestions.map((preset, i) => (
                        <button
                          key={i}
                          type="button"
                          className="preset-chip-btn"
                          onClick={() => setNewWatchlistName(preset)}
                        >
                          {preset}
                        </button>
                      ))}
                    </div>
                  </div>

                  <div className="modal-actions-row-luxury">
                    <button
                      type="button"
                      className="modal-cancel-btn-luxury"
                      onClick={() => setShowModal(false)}
                    >
                      Cancel
                    </button>
                    <button
                      type="submit"
                      className="modal-submit-btn-luxury"
                      disabled={!newWatchlistName.trim()}
                    >
                      Create Watchlist
                    </button>
                  </div>
                </form>
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
};

export default WatchlistPage;
