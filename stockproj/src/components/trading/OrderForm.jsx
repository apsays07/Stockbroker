import React from "react";

function OrderForm({ quantity, onQtyChange, price, onPriceChange, isMarketOrder }) {
  return (
    <div className="grid grid-cols-2 gap-3 text-xs">
      <div>
        <label className="text-slate-400 font-bold block mb-1">Quantity</label>
        <input
          type="number"
          min="1"
          value={quantity}
          onChange={(e) => onQtyChange(Math.max(1, parseInt(e.target.value) || 1))}
          className="w-full bg-slate-900 border border-slate-800 text-white font-extrabold px-3 py-2 rounded-xl outline-none focus:border-emerald-500 text-sm"
        />
      </div>

      <div>
        <label className="text-slate-400 font-bold block mb-1">Order Price (₹)</label>
        <input
          type="number"
          disabled={isMarketOrder}
          value={price}
          onChange={(e) => onPriceChange(parseFloat(e.target.value) || price)}
          className={`w-full bg-slate-900 border border-slate-800 text-white font-extrabold px-3 py-2 rounded-xl outline-none text-sm ${
            isMarketOrder ? "opacity-50 cursor-not-allowed" : "focus:border-emerald-500"
          }`}
        />
      </div>
    </div>
  );
}

export default OrderForm;
