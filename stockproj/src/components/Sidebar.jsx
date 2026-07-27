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
        <svg width="32" height="32" viewBox="0 0 40 40" fill="none">
          <rect x="4" y="14" width="14" height="14" rx="2" fill="#00b386" />
          <rect x="12" y="8" width="14" height="14" rx="2" fill="#00d09c" opacity="0.85" />
          <rect x="20" y="14" width="14" height="14" rx="2" fill="#00b386" opacity="0.5" />
        </svg>
        <span className="sb-brand">
          <span className="sb-brand-dark">Rise</span>
          <span className="sb-brand-green">Up</span>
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
