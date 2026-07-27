import React from "react";

function OrderError({ errorMsg, onRetry }) {
  return (
    <div className="bg-rose-500/10 border border-rose-500/20 p-4 rounded-xl text-xs text-rose-300 space-y-2">
      <div className="font-bold text-rose-400 flex items-center gap-1.5">
        <span>⚠️ Execution Alert:</span>
      </div>
      <p>{errorMsg || "Unable to place order due to high market volatility. Please try again."}</p>
      <button
        onClick={onRetry}
        className="bg-rose-500 text-white px-3 py-1 rounded-lg font-bold text-[11px]"
      >
        Retry Order
      </button>
    </div>
  );
}

export default OrderError;
