  return (
    <div className="min-h-screen flex bg-[#f8fafc] text-[#0f172a] font-sans overflow-hidden">
      {/* ===== LEFT SIDEBAR (STICKY) ===== */}
      <aside className="hidden md:flex flex-col w-[230px] border-r border-[#e2e8f0] bg-white h-screen sticky top-0 shrink-0 select-none">
        {/* Logo Section */}
        <div className="p-5 border-b border-[#f1f5f9] flex items-center gap-2.5">
          <div className="w-7.5 h-7.5 rounded-xl bg-gradient-to-br from-[#00e6ac] to-[#00a87e] flex items-center justify-center text-white font-extrabold text-[13px] shadow-[0_2px_8px_rgba(0,200,150,0.3)]">
            R
          </div>
          <span className="font-extrabold text-[17px] tracking-tight text-[#0f172a] leading-none">
            Rise<span className="text-brand-green">Up</span>
          </span>
        </div>

        {/* Sidebar Nav Links */}
        <div className="flex-1 overflow-y-auto py-4 flex flex-col gap-5 scrollbar-none">
          {/* Main Dashboard item */}
          <div className="px-3">
            <button
              onClick={() => setActiveTab("Explore")}
              className={`w-full flex items-center gap-2.5 px-3 py-2 rounded-xl text-[12.5px] font-bold transition-all cursor-pointer ${
                activeTab === "Explore"
                  ? "bg-[#00d09c]/[0.06] text-[#00d09c]"
                  : "text-[#64748b] hover:text-[#0f172a] hover:bg-[#f8fafc]"
              }`}
            >
              <Activity className="w-4 h-4 shrink-0" />
              <span>Dashboard</span>
            </button>
          </div>

          {/* Section: INVEST */}
          <div className="flex flex-col gap-1">
            <span className="px-6 text-[9.5px] font-extrabold text-[#94a3b8] tracking-widest uppercase mb-1">INVEST</span>
            {[
              { label: "Explore", tab: "Explore", icon: <Compass className="w-4 h-4 shrink-0" /> },
              { label: "Stocks", tab: "Explore", icon: <LineChart className="w-4 h-4 shrink-0" /> },
              { label: "F&O", path: "/Futureandoption", icon: <Globe className="w-4 h-4 shrink-0" /> },
              { label: "Mutual Funds", path: "/mutual-funds", icon: <Award className="w-4 h-4 shrink-0" /> },
              { label: "ETF", path: "/etfs", icon: <Layers className="w-4 h-4 shrink-0" /> },
              { label: "IPO", path: "/ipo-dashboard", icon: <FileText className="w-4 h-4 shrink-0" /> }
            ].map((item) => {
              const isActive = activeTab === item.tab && !item.path;
              return (
                <div key={item.label} className="px-3">
                  <button
                    onClick={() => {
                      if (item.path) navigate(item.path);
                      else setActiveTab(item.tab);
                    }}
                    className={`w-full flex items-center gap-2.5 px-3 py-2 rounded-xl text-[12.5px] font-bold transition-all cursor-pointer ${
                      isActive
                        ? "bg-[#00d09c]/[0.06] text-[#00d09c]"
                        : "text-[#64748b] hover:text-[#0f172a] hover:bg-[#f8fafc]"
                    }`}
                  >
                    {item.icon}
                    <span>{item.label}</span>
                  </button>
                </div>
              );
            })}
          </div>

          {/* Section: PORTFOLIO */}
          <div className="flex flex-col gap-1">
            <span className="px-6 text-[9.5px] font-extrabold text-[#94a3b8] tracking-widest uppercase mb-1">PORTFOLIO</span>
            {[
              { label: "Holdings", tab: "Holdings", icon: <Briefcase className="w-4 h-4 shrink-0" /> },
              { label: "Positions", tab: "Positions", icon: <Activity className="w-4 h-4 shrink-0" /> },
              { label: "Orders", tab: "Orders", icon: <FileText className="w-4 h-4 shrink-0" /> },
              { label: "Watchlist", tab: "Watchlist", icon: <Star className="w-4 h-4 shrink-0" /> }
            ].map((item) => {
              const isActive = activeTab === item.tab;
              return (
                <div key={item.label} className="px-3">
                  <button
                    onClick={() => setActiveTab(item.tab)}
                    className={`w-full flex items-center gap-2.5 px-3 py-2 rounded-xl text-[12.5px] font-bold transition-all cursor-pointer ${
                      isActive
                        ? "bg-[#00d09c]/[0.06] text-[#00d09c]"
                        : "text-[#64748b] hover:text-[#0f172a] hover:bg-[#f8fafc]"
                    }`}
                  >
                    {item.icon}
                    <span>{item.label}</span>
                  </button>
                </div>
              );
            })}
          </div>

          {/* Section: ACCOUNT */}
          <div className="flex flex-col gap-1">
            <span className="px-6 text-[9.5px] font-extrabold text-[#94a3b8] tracking-widest uppercase mb-1">ACCOUNT</span>
            {[
              { label: "Funds", icon: <Wallet className="w-4 h-4 shrink-0" /> },
              { label: "Reports", icon: <BarChart2 className="w-4 h-4 shrink-0" /> },
              { label: "Profile", icon: <User className="w-4 h-4 shrink-0" /> },
              { label: "Settings", icon: <Settings className="w-4 h-4 shrink-0" /> }
            ].map((item) => (
              <div key={item.label} className="px-3">
                <button
                  onClick={() => {
                    setActiveTab("Explore");
                    // Scroll to order placement or wallet
                    setTimeout(() => {
                      const section = document.getElementById("order-placement-section");
                      if (section) section.scrollIntoView({ behavior: "smooth" });
                    }, 100);
                  }}
                  className="w-full flex items-center gap-2.5 px-3 py-2 rounded-xl text-[12.5px] font-bold text-[#64748b] hover:text-[#0f172a] hover:bg-[#f8fafc] transition-all cursor-pointer"
                >
                  {item.icon}
                  <span>{item.label}</span>
                </button>
              </div>
            ))}
          </div>
        </div>

        {/* Support Section */}
        <div className="p-4 border-t border-[#f1f5f9]">
          <div className="flex items-center gap-2.5 p-2 rounded-xl hover:bg-[#f8fafc] cursor-pointer transition-colors text-[#64748b] hover:text-[#0f172a]">
            <Headphones className="w-4 h-4 text-[#94a3b8]" />
            <div className="flex flex-col leading-none">
              <span className="text-[10px] font-bold text-[#94a3b8]">Need help?</span>
              <span className="text-[11.5px] font-extrabold mt-1">Contact Support</span>
            </div>
          </div>
        </div>
      </aside>

      {/* ===== RIGHT CONTENT PANEL ===== */}
      <div className="flex-1 flex flex-col min-w-0 h-screen overflow-y-auto bg-[#f8fafc]">
        {/* Top Header */}
        <header className="h-[60px] border-b border-[#e2e8f0] bg-white sticky top-0 z-40 flex items-center justify-between px-6 shrink-0 select-none">
          {/* Left links */}
          <div className="flex items-center gap-6 h-full font-extrabold text-[13.5px]">
            <button
              onClick={() => {
                setActiveTab("Explore");
                navigate("/dashboard");
              }}
              className={`h-full flex items-center border-b-2 px-1 cursor-pointer transition-all ${
                activeTab === "Explore" ? "border-[#00d09c] text-[#00d09c]" : "border-transparent text-[#64748b] hover:text-[#0f172a]"
              }`}
            >
              Stocks
            </button>
            <button
              onClick={() => navigate("/Futureandoption")}
              className="h-full flex items-center border-b-2 border-transparent text-[#64748b] hover:text-[#0f172a] px-1 cursor-pointer"
            >
              F&O
            </button>
            <button
              onClick={() => navigate("/mutual-funds")}
              className="h-full flex items-center border-b-2 border-transparent text-[#64748b] hover:text-[#0f172a] px-1 cursor-pointer"
            >
              Mutual Funds
            </button>
          </div>

          {/* Central search bar */}
          <div className="hidden lg:flex items-center relative w-[340px]">
            <Search className="absolute left-3.5 w-3.5 h-3.5 text-[#94a3b8]" />
            <input
              type="text"
              className="w-full pl-9 pr-14 py-2 bg-[#f8fafc] border border-[#e2e8f0] rounded-full text-[12.5px] font-medium text-[#0f172a] placeholder-[#94a3b8] outline-none focus:border-[#00d09c] focus:bg-white transition-all"
              placeholder="Search for stocks, mutual funds, ETFs..."
              readOnly
            />
            <kbd className="absolute right-3.5 px-1.5 py-0.5 border border-[#e2e8f0] rounded-md text-[9px] font-bold text-[#94a3b8] bg-white select-none">
              Ctrl+K
            </kbd>
          </div>

          {/* Right actions */}
          <div className="flex items-center gap-3">
            {/* Quick Deposit button */}
            <button
              onClick={() => {
                setActiveTab("Explore");
                setTimeout(() => {
                  const section = document.getElementById("order-placement-section");
                  if (section) section.scrollIntoView({ behavior: "smooth" });
                }, 100);
              }}
              className="border border-[#e2e8f0] hover:border-[#00d09c]/30 text-[#00d09c] hover:bg-[#00d09c]/[0.05] font-extrabold text-[12px] px-4 py-1.5 rounded-full transition-all cursor-pointer flex items-center gap-1.5"
            >
              <Wallet className="w-3.5 h-3.5" />
              <span>Deposit</span>
            </button>

            {/* Notification bell */}
            <button
              onClick={() => setActiveTab("Explore")}
              className="w-8.5 h-8.5 rounded-full flex items-center justify-center hover:bg-[#f1f5f9] text-[#64748b] hover:text-[#0f172a] cursor-pointer transition-colors relative"
            >
              <Bell className="w-4.5 h-4.5" />
              {pendingOrders.length > 0 && (
                <span className="absolute top-1 right-1 w-2.5 h-2.5 bg-brand-red rounded-full border-2 border-white" />
              )}
            </button>

            {/* Profile Avatar initials */}
            <div className="w-8.5 h-8.5 rounded-full bg-[#0f172a] text-white font-extrabold text-[11.5px] flex items-center justify-center select-none shadow-xs uppercase">
              {user?.firstName?.substring(0, 1) || "A"}
            </div>
          </div>
        </header>

        {/* ===== TOP INDEX CARDS GRID ===== */}
        <div className="w-full bg-white border-b border-[#e2e8f0] py-3.5 overflow-x-auto scrollbar-none select-none shrink-0">
          <div className="max-w-7xl mx-auto px-6 flex items-center gap-3 min-w-[768px]">
            {indices.map((idx) => {
              const isPos = idx.change >= 0;
              const isActive = activeIndexForChart === idx.name;
              return (
                <motion.div
                  key={idx.name}
                  whileHover={{ y: -2 }}
                  onClick={() => {
                    setActiveIndexForChart(idx.name);
                    setHoveredPoint(null);
                  }}
                  className={`flex items-center justify-between p-3.5 rounded-2xl border transition-all cursor-pointer flex-1 min-w-[160px] ${
                    isActive
                      ? "border-[#00d09c] bg-[#00d09c]/[0.02] shadow-[0_4px_16px_rgba(0,208,156,0.08)]"
                      : "border-[#e2e8f0] hover:border-[#cbd5e1] bg-white shadow-xs"
                  }`}
                >
                  <div className="flex flex-col gap-1.5">
                    <span className="text-[11px] font-extrabold text-[#64748b] uppercase tracking-tight leading-none">{idx.name}</span>
                    <span className="text-[14.5px] font-black text-[#0f172a] leading-none" style={{ fontVariantNumeric: "tabular-nums" }}>
                      {idx.value.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                    </span>
                    <div className="flex items-center gap-1 leading-none mt-0.5">
                      <span className={`text-[10px] font-black ${isPos ? "text-[#00d09c]" : "text-brand-red"}`}>
                        {isPos ? "+" : ""}{idx.percent.toFixed(2)}%
                      </span>
                      <span className="text-[9.5px] font-bold text-[#94a3b8]" style={{ fontVariantNumeric: "tabular-nums" }}>
                        {isPos ? "+" : ""}{idx.change.toFixed(2)}
                      </span>
                    </div>
                  </div>
                  {/* Sparkline wave representation */}
                  <div className="w-11 h-6">
                    <svg viewBox="0 0 48 18" width="100%" height="100%" preserveAspectRatio="none">
                      <polyline
                        fill="none"
                        stroke={isPos ? "#00d09c" : "#f03e3e"}
                        strokeWidth="1.8"
                        points={isPos ? "0,13 8,11 16,12 24,8 32,10 40,4 48,3" : "0,4 8,6 16,5 24,10 32,8 40,12 48,11"}
                        strokeLinecap="round"
                        strokeLinejoin="round"
                      />
                    </svg>
                  </div>
                </motion.div>
              );
            })}

            {/* Market Status Dropdown Card */}
            <div className="flex items-center gap-2 text-[12px] font-bold text-[#64748b] bg-white border border-[#e2e8f0] px-4 py-4.5 rounded-2xl shadow-xs self-stretch shrink-0">
              <span>Market is</span>
              <span className="flex items-center gap-1 bg-[#00d09c]/10 text-[#00d09c] text-[11px] font-extrabold px-2.5 py-1 rounded-full">
                <span className="w-1.5 h-1.5 bg-[#00d09c] rounded-full shrink-0" />
                Open
                <span className="text-[9px] font-black ml-0.5">▼</span>
              </span>
            </div>
          </div>
        </div>

        {/* ===== MAIN CONTAINER AREA ===== */}
        <div className="max-w-7xl mx-auto w-full px-6 py-6 flex-1 min-w-0">

          {/* ===== TAB: EXPLORE (HOME DASHBOARD) ===== */}
          {activeTab === "Explore" && (
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

              {/* LEFT COLUMN */}
              <div className="lg:col-span-2 flex flex-col gap-6">

                {/* Portfolio Overview Chart */}
                <section className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-[0_1px_3px_rgba(15,23,42,0.06)] flex flex-col gap-4 relative">
                  <div className="flex items-center justify-between pb-2 border-b border-[#f1f5f9]">
                    <div className="flex items-center gap-2">
                      <h3 className="text-[14px] font-extrabold text-[#0f172a] tracking-tight">Portfolio Overview</h3>
                      <Info className="w-3.5 h-3.5 text-[#94a3b8] cursor-pointer" />
                    </div>
                    {/* Timeframe selector aligned to the right */}
                    <div className="flex bg-[#f1f5f9] p-0.5 rounded-lg border border-[#e2e8f0]">
                      {["1D", "1W", "1M", "3M", "1Y", "ALL"].map((tf) => (
                        <button
                          key={tf}
                          onClick={() => {
                            setChartTimeframe(tf === "1D" || tf === "ALL" ? "1M" : tf);
                            setHoveredPoint(null);
                          }}
                          className={`px-2.5 py-1 rounded-md text-[10px] font-bold transition-all cursor-pointer ${
                            (chartTimeframe === tf || (tf === "1D" && chartTimeframe === "1M" && !hoveredPoint))
                              ? "bg-white text-[#0f172a] shadow-sm"
                              : "text-[#64748b] hover:text-[#0f172a]"
                          }`}
                        >
                          {tf}
                        </button>
                      ))}
                    </div>
                  </div>

                  {/* Subtitle price details */}
                  <div className="flex items-baseline justify-between px-1">
                    <div>
                      <span className="text-[10px] font-bold text-[#94a3b8] uppercase tracking-wide">Total Portfolio Value</span>
                      <h2 className="text-[25px] font-black text-[#0f172a] tracking-tight leading-none mt-1" style={{ fontVariantNumeric: "tabular-nums" }}>
                        ₹{hoveredPoint 
                          ? hoveredPoint.value.toLocaleString("en-IN", { minimumFractionDigits: 2 })
                          : (activeIndexForChart === "Portfolio" 
                              ? (summary?.portfolioValue || 340496.00)
                              : (indices.find(i => i.name === activeIndexForChart)?.value || 23502.05)
                            ).toLocaleString("en-IN", { minimumFractionDigits: 2 })
                        }
                      </h2>
                      <div className="flex items-center gap-2 mt-2 leading-none">
                        <span className="text-[11.5px] font-bold text-brand-green leading-none">+₹5,646.00 (+1.98%)</span>
                        <span className="bg-[#f1f5f9] text-[#64748b] text-[10px] font-bold px-2 py-0.5 rounded-md flex items-center gap-0.5 cursor-pointer leading-none">
                          All time
                          <span className="text-[8px]">▼</span>
                        </span>
                      </div>
                    </div>
                    <span className="text-[9px] text-[#94a3b8] font-bold uppercase tracking-wider select-none">
                      {hoveredPoint ? hoveredPoint.date : `Returns trend (${chartTimeframe})`}
                    </span>
                  </div>

                  {/* SVG line chart canvas */}
                  <div className="relative w-full h-[180px] mt-2 select-none">
                    {(() => {
                      const chartData = getPerformanceData();
                      const values = chartData.map(d => d.value);
                      const minVal = Math.min(...values);
                      const maxVal = Math.max(...values);
                      const valRange = maxVal === minVal ? 1 : maxVal - minVal;

                      const svgW = 600;
                      const svgH = 180;
                      const padL = 60;
                      const padR = 20;
                      const padT = 15;
                      const padB = 25;

                      const chartW = svgW - padL - padR;
                      const chartH = svgH - padT - padB;

                      const points = chartData.map((pt, i) => {
                        const x = padL + (i * chartW) / (chartData.length - 1);
                        const y = padT + chartH - ((pt.value - minVal) / valRange) * chartH;
                        return { x, y, ...pt };
                      });

                      const pathD = points.map((p, i) => `${i === 0 ? "M" : "L"} ${p.x.toFixed(1)} ${p.y.toFixed(1)}`).join(" ");
                      const areaD = points.length > 0 ? `${pathD} L ${(padL + chartW).toFixed(1)} ${(padT + chartH).toFixed(1)} L ${padL.toFixed(1)} ${(padT + chartH).toFixed(1)} Z` : "";
                      
                      const stepY = chartH / 3;
                      const gridLevels = [0, 1, 2, 3].map(i => {
                        const y = padT + i * stepY;
                        const val = maxVal - (i / 3) * valRange;
                        return { y, val };
                      });

                      return (
                        <>
                          <svg viewBox={`0 0 ${svgW} ${svgH}`} className="w-full h-full overflow-visible">
                            <defs>
                              <linearGradient id="chartGrad" x1="0" y1="0" x2="0" y2="1">
                                <stop offset="0%" stopColor="#00c896" stopOpacity="0.22" />
                                <stop offset="100%" stopColor="#00c896" stopOpacity="0.0" />
                              </linearGradient>
                            </defs>

                            {/* Grid levels & Y Labels */}
                            {gridLevels.map((lvl, idx) => (
                              <g key={idx}>
                                <line x1={padL} y1={lvl.y} x2={svgW - padR} y2={lvl.y} stroke="#f1f5f9" strokeWidth="1" strokeDasharray="3 3" />
                                <text x={padL - 10} y={lvl.y + 3} textAnchor="end" fontSize="9.5" fontWeight="bold" fill="#94a3b8" style={{ fontVariantNumeric: "tabular-nums" }}>
                                  ₹{lvl.val.toLocaleString("en-IN", { maximumFractionDigits: 0 })}
                                </text>
                              </g>
                            ))}

                            {/* X Labels */}
                            {points.map((p, i) => {
                              if (chartTimeframe === "1M" && i % 2 !== 0) return null;
                              if (chartTimeframe === "3M" && i % 2 !== 0) return null;
                              return (
                                <text key={i} x={p.x} y={svgH - 5} textAnchor="middle" fontSize="9.5" fontWeight="bold" fill="#94a3b8">
                                  {p.label}
                                </text>
                              );
                            })}

                            {/* Area fill */}
                            {areaD && <path d={areaD} fill="url(#chartGrad)" />}

                            {/* Stroke line */}
                            {pathD && <path d={pathD} fill="none" stroke="#00c896" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />}

                            {/* Active hovered points */}
                            {hoveredPoint && (() => {
                              const hIdx = chartData.findIndex(pt => pt.label === hoveredPoint.label);
                              if (hIdx === -1) return null;
                              const hp = points[hIdx];
                              return (
                                <g>
                                  <line x1={hp.x} y1={padT} x2={hp.x} y2={svgH - padB} stroke="#cbd5e1" strokeWidth="1.5" strokeDasharray="3 3" />
                                  <circle cx={hp.x} cy={hp.y} r="5" fill="#00c896" stroke="#ffffff" strokeWidth="2.5" />
                                </g>
                              );
                            })()}

                            {/* Invisible interaction rectangle */}
                            <rect
                              width={svgW}
                              height={svgH}
                              fill="transparent"
                              className="cursor-crosshair animate-fade-in"
                              onMouseMove={(e) => {
                                const rect = e.currentTarget.getBoundingClientRect();
                                const x = e.clientX - rect.left;
                                const scaleX = (x / rect.width) * svgW;
                                const chartX = scaleX - padL;
                                const step = chartW / (chartData.length - 1);
                                let idx = Math.round(chartX / step);
                                if (idx < 0) idx = 0;
                                if (idx >= chartData.length) idx = chartData.length - 1;
                                setHoveredPoint(chartData[idx]);
                              }}
                              onMouseLeave={() => setHoveredPoint(null)}
                            />
                          </svg>

                          {/* Hover tooltip card */}
                          {hoveredPoint && (
                            <div
                              className="absolute bg-[#0f172a] text-white p-2.5 rounded-xl shadow-xl border border-white/10 text-xs flex flex-col gap-0.5 z-20 pointer-events-none"
                              style={{
                                left: `${Math.min(
                                  window.innerWidth < 640 ? 150 : 400,
                                  Math.max(10, (chartData.findIndex(pt => pt.label === hoveredPoint.label) / (chartData.length - 1)) * 80 + 10)
                                )}%`,
                                top: "10px"
                              }}
                            >
                              <span className="font-semibold text-white/50 text-[9px] uppercase tracking-wide leading-none">{hoveredPoint.date}</span>
                              <span className="text-[12.5px] font-extrabold mt-1 leading-none">₹{hoveredPoint.value.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
                            </div>
                          )}
                        </>
                      );
                    })()}
                  </div>
                </section>

                {/* Most Bought on RiseUp (Cards row) */}
                <section>
                  <div className="flex items-center justify-between mb-4">
                    <h3 className="text-[14.5px] font-bold text-[#0f172a] tracking-tight">Most bought on RiseUp</h3>
                    <button onClick={() => navigate("/top-movers")} className="text-[12px] font-extrabold text-[#00d09c] hover:underline cursor-pointer">
                      See more
                    </button>
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-3.5 select-none">
                    {popularStocks.map((stock) => {
                      const isPos = stock.priceChange >= 0;
                      return (
                        <motion.div
                          key={stock.symbol}
                          whileHover={{ y: -3, boxShadow: "0 8px 24px rgba(0,200,150,0.06)" }}
                          onClick={() => handleSelectStockForOrder(stock.symbol)}
                          className="bg-white border border-[#e2e8f0] hover:border-brand-green/30 rounded-2xl p-4 flex flex-col shadow-xs transition-all cursor-pointer h-[175px]"
                        >
                          <div className="mb-3"><StockLogo symbol={stock.symbol} /></div>
                          <div className="flex flex-col flex-1">
                            <span className="font-semibold text-[13px] text-[#0f172a] leading-snug truncate mb-0.5">{stock.companyName}</span>
                            <span className="text-[10px] font-medium text-[#94a3b8] uppercase tracking-wider mb-auto">{stock.symbol}</span>
                            <div className="mt-2.5">
                              <span className="block font-black text-[#0f172a] text-[14.5px]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{stock.currentPrice.toFixed(2)}</span>
                              <span className={`text-[10.5px] font-semibold ${isPos ? "text-brand-green" : "text-brand-red"}`} style={{ fontVariantNumeric: "tabular-nums" }}>
                                {isPos ? "+" : ""}{stock.priceChange.toFixed(2)} ({isPos ? "+" : ""}{stock.priceChangePercent.toFixed(2)}%)
                              </span>
                            </div>
                          </div>
                        </motion.div>
                      );
                    })}
                  </div>
                </section>

                {/* Sector Allocation & News Widget (2-Column Grid) */}
                <section className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  
                  {/* Sector Allocation */}
                  <div className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs flex flex-col gap-4">
                    <div className="flex items-center gap-2 pb-2 border-b border-[#f1f5f9]">
                      <div className="p-1.5 bg-[#4f46e5]/10 rounded-lg">
                        <PieChart className="w-4 h-4 text-[#4f46e5]" />
                      </div>
                      <div>
                        <h3 className="text-[14px] font-bold text-[#0f172a]">Sector Allocation</h3>
                        <p className="text-[9.5px] text-[#94a3b8] font-bold uppercase tracking-wider mt-0.5">Asset Spread Summary</p>
                      </div>
                    </div>

                    <div className="flex gap-4 items-center">
                      <div className="w-[110px] h-[110px] shrink-0 relative select-none">
                        <svg viewBox="0 0 120 120" className="w-full h-full overflow-visible">
                          {(() => {
                            const sectorsData = sectors || defaultSectors;
                            const colors = ["#4f46e5", "#00c896", "#06b6d4", "#a855f7", "#f59e0b"];
                            const r = 38;
                            const circ = 2 * Math.PI * r;

                            let acc = 0;
                            return sectorsData.map((slice, idx) => {
                              const strokeLength = (slice.weight / 100) * circ;
                              const offset = circ - (acc / 100) * circ;
                              acc += slice.weight;
                              
                              const isHovered = hoveredSector?.sectorName === slice.sectorName;

                              return (
                                <circle
                                  key={slice.sectorName}
                                  cx="60"
                                  cy="60"
                                  r={r}
                                  fill="none"
                                  stroke={colors[idx % colors.length]}
                                  strokeWidth={isHovered ? 11 : 7}
                                  strokeDasharray={`${strokeLength} ${circ}`}
                                  strokeDashoffset={offset}
                                  transform="rotate(-90 60 60)"
                                  className="transition-all duration-200 cursor-pointer origin-center"
                                  onMouseEnter={() => setHoveredSector(slice)}
                                  onMouseLeave={() => setHoveredSector(null)}
                                />
                              );
                            });
                          })()}
                          <g className="pointer-events-none">
                            <text x="60" y="56" textAnchor="middle" fontSize="7.5" fontWeight="bold" fill="#94a3b8" className="uppercase tracking-wider">
                              {hoveredSector ? hoveredSector.sectorName.substring(0, 9) + "..." : "ALL SECTORS"}
                            </text>
                            <text x="60" y="72" textAnchor="middle" fontSize="12" fontWeight="black" fill="#0f172a">
                              {hoveredSector ? `${hoveredSector.weight}%` : "100%"}
                            </text>
                          </g>
                        </svg>
                      </div>

                      <div className="flex flex-col gap-1.5 flex-1 justify-center max-h-[130px] overflow-y-auto pr-0.5">
                        {(() => {
                          const sectorsData = sectors || defaultSectors;
                          const colors = ["#4f46e5", "#00c896", "#06b6d4", "#a855f7", "#f59e0b"];
                          return sectorsData.map((slice, idx) => (
                            <div
                              key={slice.sectorName}
                              className={`flex items-center gap-2 p-1 rounded-xl transition-all cursor-pointer ${
                                hoveredSector?.sectorName === slice.sectorName ? "bg-[#f8fafc]" : ""
                              }`}
                              onMouseEnter={() => setHoveredSector(slice)}
                              onMouseLeave={() => setHoveredSector(null)}
                            >
                              <span className="w-2.5 h-2.5 rounded-full shrink-0" style={{ backgroundColor: colors[idx % colors.length] }} />
                              <div className="flex-1 min-w-0">
                                <span className="block text-[11px] font-bold text-[#0f172a] truncate leading-tight">{slice.sectorName}</span>
                                <span className="block text-[9.5px] text-[#94a3b8] font-bold mt-0.5 leading-none" style={{ fontVariantNumeric: "tabular-nums" }}>
                                  {slice.weight}% • ₹{slice.allocation.toLocaleString("en-IN", { maximumFractionDigits: 0 })}
                                </span>
                              </div>
                            </div>
                          ));
                        })()}
                      </div>
                    </div>
                  </div>

                  {/* Market News */}
                  <div className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs flex flex-col gap-4">
                    <div className="flex items-center gap-2 pb-2 border-b border-[#f1f5f9]">
                      <div className="p-1.5 bg-brand-green/10 rounded-lg">
                        <Newspaper className="w-4 h-4 text-brand-green" />
                      </div>
                      <div>
                        <h3 className="text-[14px] font-bold text-[#0f172a]">Market Highlights</h3>
                        <p className="text-[9.5px] text-[#94a3b8] font-bold uppercase tracking-wider mt-0.5">Fintech updates</p>
                      </div>
                    </div>

                    <div className="flex flex-col gap-3 max-h-[130px] overflow-y-auto pr-0.5">
                      {staticNews.map((item, idx) => {
                        const isPositive = item.change >= 0;
                        return (
                          <div key={idx} className="flex flex-col gap-1.5 p-2.5 rounded-xl border border-[#f1f5f9] hover:border-[#00d09c]/20 transition-all bg-[#fafcff] cursor-pointer">
                            <div className="flex items-center justify-between leading-none">
                              <span className="text-[9px] font-black text-[#64748b] bg-[#e2e8f0] px-2 py-0.5 rounded uppercase tracking-wider">{item.company}</span>
                              <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-[9.5px] font-extrabold ${isPositive ? "bg-[#00d09c]/10 text-[#00d09c]" : "bg-red-50 text-brand-red"}`} style={{ fontVariantNumeric: "tabular-nums" }}>
                                {isPositive ? "▲" : "▼"} {Math.abs(item.change)}%
                              </span>
                            </div>
                            <p className="text-[11.5px] font-bold text-[#0f172a] leading-snug">{item.headline}</p>
                            <div className="flex items-center gap-1 text-[9px] text-[#94a3b8] font-semibold mt-0.5 leading-none">
                              <Clock className="w-2.5 h-2.5" />
                              <span>{item.time}</span>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </section>

                {/* Top Movers today table */}
                <section className="bg-white border border-[#e2e8f0] rounded-2xl shadow-xs overflow-hidden">
                  <div className="px-5 pt-5 pb-0 flex items-center justify-between">
                    <h3 className="text-[14.5px] font-bold text-[#0f172a] tracking-tight">Top movers today</h3>
                    <button onClick={() => navigate("/top-movers")} className="text-[12px] font-extrabold text-[#00d09c] hover:underline cursor-pointer">
                      See more
                    </button>
                  </div>
                  <div className="px-5 pt-4 pb-2 flex flex-wrap items-center gap-2 border-b border-[#f1f5f9]">
                    {[
                      { id: "gainers", label: "Top Gainers", activeClass: "border-brand-green/40 bg-brand-green/[0.07] text-brand-green" },
                      { id: "losers",  label: "Top Losers",  activeClass: "border-brand-red/40 bg-brand-red/[0.07] text-brand-red" },
                      { id: "volume",  label: "Most Active", activeClass: "border-brand-green/40 bg-brand-green/[0.07] text-brand-green" },
                    ].map(({ id, label, activeClass }) => (
                      <button
                        key={id}
                        onClick={() => setMoversTab(id)}
                        className={`px-3.5 py-1.5 rounded-full border text-[11.5px] font-extrabold cursor-pointer transition-all ${
                          moversTab === id ? activeClass : "border-[#e2e8f0] bg-white text-[#64748b] hover:bg-[#f8fafc]"
                        }`}
                      >
                        {label}
                      </button>
                    ))}
                  </div>
                  <div className="w-full overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="bg-[#f8fafc] border-b border-[#e2e8f0] text-[#94a3b8] text-[10px] uppercase tracking-wider font-extrabold">
                          <th className="py-3 px-5">Company</th>
                          <th className="py-3 px-4 text-center">Trend (1D)</th>
                          <th className="py-3 px-4 text-right">Market Price</th>
                          <th className="py-3 px-5 text-right">Change</th>
                        </tr>
                      </thead>
                      <tbody>
                        {(moversTab === "gainers" ? gainers : moversTab === "losers" ? losers : volumeShockers).slice(0, 4).map((st, rowIdx) => {
                          const isPos = moversTab === "gainers" || (st.priceChange && st.priceChange >= 0);
                          return (
                            <tr
                              key={st.symbol}
                              onClick={() => handleSelectStockForOrder(st.symbol)}
                              className={`cursor-pointer transition-colors border-b border-[#f1f5f9] hover:bg-[#f8fafc] ${rowIdx % 2 === 0 ? "bg-white" : "bg-[#fafcff]"}`}
                            >
                              <td className="py-3.5 px-5">
                                <div className="flex items-center gap-3">
                                  <StockLogo symbol={st.symbol} />
                                  <div>
                                    <span className="block font-bold text-[13px] text-[#0f172a] leading-none mb-1">{st.companyName}</span>
                                    <span className="text-[10px] font-semibold text-[#94a3b8] uppercase leading-none">{st.symbol} • NSE</span>
                                  </div>
                                </div>
                              </td>
                              <td className="py-3.5 px-4 text-center">
                                <svg viewBox="0 0 100 25" width="70" height="18" className="mx-auto">
                                  <polyline fill="none" stroke={isPos ? "#00c896" : "#f03e3e"} strokeWidth="1.8"
                                    points={isPos ? "0,20 20,15 40,17 60,8 80,10 100,3" : "0,5 20,10 40,8 60,18 80,16 100,22"}
                                    strokeLinecap="round" strokeLinejoin="round" />
                                </svg>
                              </td>
                              <td className="py-3.5 px-4 text-right">
                                <span className="block font-black text-[13.5px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{st.currentPrice.toFixed(2)}</span>
                              </td>
                              <td className="py-3.5 px-5 text-right font-semibold text-[12px]">
                                <span className={isPos ? "text-brand-green" : "text-brand-red"} style={{ fontVariantNumeric: "tabular-nums" }}>
                                  {isPos ? "+" : ""}{st.priceChange?.toFixed(2) || "0.00"} ({isPos ? "+" : ""}{Math.abs(st.priceChangePercent || 1.25).toFixed(2)}%)
                                </span>
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>
                </section>

                {/* Watchlist Preview & Recent Orders */}
                <section className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  
                  {/* Watchlist card */}
                  <div className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs flex flex-col gap-4">
                    <div className="flex items-center justify-between pb-2 border-b border-[#f1f5f9]">
                      <div className="flex items-center gap-2">
                        <div className="p-1 bg-amber-500/10 rounded-lg">
                          <Star className="w-4 h-4 text-amber-500 fill-amber-500" />
                        </div>
                        <h3 className="text-[14px] font-bold text-[#0f172a]">Watchlist</h3>
                      </div>
                      <button onClick={() => setActiveTab("Watchlist")} className="text-[11px] font-extrabold text-[#00d09c] hover:underline cursor-pointer">
                        See all
                      </button>
                    </div>

                    <div className="flex flex-col gap-2">
                      {watchlist.slice(0, 3).map((wItem) => {
                        const isPos = wItem.symbol !== "TATAGOLD" && wItem.symbol !== "TATSILV";
                        return (
                          <div key={wItem.symbol} className="flex items-center justify-between p-2.5 rounded-xl border border-[#f1f5f9] hover:bg-[#f8fafc] transition-colors cursor-pointer" onClick={() => handleSelectStockForOrder(wItem.symbol)}>
                            <div className="flex items-center gap-2.5">
                              <StockLogo symbol={wItem.symbol} />
                              <div className="flex flex-col">
                                <span className="text-[12.5px] font-bold text-[#0f172a] leading-none mb-1">{wItem.symbol}</span>
                                <span className="text-[9.5px] text-[#94a3b8] truncate max-w-[120px] leading-none">{wItem.companyName}</span>
                              </div>
                            </div>
                            <div className="flex items-center gap-3">
                              <div className="flex flex-col items-end">
                                <span className="text-[13px] font-extrabold text-[#0f172a]">₹{wItem.currentPrice.toFixed(2)}</span>
                                <span className={`text-[10px] font-bold mt-0.5 ${isPos ? "text-brand-green" : "text-brand-red"}`}>
                                  {isPos ? "+" : "-"}1.25%
                                </span>
                              </div>
                              {/* Sparkline wave */}
                              <div className="w-9 h-5">
                                <svg viewBox="0 0 48 18" width="100%" height="100%" preserveAspectRatio="none">
                                  <polyline fill="none" stroke={isPos ? "#00d09c" : "#f03e3e"} strokeWidth="1.5" points={isPos ? "0,13 12,9 24,10 36,5 48,3" : "0,4 12,6 24,5 36,11 48,10"} strokeLinecap="round" strokeLinejoin="round" />
                                </svg>
                              </div>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>

                  {/* Recent Orders card */}
                  <div className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs flex flex-col gap-4">
                    <div className="flex items-center justify-between pb-2 border-b border-[#f1f5f9]">
                      <div className="flex items-center gap-2">
                        <div className="p-1 bg-[#06b6d4]/10 rounded-lg">
                          <FileText className="w-4 h-4 text-[#06b6d4]" />
                        </div>
                        <h3 className="text-[14px] font-bold text-[#0f172a]">Recent Orders</h3>
                      </div>
                      <button onClick={() => setActiveTab("Orders")} className="text-[11px] font-extrabold text-[#00d09c] hover:underline cursor-pointer">
                        See all
                      </button>
                    </div>

                    <div className="flex flex-col gap-2">
                      {orders.slice(0, 3).map((ord) => (
                        <div key={ord.orderReference} className="flex items-center justify-between p-2.5 rounded-xl border border-[#f1f5f9] hover:bg-[#f8fafc] transition-colors">
                          <div className="flex items-center gap-2.5">
                            <div className={`w-8 h-8 rounded-lg flex items-center justify-center font-extrabold text-[9.5px] ${
                              ord.transactionType === "BUY" ? "bg-brand-green/10 text-brand-green" : "bg-red-50 text-brand-red"
                            }`}>
                              {ord.transactionType}
                            </div>
                            <div className="flex flex-col">
                              <span className="text-[12.5px] font-bold text-[#0f172a] leading-none mb-1">{ord.symbol}</span>
                              <span className="text-[9.5px] text-[#94a3b8] leading-none">{ord.orderType} • Qty {ord.quantity}</span>
                            </div>
                          </div>
                          <div className="flex flex-col items-end">
                            <span className="text-[12.5px] font-bold text-[#0f172a]">₹{(ord.limitPrice || getSymbolPrice(ord.symbol) || 100.00).toFixed(2)}</span>
                            <span className={`text-[9.5px] font-extrabold uppercase mt-1 ${
                              ord.status === "COMPLETED" ? "text-brand-green" : "text-[#94a3b8]"
                            }`}>{ord.status}</span>
                          </div>
                        </div>
                      ))}
                      {orders.length === 0 && (
                        <div className="text-center py-6 text-[12px] text-[#94a3b8]">No recent orders</div>
                      )}
                    </div>
                  </div>
                </section>
              </div>

              {/* RIGHT COLUMN */}
              <div className="flex flex-col gap-6">

                {/* Portfolio Summary Card */}
                <div className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs">
                  <div className="flex items-center justify-between mb-4">
                    <span className="text-[11px] font-extrabold text-[#0f172a] tracking-tight">Portfolio Summary</span>
                    <span className="bg-[#00d09c]/10 text-[#00d09c] text-[9px] font-black px-2 py-0.5 rounded-full select-none">✓ Secure</span>
                  </div>
                  <div className="mb-4">
                    <span className="text-[10px] font-semibold text-[#64748b] block mb-0.5">Current Value</span>
                    <span className="text-[25px] font-black text-[#0f172a] tracking-tight leading-none" style={{ fontVariantNumeric: "tabular-nums" }}>
                      ₹{summary?.portfolioValue?.toLocaleString("en-IN", { minimumFractionDigits: 2 }) || "0.00"}
                    </span>
                  </div>
                  <div className="grid grid-cols-2 border-t border-[#f1f5f9] pt-4 gap-4">
                    <div>
                      <span className="text-[10px] font-bold text-[#94a3b8] block mb-1">Total Invested</span>
                      <span className="text-[13px] font-black text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>
                        ₹{summary?.totalInvested?.toLocaleString("en-IN", { minimumFractionDigits: 2 }) || "0.00"}
                      </span>
                    </div>
                    <div>
                      <span className="text-[10px] font-bold text-[#94a3b8] block mb-1">Total Returns</span>
                      <span className="text-[13px] font-black text-brand-green" style={{ fontVariantNumeric: "tabular-nums" }}>
                        +₹{Math.abs(summary?.totalPnL).toLocaleString("en-IN", { minimumFractionDigits: 2 })} (+1.98%)
                      </span>
                    </div>
                  </div>
                </div>

                {/* Today's Profit & Loss Card */}
                <div className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs flex flex-col">
                  <div className="flex items-center justify-between mb-3.5">
                    <span className="text-[11px] font-extrabold text-[#0f172a] tracking-tight">Today's Profit &amp; Loss</span>
                    <span className="text-[11.5px] font-black text-[#00c896]" style={{ fontVariantNumeric: "tabular-nums" }}>
                      +0.10%
                    </span>
                  </div>
                  <div className="flex items-baseline justify-between mb-2">
                    <span className="text-[21px] font-black text-[#00c896] inline-flex items-center gap-1" style={{ fontVariantNumeric: "tabular-nums" }}>
                      +₹282.30
                    </span>
                  </div>
                  {/* SVG wave line */}
                  <div className="h-7 w-full mt-2">
                    <svg viewBox="0 0 100 20" width="100%" height="100%" preserveAspectRatio="none" className="overflow-visible">
                      <defs>
                        <linearGradient id="todayGrad2" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="0%" stopColor="#00c896" stopOpacity="0.2" />
                          <stop offset="100%" stopColor="#00c896" stopOpacity="0" />
                        </linearGradient>
                      </defs>
                      <path d="M 0 15 Q 15 12 30 18 Q 45 8 60 12 Q 75 4 100 5 L 100 20 L 0 20 Z" fill="url(#todayGrad2)" />
                      <polyline fill="none" stroke="#00c896" strokeWidth="1.8" points="0,15 30,18 45,8 60,12 75,4 100,5" strokeLinecap="round" strokeLinejoin="round" />
                      <circle cx="100" cy="5" r="2" fill="#00c896" />
                    </svg>
                  </div>
                </div>

                {/* Digital Wallet Card */}
                <div className="bg-white border border-[#e2e8f0] rounded-2xl shadow-xs overflow-hidden">
                  <div className="bg-gradient-to-br from-[#0f172a] to-[#1e293b] px-5 py-4">
                    <div className="flex items-center justify-between mb-3">
                      <div className="flex items-center gap-2">
                        <Wallet className="w-4 h-4 text-brand-green" />
                        <span className="text-[10.5px] font-bold text-white/60 uppercase tracking-widest">Digital Wallet</span>
                      </div>
                      <span className="text-[10px] font-semibold text-brand-green flex items-center gap-1.5 select-none">
                        <span className="w-1.5 h-1.5 rounded-full bg-[#00d09c] inline-block shrink-0" />
                        Verified
                      </span>
                    </div>
                    <div>
                      <span className="text-[10px] text-white/50 font-medium">Available Cash</span>
                      <h2 className="text-[23px] font-extrabold text-white tracking-tight leading-tight" style={{ fontVariantNumeric: "tabular-nums" }}>
                        ₹{wallet?.availableBalance?.toLocaleString("en-IN", { minimumFractionDigits: 2 }) || "0.00"}
                      </h2>
                    </div>
                    <div className="mt-3">
                      <div className="flex items-center justify-between text-[10px] font-medium text-white/50 mb-1 leading-none">
                        <span>Available (100%)</span>
                        <span>Blocked</span>
                      </div>
                      <div className="w-full h-1 bg-white/10 rounded-full overflow-hidden">
                        <div className="h-full bg-[#00d09c] rounded-full transition-all" style={{ width: "100%" }} />
                      </div>
                    </div>
                  </div>
                  <div className="p-5">
                    <div className="flex items-center gap-2 mb-4">
                      <div className="flex-1 bg-[#f8fafc] border border-[#e2e8f0] p-2.5 rounded-xl text-center">
                        <span className="text-[9.5px] font-semibold text-[#94a3b8] block mb-0.5 uppercase tracking-wide">Blocked Margin</span>
                        <span className="text-[12.5px] font-bold text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{wallet?.blockedBalance?.toLocaleString("en-IN", { minimumFractionDigits: 2 }) || "0.00"}</span>
                      </div>
                      <div className="flex-1 bg-[#f8fafc] border border-[#e2e8f0] p-2.5 rounded-xl text-center">
                        <span className="text-[9.5px] font-semibold text-[#94a3b8] block mb-0.5 uppercase tracking-wide">Total Balance</span>
                        <span className="text-[12.5px] font-bold text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{wallet?.totalBalance?.toLocaleString("en-IN", { minimumFractionDigits: 2 }) || "0.00"}</span>
                      </div>
                    </div>
                    <div className="mb-4">
                      <span className="text-[10px] font-semibold text-[#94a3b8] uppercase tracking-wide block mb-2">Quick Add</span>
                      <div className="flex gap-2">
                        {[1000, 5000, 10000].map((amt) => (
                          <button key={amt} onClick={() => setWalletAmount(amt.toString())}
                            className="flex-1 bg-[#f8fafc] hover:bg-[#00d09c]/[0.05] border border-[#e2e8f0] hover:border-[#00d09c]/30 text-[#0f172a] hover:text-[#00d09c] text-[11.5px] font-extrabold py-2.5 rounded-full transition-all duration-200 cursor-pointer text-center">
                            +₹{amt.toLocaleString("en-IN")}
                          </button>
                        ))}
                      </div>
                    </div>
                    <div className="flex flex-col gap-2.5">
                      <div className="relative flex items-center">
                        <span className="absolute left-4 font-bold text-[#64748b]">₹</span>
                        <input type="number" value={walletAmount} onChange={(e) => setWalletAmount(e.target.value)}
                          className="w-full pl-8 pr-4 py-2.5 bg-[#f8fafc] border border-[#e2e8f0] rounded-xl text-[13px] font-medium outline-none focus:border-brand-green focus:bg-white transition-all"
                          placeholder="Enter amount..." />
                      </div>
                      <div className="flex gap-2.5">
                        <button onClick={handleDeposit}
                          className="flex-1 bg-[#00d09c] hover:bg-[#00b887] text-white font-extrabold text-[12px] py-3 rounded-full shadow-[0_4px_12px_rgba(0,208,156,0.2)] hover:shadow-[0_6px_18px_rgba(0,208,156,0.3)] transition-all duration-200 transform hover:scale-[1.01] active:scale-[0.99] cursor-pointer flex items-center justify-center gap-1.5">
                          Deposit
                        </button>
                        <button onClick={handleWithdraw}
                          className="flex-1 bg-brand-red hover:bg-[#e03131] text-white font-extrabold text-[12px] py-3 rounded-full shadow-[0_4px_12px_rgba(240,62,62,0.15)] hover:shadow-[0_6px_18px_rgba(240,62,62,0.25)] transition-all duration-200 transform hover:scale-[1.01] active:scale-[0.99] cursor-pointer flex items-center justify-center gap-1.5">
                          Withdraw
                        </button>
                      </div>
                    </div>
                    
                    {/* Recent Transactions list */}
                    <div className="mt-5 border-t border-[#f1f5f9] pt-4">
                      <div className="flex items-center justify-between mb-3">
                        <span className="text-[12px] font-bold text-[#0f172a]">Recent Transactions</span>
                        <span className="text-[10px] font-semibold text-[#94a3b8] uppercase tracking-wider">Feed</span>
                      </div>
                      <div className="flex flex-col gap-2 max-h-40 overflow-y-auto">
                        {transactions.slice(0, 3).map((tx, idx) => {
                          const isCredit = tx.transactionType === "DEPOSIT" || tx.transactionType === "SELL_REVENUE";
                          return (
                            <div key={idx} className="flex justify-between items-center bg-[#f8fafc] border border-[#e2e8f0] rounded-xl px-3 py-2.5">
                              <div className="flex items-center gap-2.5">
                                <div className={`w-7 h-7 rounded-xl flex items-center justify-center ${isCredit ? "bg-brand-green/10" : "bg-brand-red/10"}`}>
                                  {isCredit ? <Plus className="w-3.5 h-3.5 text-[#00d09c]" /> : <Minus className="w-3.5 h-3.5 text-brand-red" />}
                                </div>
                                <div>
                                  <span className="block font-semibold text-[12px] text-[#0f172a] capitalize leading-none mb-1">{tx.transactionType?.toLowerCase().replace("_", " ")}</span>
                                  <span className="text-[9.5px] text-[#94a3b8] font-bold leading-none">{new Date(tx.createdAt).toLocaleDateString()}</span>
                                </div>
                              </div>
                              <span className={`font-bold text-[12.5px] ${isCredit ? "text-brand-green" : "text-brand-red"}`} style={{ fontVariantNumeric: "tabular-nums" }}>
                                {isCredit ? "+" : "-"}₹{tx.amount.toFixed(2)}
                              </span>
                            </div>
                          );
                        })}
                        {transactions.length === 0 && (
                          <div className="text-center py-5 text-[12px] text-[#94a3b8]">No transactions yet</div>
                        )}
                      </div>
                    </div>
                  </div>
                </div>

                {/* Place Order Card */}
                <div id="order-placement-section" className="bg-white border border-[#e2e8f0] rounded-2xl p-5 shadow-xs scroll-mt-20">
                  <div className="flex items-center justify-between mb-4">
                    <p className="text-[11px] font-extrabold text-[#0f172a] tracking-tight">Place Order</p>
                    {/* Order selector dropdown */}
                    <div className="flex items-center gap-1 bg-[#f1f5f9] px-2.5 py-1 rounded-lg border border-[#e2e8f0] cursor-pointer text-[10.5px] font-bold text-[#64748b]">
                      <span>Intraday</span>
                      <span className="text-[8px]">▼</span>
                    </div>
                  </div>
                  <form onSubmit={handlePlaceOrder} className="flex flex-col gap-3.5">
                    <div className="flex bg-[#f8fafc] p-1 rounded-full border border-[#e2e8f0]">
                      <button type="button" onClick={() => setTransType("BUY")}
                        className={`flex-1 text-[12.5px] font-extrabold py-2 rounded-full cursor-pointer transition-all duration-200 ${transType === "BUY" ? "bg-[#00d09c] text-white shadow-sm" : "text-[#64748b]"}`}>
                        BUY
                      </button>
                      <button type="button" onClick={() => setTransType("SELL")}
                        className={`flex-1 text-[12.5px] font-extrabold py-2 rounded-full cursor-pointer transition-all duration-200 ${transType === "SELL" ? "bg-brand-red text-white shadow-sm" : "text-[#64748b]"}`}>
                        SELL
                      </button>
                    </div>
                    <div className="flex flex-col gap-1">
                      <label className="text-[10px] font-semibold text-[#94a3b8] uppercase tracking-wider ml-1">Stock Ticker</label>
                      <input type="text" value={orderSymbol} onChange={(e) => setOrderSymbol(e.target.value.toUpperCase())}
                        className="w-full px-3.5 py-2.5 bg-[#f8fafc] border border-[#e2e8f0] rounded-xl text-[13px] font-medium outline-none focus:border-brand-green focus:bg-white transition-all"
                        placeholder="e.g. RELIANCE, TCS..." />
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <div className="flex flex-col gap-1">
                        <label className="text-[10px] font-semibold text-[#94a3b8] uppercase tracking-wider ml-1">Quantity</label>
                        <input type="number" value={orderQty} onChange={(e) => setOrderQty(Math.max(1, parseInt(e.target.value) || 1))}
                          className="w-full px-3.5 py-2.5 bg-[#f8fafc] border border-[#e2e8f0] rounded-xl text-[13px] font-medium outline-none focus:border-brand-green focus:bg-white transition-all" min="1" />
                      </div>
                      <div className="flex flex-col gap-1">
                        <label className="text-[10px] font-semibold text-[#94a3b8] uppercase tracking-wider ml-1">Order Type</label>
                        <select value={orderType} onChange={(e) => setOrderType(e.target.value)}
                          className="w-full px-3.5 py-2.5 bg-[#f8fafc] border border-[#e2e8f0] rounded-xl text-[13px] font-medium outline-none focus:border-brand-green focus:bg-white transition-all cursor-pointer">
                          <option value="MARKET">Market</option>
                          <option value="LIMIT">Limit</option>
                        </select>
                      </div>
                    </div>
                    {orderType === "LIMIT" && (
                      <motion.div initial={{ opacity: 0, height: 0 }} animate={{ opacity: 1, height: "auto" }} className="flex flex-col gap-1">
                        <label className="text-[10px] font-semibold text-[#94a3b8] uppercase tracking-wider ml-1">Limit Price (₹)</label>
                        <input type="number" step="0.05" value={orderPrice} onChange={(e) => setOrderPrice(e.target.value)}
                          className="w-full px-3.5 py-2.5 bg-[#f8fafc] border border-[#e2e8f0] rounded-xl text-[13px] font-medium outline-none focus:border-brand-green focus:bg-white transition-all"
                          placeholder="Enter limit price..." />
                      </motion.div>
                    )}
                    <div className="bg-[#f8fafc] border border-[#e2e8f0] rounded-xl px-3.5 py-2.5 flex justify-between items-center">
                      <span className="text-[11.5px] text-[#64748b] font-medium">Est. Cost</span>
                      <span className="text-[14px] font-extrabold text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>
                        ₹{((orderType === "LIMIT" ? parseFloat(orderPrice) || 0 : getSymbolPrice(orderSymbol)) * orderQty).toLocaleString("en-IN", { minimumFractionDigits: 2 })}
                      </span>
                    </div>
                    <button type="submit"
                      className={`w-full text-white font-extrabold text-[13px] py-3.5 rounded-full transition-all duration-200 transform hover:scale-[1.01] active:scale-[0.99] cursor-pointer shadow-lg ${
                        transType === "BUY"
                          ? "bg-[#00d09c] hover:bg-[#00b887] shadow-[0_4px_14px_rgba(0,208,156,0.25)] hover:shadow-[0_6px_20px_rgba(0,208,156,0.35)]"
                          : "bg-brand-red hover:bg-[#e03131] shadow-[0_4px_14px_rgba(240,62,62,0.2)] hover:shadow-[0_6px_20px_rgba(240,62,62,0.3)]"
                      }`}>
                      Place {transType} Order
                    </button>
                  </form>
                </div>

              </div>
            </div>
          )}

          {/* ===== TAB: HOLDINGS ===== */}
          {activeTab === "Holdings" && (
            <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="bg-white border border-[#e2e8f0] rounded-2xl shadow-[0_1px_3px_rgba(15,23,42,0.06)] overflow-hidden">
              <div className="px-6 py-5 border-b border-[#f1f5f9]">
                <h3 className="text-[14.5px] font-bold text-[#0f172a]">Your Demat Holdings</h3>
              </div>
              <div className="w-full overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="bg-[#f8fafc] border-b border-[#e2e8f0] text-[#94a3b8] text-[10.5px] uppercase tracking-wider">
                      <th className="py-3 px-6 font-semibold">Company</th>
                      <th className="py-3 px-4 font-semibold text-right">Qty</th>
                      <th className="py-3 px-4 font-semibold text-right">Avg Price</th>
                      <th className="py-3 px-4 font-semibold text-right">LTP</th>
                      <th className="py-3 px-4 font-semibold text-right">Current Value</th>
                      <th className="py-3 px-6 font-semibold text-right">Returns</th>
                    </tr>
                  </thead>
                  <tbody>
                    {holdings.map((hld, rowIdx) => {
                      const isPos = hld.unrealizedPnL >= 0;
                      const currentValue = hld.currentPrice * hld.quantity;
                      const investedValue = hld.averagePrice * hld.quantity;
                      return (
                        <tr key={hld.symbol} onClick={() => handleSelectStockForOrder(hld.symbol)}
                          className={`cursor-pointer transition-colors border-b border-[#f1f5f9] hover:bg-[#f8fafc] ${rowIdx % 2 === 0 ? "bg-white" : "bg-[#fafcff]"}`}>
                          <td className="py-4 px-6">
                            <div className="flex items-center gap-3">
                              <StockLogo symbol={hld.symbol} />
                              <div>
                                <span className="block font-bold text-[13px] text-[#0f172a]">{hld.symbol}</span>
                                <span className="text-[10.5px] font-medium text-[#94a3b8]">{hld.companyName}</span>
                              </div>
                            </div>
                          </td>
                          <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>{hld.quantity}</td>
                          <td className="py-4 px-4 text-right font-medium text-[13px] text-[#64748b]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{hld.averagePrice.toFixed(2)}</td>
                          <td className="py-4 px-4 text-right font-semibold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{hld.currentPrice.toFixed(2)}</td>
                          <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{currentValue.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</td>
                          <td className="py-4 px-6 text-right">
                            <span className={`inline-flex items-center px-2.5 py-1 rounded-lg text-[11.5px] font-bold ${isPos ? "bg-brand-green/[0.08] text-brand-green" : "bg-brand-red/[0.08] text-brand-red"}`} style={{ fontVariantNumeric: "tabular-nums" }}>
                              {isPos ? "+" : ""}₹{hld.unrealizedPnL.toLocaleString("en-IN", { minimumFractionDigits: 2 })} ({((hld.unrealizedPnL / investedValue) * 100).toFixed(2)}%)
                            </span>
                          </td>
                        </tr>
                      );
                    })}
                    {holdings.length === 0 && (
                      <tr><td colSpan="6" className="text-center py-12 text-[#94a3b8] text-[13px]">You don't have any holdings yet.</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </motion.div>
          )}

          {/* ===== TAB: POSITIONS ===== */}
          {activeTab === "Positions" && (
            <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="bg-white border border-[#e2e8f0] rounded-2xl shadow-[0_1px_3px_rgba(15,23,42,0.06)] overflow-hidden">
              <div className="px-6 py-5 border-b border-[#f1f5f9]">
                <h3 className="text-[14.5px] font-bold text-[#0f172a]">Executed Day Trades</h3>
              </div>
              <div className="w-full overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="bg-[#f8fafc] border-b border-[#e2e8f0] text-[#94a3b8] text-[10.5px] uppercase tracking-wider">
                      <th className="py-3 px-6 font-semibold">Stock</th>
                      <th className="py-3 px-4 font-semibold">Action</th>
                      <th className="py-3 px-4 font-semibold text-right">Quantity</th>
                      <th className="py-3 px-4 font-semibold text-right">Price</th>
                      <th className="py-3 px-4 font-semibold text-right">Product</th>
                      <th className="py-3 px-6 font-semibold text-right">Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {trades.map((trade, rowIdx) => (
                      <tr key={rowIdx} onClick={() => handleSelectStockForOrder(trade.symbol)}
                        className={`cursor-pointer transition-colors border-b border-[#f1f5f9] hover:bg-[#f8fafc] ${rowIdx % 2 === 0 ? "bg-white" : "bg-[#fafcff]"}`}>
                        <td className="py-4 px-6">
                          <div className="flex items-center gap-3">
                            <StockLogo symbol={trade.symbol} />
                            <span className="font-bold text-[13px] text-[#0f172a]">{trade.symbol}</span>
                          </div>
                        </td>
                        <td className="py-4 px-4">
                          <span className={`px-2.5 py-1 rounded-lg text-[11px] font-bold ${trade.transactionType === "BUY" ? "bg-brand-green/[0.08] text-brand-green" : "bg-brand-red/[0.08] text-brand-red"}`}>
                            {trade.transactionType}
                          </span>
                        </td>
                        <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>{trade.quantity}</td>
                        <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{trade.price.toFixed(2)}</td>
                        <td className="py-4 px-4 text-right font-medium text-[12.5px] text-[#64748b]">{trade.productType || "CNC"}</td>
                        <td className="py-4 px-6 text-right font-medium text-[12.5px] text-[#64748b]">{new Date(trade.createdAt).toLocaleDateString()}</td>
                      </tr>
                    ))}
                    {trades.length === 0 && (
                      <tr><td colSpan="6" className="text-center py-12 text-[#94a3b8] text-[13px]">No day positions found.</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </motion.div>
          )}

          {/* ===== TAB: ORDERS ===== */}
          {activeTab === "Orders" && (
            <div className="flex flex-col gap-6">
              <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="bg-white border border-[#e2e8f0] rounded-2xl shadow-[0_1px_3px_rgba(15,23,42,0.06)] overflow-hidden">
                <div className="px-6 py-5 border-b border-[#f1f5f9]">
                  <h3 className="text-[14.5px] font-bold text-[#0f172a]">Open &amp; Pending Orders</h3>
                </div>
                <div className="w-full overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-[#f8fafc] border-b border-[#e2e8f0] text-[#94a3b8] text-[10.5px] uppercase tracking-wider">
                        <th className="py-3 px-6 font-semibold">Stock</th>
                        <th className="py-3 px-4 font-semibold">Transaction</th>
                        <th className="py-3 px-4 font-semibold">Type</th>
                        <th className="py-3 px-4 font-semibold text-right">Qty</th>
                        <th className="py-3 px-4 font-semibold text-right">Price Trigger</th>
                        <th className="py-3 px-6 font-semibold text-center">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {pendingOrders.map((ord, rowIdx) => (
                        <tr key={ord.orderReference} className={`transition-colors border-b border-[#f1f5f9] hover:bg-[#f8fafc] ${rowIdx % 2 === 0 ? "bg-white" : "bg-[#fafcff]"}`}>
                          <td className="py-4 px-6">
                            <div className="flex items-center gap-3">
                              <StockLogo symbol={ord.symbol} />
                              <span className="font-bold text-[13px] text-[#0f172a]">{ord.symbol}</span>
                            </div>
                          </td>
                          <td className="py-4 px-4">
                            <span className={`px-2.5 py-1 rounded-lg text-[11px] font-bold ${ord.transactionType === "BUY" ? "bg-brand-green/[0.08] text-brand-green" : "bg-brand-red/[0.08] text-brand-red"}`}>
                              {ord.transactionType}
                            </span>
                          </td>
                          <td className="py-4 px-4 text-[#64748b] font-semibold text-[12.5px]">{ord.orderType}</td>
                          <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>{ord.quantity}</td>
                          <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>
                            {ord.orderType === "LIMIT" ? `₹${ord.limitPrice.toFixed(2)}` : "LTP"}
                          </td>
                          <td className="py-4 px-6 text-center">
                            <button onClick={() => handleCancelOrder(ord.orderReference)}
                              className="bg-brand-red/[0.08] hover:bg-brand-red text-brand-red hover:text-white text-[11.5px] font-bold px-3 py-1.5 rounded-lg transition-all cursor-pointer">
                              Cancel
                            </button>
                          </td>
                        </tr>
                      ))}
                      {pendingOrders.length === 0 && (
                        <tr><td colSpan="6" className="text-center py-12 text-[#94a3b8] text-[13px]">No pending orders.</td></tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </motion.div>

              <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="bg-white border border-[#e2e8f0] rounded-2xl shadow-[0_1px_3px_rgba(15,23,42,0.06)] overflow-hidden">
                <div className="px-6 py-5 border-b border-[#f1f5f9]">
                  <h3 className="text-[14.5px] font-bold text-[#0f172a]">Completed Order History</h3>
                </div>
                <div className="w-full overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-[#f8fafc] border-b border-[#e2e8f0] text-[#94a3b8] text-[10.5px] uppercase tracking-wider">
                        <th className="py-3 px-6 font-semibold">Stock</th>
                        <th className="py-3 px-4 font-semibold">Action</th>
                        <th className="py-3 px-4 font-semibold">Type</th>
                        <th className="py-3 px-4 font-semibold text-right">Qty</th>
                        <th className="py-3 px-4 font-semibold text-right">Price</th>
                        <th className="py-3 px-4 font-semibold text-right">Status</th>
                        <th className="py-3 px-6 font-semibold text-right">Ref</th>
                      </tr>
                    </thead>
                    <tbody>
                      {orders.map((ord, rowIdx) => (
                        <tr key={ord.orderReference} className={`transition-colors border-b border-[#f1f5f9] hover:bg-[#f8fafc] ${rowIdx % 2 === 0 ? "bg-white" : "bg-[#fafcff]"}`}>
                          <td className="py-4 px-6">
                            <div className="flex items-center gap-3">
                              <StockLogo symbol={ord.symbol} />
                              <span className="font-bold text-[13px] text-[#0f172a]">{ord.symbol}</span>
                            </div>
                          </td>
                          <td className="py-4 px-4">
                            <span className={`px-2.5 py-1 rounded-lg text-[11px] font-bold ${ord.transactionType === "BUY" ? "bg-brand-green/[0.08] text-brand-green" : "bg-brand-red/[0.08] text-brand-red"}`}>
                              {ord.transactionType}
                            </span>
                          </td>
                          <td className="py-4 px-4 text-[#64748b] font-semibold text-[12.5px]">{ord.orderType}</td>
                          <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>{ord.quantity}</td>
                          <td className="py-4 px-4 text-right font-bold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>
                            {ord.limitPrice ? `₹${ord.limitPrice.toFixed(2)}` : "LTP"}
                          </td>
                          <td className="py-4 px-4 text-right">
                            <span className={`text-[11.5px] font-bold ${ord.status === "COMPLETED" ? "text-[#00d09c]" : ord.status === "CANCELLED" ? "text-[#94a3b8]" : "text-brand-red"}`}>
                              {ord.status}
                            </span>
                          </td>
                          <td className="py-4 px-6 text-right text-[#94a3b8] text-[11px] font-medium">{ord.orderReference}</td>
                        </tr>
                      ))}
                      {orders.length === 0 && (
                        <tr><td colSpan="7" className="text-center py-12 text-[#94a3b8] text-[13px]">No complete order history found.</td></tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </motion.div>
            </div>
          )}

          {/* ===== TAB: WATCHLIST ===== */}
          {activeTab === "Watchlist" && (
            <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="bg-white border border-[#e2e8f0] rounded-2xl shadow-[0_1px_3px_rgba(15,23,42,0.06)] overflow-hidden">
              <div className="px-6 py-5 border-b border-[#f1f5f9]">
                <h3 className="text-[14.5px] font-bold text-[#0f172a]">Your Custom Watchlist</h3>
              </div>
              <div className="w-full overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="bg-[#f8fafc] border-b border-[#e2e8f0] text-[#94a3b8] text-[10.5px] uppercase tracking-wider">
                      <th className="py-3 px-6 font-semibold">Company</th>
                      <th className="py-3 px-4 font-semibold">Sector</th>
                      <th className="py-3 px-4 font-semibold text-right">Current Price</th>
                      <th className="py-3 px-4 font-semibold text-right">Day High</th>
                      <th className="py-3 px-4 font-semibold text-right">Day Low</th>
                      <th className="py-3 px-6 font-semibold text-center">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {watchlist.map((wItem, rowIdx) => (
                      <tr key={wItem.symbol} className={`transition-colors border-b border-[#f1f5f9] hover:bg-[#f8fafc] ${rowIdx % 2 === 0 ? "bg-white" : "bg-[#fafcff]"}`}>
                        <td onClick={() => handleSelectStockForOrder(wItem.symbol)} className="py-4 px-6 cursor-pointer">
                          <div className="flex items-center gap-3">
                            <StockLogo symbol={wItem.symbol} />
                            <div>
                              <span className="block font-bold text-[13px] text-[#0f172a]">{wItem.symbol}</span>
                              <span className="text-[10.5px] font-medium text-[#94a3b8]">{wItem.companyName}</span>
                            </div>
                          </div>
                        </td>
                        <td className="py-4 px-4">
                          <span className="text-[11px] font-semibold text-[#64748b] bg-[#f1f5f9] px-2 py-0.5 rounded-md uppercase">{wItem.sector || "General"}</span>
                        </td>
                        <td className="py-4 px-4 text-right font-extrabold text-[13px] text-[#0f172a]" style={{ fontVariantNumeric: "tabular-nums" }}>₹{wItem.currentPrice.toFixed(2)}</td>
                        <td className="py-4 px-4 text-right font-bold text-[13px] text-brand-green" style={{ fontVariantNumeric: "tabular-nums" }}>₹{wItem.dayHigh.toFixed(2)}</td>
                        <td className="py-4 px-4 text-right font-bold text-[13px] text-brand-red" style={{ fontVariantNumeric: "tabular-nums" }}>₹{wItem.dayLow.toFixed(2)}</td>
                        <td className="py-4 px-6 text-center">
                          <button onClick={() => handleToggleWatchlist(wItem.symbol)}
                            className="bg-[#f8fafc] hover:bg-brand-red/[0.07] text-[#64748b] hover:text-brand-red border border-[#e2e8f0] hover:border-brand-red/20 text-[11.5px] font-bold px-3 py-1.5 rounded-lg transition-all cursor-pointer">
                            Remove
                          </button>
                        </td>
                      </tr>
                    ))}
                    {watchlist.length === 0 && (
                      <tr><td colSpan="6" className="text-center py-12 text-[#94a3b8] text-[13px]">Your watchlist is currently empty.</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </motion.div>
          )}
        </div>

        {/* ===== MOBILE BOTTOM NAVIGATION BAR ===== */}
        <div className="fixed bottom-0 left-0 right-0 h-16 bg-white/95 backdrop-blur-md border-t border-[#e2e8f0] flex items-center justify-around z-40 md:hidden shadow-[0_-4px_16px_rgba(15,23,42,0.08)]">
          {[
            { tab: "Explore",   icon: <Compass   className="w-5 h-5" /> },
            { tab: "Holdings",  icon: <Briefcase className="w-5 h-5" /> },
            { tab: "Positions", icon: <Activity  className="w-5 h-5" /> },
            { tab: "Orders",    icon: <FileText  className="w-5 h-5" /> },
            { tab: "Watchlist", icon: <Star      className="w-5 h-5" /> },
          ].map((item) => (
            <button key={item.tab} onClick={() => setActiveTab(item.tab)}
              className={`relative flex flex-col items-center justify-center gap-1 flex-1 h-full cursor-pointer transition-colors ${activeTab === item.tab ? "text-brand-green" : "text-[#94a3b8]"}`}>
              {activeTab === item.tab && (
                <motion.div layoutId="mobileTabIndicator" className="absolute top-0 left-1/2 -translate-x-1/2 w-10 h-[3px] bg-brand-green rounded-b-full" />
              )}
              {item.icon}
              <span className="text-[9.5px] font-semibold">{item.tab}</span>
            </button>
          ))}
        </div>
      </div>
    </div>
  );
