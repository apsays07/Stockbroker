// src/components/TopMovers.jsx
import React, { useState, useEffect } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import Navbar from "./Navbar";
import "./TopMovers.css";

const STOCK_DETAILS = {
  RELIANCE: { name: "Reliance Industries Ltd.", base: 2780.15 },
  TCS: { name: "Tata Consultancy Services Ltd.", base: 3905.60 },
  INFY: { name: "Infosys Ltd.", base: 1520.40 },
  HDFCBANK: { name: "HDFC Bank", base: 758.65 },
  ICICIBANK: { name: "ICICI Bank Ltd.", base: 1045.70 },
  TATASTEEL: { name: "Tata Steel Ltd.", base: 164.30 },
  SBIN: { name: "State Bank of India", base: 742.80 },
  WIPRO: { name: "Wipro Ltd.", base: 466.10 },
  ADANITOT: { name: "Adani Total Gas", base: 808.55 },
  APOLLO: { name: "Apollo Micro Systems", base: 417.85 },
  SUZLON: { name: "Suzlon Energy", base: 57.53 },
  CUMMINSIND: { name: "Cummins India Ltd.", base: 6027.50 },
  SIEMENS_EQ: { name: "Siemens Energy India", base: 3766.10 },
  CGPOWER: { name: "CG Power & Inds Ltd.", base: 934.80 },
  ABB: { name: "ABB India Ltd.", base: 7219.00 },
  SIEMENS: { name: "Siemens Ltd.", base: 3878.70 },
  ADANIENSOL: { name: "Adani Energy Solut", base: 1540.10 },
};

const formatStockPrice = (price) => {
  if (price === undefined || price === null || isNaN(price)) return "0.00";
  if (Math.abs(price) >= 1000) {
    return Math.round(price).toLocaleString("en-IN");
  }
  return price.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
};

const renderStockLogo = (symbol) => {
  const logos = {
    ADANITOT: <div style={{ color: "#d97706", fontWeight: 800, fontSize: "0.75rem" }}>adani</div>,
    APOLLO: <div style={{ color: "#3b82f6", fontWeight: 700, fontSize: "0.75rem", fontStyle: "italic", border: "1.5px solid #3b82f6", padding: "1px 3px", borderRadius: "4px" }}>AMS</div>,
    SUZLON: <div style={{ color: "#16a34a", fontWeight: 800, fontSize: "0.6rem" }}>SUZLON</div>,
    HDFCBANK: (
      <div style={{ background: "#0f2e6e", width: "100%", height: "100%", display: "flex", alignItems: "center", justifyContent: "center" }}>
        <div style={{ border: "2px solid #ef4444", width: "16px", height: "16px", display: "flex", alignItems: "center", justifyContent: "center", background: "#ffffff" }}>
          <div style={{ background: "#0f2e6e", width: "6px", height: "6px" }} />
        </div>
      </div>
    ),
    CUMMINSIND: <div style={{ background: "#ffffff", border: "2px solid #ef4444", color: "#ef4444", fontWeight: 900, fontSize: "0.8rem", width: "24px", height: "24px", display: "flex", alignItems: "center", justifyContent: "center" }}>C</div>,
    SIEMENS_EQ: <div style={{ color: "#00a3a3", fontWeight: 800, fontSize: "0.5rem" }}>SIEMENS</div>,
    SIEMENS: <div style={{ color: "#00a3a3", fontWeight: 800, fontSize: "0.5rem" }}>SIEMENS</div>,
    CGPOWER: <div style={{ background: "#2563eb", borderRadius: "50%", width: "24px", height: "24px", display: "flex", alignItems: "center", justifyContent: "center", color: "#ffffff", fontWeight: 800, fontSize: "0.6rem" }}>CG</div>,
    ABB: <div style={{ background: "#ef4444", color: "#ffffff", fontWeight: 800, fontSize: "0.68rem", padding: "1px 3px", borderRadius: "2px" }}>ABB</div>,
    ADANIENSOL: <div style={{ color: "#d97706", fontWeight: 800, fontSize: "0.6rem" }}>adani</div>,
  };

  return (
    <div className="movers-logo-box">
      {logos[symbol] || <div style={{ color: "#64748b", fontWeight: 700, fontSize: "0.9rem" }}>{symbol.slice(0, 2)}</div>}
    </div>
  );
};

