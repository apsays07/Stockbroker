import React from "react";
import { useLocation, useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  Compass,
  BarChart3,
  Zap,
  Shield,
  TrendingUp,
  Megaphone,
  Package,
  Briefcase,
  ClipboardList,
  Star,
  Wallet,
  FileText,
  User,
  Settings,
  Headphones,
} from "lucide-react";
import "./Sidebar.css";

const menuSections = [
  {
    title: "INVEST",
    items: [
      { icon: Compass, label: "Explore", route: "/dashboard" },
      { icon: BarChart3, label: "Stocks", route: "/stocks-intraday" },
      { icon: Zap, label: "F&O", route: "/Futureandoption" },
      { icon: Shield, label: "Mutual Funds", route: "/mutual-funds" },
      { icon: TrendingUp, label: "ETF", route: "/etfs" },
      { icon: Megaphone, label: "IPO", route: "/ipo-dashboard" },
    ],
  },
  {
    title: "PORTFOLIO",
    items: [
      { icon: Package, label: "Holdings", route: "/holdings" },
      { icon: Briefcase, label: "Positions", route: "/positions" },
      { icon: ClipboardList, label: "Orders", route: "/orders" },
      { icon: Star, label: "Watchlist", route: "/watchlist" },
    ],
  },
  {
    title: "ACCOUNT",
    items: [
      { icon: Wallet, label: "Funds", route: "/funds" },
      { icon: FileText, label: "Reports", route: "/reports" },
      { icon: User, label: "Profile", route: "/profile" },
      { icon: Settings, label: "Settings", route: "/settings" },
    ],
  },
];

function Sidebar({ activeTab }) {
  const location = useLocation();
  const navigate = useNavigate();

  const handleClick = (item) => {
    if (item.route && location.pathname !== item.route) {
      navigate(item.route);
    }
  };

  const isActive = (item) => {
    if (item.label === activeTab) return true;
    if (item.route) {
      return location.pathname === item.route;
    }
    return false;
  };

  const isDashboardActive = location.pathname === "/dashboard";

  return (
    <aside className="app-sidebar">
      {/* ── Logo ── */}
      <div className="sb-logo" onClick={() => navigate("/dashboard")}>
        {/* RiseUp Diamond Gem Icon — matches reference */}
        <svg width="34" height="34" viewBox="0 0 44 44" fill="none" xmlns="http://www.w3.org/2000/svg">
          {/* Outer diamond shape */}
          <path
            d="M22 3 L39 16 L32 41 L12 41 L5 16 Z"
            fill="url(#riseup-grad)"
            rx="3"
          />
          {/* Top-left facet — lighter */}
          <path d="M22 3 L39 16 L22 13 Z" fill="rgba(255,255,255,0.18)" />
          {/* Inner dark upward arrow */}
          <path
            d="M22 14 L30 30 L22 25 L14 30 Z"
            fill="#0d4f3c"
            opacity="0.85"
          />
          <defs>
            <linearGradient id="riseup-grad" x1="5" y1="3" x2="39" y2="41" gradientUnits="userSpaceOnUse">
              <stop offset="0%" stopColor="#2ecc8e" />
              <stop offset="100%" stopColor="#00956a" />
            </linearGradient>
          </defs>
        </svg>
        <span className="sb-brand">
          <span className="sb-brand-dark">Rise</span><span className="sb-brand-green">Up</span>
        </span>
      </div>

      {/* ── Dashboard (top-level) ── */}
      <button
        className={`sb-item sb-dashboard-item ${isDashboardActive ? "sb-active" : ""}`}
        onClick={() => {
          if (location.pathname !== "/dashboard") navigate("/dashboard");
        }}
      >
        <LayoutDashboard size={20} />
        <span>Dashboard</span>
      </button>

      {/* ── Scrollable Menu ── */}
      <div className="sb-scroll">
        {menuSections.map((section) => (
          <div className="sb-section" key={section.title}>
            <div className="sb-section-title">{section.title}</div>
            {section.items.map((item) => {
              const Icon = item.icon;
              const active = isActive(item);
              return (
                <button
                  key={item.label}
                  className={`sb-item ${active ? "sb-active" : ""}`}
                  onClick={() => handleClick(item)}
                >
                  <Icon size={20} />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </div>
        ))}
      </div>

      {/* ── Bottom Support ── */}
      <div className="sb-support">
        <Headphones size={20} className="sb-support-icon" />
        <div>
          <div className="sb-support-title">Need help?</div>
          <div className="sb-support-sub">Contact Support</div>
        </div>
      </div>
    </aside>
  );
}

export default Sidebar;
