import React, { useState } from "react";
import OrderHeader from "./OrderHeader";
import OrderTypeSelector from "./OrderTypeSelector";
import StockSearch from "./StockSearch";
import OrderForm from "./OrderForm";
import OrderSummary from "./OrderSummary";
import RiskAnalysis from "./RiskAnalysis";
import AISuggestions from "./AISuggestions";
import OrderSuccess from "./OrderSuccess";

function PlaceOrder({ selectedStockFromParent }) {
  const [selectedStock, setSelectedStock] = useState(
    selectedStockFromParent || { name: "TCS", price: 4120.10, change: -45.30, percent: -1.09 }
  );

  const [isBuy, setIsBuy] = useState(true);
  const [orderType, setOrderType] = useState("Market");
  const [productType, setProductType] = useState("CNC");
  const [quantity, setQuantity] = useState(10);
  const [price, setPrice] = useState(selectedStock.price);
  const [isSubmitted, setIsSubmitted] = useState(false);

  const handleSelectStock = (stock) => {
    setSelectedStock(stock);
    setPrice(stock.price);
  };

  const handleOrderSubmit = (e) => {
    e.preventDefault();
    setIsSubmitted(true);
  };

  if (isSubmitted) {
    return (
      <OrderSuccess
        orderDetails={{ symbol: selectedStock.name, quantity, price, isBuy }}
        onClose={() => setIsSubmitted(false)}
      />
    );
  }

  const estCost = quantity * price;

  return (
    <div className="w-full bg-slate-950/90 border border-slate-800/90 rounded-[24px] shadow-xl overflow-hidden mb-6 text-white">
      <OrderHeader selectedStock={selectedStock} isBuy={isBuy} />

      <form onSubmit={handleOrderSubmit} className="p-5 space-y-4">
        {/* Buy / Sell Toggle */}
        <div className="grid grid-cols-2 gap-2 bg-slate-900 p-1 rounded-xl border border-slate-800">
          <button
            type="button"
            onClick={() => setIsBuy(true)}
            className={`py-2 rounded-lg font-black text-sm transition-all ${
              isBuy ? "bg-emerald-500 text-slate-950 shadow-lg" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            BUY {selectedStock.name}
          </button>
          <button
            type="button"
            onClick={() => setIsBuy(false)}
            className={`py-2 rounded-lg font-black text-sm transition-all ${
              !isBuy ? "bg-rose-500 text-white shadow-lg" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            SELL {selectedStock.name}
          </button>
        </div>

        <StockSearch onSelectStock={handleSelectStock} />

        <OrderTypeSelector
          orderType={orderType}
          onOrderTypeChange={setOrderType}
          productType={productType}
          onProductTypeChange={setProductType}
        />

        <OrderForm
          quantity={quantity}
          onQtyChange={setQuantity}
          price={price}
          onPriceChange={setPrice}
          isMarketOrder={orderType === "Market"}
        />

        <OrderSummary estCost={estCost} isBuy={isBuy} />
        <RiskAnalysis quantity={quantity} price={price} />
        <AISuggestions stockName={selectedStock.name} />

        <button
          type="submit"
          className={`w-full py-3 rounded-xl font-black text-sm tracking-wide transition-all shadow-lg ${
            isBuy
              ? "bg-emerald-500 hover:bg-emerald-400 text-slate-950"
              : "bg-rose-500 hover:bg-rose-400 text-white"
          }`}
        >
          CONFIRM {isBuy ? "BUY" : "SELL"} ORDER (₹{estCost.toLocaleString("en-IN", { minimumFractionDigits: 2 })})
        </button>
      </form>
    </div>
  );
}

export default PlaceOrder;