const TAB_STOCKS = {
  "Top gainers": ["CUMMINSIND", "SIEMENS_EQ", "CGPOWER", "ABB", "SIEMENS", "ADANIENSOL"],
  "Top losers": ["WIPRO", "INFY", "TCS", "RELIANCE"],
  "Volume shockers": ["SUZLON", "APOLLO", "TATASTEEL"],
  "Top by volume": ["HDFCBANK", "SBIN", "ICICIBANK", "WIPRO", "SUZLON", "RELIANCE"],
  "52W high": ["ABB", "CGPOWER", "CUMMINSIND", "SIEMENS"],
  "52W low": ["WIPRO", "INFY"],
};

const SUBTEXT_MAP = {
  CUMMINSIND: "Results today",
  SIEMENS: "Results yesterday",
  TCS: "Results yesterday",
  RELIANCE: "Dividend declared",
};

const VOLUME_MAP = {
  CUMMINSIND: "17,22,262",
  SIEMENS_EQ: "19,61,116",
  CGPOWER: "92,58,467",
  ABB: "6,36,096",
  SIEMENS: "17,38,785",
  ADANIENSOL: "78,41,736",
  WIPRO: "45,21,110",
  INFY: "23,10,987",
  TCS: "12,98,456",
  RELIANCE: "34,98,121",
  SUZLON: "4,59,87,123",
  APOLLO: "1,24,98,712",
  TATASTEEL: "3,45,98,123",
  HDFCBANK: "2,45,98,110",
  SBIN: "1,98,45,123",
  ICICIBANK: "89,12,345",
};

