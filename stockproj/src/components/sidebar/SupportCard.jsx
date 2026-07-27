import React from "react";

function SupportCard() {
  return (
    <div
      className="sidebar-footer-support flex items-center gap-3 p-2.5 mt-auto pt-3 border-t border-slate-100 rounded-xl cursor-pointer hover:bg-slate-50 transition-colors"
      onClick={() => alert("Opening Contact Support...")}
    >
      <div className="support-icon-wrapper text-slate-500 text-lg">
        🎧
      </div>
      <div className="support-text-block text-left">
        <span className="support-title block text-xs font-bold text-slate-800">Need help?</span>
        <span className="support-subtitle block text-[11px] text-slate-500">Contact Support</span>
      </div>
    </div>
  );
}

export default SupportCard;
