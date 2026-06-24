import React, { useState, useEffect } from "react";
import Navbar from "./Navbar";
import "./Etfs.css";

const MOCK_ETFS = [
  {
    symbol: "TATSILV",
    name: "Tata Silver ETF",
    category: "SILVER",
    basePrice: 85.45,
    sparkPoints: [82, 83, 81, 84, 85, 84, 86, 85.45],
    aum: "1,245 Cr",
    expenseRatio: "0.40%",
    trackingError: "0.12%",
    logoText: "TS",
    logoBg: "linear-gradient(135deg, #e2e8f0 0%, #94a3b8 100%)",
  },
  {
    symbol: "SILVERBEES",
    name: "Nippon India Silver ETF",
    category: "SILVER",
    basePrice: 88.20,
    sparkPoints: [87, 89, 86, 88, 87, 89, 88, 88.20],
    aum: "3,820 Cr",
    expenseRatio: "0.35%",
    trackingError: "0.08%",
    logoText: "SB",
    logoBg: "linear-gradient(135deg, #cbd5e1 0%, #64748b 100%)",
  },
  {
    symbol: "GOLDBEES",
    name: "Nippon India Gold ETF",
    category: "GOLD",
    basePrice: 62.15,
    sparkPoints: [60, 61, 63, 62, 61, 63, 62, 62.15],
    aum: "8,940 Cr",
    expenseRatio: "0.50%",
    trackingError: "0.05%",
    logoText: "GB",
    logoBg: "linear-gradient(135deg, #fef08a 0%, #ca8a04 100%)",
  },
  {
    symbol: "AXISGOLD",
    name: "Axis Gold ETF",
    category: "GOLD",
    basePrice: 58.70,
    sparkPoints: [57, 59, 58, 59, 58, 60, 59, 58.70],
    aum: "950 Cr",
    expenseRatio: "0.55%",
    trackingError: "0.07%",
    logoText: "AG",
    logoBg: "linear-gradient(135deg, #fef9c3 0%, #eab308 100%)",
  },
  {
    symbol: "NIFTYBEES",
    name: "Nippon India ETF Nifty 50 BeES",
    category: "NIFTY 50",
    basePrice: 245.30,
    sparkPoints: [240, 242, 241, 243, 244, 242, 246, 245.30],
    aum: "18,450 Cr",
    expenseRatio: "0.12%",
    trackingError: "0.02%",
    logoText: "NB",
    logoBg: "linear-gradient(135deg, #bfdbfe 0%, #2563eb 100%)",
  },
  {
    symbol: "SBIETFN50",
    name: "SBI ETF Nifty 50",
    category: "NIFTY 50",
    basePrice: 252.10,
    sparkPoints: [248, 250, 249, 253, 251, 254, 253, 252.10],
    aum: "142,500 Cr",
    expenseRatio: "0.07%",
    trackingError: "0.02%",
    logoText: "SE",
    logoBg: "linear-gradient(135deg, #dbeafe 0%, #1d4ed8 100%)",
  },
  {
    symbol: "MON100",
    name: "Motilal Oswal Nasdaq 100 ETF",
    category: "INTERNATIONAL",
    basePrice: 148.90,
    sparkPoints: [142, 145, 146, 144, 148, 149, 147, 148.90],
    aum: "6,740 Cr",
    expenseRatio: "0.57%",
    trackingError: "0.15%",
    logoText: "MO",
    logoBg: "linear-gradient(135deg, #e9d5ff 0%, #7e22ce 100%)",
  },
  {
    symbol: "MASPT50",
    name: "Mirae Asset S&P 500 ETF",
    category: "INTERNATIONAL",
    basePrice: 42.60,
    sparkPoints: [40, 41, 41.5, 43, 42, 43.5, 43, 42.60],
    aum: "2,150 Cr",
    expenseRatio: "0.50%",
    trackingError: "0.10%",
    logoText: "MA",
    logoBg: "linear-gradient(135deg, #f3e8ff 0%, #6b21a8 100%)",
  },
];

