import React, { useState } from "react";
import MarketMoversHeader from "./MarketMoversHeader";
import MarketTabs from "./MarketTabs";
import MarketInsights from "./MarketInsights";
import MarketFilters from "./MarketFilters";
import MarketRow from "./MarketRow";

const initialMoversData = {
  "Top Gainers": [
    { name: "Zydus Lifesciences", ticker: "ZYDUSLIFE", price: 1112.20, change: 26.70, percent: 2.46, volume: "24,29,505", tag: "Breaking Out", spark: [1085, 1092, 1088, 1100, 1112.20] },
    { name: "Avenue Supermarts", ticker: "DMART", price: 4392.90, change: 62.30, percent: 1.44, volume: "1,23,28,516", tag: "AI Pick", spark: [4330, 4350, 4342, 4370, 4392.90] },
    { name: "Torrent Pharma", ticker: "TORNTPHARM", price: 4514.10, change: 57.10, percent: 1.28, volume: "5,18,244", tag: "Bullish", spark: [4450, 4480, 4465, 4495, 4514.10] },
    { name: "Cipla Limited", ticker: "CIPLA", price: 1433.10, change: 17.40, percent: 1.23, volume: "49,58,067", tag: "Hot", spark: [1415, 1422, 1418, 1428, 1433.10] },
    { name: "Dr Reddy's Labs", ticker: "DRREDDY", price: 1301.30, change: 10.60, percent: 0.82, volume: "28,78,800", tag: "AI Pick", spark: [1290, 1295, 1292, 1298, 1301.30] },
  ],
  "Top Losers": [
    { name: "Infosys Limited", ticker: "INFY", price: 1820.40, change: -35.20, percent: -1.90, volume: "52,14,250", tag: "High Volume", spark: [1855, 1842, 1845, 1830, 1820.40] },
    { name: "Tata Consultancy", ticker: "TCS", price: 4120.10, change: -45.30, percent: -1.09, volume: "18,92,400", tag: "High Volume", spark: [4165, 4150, 4155, 4135, 4120.10] },
    { name: "Wipro Limited", ticker: "WIPRO", price: 480.30, change: -8.20, percent: -1.68, volume: "89,12,000", tag: "High Volume", spark: [488, 485, 486, 482, 480.30] },
  ],
  "Most Active": [
    { name: "Power Grid Corp", ticker: "POWERGRID", price: 291.95, change: 4.80, percent: 1.67, volume: "1,23,28,516", tag: "High Volume", spark: [287, 289, 288, 290, 291.95] },
    { name: "State Bank of India", ticker: "SBIN", price: 785.40, change: 12.30, percent: 1.59, volume: "98,12,450", tag: "Breaking Out", spark: [773, 778, 775, 782, 785.40] },
    { name: "Tata Motors", ticker: "TATAMOTORS", price: 928.10, change: 18.20, percent: 2.00, volume: "85,60,200", tag: "Hot", spark: [910, 915, 912, 922, 928.10] },
  ],
  "Trending": [
    { name: "Reliance Industries", ticker: "RELIANCE", price: 2850.50, change: 34.20, percent: 1.21, volume: "45,12,000", tag: "AI Pick", spark: [2810, 2830, 2840, 2850.50] },
    { name: "HDFC Bank", ticker: "HDFCBANK", price: 1612.40, change: 8.50, percent: 0.53, volume: "68,14,000", tag: "Bullish", spark: [1604, 1608, 1605, 1612.40] },
  ]
};

function MarketMovers({ onSelectStock }) {
  const [activeTab, setActiveTab] = useState("Top Gainers");
  const [searchTerm, setSearchTerm] = useState("");
  const [selectedSector, setSelectedSector] = useState("All Sectors");

  const currentList = initialMoversData[activeTab] || initialMoversData["Top Gainers"];

  const filteredList = currentList.filter(stock => 
    stock.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    (stock.ticker && stock.ticker.toLowerCase().includes(searchTerm.toLowerCase()))
  );

  return (
    <div className="w-full bg-slate-950/90 border border-slate-800/90 p-6 rounded-[24px] shadow-xl mb-6 text-white">
      <MarketMoversHeader
        searchTerm={searchTerm}
        onSearchChange={setSearchTerm}
        onRefresh={() => alert("Refreshed live market scanner feeds")}
      />

      <MarketInsights />
      <MarketTabs activeTab={activeTab} onSelectTab={setActiveTab} />
      <MarketFilters selectedSector={selectedSector} onSectorChange={setSelectedSector} />

      <div className="overflow-x-auto rounded-xl border border-slate-800">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="bg-slate-900/80 text-slate-400 text-[11px] font-bold uppercase tracking-wider border-b border-slate-800">
              <th className="py-3 px-4">Company</th>
              <th className="py-3 px-4">Signal Tag</th>
              <th className="py-3 px-4 text-center">Trend (1D)</th>
              <th className="py-3 px-4 text-right">Market Price</th>
              <th className="py-3 px-4 text-right">Volume</th>
              <th className="py-3 px-4 text-right">Action</th>
            </tr>
          </thead>
          <tbody>
            {filteredList.map((stock) => (
              <MarketRow key={stock.name} stock={stock} onSelectStock={onSelectStock} />
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default MarketMovers;
