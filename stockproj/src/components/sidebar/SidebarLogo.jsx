import React from "react";
import { useNavigate } from "react-router-dom";

function SidebarLogo() {
  const navigate = useNavigate();

  return (
    <div
      className="sidebar-brand flex items-center gap-2.5 px-3 py-2 cursor-pointer mb-2"
      onClick={() => navigate("/dashboard")}
    >
      <div className="brand-logo-icon flex items-center justify-center">
        <svg width="28" height="28" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M16 2L4 9v14l12 7 12-7V9L16 2z" fill="#00b386" />
          <path d="M16 2v14l12 7V9L16 2z" fill="#00d09c" />
          <path d="M16 16L4 23l12 7 12-7-12-7z" fill="#047857" opacity="0.25" />
        </svg>
      </div>
      <span className="text-xl font-extrabold tracking-tight flex items-center">
        <span className="text-slate-900">Rise</span>
        <span className="text-[#00b386]">Up</span>
      </span>
    </div>
  );
}

export default SidebarLogo;