const MORE_MOCK_ETFS = [
  {
    symbol: "LICNETF50",
    name: "LIC MF Nifty 50 ETF",
    category: "NIFTY 50",
    basePrice: 248.10,
    sparkPoints: [244, 246, 245, 247, 248, 246, 249, 248.10],
    aum: "820 Cr",
    expenseRatio: "0.10%",
    trackingError: "0.04%",
    logoText: "LE",
    logoBg: "linear-gradient(135deg, #dbeafe 0%, #1e40af 100%)",
  },
  {
    symbol: "KOTAKGOLD",
    name: "Kotak Gold ETF",
    category: "GOLD",
    basePrice: 61.80,
    sparkPoints: [59.5, 60.2, 61.1, 60.8, 61.4, 62.0, 61.5, 61.80],
    aum: "3,150 Cr",
    expenseRatio: "0.52%",
    trackingError: "0.06%",
    logoText: "KG",
    logoBg: "linear-gradient(135deg, #fef9c3 0%, #ca8a04 100%)",
  },
  {
    symbol: "ICICILIQ",
    name: "ICICI Prudential Liquid ETF",
    category: "LIQUID",
    basePrice: 1000.00,
    sparkPoints: [1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000.00],
    aum: "4,680 Cr",
    expenseRatio: "0.25%",
    trackingError: "0.01%",
    logoText: "IL",
    logoBg: "linear-gradient(135deg, #ffedd5 0%, #ea580c 100%)",
  },
  {
    symbol: "CPSEETF",
    name: "CPSE ETF",
    category: "NIFTY 50",
    basePrice: 85.30,
    sparkPoints: [81, 83, 82, 86, 84, 87, 86, 85.30],
    aum: "41,200 Cr",
    expenseRatio: "0.05%",
    trackingError: "0.03%",
    logoText: "CP",
    logoBg: "linear-gradient(135deg, #ccfbf1 0%, #0d9488 100%)",
  },
  {
    symbol: "NETFIT",
    name: "Nippon India Nifty IT ETF",
    category: "INTERNATIONAL",
    basePrice: 382.40,
    sparkPoints: [375, 379, 377, 381, 383, 380, 384, 382.40],
    aum: "2,450 Cr",
    expenseRatio: "0.22%",
    trackingError: "0.04%",
    logoText: "NI",
    logoBg: "linear-gradient(135deg, #e0f2fe 0%, #0369a1 100%)",
  },
  {
    symbol: "HDFCSENET",
    name: "HDFC Sensex ETF",
    category: "NIFTY 50",
    basePrice: 754.20,
    sparkPoints: [740, 746, 743, 750, 752, 748, 755, 754.20],
    aum: "5,890 Cr",
    expenseRatio: "0.07%",
    trackingError: "0.03%",
    logoText: "HS",
    logoBg: "linear-gradient(135deg, #dbeafe 0%, #1d4ed8 100%)",
  },
  {
    symbol: "DSPNEWETF",
    name: "DSP Nifty 50 ETF",
    category: "NIFTY 50",
    basePrice: 244.60,
    sparkPoints: [238, 241, 240, 243, 245, 242, 246, 244.60],
    aum: "450 Cr",
    expenseRatio: "0.15%",
    trackingError: "0.05%",
    logoText: "DS",
    logoBg: "linear-gradient(135deg, #fae8ff 0%, #a21caf 100%)",
  },
];

