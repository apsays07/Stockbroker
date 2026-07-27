import React from "react";

function MarketFilters({ selectedSector, onSectorChange }) {
  const sectors = ["All Sectors", "Banking & Finance", "Information Tech", "Pharma & Healthcare", "Automobile", "Consumer Goods"];

  return (
    <div className="flex items-center gap-2 mb-3 text-xs">
      <span className="text-slate-400 font-medium">Sector:</span>
      <select
        value={selectedSector}
        onChange={(e) => onSectorChange(e.target.value)}
        className="bg-slate-900 border border-slate-800 text-slate-200 px-3 py-1 rounded-lg outline-none cursor-pointer"
      >
        {sectors.map((s) => (
          <option key={s} value={s}>{s}</option>
        ))}
      </select>
    </div>
  );
}

export default MarketFilters;
