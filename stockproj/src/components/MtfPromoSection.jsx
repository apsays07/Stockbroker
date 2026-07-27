import React, { useState } from "react";
import { Check, ShieldCheck, CheckCircle2, ChevronDown } from "lucide-react";
import "./MtfPromoSection.css";

const faqData = [
  {
    question: "What is MTF?",
    answer:
      "Margin Trading Facility (MTF) allows investors to buy eligible stocks by paying only a fraction of the total trade value (margin) upfront while RiseUp funds the remaining amount at an attractive daily interest rate.",
  },
  {
    question: "What is Margin Shortfall?",
    answer:
      "Margin Shortfall occurs when the market value of your pledged shares falls below the required maintenance margin due to market price declines.",
  },
  {
    question: "What are the charges for using MTF?",
    answer:
      "Interest is charged at a competitive daily rate of 0.041% (approx 14.99% per annum) on the funded amount, along with standard brokerage and CDSL pledge fees.",
  },
  {
    question: "Which stocks are eligible for MTF?",
    answer:
      "Over 1,000+ approved F&O and high-liquidity stocks approved by SEBI are eligible for Margin Trading Facility on RiseUp.",
  },
  {
    question: "What is the cut-off time for pledging MTF stocks?",
    answer:
      "The OTP pledge authentication cut-off time on CDSL is 9:00 PM on the same trading day (T-day).",
  },
  {
    question: "What happens if shares aren't pledged by the cut-off time?",
    answer:
      "If shares are not pledged before the cut-off time, the position will be converted to a regular delivery order or squared off on T+1 day as per SEBI regulations.",
  },
  {
    question: "What is the maximum funding allowed under MTF?",
    answer:
      "You can get up to 4X leverage (75% funding) depending on the volatility and Category tier of the selected stock.",
  },
  {
    question: "What can be used as collateral for MTF?",
    answer:
      "Available cash balance in your RiseUp wallet or pre-approved liquid ETFs & stocks can be pledged as margin collateral.",
  },
];