function Etfs() {
  const [etfs, setEtfs] = useState(MOCK_ETFS);
  const [showMoreEtfsModal, setShowMoreEtfsModal] = useState(false);
  const [selectedFilter, setSelectedFilter] = useState("ALL"); // ALL, GOLD, SILVER, NIFTY 50, INTERNATIONAL
  const [searchQuery, setSearchQuery] = useState("");
  const [expandedRow, setExpandedRow] = useState(null); // Symbol of expanded row

  // Live price fluctuations seeded from WebSocket
  const [niftyPercent, setNiftyPercent] = useState(0.0);

  // LocalStorage Brokerage State
  const [margin, setMargin] = useState(() => {
    return parseFloat(localStorage.getItem("riseup_margin") || "1000000.0");
  });
  const [holdings, setHoldings] = useState(() => {
    return JSON.parse(localStorage.getItem("riseup_holdings") || "[]");
  });
  const [positions, setPositions] = useState(() => {
    return JSON.parse(localStorage.getItem("riseup_positions") || "[]");
  });
  const [orders, setOrders] = useState(() => {
    return JSON.parse(localStorage.getItem("riseup_orders") || "[]");
  });
  const [watchlist, setWatchlist] = useState(() => {
    return JSON.parse(localStorage.getItem("riseup_watchlist") || "[\"TATSILV\", \"NIFTYBEES\"]");
  });

  // Transaction Modal State
  const [tradeModalOpen, setTradeModalOpen] = useState(false);
  const [tradeType, setTradeType] = useState("BUY"); // BUY or SELL
  const [selectedEtf, setSelectedEtf] = useState(null);
  const [tradeQty, setTradeQty] = useState(10);
  const [tradeProduct, setTradeProduct] = useState("CNC"); // CNC (Delivery) or MIS (Intraday)
  const [tradePriceType, setTradePriceType] = useState("MARKET"); // MARKET or LIMIT
  const [tradeLimitPrice, setTradeLimitPrice] = useState(0);

  // Sync to local storage
  useEffect(() => {
    localStorage.setItem("riseup_margin", margin.toString());
  }, [margin]);

  useEffect(() => {
    localStorage.setItem("riseup_holdings", JSON.stringify(holdings));
  }, [holdings]);

  useEffect(() => {
    localStorage.setItem("riseup_positions", JSON.stringify(positions));
  }, [positions]);

  useEffect(() => {
    localStorage.setItem("riseup_orders", JSON.stringify(orders));
  }, [orders]);

  useEffect(() => {
    localStorage.setItem("riseup_watchlist", JSON.stringify(watchlist));
  }, [watchlist]);

  // Connect to Indices WebSocket for live price updates
  useEffect(() => {
    const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
    const wsUrl = `${protocol}//${window.location.host}/ws/indices`;
    
    console.log("ETFs page WebSocket connecting:", wsUrl);
    let socket = new WebSocket(wsUrl);
    let reconnectTimeout;

    const connect = () => {
      socket.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data);
          if (message.type === "INDICES_UPDATE" && message.data) {
            if (message.data.NIFTY) {
              setNiftyPercent(message.data.NIFTY.percent);
            }
          }
        } catch (err) {
          console.error("Error parsing websocket message in ETFs page:", err);
        }
      };

      socket.onerror = (err) => {
        console.error("ETFs WebSocket error:", err);
      };

      socket.onclose = () => {
        console.log("ETFs WebSocket disconnected. Reconnecting in 5 seconds...");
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

  // scroll-in animations observer
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("show");
          }
        });
      },
      { threshold: 0.15 }
    );

    const animatedEls = document.querySelectorAll(".etfs-animate");
    animatedEls.forEach((el) => observer.observe(el));

    return () => {
      animatedEls.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  // Calculate live LTP based on basePrice and niftyPercent
  const getEtfLTP = (etf) => {
    // Generate deterministic variance per ETF symbol
    const variance = (etf.symbol.charCodeAt(0) % 5 - 2) * 0.06;
    const currentPercent = niftyPercent + variance;
    const factor = 1.0 + currentPercent / 100.0;
    return Math.round(etf.basePrice * factor * 100.0) / 100.0;
  };

  const getEtfChange = (etf) => {
    const variance = (etf.symbol.charCodeAt(0) % 5 - 2) * 0.06;
    return niftyPercent + variance;
  };

  const handleToggleWatchlist = (e, symbol) => {
    e.stopPropagation();
    if (watchlist.includes(symbol)) {
      setWatchlist((prev) => prev.filter((s) => s !== symbol));
    } else {
      setWatchlist((prev) => [...prev, symbol]);
    }
  };

  const handleOpenTradeModal = (e, etf, type) => {
    e.stopPropagation();
    setSelectedEtf(etf);
    setTradeType(type);
    setTradeQty(10);
    setTradeProduct("CNC");
    setTradePriceType("MARKET");
    setTradeLimitPrice(getEtfLTP(etf));
    setTradeModalOpen(true);
  };

  const handlePlaceOrder = (e) => {
    e.preventDefault();
    if (!selectedEtf) return;

    const ltp = getEtfLTP(selectedEtf);
    const executionPrice = tradePriceType === "MARKET" ? ltp : parseFloat(tradeLimitPrice);
    
    if (isNaN(executionPrice) || executionPrice <= 0) {
      alert("Please enter a valid price.");
      return;
    }
    if (tradeQty <= 0) {
      alert("Quantity must be greater than 0");
      return;
    }

    const cost = executionPrice * tradeQty;
    const requiredMargin = tradeProduct === "MIS" ? cost * 0.05 : cost;

    if (tradeType === "BUY") {
      if (margin < requiredMargin) {
        // Log rejected order
        const newOrder = {
          time: new Date().toLocaleTimeString(),
          type: "BUY",
          symbol: selectedEtf.symbol,
          product: tradeProduct,
          qty: tradeQty,
          price: executionPrice,
          status: "REJECTED (Insufficient Margin)",
        };
        setOrders((prev) => [newOrder, ...prev]);
        alert("Order Rejected: Insufficient Margin Balance!");
        setTradeModalOpen(false);
        return;
      }

      // Deduct margin
      setMargin((prev) => prev - requiredMargin);

      // Add to Holdings (CNC) or Positions (MIS)
      if (tradeProduct === "CNC") {
        setHoldings((prev) => {
          const existing = prev.find((h) => h.symbol === selectedEtf.symbol);
          if (existing) {
            const newQty = existing.qty + tradeQty;
            const newAvg = (existing.qty * existing.avgPrice + cost) / newQty;
            return prev.map((h) =>
              h.symbol === selectedEtf.symbol
                ? { ...h, qty: newQty, avgPrice: Math.round(newAvg * 100.0) / 100.0 }
                : h
            );
          } else {
            return [...prev, { symbol: selectedEtf.symbol, qty: tradeQty, avgPrice: executionPrice }];
          }
        });
      } else {
        setPositions((prev) => {
          const existing = prev.find((p) => p.symbol === selectedEtf.symbol && p.product === "MIS");
          if (existing) {
            const newQty = existing.qty + tradeQty;
            const newAvg = (existing.qty * existing.avgPrice + cost) / newQty;
            return prev.map((p) =>
              p.symbol === selectedEtf.symbol && p.product === "MIS"
                ? { ...p, qty: newQty, avgPrice: Math.round(newAvg * 100.0) / 100.0 }
                : p
            );
          } else {
            return [...prev, { symbol: selectedEtf.symbol, qty: tradeQty, avgPrice: executionPrice, product: "MIS" }];
          }
        });
      }

      // Log successful order
      const newOrder = {
        time: new Date().toLocaleTimeString(),
        type: "BUY",
        symbol: selectedEtf.symbol,
        product: tradeProduct,
        qty: tradeQty,
        price: executionPrice,
        status: "COMPLETED",
      };
      setOrders((prev) => [newOrder, ...prev]);
      alert(`Successfully placed BUY order for ${tradeQty} shares of ${selectedEtf.symbol}!`);
    } else {
      // SELL Transaction
      if (tradeProduct === "CNC") {
        const owned = holdings.find((h) => h.symbol === selectedEtf.symbol);
        if (!owned || owned.qty < tradeQty) {
          alert(`You do not own enough quantity of ${selectedEtf.symbol} to sell!`);
          return;
        }

        // Credit margin
        setMargin((prev) => prev + cost);

        // Update Holdings
        setHoldings((prev) => {
          return prev
            .map((h) =>
              h.symbol === selectedEtf.symbol ? { ...h, qty: h.qty - tradeQty } : h
            )
            .filter((h) => h.qty > 0);
        });
      } else {
        // Intraday (MIS) Sell - short selling
        if (margin < requiredMargin) {
          // Log rejected order
          const newOrder = {
            time: new Date().toLocaleTimeString(),
            type: "SELL",
            symbol: selectedEtf.symbol,
            product: "MIS",
            qty: tradeQty,
            price: executionPrice,
            status: "REJECTED (Insufficient Margin)",
          };
          setOrders((prev) => [newOrder, ...prev]);
          alert("Order Rejected: Insufficient Margin Balance!");
          setTradeModalOpen(false);
          return;
        }

        // Deduct blocked margin
        setMargin((prev) => prev - requiredMargin);

        setPositions((prev) => {
          const existing = prev.find((p) => p.symbol === selectedEtf.symbol && p.product === "MIS");
          if (existing) {
            const newQty = existing.qty - tradeQty;
            return prev
              .map((p) =>
                p.symbol === selectedEtf.symbol && p.product === "MIS" ? { ...p, qty: newQty } : p
              )
              .filter((p) => p.qty !== 0);
          } else {
            return [...prev, { symbol: selectedEtf.symbol, qty: -tradeQty, avgPrice: executionPrice, product: "MIS" }];
          }
        });
      }

      // Log successful order
      const newOrder = {
        time: new Date().toLocaleTimeString(),
        type: "SELL",
        symbol: selectedEtf.symbol,
        product: tradeProduct,
        qty: tradeQty,
        price: executionPrice,
        status: "COMPLETED",
      };
      setOrders((prev) => [newOrder, ...prev]);
      alert(`Successfully placed SELL order for ${tradeQty} shares of ${selectedEtf.symbol}!`);
    }

    setTradeModalOpen(false);
  };

  // Filtered lists
  const filteredEtfs = etfs.filter((etf) => {
    const matchesFilter = selectedFilter === "ALL" ? true : etf.category === selectedFilter;
    const matchesSearch =
      etf.symbol.toLowerCase().includes(searchQuery.toLowerCase()) ||
      etf.name.toLowerCase().includes(searchQuery.toLowerCase());
    return matchesFilter && matchesSearch;
  });

  const popularEtfs = etfs.filter((etf) =>
    ["TATSILV", "GOLDBEES", "SILVERBEES", "NIFTYBEES"].includes(etf.symbol)
  );

  return (
    <div className="etfs-layout">
      <Navbar />
      <div className="etfs-page-wrapper">
        {/* Popular ETFs Section */}
        <section className="popular-etfs-section etfs-animate">
          <h2 className="etf-section-title">Popular ETFs</h2>
          <div className="popular-etfs-grid">
            {popularEtfs.map((etf) => {
              const ltp = getEtfLTP(etf);
              const change = getEtfChange(etf);
              const isUp = change >= 0;
              return (
                <div
                  key={etf.symbol}
                  className="popular-etf-card"
                  onClick={() => setExpandedRow(expandedRow === etf.symbol ? null : etf.symbol)}
                >
                  <div className="popular-card-head">
                    <span className="popular-category-pill">{etf.category}</span>
                    <button
                      className={`popular-bookmark ${watchlist.includes(etf.symbol) ? "bookmarked" : ""}`}
                      onClick={(e) => handleToggleWatchlist(e, etf.symbol)}
                    >
                      {watchlist.includes(etf.symbol) ? "★" : "☆"}
                    </button>
                  </div>
                  <div className="popular-card-body">
                    <div className="logo-initials-row">
                      <div className="popular-logo-circle" style={{ background: etf.logoBg }}>
                        {etf.logoText}
                      </div>
                      <span className="popular-symbol">{etf.symbol}</span>
                    </div>
                    <span className="popular-name">{etf.name}</span>
                  </div>
                  <div className="popular-card-footer">
                    <span className="popular-price">₹{ltp.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                    <span className={`popular-change ${isUp ? "positive" : "negative"}`}>
                      {isUp ? "+" : ""}{change.toFixed(2)}%
                    </span>
                  </div>
                </div>
              );
            })}

            {/* Info Card with isometric arrows */}
            <div className="popular-info-card">
              <div className="info-card-graphics">
                <svg className="isometric-svg" viewBox="0 0 100 100" width="60" height="60">
                  <path d="M10 50 L50 30 L90 50 L50 70 Z" fill="#e2fdf5" stroke="#00d09c" strokeWidth="1.5" />
                  <path d="M10 50 L10 58 L50 78 L90 58 L90 50 L50 70 Z" fill="#00d09c" opacity="0.8" />
                  {/* Arrow 1 */}
                  <path d="M35 55 L35 30 L45 35 L35 55 Z" fill="#00d09c" />
                  <polyline points="35,55 35,25 45,35" fill="none" stroke="#00d09c" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
                  {/* Arrow 2 */}
                  <polyline points="55,45 55,15 65,25" fill="none" stroke="#00d09c" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
                </svg>
              </div>
              <div className="info-card-text">
                <h3>ETFs: High growth, low costs</h3>
                <p>Invest in full sectors or baskets with ultra-low expense ratios starting at just 0.07%.</p>
              </div>
            </div>
          </div>
        </section>

        {/* Collections Section */}
        <section className="collections-section etfs-animate">
          <h2 className="etf-section-title">Explore Collections</h2>
          <div className="collections-grid">
            {/* Silver */}
            <div
              className={`collection-card silver-theme ${selectedFilter === "SILVER" ? "active" : ""}`}
              onClick={() => setSelectedFilter(selectedFilter === "SILVER" ? "ALL" : "SILVER")}
            >
              <div className="collection-icon silver-isometric">
                <svg viewBox="0 0 64 64" width="40" height="40">
                  <rect x="12" y="12" width="40" height="40" rx="8" fill="url(#silverGrad)" transform="rotate(45 32 32)" />
                  <circle cx="32" cy="32" r="12" fill="#cbd5e1" />
                  <defs>
                    <linearGradient id="silverGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                      <stop offset="0%" stopColor="#f1f5f9" />
                      <stop offset="100%" stopColor="#94a3b8" />
                    </linearGradient>
                  </defs>
                </svg>
              </div>
              <div className="collection-info">
                <h3>Silver ETFs</h3>
                <p>Invest in physical silver index baskets</p>
                <span className="collection-action-lbl">Invest in silver indices</span>
              </div>
            </div>

            {/* Gold */}
            <div
              className={`collection-card gold-theme ${selectedFilter === "GOLD" ? "active" : ""}`}
              onClick={() => setSelectedFilter(selectedFilter === "GOLD" ? "ALL" : "GOLD")}
            >
              <div className="collection-icon gold-isometric">
                <svg viewBox="0 0 64 64" width="40" height="40">
                  <rect x="12" y="12" width="40" height="40" rx="8" fill="url(#goldGrad)" transform="rotate(45 32 32)" />
                  <circle cx="32" cy="32" r="12" fill="#facc15" />
                  <defs>
                    <linearGradient id="goldGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                      <stop offset="0%" stopColor="#fef08a" />
                      <stop offset="100%" stopColor="#d97706" />
                    </linearGradient>
                  </defs>
                </svg>
              </div>
              <div className="collection-info">
                <h3>Gold ETFs</h3>
                <p>Secure returns matched with spot gold price</p>
                <span className="collection-action-lbl">Invest in physical gold</span>
              </div>
            </div>

            {/* Nifty 50 */}
            <div
              className={`collection-card nifty-theme ${selectedFilter === "NIFTY 50" ? "active" : ""}`}
              onClick={() => setSelectedFilter(selectedFilter === "NIFTY 50" ? "ALL" : "NIFTY 50")}
            >
              <div className="collection-icon nifty-isometric">
                <svg viewBox="0 0 64 64" width="40" height="40">
                  <rect x="12" y="12" width="40" height="40" rx="8" fill="url(#niftyGrad)" transform="rotate(45 32 32)" />
                  <path d="M22 42 L30 30 L38 36 L46 22" fill="none" stroke="#2563eb" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
                  <defs>
                    <linearGradient id="niftyGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                      <stop offset="0%" stopColor="#bfdbfe" />
                      <stop offset="100%" stopColor="#2563eb" />
                    </linearGradient>
                  </defs>
                </svg>
              </div>
              <div className="collection-info">
                <h3>Nifty 50 ETFs</h3>
                <p>Invest in India's top 50 blue chip giants</p>
                <span className="collection-action-lbl">Invest in India's top 50</span>
              </div>
            </div>

            {/* International */}
            <div
              className={`collection-card global-theme ${selectedFilter === "INTERNATIONAL" ? "active" : ""}`}
              onClick={() => setSelectedFilter(selectedFilter === "INTERNATIONAL" ? "ALL" : "INTERNATIONAL")}
            >
              <div className="collection-icon global-isometric">
                <svg viewBox="0 0 64 64" width="40" height="40">
                  <rect x="12" y="12" width="40" height="40" rx="8" fill="url(#intlGrad)" transform="rotate(45 32 32)" />
                  <circle cx="32" cy="32" r="14" fill="none" stroke="#7e22ce" strokeWidth="2.5" />
                  <line x1="18" y1="32" x2="46" y2="32" stroke="#7e22ce" strokeWidth="2" />
                  <line x1="32" y1="18" x2="32" y2="46" stroke="#7e22ce" strokeWidth="2" />
                  <defs>
                    <linearGradient id="intlGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                      <stop offset="0%" stopColor="#e9d5ff" />
                      <stop offset="100%" stopColor="#7e22ce" />
                    </linearGradient>
                  </defs>
                </svg>
              </div>
              <div className="collection-info">
                <h3>International ETFs</h3>
                <p>Diversify into US giants and global indexes</p>
                <span className="collection-action-lbl">Invest in US & global indices</span>
              </div>
            </div>
          </div>
        </section>

        {/* Filter and Table Section */}
        <section className="etfs-table-section etfs-animate">
          <div className="table-controls-row">
            <h2 className="table-headline">
              {selectedFilter === "ALL" && "All ETFs"}
              {selectedFilter === "GOLD" && "Best Gold ETFs"}
              {selectedFilter === "SILVER" && "Best Silver ETFs"}
              {selectedFilter === "NIFTY 50" && "Best Nifty 50 ETFs"}
              {selectedFilter === "INTERNATIONAL" && "Best International ETFs"}
            </h2>
            <div className="search-and-filters">
              <div className="margin-indicator">
                Available Margin: <strong>₹{margin.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</strong>
              </div>
              <div className="table-search-box">
                <input
                  type="text"
                  placeholder="Search ETFs by name or symbol..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="etf-search-input"
                />
              </div>
              <div className="filter-chips">
                {["ALL", "GOLD", "SILVER", "NIFTY 50", "INTERNATIONAL"].map((filter) => (
                  <button
                    key={filter}
                    className={`filter-chip ${selectedFilter === filter ? "active" : ""}`}
                    onClick={() => setSelectedFilter(filter)}
                  >
                    {filter}
                  </button>
                ))}
              </div>
            </div>
          </div>

          <div className="etfs-table-card">
            <div className="etfs-table-header">
              <div className="col-header company-col">Company</div>
              <div className="col-header sparkline-col">Trend</div>
              <div className="col-header price-col">Market Price (LTP)</div>
              <div className="col-header change-col">1D Change</div>
              <div className="col-header action-col">Options</div>
            </div>

            <div className="etfs-table-body">
              {filteredEtfs.length > 0 ? (
                filteredEtfs.map((etf) => {
                  const ltp = getEtfLTP(etf);
                  const change = getEtfChange(etf);
                  const isUp = change >= 0;
                  const absDiff = Math.abs(ltp - etf.basePrice);
                  const isExpanded = expandedRow === etf.symbol;

                  return (
                    <div
                      key={etf.symbol}
                      className={`etf-table-row-container ${isExpanded ? "expanded" : ""}`}
                    >
                      <div
                        className="etf-table-row"
                        onClick={() => setExpandedRow(isExpanded ? null : etf.symbol)}
                      >
                        <div className="company-col table-company-info">
                          <div className="table-logo-box" style={{ background: etf.logoBg }}>
                            {etf.logoText}
                          </div>
                          <div className="name-and-ticker">
                            <span className="etf-full-name">{etf.name}</span>
                            <span className="etf-ticker-lbl">{etf.symbol}</span>
                          </div>
                        </div>

                        <div className="sparkline-col">
                          <svg className="spark-svg" viewBox="0 0 100 24">
                            <polyline
                              fill="none"
                              stroke={isUp ? "#00d09c" : "#ef4444"}
                              strokeWidth="2"
                              points={etf.sparkPoints
                                .map((pt, i) => `${(i / (etf.sparkPoints.length - 1)) * 100},${24 - ((pt - Math.min(...etf.sparkPoints)) / (Math.max(...etf.sparkPoints) - Math.min(...etf.sparkPoints) || 1)) * 20 - 2}`)
                                .join(" ")}
                            />
                          </svg>
                        </div>

                        <div className="price-col font-numeric">
                          ₹{ltp.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                        </div>

                        <div className={`change-col font-numeric ${isUp ? "text-success" : "text-danger"}`}>
                          {isUp ? "+" : ""}{absDiff.toFixed(2)} ({isUp ? "+" : ""}{change.toFixed(2)}%)
                        </div>

                        <div className="action-col">
                          <button className={`expand-arrow ${isExpanded ? "up" : "down"}`}>
                            ▼
                          </button>
                        </div>
                      </div>

                      {/* Row Expansion Panel */}
                      {isExpanded && (
                        <div className="row-expansion-panel">
                          <div className="etf-metrics-grid">
                            <div className="metric-box">
                              <span className="lbl">AUM (Asset Under Mgmt)</span>
                              <span className="val">{etf.aum}</span>
                            </div>
                            <div className="metric-box">
                              <span className="lbl">Expense Ratio</span>
                              <span className="val">{etf.expenseRatio}</span>
                            </div>
                            <div className="metric-box">
                              <span className="lbl">Tracking Error</span>
                              <span className="val">{etf.trackingError}</span>
                            </div>
                            <div className="metric-box">
                              <span className="lbl">Category</span>
                              <span className="val">{etf.category}</span>
                            </div>
                          </div>

                          <div className="panel-actions-row">
                            <button
                              className={`action-btn bookmark-btn ${watchlist.includes(etf.symbol) ? "bookmarked" : ""}`}
                              onClick={(e) => handleToggleWatchlist(e, etf.symbol)}
                            >
                              {watchlist.includes(etf.symbol) ? "★ Bookmarked" : "☆ Add Bookmark"}
                            </button>
                            <button
                              className="action-btn sip-btn"
                              onClick={() => alert(`SIP of ₹1,000 scheduled monthly for ${etf.name}`)}
                            >
                              🗓 Start SIP
                            </button>
                            <div className="trade-buttons">
                              <button
                                className="trade-btn buy-btn"
                                onClick={(e) => handleOpenTradeModal(e, etf, "BUY")}
                              >
                                BUY
                              </button>
                              <button
                                className="trade-btn sell-btn"
                                onClick={(e) => handleOpenTradeModal(e, etf, "SELL")}
                              >
                                SELL
                              </button>
                            </div>
                          </div>
                        </div>
                      )}
                    </div>
                  );
                })
              ) : (
                <div className="empty-table-state">
                  <p>No ETFs found matching your criteria.</p>
                </div>
              )}
            </div>
          </div>

          <div className="table-footer-actions">
            <button className="see-more-etfs-btn" onClick={() => setShowMoreEtfsModal(true)}>
              See More ETFs
            </button>
          </div>
        </section>
      </div>

      {/* Transaction Trading Modal */}
      {tradeModalOpen && selectedEtf && (
        <div className="trade-modal-overlay" onClick={() => setTradeModalOpen(false)}>
          <div
            className={`trade-modal-window ${tradeType.toLowerCase()}-mode`}
            onClick={(e) => e.stopPropagation()}
          >
            <header className="trade-modal-header">
              <div className="trade-modal-title">
                <span className={`trade-badge ${tradeType.toLowerCase()}`}>{tradeType}</span>
                <h2>{selectedEtf.name}</h2>
                <span className="trade-symbol-subtitle">{selectedEtf.symbol} · NSE</span>
              </div>
              <button className="trade-modal-close" onClick={() => setTradeModalOpen(false)}>
                ×
              </button>
            </header>

            <form className="trade-modal-form" onSubmit={handlePlaceOrder}>
              {/* Product Type Selection */}
              <div className="form-section">
                <label className="section-label">Product Type</label>
                <div className="radio-group">
                  <label className={`radio-label ${tradeProduct === "CNC" ? "active" : ""}`}>
                    <input
                      type="radio"
                      name="productType"
                      value="CNC"
                      checked={tradeProduct === "CNC"}
                      onChange={() => setTradeProduct("CNC")}
                    />
                    <span>Delivery (CNC)</span>
                  </label>
                  <label className={`radio-label ${tradeProduct === "MIS" ? "active" : ""}`}>
                    <input
                      type="radio"
                      name="productType"
                      value="MIS"
                      checked={tradeProduct === "MIS"}
                      onChange={() => setTradeProduct("MIS")}
                    />
                    <span>Intraday (MIS)</span>
                  </label>
                </div>
              </div>

              {/* Quantity and Price row */}
              <div className="form-row">
                <div className="form-group flex-1">
                  <label className="section-label">Qty</label>
                  <input
                    type="number"
                    min="1"
                    className="trade-qty-input"
                    value={tradeQty}
                    onChange={(e) => setTradeQty(parseInt(e.target.value) || 1)}
                    required
                  />
                </div>

                <div className="form-group flex-1">
                  <label className="section-label">Price Type</label>
                  <div className="radio-group mini">
                    <label className={`radio-label ${tradePriceType === "MARKET" ? "active" : ""}`}>
                      <input
                        type="radio"
                        name="priceType"
                        value="MARKET"
                        checked={tradePriceType === "MARKET"}
                        onChange={() => setTradePriceType("MARKET")}
                      />
                      <span>Market</span>
                    </label>
                    <label className={`radio-label ${tradePriceType === "LIMIT" ? "active" : ""}`}>
                      <input
                        type="radio"
                        name="priceType"
                        value="LIMIT"
                        checked={tradePriceType === "LIMIT"}
                        onChange={() => setTradePriceType("LIMIT")}
                      />
                      <span>Limit</span>
                    </label>
                  </div>
                </div>
              </div>

              {/* Limit Price Input if limit is selected */}
              {tradePriceType === "LIMIT" && (
                <div className="form-section price-input-section">
                  <label className="section-label">Limit Price (₹)</label>
                  <input
                    type="number"
                    step="0.05"
                    min="0.05"
                    className="trade-price-input"
                    value={tradeLimitPrice}
                    onChange={(e) => setTradeLimitPrice(parseFloat(e.target.value) || 0)}
                    required
                  />
                </div>
              )}

              {/* Estimates summary */}
              <div className="trade-estimates">
                <div className="estimate-row">
                  <span>Estimated Price</span>
                  <span className="val">₹{getEtfLTP(selectedEtf).toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                </div>
                <div className="estimate-row">
                  <span>Required Margin</span>
                  <span className="val">
                    ₹{((tradePriceType === "MARKET" ? getEtfLTP(selectedEtf) : tradeLimitPrice) * tradeQty * (tradeProduct === "MIS" ? 0.05 : 1)).toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                  </span>
                </div>
                <div className="estimate-row">
                  <span>Available Margin</span>
                  <span className="val">₹{margin.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                </div>
              </div>

              <footer className="trade-modal-footer">
                <button
                  type="button"
                  className="btn-cancel"
                  onClick={() => setTradeModalOpen(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className={`btn-execute ${tradeType.toLowerCase()}`}
                >
                  PLACE {tradeType} ORDER
                </button>
              </footer>
            </form>
          </div>
        </div>
      )}

      {/* More ETFs Modal Popup */}
      {showMoreEtfsModal && (
        <div className="more-etfs-modal-overlay" onClick={() => setShowMoreEtfsModal(false)}>
          <div className="more-etfs-modal-window" onClick={(e) => e.stopPropagation()}>
            <header className="more-etfs-modal-header">
              <h2>More Exchange Traded Funds (ETFs)</h2>
              <button className="more-etfs-modal-close" onClick={() => setShowMoreEtfsModal(false)}>
                ×
              </button>
            </header>
            
            <div className="more-etfs-list-container">
              {MORE_MOCK_ETFS.map((etf) => {
                const ltp = getEtfLTP(etf);
                const change = getEtfChange(etf);
                const isUp = change >= 0;
                return (
                  <div key={etf.symbol} className="more-etf-row">
                    <div className="more-etf-left">
                      <div className="more-etf-logo-circle" style={{ background: etf.logoBg }}>
                        {etf.logoText}
                      </div>
                      <div className="more-etf-info">
                        <span className="more-etf-symbol">{etf.symbol}</span>
                        <span className="more-etf-name">{etf.name}</span>
                      </div>
                    </div>
                    
                    <div className="more-etf-right">
                      <div className="more-etf-price-col">
                        <span className="more-etf-price">₹{ltp.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                        <span className={`more-etf-change ${isUp ? "positive" : "negative"}`}>
                          {isUp ? "+" : ""}{change.toFixed(2)}%
                        </span>
                      </div>
                      <div className="more-etf-actions">
                        <button
                          className="more-etf-trade-btn buy"
                          onClick={(e) => handleOpenTradeModal(e, etf, "BUY")}
                        >
                          Buy
                        </button>
                        <button
                          className="more-etf-trade-btn sell"
                          onClick={(e) => handleOpenTradeModal(e, etf, "SELL")}
                        >
                          Sell
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default Etfs;
