import React from "react";
import { motion } from "framer-motion";

function OrderSuccess({ orderDetails, onClose }) {
  return (
    <motion.div
      initial={{ opacity: 0, scale: 0.95 }}
      animate={{ opacity: 1, scale: 1 }}
      className="bg-slate-900 border border-slate-800 p-6 rounded-[24px] text-center space-y-4 shadow-2xl"
    >
      <div className="w-12 h-12 bg-emerald-500/20 text-emerald-400 rounded-full flex items-center justify-center mx-auto text-2xl">
        ✓
      </div>
      <div>
        <h3 className="text-xl font-extrabold text-white">Order Executed Successfully!</h3>
        <p className="text-xs text-slate-400 mt-1">Order ID: #{Math.floor(100000 + Math.random() * 900000)}</p>
      </div>

      <div className="bg-slate-950 p-3 rounded-xl text-xs space-y-1.5 text-left text-slate-300">
        <div className="flex justify-between">
          <span className="text-slate-500">Stock</span>
          <span className="font-bold text-white">{orderDetails.symbol}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-slate-500">Quantity & Type</span>
          <span className="font-bold text-emerald-400">{orderDetails.quantity} Qty ({orderDetails.isBuy ? "BUY" : "SELL"})</span>
        </div>
        <div className="flex justify-between">
          <span className="text-slate-500">Execution Price</span>
          <span className="font-bold text-white">₹{orderDetails.price}</span>
        </div>
      </div>

      <button
        onClick={onClose}
        className="w-full bg-emerald-500 hover:bg-emerald-600 text-slate-950 font-bold py-2.5 rounded-xl text-sm transition"
      >
        Done
      </button>
    </motion.div>
  );
}

export default OrderSuccess;
