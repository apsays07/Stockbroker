import React from "react";

function MarketSparkline({ points = [10, 12, 11, 15, 14, 18], isPos = true }) {
  const min = Math.min(...points);
  const max = Math.max(...points) || 1;

  const path = points
    .map((p, i) => {
      const x = (i / (points.length - 1)) * 90;
      const y = 24 - ((p - min) / (max - min || 1)) * 20;
      return `${x},${y}`;
    })
    .join(" ");

  return (
    <svg width="90" height="24" className="overflow-visible">
      <polyline
        fill="none"
        stroke={isPos ? "#10b981" : "#f43f5e"}
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
        points={path}
      />
    </svg>
  );
}

export default MarketSparkline;
