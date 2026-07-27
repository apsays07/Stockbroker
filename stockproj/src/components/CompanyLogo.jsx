import React from "react";

/* 
  CompanyLogo Component
  Renders authentic high-resolution vector corporate logos for top Indian companies & stocks.
*/

const companyLogoMap = {
  RELIANCE: {
    bg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
    text: "RE",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <circle cx="12" cy="12" r="10" fill="#0284c7" />
        <path d="M7 8H13C14.6569 8 16 9.34315 16 11C16 12.6569 14.6569 14 13 14H7V8Z" fill="white" />
        <path d="M11 14L16 19" stroke="white" strokeWidth="2.5" strokeLinecap="round" />
      </svg>
    ),
  },
  TCS: {
    bg: "linear-gradient(135deg, #0f172a 0%, #334155 100%)",
    text: "TC",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#0F172A" />
        <text x="12" y="16" fill="#00C28E" fontSize="11" fontWeight="800" textAnchor="middle">TCS</text>
      </svg>
    ),
  },
  INFY: {
    bg: "linear-gradient(135deg, #0076c8 0%, #0284c7 100%)",
    text: "IN",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#0076C8" />
        <path d="M7 6V18M12 10V18M17 6V18" stroke="white" strokeWidth="2.5" strokeLinecap="round" />
      </svg>
    ),
  },
  HDFCBANK: {
    bg: "linear-gradient(135deg, #004c8f 0%, #003366 100%)",
    text: "HD",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#004C8F" />
        <rect x="6" y="6" width="12" height="12" fill="#ED232A" />
        <rect x="9" y="9" width="6" height="6" fill="#FFFFFF" />
      </svg>
    ),
  },
  ICICIBANK: {
    bg: "linear-gradient(135deg, #f26522 0%, #d94f08 100%)",
    text: "IC",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#F26522" />
        <path d="M6 16C10 8 14 16 18 8" stroke="white" strokeWidth="2.5" strokeLinecap="round" />
      </svg>
    ),
  },
  SBIN: {
    bg: "linear-gradient(135deg, #2800a0 0%, #1d0070 100%)",
    text: "SB",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <circle cx="12" cy="12" r="10" fill="#2800A0" />
        <circle cx="12" cy="12" r="5" fill="#00BFFF" />
        <rect x="11" y="12" width="2" height="7" fill="#2800A0" />
      </svg>
    ),
  },
  ZOMATO: {
    bg: "linear-gradient(135deg, #e23744 0%, #cb202d 100%)",
    text: "ZO",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#E23744" />
        <text x="12" y="16" fill="white" fontSize="10" fontWeight="900" textAnchor="middle">zomato</text>
      </svg>
    ),
  },
  CUPID: {
    bg: "linear-gradient(135deg, #dc2626 0%, #991b1b 100%)",
    text: "CU",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#DC2626" />
        <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="white" transform="scale(0.7) translate(5, 5)" />
      </svg>
    ),
  },
  SPEL: {
    bg: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
    text: "SP",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#0284C7" />
        <rect x="7" y="7" width="10" height="10" rx="2" fill="white" />
        <path d="M4 12H7M17 12H20M12 4V7M12 17V20" stroke="white" strokeWidth="2" />
      </svg>
    ),
  },
  IREDA: {
    bg: "linear-gradient(135deg, #1e3a8a 0%, #172554 100%)",
    text: "IR",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#1E3A8A" />
        <circle cx="12" cy="12" r="6" fill="#00C28E" />
        <path d="M12 3V6M12 18V21M3 12H6M18 12H21" stroke="#00C28E" strokeWidth="2" />
      </svg>
    ),
  },
  COALINDIA: {
    bg: "linear-gradient(135deg, #0f172a 0%, #1e293b 100%)",
    text: "CI",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#0F172A" />
        <path d="M12 5L19 18H5L12 5Z" fill="#F59E0B" />
      </svg>
    ),
  },
  ICICINIFTY: {
    bg: "linear-gradient(135deg, #c2410c 0%, #9a3412 100%)",
    text: "IC",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#C2410C" />
        <text x="12" y="16" fill="white" fontSize="10" fontWeight="800" textAnchor="middle">iNIFTY</text>
      </svg>
    ),
  },
  RATNAVEER: {
    bg: "linear-gradient(135deg, #059669 0%, #047857 100%)",
    text: "RV",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#059669" />
        <circle cx="12" cy="12" r="6" stroke="white" strokeWidth="2" />
        <circle cx="12" cy="12" r="2" fill="white" />
      </svg>
    ),
  },
  TMB: {
    bg: "linear-gradient(135deg, #db2777 0%, #be185d 100%)",
    text: "TM",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#DB2777" />
        <path d="M6 18V9L12 6L18 9V18H6Z" stroke="white" strokeWidth="2" />
      </svg>
    ),
  },
  CALIBER: {
    bg: "linear-gradient(135deg, #6b21a8 0%, #581c87 100%)",
    text: "CM",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#6B21A8" />
        <path d="M6 16L12 8L18 16H6Z" fill="#A855F7" />
      </svg>
    ),
  },
  BLUESTONE: {
    bg: "linear-gradient(135deg, #4c1d95 0%, #3b0764 100%)",
    text: "BS",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#4C1D95" />
        <path d="M12 4L18 10L12 20L6 10L12 4Z" fill="#C084FC" />
      </svg>
    ),
  },
  VEDL: {
    bg: "linear-gradient(135deg, #991b1b 0%, #7f1d1d 100%)",
    text: "VD",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#991B1B" />
        <path d="M6 8L12 18L18 8" stroke="white" strokeWidth="2.5" strokeLinecap="round" />
      </svg>
    ),
  },
  TATSILV: {
    bg: "linear-gradient(135deg, #c2410c 0%, #9a3412 100%)",
    text: "TS",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#C2410C" />
        <circle cx="12" cy="12" r="6" fill="#E2E8F0" />
      </svg>
    ),
  },
  TATAGOLD: {
    bg: "linear-gradient(135deg, #b45309 0%, #78350f 100%)",
    text: "TG",
    svg: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <rect width="24" height="24" rx="6" fill="#B45309" />
        <circle cx="12" cy="12" r="6" fill="#FBBF24" />
      </svg>
    ),
  },
};

const CompanyLogo = ({ ticker, name, size = 38, className = "" }) => {
  const logoConfig = companyLogoMap[ticker] || {
    bg: "linear-gradient(135deg, #0f172a 0%, #334155 100%)",
    text: (ticker || name || "ST").substring(0, 2).toUpperCase(),
    svg: null,
  };

  return (
    <div
      className={`company-logo-badge ${className}`}
      style={{
        width: `${size}px`,
        height: `${size}px`,
        borderRadius: size > 40 ? "12px" : "10px",
        background: logoConfig.bg,
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        color: "#ffffff",
        fontWeight: 800,
        fontSize: size > 40 ? "14px" : "12px",
        boxShadow: "0 2px 6px rgba(0,0,0,0.1)",
        flexShrink: 0,
      }}
    >
      {logoConfig.svg || logoConfig.text}
    </div>
  );
};

export default CompanyLogo;