function TopMoversPage() {
  const location = useLocation();
  const navigate = useNavigate();

  // Determine initial active tab based on dashboard click navigation state
  const getInitialTab = () => {
    if (location.state && location.state.activeTab) {
      if (location.state.activeTab === "Gainers") return "Top gainers";
      if (location.state.activeTab === "Losers") return "Top losers";
      if (location.state.activeTab === "Volume shockers") return "Volume shockers";
    }
    return "Top gainers";
  };

  const [activeTab, setActiveTab] = useState(getInitialTab);
  const [niftyPercent, setNiftyPercent] = useState(0.0);
  
  // Selection state for detail Buy/Sell panel
  const [selectedStock, setSelectedStock] = useState(() => {
    const list = TAB_STOCKS[getInitialTab()] || [];
    return list[0] || "CUMMINSIND";
  });

  // Sync selected stock when tab changes
  useEffect(() => {
    const list = TAB_STOCKS[activeTab] || [];
    if (list.length > 0 && !list.includes(selectedStock)) {
      setSelectedStock(list[0]);
    }
  }, [activeTab]);

  // ===== WEB SOCKET CONNECTION =====
  useEffect(() => {
    const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
    const wsUrl = `${protocol}//${window.location.host}/ws/indices`;
    
    console.log("Connecting to WebSocket from Movers:", wsUrl);
    let socket = new WebSocket(wsUrl);
    let reconnectTimeout;

    const connect = () => {
      socket.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data);
          if (message.type === "INDICES_UPDATE" && message.data && message.data.NIFTY) {
            setNiftyPercent(message.data.NIFTY.percent);
          }
        } catch (err) {
          console.error("Error parsing websocket message:", err);
        }
      };

      socket.onclose = () => {
        reconnectTimeout = setTimeout(() => {
          socket = new WebSocket(wsUrl);
          connect();
        }, 5000);
      };
    };

    connect();

    return () => {
      socket.close();
      clearTimeout(reconnectTimeout);
    };
  }, []);

  // Stock pricing helpers
  const getStockLTP = (symbol) => {
    const stock = STOCK_DETAILS[symbol];
    if (!stock) return 0.0;
    const variance = (symbol.charCodeAt(0) % 5 - 2) * 0.05;
    const factor = 1.0 + (niftyPercent + variance) / 100.0;
    return Math.round(stock.base * factor * 100.0) / 100.0;
  };

  const getStockChange = (symbol) => {
    const variance = (symbol.charCodeAt(0) % 5 - 2) * 0.05;
    let multiplier = 1.0;
    if (activeTab === "Top losers") multiplier = -0.6;
    if (activeTab === "Volume shockers") multiplier = 0.3;
    let change = niftyPercent * multiplier + variance;
    if (activeTab === "Top losers" && change > 0) change = -change;
    if (activeTab === "Top gainers" && change < 0) change = -change;
    return Math.round(change * 100.0) / 100.0;
  };

  // ===== BUY/SELL PANEL INTERACTIVE STATE =====
  const [tradeType, setTradeType] = useState("BUY"); // BUY or SELL
  const [productType, setProductType] = useState("Delivery"); // Delivery, Intraday, MTF
  const [qty, setQty] = useState(1);
  const [priceType, setPriceType] = useState("Limit"); // Limit or Market
  const [limitPriceInput, setLimitPriceInput] = useState("");

  // Update limit price default value when stock changes
  useEffect(() => {
    setLimitPriceInput(getStockLTP(selectedStock).toFixed(2));
  }, [selectedStock]);

  const ltp = getStockLTP(selectedStock);
  const change = getStockChange(selectedStock);
  const isUp = change >= 0;
  const basePrice = STOCK_DETAILS[selectedStock]?.base || ltp;
  const absChange = Math.round((ltp - basePrice) * 100) / 100;

  // Execute trade (synchronizes with Dashboard via localStorage)
  const handleExecuteTrade = (e) => {
    e.preventDefault();

    const finalPrice = priceType === "Market" ? ltp : parseFloat(limitPriceInput) || ltp;
    const cost = finalPrice * qty;
    const requiredMargin = productType === "Intraday" ? cost * 0.05 : cost;

    // Load from localStorage
    let margin = parseFloat(localStorage.getItem("riseup_margin") || "1000000.0");
    let holdings = JSON.parse(localStorage.getItem("riseup_holdings") || '[{"symbol":"RELIANCE","qty":50,"avgPrice":2750.0},{"symbol":"TCS","qty":20,"avgPrice":3880.0},{"symbol":"INFY","qty":45,"avgPrice":1550.0}]');
    let positions = JSON.parse(localStorage.getItem("riseup_positions") || '[{"symbol":"TATASTEEL","qty":100,"avgPrice":162.5,"product":"MIS"}]');
    let orders = JSON.parse(localStorage.getItem("riseup_orders") || "[]");

    if (tradeType === "BUY") {
      if (margin < requiredMargin) {
        const rejectedOrder = {
          time: new Date().toLocaleTimeString(),
          type: "BUY",
          symbol: selectedStock,
          product: productType === "Delivery" ? "CNC" : "MIS",
          qty: qty,
          price: finalPrice,
          status: "REJECTED (Insufficient Margin)",
        };
        orders.unshift(rejectedOrder);
        localStorage.setItem("riseup_orders", JSON.stringify(orders));
        alert("Order Rejected: Insufficient margin balance!");
        return;
      }

      margin -= requiredMargin;

      if (productType === "Delivery") {
        const existing = holdings.find((h) => h.symbol === selectedStock);
        if (existing) {
          const totalQty = existing.qty + qty;
          existing.avgPrice = Math.round(((existing.qty * existing.avgPrice) + cost) / totalQty * 100) / 100;
          existing.qty = totalQty;
        } else {
          holdings.push({ symbol: selectedStock, qty: qty, avgPrice: finalPrice });
        }
      } else {
        const existing = positions.find((p) => p.symbol === selectedStock && p.product === "MIS");
        if (existing) {
          const totalQty = existing.qty + qty;
          existing.avgPrice = Math.round(((existing.qty * existing.avgPrice) + cost) / totalQty * 100) / 100;
          existing.qty = totalQty;
        } else {
          positions.push({ symbol: selectedStock, qty: qty, avgPrice: finalPrice, product: "MIS" });
        }
      }

      const completedOrder = {
        time: new Date().toLocaleTimeString(),
        type: "BUY",
        symbol: selectedStock,
        product: productType === "Delivery" ? "CNC" : "MIS",
        qty: qty,
        price: finalPrice,
        status: "COMPLETED",
      };
      orders.unshift(completedOrder);

    } else {
      // SELL Transaction
      if (productType === "Delivery") {
        const existing = holdings.find((h) => h.symbol === selectedStock);
        if (!existing || existing.qty < qty) {
          alert(`You do not own enough shares of ${selectedStock} in Delivery portfolio.`);
          return;
        }
        existing.qty -= qty;
        if (existing.qty <= 0) {
          holdings = holdings.filter((h) => h.symbol !== selectedStock);
        }
        margin += cost;
      } else {
        // Intraday (MIS) Sell - short selling!
        if (margin < requiredMargin) {
          const rejectedOrder = {
            time: new Date().toLocaleTimeString(),
            type: "SELL",
            symbol: selectedStock,
            product: "MIS",
            qty: qty,
            price: finalPrice,
            status: "REJECTED (Insufficient Margin)",
          };
          orders.unshift(rejectedOrder);
          localStorage.setItem("riseup_orders", JSON.stringify(orders));
          alert("Order Rejected: Insufficient margin balance!");
          return;
        }

        margin -= requiredMargin;

        const existing = positions.find((p) => p.symbol === selectedStock && p.product === "MIS");
        if (existing) {
          existing.qty -= qty;
          if (existing.qty === 0) {
            positions = positions.filter((p) => !(p.symbol === selectedStock && p.product === "MIS"));
          }
        } else {
          positions.push({ symbol: selectedStock, qty: -qty, avgPrice: finalPrice, product: "MIS" });
        }
      }

      const completedOrder = {
        time: new Date().toLocaleTimeString(),
        type: "SELL",
        symbol: selectedStock,
        product: productType === "Delivery" ? "CNC" : "MIS",
        qty: qty,
        price: finalPrice,
        status: "COMPLETED",
      };
      orders.unshift(completedOrder);
    }

    // Save back to localStorage
    localStorage.setItem("riseup_margin", margin.toString());
    localStorage.setItem("riseup_holdings", JSON.stringify(holdings));
    localStorage.setItem("riseup_positions", JSON.stringify(positions));
    localStorage.setItem("riseup_orders", JSON.stringify(orders));

    alert(`Order Placed Successfully! ${tradeType} ${qty} shares of ${selectedStock} at ₹${finalPrice.toFixed(2)}.`);
  };

  const currentStocks = TAB_STOCKS[activeTab] || [];

  return (
    <div className="top-movers-page">
      <Navbar />

      <div className="movers-page-container">
        {/* Header Title & Subheader Tab Bar */}
        <h1 className="movers-page-title">{activeTab} today</h1>
        
        <div className="movers-page-tabs-bar">
          <div className="movers-page-tabs-left">
            {Object.keys(TAB_STOCKS).map((tab) => (
              <button
                key={tab}
                className={`movers-page-tab-btn ${activeTab === tab ? "active" : ""}`}
                onClick={() => setActiveTab(tab)}
              >
                {tab}
              </button>
            ))}
          </div>

          <select className="movers-page-select" defaultValue="NIFTY 100">
            <option value="NIFTY 100">NIFTY 100</option>
            <option value="NIFTY 50">NIFTY 50</option>
            <option value="NIFTY BANK">NIFTY BANK</option>
          </select>
        </div>

        {/* Double Panel Layout */}
        <div className="movers-page-layout">
          {/* Left Column: Stocks Table List */}
          <div className="movers-page-table-box">
            <table className="movers-page-table">
              <thead>
                <tr>
                  <th>Company</th>
                  <th style={{ textAlign: "center" }}>Trend (1D)</th>
                  <th style={{ textAlign: "right" }}>Market Price (1D)</th>
                  <th style={{ textAlign: "right" }}>Volume</th>
                </tr>
              </thead>
              <tbody>
                {currentStocks.map((sym) => {
                  const stockLtp = getStockLTP(sym);
                  const stockChange = getStockChange(sym);
                  const stockIsUp = stockChange >= 0;
                  const stockBasePrice = STOCK_DETAILS[sym]?.base || stockLtp;
                  const stockAbsChange = Math.round((stockLtp - stockBasePrice) * 100) / 100;
                  const subtext = SUBTEXT_MAP[sym];

                  return (
                    <tr 
                      key={sym} 
                      className={`movers-page-row ${selectedStock === sym ? "selected" : ""}`}
                      onClick={() => setSelectedStock(sym)}
                    >
                      {/* Logo & Name Column */}
                      <td>
                        <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                          {renderStockLogo(sym)}
                          <div style={{ display: "flex", flexDirection: "column" }}>
                            <span className="movers-stock-name">
                              {STOCK_DETAILS[sym]?.name?.replace(" Ltd.", "")?.replace(" & Inds Ltd.", " & Inds") || sym}
                            </span>
                            {subtext && <span className="movers-stock-subtext">{subtext}</span>}
                          </div>
                        </div>
                      </td>

                      {/* Sparkline Graph Column */}
                      <td>
                        <div style={{ display: "flex", justifyContent: "center" }}>
                          <svg className="movers-sparkline-svg" viewBox="0 0 100 24">
                            {stockIsUp ? (
                              <polyline
                                fill="none"
                                stroke="#10b981"
                                strokeWidth="2"
                                points="0,18 15,16 30,17 45,11 60,13 75,5 90,8 100,2"
                              />
                            ) : (
                              <polyline
                                fill="none"
                                stroke="#ef4444"
                                strokeWidth="2"
                                points="0,2 15,5 30,3 45,11 60,8 75,15 90,12 100,18"
                              />
                            )}
                          </svg>
                        </div>
                      </td>

                      {/* Market Price Column */}
                      <td>
                        <div className="movers-price-info">
                           <span className="movers-ltp">₹{formatStockPrice(stockLtp)}</span>
                          <span className={`movers-change-pct ${stockIsUp ? "text-success" : "text-danger"}`}>
                            {stockIsUp ? "" : "-"}{Math.abs(stockAbsChange).toFixed(2)} ({stockIsUp ? "" : "-"}{Math.abs(stockChange).toFixed(2)}%)
                          </span>
                        </div>
                      </td>

                      {/* Volume Column */}
                      <td style={{ textAlign: "right", fontWeight: 600, color: "#64748b" }}>
                        {VOLUME_MAP[sym] || "1,20,405"}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>

          {/* Right Column: Detailed BUY/SELL Panel */}
          <div className="movers-page-trade-box">
            <div className="movers-trade-card">
              <header className="movers-trade-header">
                <h2>{STOCK_DETAILS[selectedStock]?.name?.replace(" Ltd.", "") || selectedStock}</h2>
                <div className="movers-trade-prices">
                   <span className="movers-trade-nse">
                    NSE <strong>₹{formatStockPrice(ltp)}</strong>
                   </span>
                   <span className="movers-trade-bse">
                    BSE <strong>₹{formatStockPrice(ltp - 4.65)}</strong>
                   </span>
                  <span className={`movers-trade-pct ${isUp ? "text-success" : "text-danger"}`}>
                    ({isUp ? "+" : ""}{change.toFixed(2)}%)
                  </span>
                  <span className="movers-trade-depth">Depth</span>
                </div>
              </header>

              {/* BUY / SELL Switch Tab */}
              <div className="movers-trade-tabs">
                <button 
                  className={`movers-trade-tab ${tradeType === "BUY" ? "active-buy" : ""}`}
                  onClick={() => setTradeType("BUY")}
                >
                  BUY
                </button>
                <button 
                  className={`movers-trade-tab ${tradeType === "SELL" ? "active-sell" : ""}`}
                  onClick={() => setTradeType("SELL")}
                >
                  SELL
                </button>
              </div>

              <form onSubmit={handleExecuteTrade}>
                <div className="movers-trade-body">
                  {/* Delivery / Intraday / MTF Subtabs */}
                  <div className="movers-trade-subtabs">
                    {["Delivery", "Intraday", "MTF 4.02x"].map((sub) => (
                      <button
                        key={sub}
                        type="button"
                        className={`movers-trade-subtab-btn ${productType === sub.replace(" 4.02x", "") ? "active" : ""}`}
                        onClick={() => setProductType(sub.replace(" 4.02x", ""))}
                      >
                        {sub}
                      </button>
                    ))}
                    <button type="button" className="movers-trade-settings-btn">⚙️</button>
                  </div>

                  {/* Quantity Input */}
                  <div className="movers-trade-field-row">
                    <div className="movers-trade-field-label">
                      Qty <strong>BSE</strong> <span>↕</span>
                    </div>
                    <input 
                      type="number" 
                      className="movers-trade-input" 
                      value={qty}
                      min="1"
                      onChange={(e) => setQty(Math.max(1, parseInt(e.target.value, 10) || 1))}
                    />
                  </div>

                  {/* Price Limit Input */}
                  <div className="movers-trade-field-row">
                    <div className="movers-trade-field-label" style={{ display: "flex", gap: "8px", alignItems: "center" }}>
                      Price 
                      <select 
                        className="movers-price-select" 
                        value={priceType}
                        onChange={(e) => setPriceType(e.target.value)}
                      >
                        <option value="Limit">Limit</option>
                        <option value="Market">Market</option>
                      </select>
                      <span>↕</span>
                    </div>
                    <input 
                      type="number" 
                      className="movers-trade-input" 
                      step="0.05"
                      disabled={priceType === "Market"}
                      value={priceType === "Market" ? ltp : limitPriceInput}
                      onChange={(e) => setLimitPriceInput(e.target.value)}
                    />
                  </div>

                   {/* Estimated Cost Summary */}
                   <div className="movers-trade-summary" style={{ display: "flex", flexDirection: "column", gap: "6px" }}>
                     <div style={{ display: "flex", justifyContent: "space-between", width: "100%" }}>
                       <span>Approx. Order Value:</span>
                       <strong>₹{formatStockPrice(ltp * qty)}</strong>
                     </div>
                     <div style={{ display: "flex", justifyContent: "space-between", width: "100%", borderTop: "1px dashed #cbd5e1", paddingTop: "6px", marginTop: "2px" }}>
                       <span>Margin Required ({productType === "Intraday" ? "5%" : "100%"}):</span>
                       <strong style={{ color: "#00d09c" }}>
                         ₹{formatStockPrice((ltp * qty) * (productType === "Intraday" ? 0.05 : 1.0))}
                       </strong>
                     </div>
                   </div>

                  {/* Submit execution Button */}
                  <button 
                    type="submit" 
                    className={`movers-trade-submit-btn ${tradeType === "BUY" ? "buy" : "sell"}`}
                  >
                    PLACE {tradeType} ORDER
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default TopMoversPage;
