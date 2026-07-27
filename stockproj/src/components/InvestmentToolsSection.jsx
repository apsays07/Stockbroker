import React from "react";
import { Calculator, Layers, Sliders, Percent, ChevronRight } from "lucide-react";
import "./InvestmentToolsSection.css";

const toolsData = [
  {
    title: "SIP Calculator",
    subtitle: "Calculate wealth growth with monthly SIP compounding",
    icon: Calculator,
    color: "#00C28E",
    bg: "#e6f9f3",
    tag: "POPULAR",
  },
  {
    title: "Basket Orders",
    subtitle: "Execute multi-leg option strategies in a single click",
    icon: Layers,
    color: "#0284C7",
    bg: "#e0f2fe",
    tag: "PRO TRADING",
  },
  {
    title: "F&O Screener",
    subtitle: "Filter contracts by Open Interest (OI) & Implied Volatility",
    icon: Sliders,
    color: "#8B5CF6",
    bg: "#f3e8ff",
    tag: "ANALYTICS",
  },
  {
    title: "Margin Calculator",
    subtitle: "Calculate exact required margin & leverage for intraday",
    icon: Percent,
    color: "#F59E0B",
    bg: "#fef3c7",
    tag: "TOOLS",
  },
];

const InvestmentToolsSection = () => {
  return (
    <div className="tools-section-container">
      <h3 className="tools-section-title">Investment products & tools</h3>

      <div className="tools-cards-grid">
        {toolsData.map((tool, idx) => {
          const IconComponent = tool.icon;
          return (
            <div className="tool-card-item" key={idx}>
              <div className="tool-card-top">
                <div className="tool-icon-box" style={{ backgroundColor: tool.bg, color: tool.color }}>
                  <IconComponent size={22} />
                </div>
                <span className="tool-tag" style={{ color: tool.color, backgroundColor: tool.bg }}>
                  {tool.tag}
                </span>
              </div>
              <h4 className="tool-card-title">{tool.title}</h4>
              <p className="tool-card-desc">{tool.subtitle}</p>
              <div className="tool-card-footer">
                <span>Explore tool</span>
                <ChevronRight size={16} />
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default InvestmentToolsSection;
