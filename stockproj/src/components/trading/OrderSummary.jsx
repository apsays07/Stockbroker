import React from "react";

function OrderSummary({ estCost, brokerage = 0, taxes = 12.50, isBuy = true }) {
  const total = estCost + brokerage + taxes;

  return (
    <div className="bg-slate-900/90 border border-slate-800 p-4 rounded-xl space-y-2 text-xs">
      <div className="flex items-center justify-between text-slate-400">
        <span>Order Value</span>
        <span className="font-semibold text-slate-200">₹{estCost.toLocaleString("en-IN", { minimumFractionDigits: 2 })}</span>
      </div>

      <div className="flex items-center justify-between text-slate-400">
        <span>Brokerage</span>
        <span className="font-semibold text-emerald-400">{brokerage === 0 ? "FREE (₹0)" : `₹${brokerage}`}</span>
      </div>

      <div className="flex items-center justify-between text-slate-400">
        <span>STT & Exchange Taxes</span>
        <span className="font-semibold text-slate-200">₹{taxes.toFixed(2)}</span>
      </div>

      <div className="pt-2 border-t border-slate-800 flex items-center justify-between font-bold text-sm">
        <span className="text-white">Estimated Total</span>
        <span className={isBuy ? "text-emerald-400" : "text-rose-400"}>
          ₹{total.toLocaleString("en-IN", { minimumFractionDigits: 2 })}
        </span>
      </div>
    </div>
  );
}

export default OrderSummary;