const MtfPromoSection = () => {
  const [agreed, setAgreed] = useState(true);
  const [activated, setActivated] = useState(false);
  const [openFaqIndex, setOpenFaqIndex] = useState(null);

  const handleActivate = () => {
    setActivated(true);
    setTimeout(() => setActivated(false), 4000);
  };

  const toggleFaq = (idx) => {
    setOpenFaqIndex(openFaqIndex === idx ? null : idx);
  };

  return (
    <div className="mtf-promo-container">
      {/* Top Header */}
      <span className="mtf-super-tag">INTRODUCING</span>
      <h2 className="mtf-main-title">Pay Later with MTF</h2>
      <p className="mtf-main-desc">
        MTF lets you buy stocks by paying only a fraction of the order amount
        and RiseUp funds the rest
      </p>

      {/* Checkbox */}
      <div className="mtf-terms-row" onClick={() => setAgreed(!agreed)}>
        <div className={`mtf-checkbox ${agreed ? "checked" : ""}`}>
          {agreed && <Check size={14} strokeWidth={3} />}
        </div>
        <span className="mtf-terms-text">
          I agree to the <a href="#" onClick={(e) => e.stopPropagation()}>terms and conditions</a>
        </span>
      </div>

      {/* Activate Button */}
      <button
        className="mtf-activate-btn"
        disabled={!agreed}
        onClick={handleActivate}
      >
        {activated ? "MTF Activated Successfully!" : "Activate MTF"}
      </button>

      {activated && (
        <div className="mtf-success-toast">
          <CheckCircle2 size={16} />
          <span>Margin Trading Facility (MTF) activated for your account!</span>
        </div>
      )}

      {/* Ratio Bar */}
      <div className="mtf-ratio-bar-wrapper">
        <div className="mtf-ratio-bar">
          <div className="ratio-segment yellow" style={{ width: "25%" }} />
          <div className="ratio-segment blue" style={{ width: "75%" }} />
        </div>
        <div className="mtf-ratio-labels">
          <span className="ratio-lbl-left">Paid by you</span>
          <span className="ratio-lbl-right">RiseUp funded</span>
        </div>
      </div>

      {/* 3 Features & SEBI Regulatory Footer */}
      <div className="mtf-features-card">
        <div className="mtf-features-grid">
          {/* Feature 1: 4X Leverage */}
          <div className="mtf-feature-item">
            <div className="feature-icon-box">
              <svg width="56" height="56" viewBox="0 0 64 64" fill="none">
                <rect x="14" y="24" width="36" height="24" rx="4" fill="#00C28E" opacity="0.2" />
                <rect x="18" y="20" width="36" height="24" rx="4" fill="#00C28E" opacity="0.4" />
                <rect x="22" y="16" width="36" height="24" rx="4" fill="#00C28E" stroke="#047857" strokeWidth="2" />
                <circle cx="40" cy="28" r="5" fill="#ffffff" />
                <path d="M12 12L16 8L20 12" stroke="#00C28E" strokeWidth="2" strokeLinecap="round" />
                <path d="M48 44L52 48L56 44" stroke="#00C28E" strokeWidth="2" strokeLinecap="round" />
              </svg>
            </div>
            <h4 className="feature-title">Buy with upto 4X leverage</h4>
          </div>

          {/* Feature 2: Volatility */}
          <div className="mtf-feature-item">
            <div className="feature-icon-box">
              <svg width="56" height="56" viewBox="0 0 64 64" fill="none">
                <circle cx="32" cy="34" r="18" fill="#e0f2fe" stroke="#0284c7" strokeWidth="2" />
                <polyline points="32 24 32 34 40 38" stroke="#0284c7" strokeWidth="2.5" strokeLinecap="round" />
                <path d="M22 14L28 18" stroke="#0284c7" strokeWidth="2" strokeLinecap="round" />
                <path d="M42 14L36 18" stroke="#0284c7" strokeWidth="2" strokeLinecap="round" />
                <circle cx="48" cy="18" r="1.5" fill="#0284c7" />
                <circle cx="16" cy="42" r="1.5" fill="#0284c7" />
              </svg>
            </div>
            <h4 className="feature-title">Capitalize on market volatility</h4>
          </div>

          {/* Feature 3: Interest Rate */}
          <div className="mtf-feature-item">
            <div className="feature-icon-box">
              <svg width="56" height="56" viewBox="0 0 64 64" fill="none">
                <path d="M18 44L46 20" stroke="#00C28E" strokeWidth="3.5" strokeLinecap="round" />
                <circle cx="22" cy="24" r="6" fill="#e6f9f3" stroke="#00C28E" strokeWidth="2.5" />
                <circle cx="42" cy="40" r="6" fill="#e6f9f3" stroke="#00C28E" strokeWidth="2.5" />
              </svg>
            </div>
            <h4 className="feature-title">Interest rate at 0.041% per day</h4>
          </div>
        </div>

        {/* Regulatory SEBI Footer Bar */}
        <div className="mtf-sebi-footer">
          <ShieldCheck size={18} className="sebi-icon" />
          <span>Regulated by SEBI</span>
        </div>
      </div>

      {/* ═══ FAQS ACCORDION SECTION (EXACT MATCH) ═══ */}
      <div className="mtf-faqs-wrapper">
        <h3 className="faqs-title">FAQs</h3>

        <div className="faqs-list">
          {faqData.map((faq, idx) => {
            const isOpen = openFaqIndex === idx;
            return (
              <div className={`faq-item ${isOpen ? "open" : ""}`} key={idx}>
                <button
                  className="faq-question-btn"
                  onClick={() => toggleFaq(idx)}
                >
                  <span className="faq-q-text">{faq.question}</span>
                  <ChevronDown
                    size={18}
                    className={`faq-chevron ${isOpen ? "rotated" : ""}`}
                  />
                </button>

                {isOpen && (
                  <div className="faq-answer-body">
                    <p className="faq-ans-text">{faq.answer}</p>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export default MtfPromoSection;
