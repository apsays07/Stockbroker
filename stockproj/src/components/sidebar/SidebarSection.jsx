import React from "react";

function SidebarSection({ title, children }) {
  return (
    <div className="sidebar-group my-3">
      <div className="sidebar-group-title text-[11px] font-bold text-slate-400 uppercase tracking-wider px-3 mb-1.5">
        {title}
      </div>
      <div className="space-y-0.5">{children}</div>
    </div>
  );
}

export default SidebarSection;
