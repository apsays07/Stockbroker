import React from "react";
import { ChevronRight, ArrowRight } from "lucide-react";
import "./TradingScreensSection.css";

const TradingScreensSection = () => {
  return (
    <div className="trading-screens-container">
      <h3 className="trading-screens-title">Trading screens</h3>

      <div className="trading-screens-card">
        {/* Row 1: Resistance Breakouts */}
        <div className="trading-screen-row">
          <div className="ts-row-left">
            <span className="ts-badge bullish">Bullish</span>
            <h4 className="ts-row-title">Resistance breakouts</h4>
          </div>
          <div className="ts-row-right">
            <div className="ts-diagram-box">
              <svg width="90" height="42" viewBox="0 0 90 42" fill="none">
                <line x1="8" y1="20" x2="82" y2="20" stroke="#94A3B8" strokeDasharray="3 3" strokeWidth="1.2" />
                {/* Candlesticks */}
                <rect x="14" y="24" width="4" height="12" rx="2" fill="#E2E8F0" />
                <rect x="26" y="18" width="4" height="16" rx="2" fill="#00C28E" opacity="0.3" />
                <rect x="38" y="26" width="4" height="10" rx="2" fill="#E2E8F0" />
                <rect x="50" y="16" width="4" height="18" rx="2" fill="#00C28E" opacity="0.4" />
                {/* Glowing Breakout Line */}
                <path
                  d="M 8,30 C 26,10 46,26 82,10"
                  fill="none"
                  stroke="#00C28E"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />
                <circle cx="82" cy="10" r="3.5" fill="#00C28E" stroke="#ffffff" strokeWidth="1.5" />
              </svg>
            </div>
            <ArrowRight size={16} className="ts-hover-arrow" />
          </div>
        </div>

        {/* Row 2: MACD Above Signal Line */}
        <div className="trading-screen-row">
          <div className="ts-row-left">
            <span className="ts-badge bullish">Bullish</span>
            <h4 className="ts-row-title">MACD above signal line</h4>
          </div>
          <div className="ts-row-right">
            <div className="ts-diagram-box">
              <svg width="90" height="42" viewBox="0 0 90 42" fill="none">
                {/* Histogram bars */}
                <rect x="12" y="18" width="5" height="12" rx="2" fill="#00C28E" opacity="0.3" />
                <rect x="20" y="14" width="5" height="16" rx="2" fill="#00C28E" opacity="0.5" />
                <rect x="28" y="10" width="5" height="20" rx="2" fill="#00C28E" opacity="0.7" />
                <rect x="36" y="16" width="5" height="14" rx="2" fill="#EB5757" opacity="0.4" />
                <rect x="44" y="20" width="5" height="10" rx="2" fill="#EB5757" opacity="0.4" />
                <rect x="52" y="16" width="5" height="14" rx="2" fill="#EB5757" opacity="0.4" />
                <rect x="60" y="12" width="5" height="18" rx="2" fill="#00C28E" opacity="0.6" />
                {/* Dual MACD Curves */}
                <path d="M 8,26 C 28,8 60,32 82,14" fill="none" stroke="#00C28E" strokeWidth="2" />
                <path d="M 8,18 C 36,32 64,12 82,22" fill="none" stroke="#0284C7" strokeWidth="2" />
              </svg>
            </div>
            <ArrowRight size={16} className="ts-hover-arrow" />
          </div>
        </div>

        {/* Row 3: RSI Overbought */}
        <div className="trading-screen-row">
          <div className="ts-row-left">
            <span className="ts-badge bearish">Bearish</span>
            <h4 className="ts-row-title">RSI overbought</h4>
          </div>
          <div className="ts-row-right">
            <div className="ts-diagram-box">
              <svg width="90" height="42" viewBox="0 0 90 42" fill="none">
                {/* Histogram */}
                <rect x="14" y="26" width="6" height="12" rx="2" fill="#E2E8F0" />
                <rect x="24" y="18" width="6" height="20" rx="2" fill="#EB5757" opacity="0.5" />
                <rect x="34" y="8" width="8" height="30" rx="3" fill="#EB5757" />
                <circle cx="38" cy="14" r="2.5" fill="#ffffff" />
                <rect x="46" y="18" width="6" height="20" rx="2" fill="#EB5757" opacity="0.5" />
                <rect x="56" y="26" width="6" height="12" rx="2" fill="#E2E8F0" />
                {/* Overbought Threshold Curve */}
                <path d="M 8,30 Q 38,4 82,30" fill="none" stroke="#EB5757" strokeDasharray="3 3" strokeWidth="2" />
              </svg>
            </div>
            <ArrowRight size={16} className="ts-hover-arrow" />
          </div>
        </div>

        {/* Row 4: RSI Oversold */}
        <div className="trading-screen-row">
          <div className="ts-row-left">
            <span className="ts-badge bullish">Bullish</span>
            <h4 className="ts-row-title">RSI oversold</h4>
          </div>
          <div className="ts-row-right">
            <div className="ts-diagram-box">
              <svg width="90" height="42" viewBox="0 0 90 42" fill="none">
                {/* Oversold histogram */}
                <rect x="14" y="22" width="6" height="14" rx="2" fill="#00C28E" opacity="0.3" />
                <rect x="24" y="28" width="6" height="10" rx="2" fill="#00C28E" opacity="0.5" />
                <rect x="34" y="10" width="8" height="28" rx="3" fill="#00C28E" />
                <circle cx="38" cy="30" r="2.5" fill="#ffffff" />
                <rect x="46" y="26" width="6" height="12" rx="2" fill="#00C28E" opacity="0.5" />
                <rect x="56" y="22" width="6" height="14" rx="2" fill="#E2E8F0" />
                {/* Oversold Curve */}
                <path d="M 8,12 Q 38,38 82,12" fill="none" stroke="#00C28E" strokeDasharray="3 3" strokeWidth="2" />
              </svg>
            </div>
            <ArrowRight size={16} className="ts-hover-arrow" />
          </div>
        </div>

        {/* Footer Screener Link */}
        <div className="trading-screens-footer">
          <a href="#" className="screener-pill-link">
            <span>Intraday screener</span>
            <ChevronRight size={16} />
          </a>
        </div>
      </div>
    </div>
  );
};

export default TradingScreensSection;
