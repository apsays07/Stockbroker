import React from "react";

const orderTypes = ["Market", "Limit", "Stop Loss", "Cover"];
const productTypes = [
  { id: "CNC", label: "Delivery (CNC)" },
  { id: "MIS", label: "Intraday (MIS)" },
  { id: "MTF", label: "Margin (MTF)" },
];

function OrderTypeSelector({ orderType, onOrderTypeChange, productType, onProductTypeChange }) {
  return (
    <div className="space-y-3">
      {/* Product Type Tabs */}
      <div className="grid grid-cols-3 gap-1 bg-slate-900 p-1 rounded-xl border border-slate-800 text-xs">
        {productTypes.map((pt) => (
          <button
            key={pt.id}
            onClick={() => onProductTypeChange(pt.id)}
            className={`py-1.5 rounded-lg font-bold transition-colors ${
              productType === pt.id ? "bg-slate-800 text-white shadow-sm" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            {pt.label}
          </button>
        ))}
      </div>

      {/* Order Type Tabs */}
      <div className="flex items-center gap-1 bg-slate-900/60 p-1 rounded-xl border border-slate-800 text-xs">
        {orderTypes.map((ot) => (
          <button
            key={ot}
            onClick={() => onOrderTypeChange(ot)}
            className={`flex-1 py-1 rounded-lg font-semibold transition-colors ${
              orderType === ot ? "bg-emerald-500/20 text-emerald-400 border border-emerald-500/30" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            {ot}
          </button>
        ))}
      </div>
    </div>
  );
}

export default OrderTypeSelector;
