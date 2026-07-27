import React from "react";

function SidebarItem({ icon, label, isActive, onClick, isMainDashboard }) {
  return (
    <button
      onClick={onClick}
      className={`sidebar-item w-full flex items-center gap-3 px-3 py-2 rounded-xl text-xs font-semibold transition-all duration-200 ${
        isMainDashboard ? "mb-2 text-sm" : ""
      } ${
        isActive
          ? "bg-[#e6f7f0] text-[#00b386] font-bold shadow-sm"
          : "text-slate-600 hover:bg-slate-100 hover:text-slate-900"
      }`}
    >
      <span className={`sidebar-icon flex-shrink-0 text-lg ${isActive ? "text-[#00b386]" : "text-slate-500"}`}>
        {icon}
      </span>
      <span className="truncate">{label}</span>
    </button>
  );
}

export default SidebarItem;
