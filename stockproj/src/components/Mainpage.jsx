import React, { useEffect, useState } from "react";
import "./Mainpage.css";

// React Router for navigation
import { useNavigate } from "react-router-dom";

// Right-side hero image for "Indian markets at your fingertips"
import MarketHeroImage from "../assets/main1.png";

// Hero slider images
import Hero1 from "../assets/hero1.png";
import Hero2 from "../assets/hero2.png";
import Hero3 from "../assets/hero3.png";
import Hero4 from "../assets/hero4.png";

// Icons for the four cards in the "Indian markets" section
import stockIcon from "../assets/stock.png";
import mutualFundIcon from "../assets/mutualfund.png";
import fnoIcon from "../assets/fnoi.png";
import commoditiesIcon from "../assets/como.png";

// Icons for 3rd hero section
import quickIcon from "../assets/1st.png";
import secureIcon from "../assets/2nd.png";
import pledgeIcon from "../assets/3rd.png";
import digitalIcon from "../assets/4th.png";

// Happy customers images (replace with real ones later)
import customer1 from "../assets/main1.png";
import customer2 from "../assets/main1.png";
import customer3 from "../assets/main1.png";

// Clerk Auth
import {
  SignedIn,
  SignedOut,
  SignInButton,
  useUser,
} from "@clerk/clerk-react";

// Reusable navbar component (same folder)
import Navbar from "./Navbar";

function Mainpage() {
  const navigate = useNavigate();

  // ============ HAPPY CUSTOMERS DATA ============
  const testimonials = [
    {
      name: "Mr. Ganesh Jadhav",
      location: "Mumbai",
      feedback:
        "It has been a great experience to be associated with such brokers who value their client's money and provide expert and first-hand advice. Undoubtedly one of the best capital market advisory services.",
      image: customer1,
    },
    {
      name: "Ms. Taniya Sharma",
      location: "New Delhi",
      feedback:
        "RiseUp makes investing easy. From Demat account opening to online trading, everything is smooth and secure. It’s the only platform I need to invest in the Indian share market.",
      image: customer2,
    },
    {
      name: "Mr. Raj Mehta",
      location: "Bengaluru",
      feedback:
        "Clean interface, quick support and powerful tools. Perfect for both beginners and active traders looking for a reliable platform.",
      image: customer3,
    },
  ];

  // ============ DEMAT JOURNEY STEPS ============
  const dematSteps = [
    {
      title: "Sign up on RiseUp",
      text: "Start with your mobile number and email. Create your RiseUp profile in a few seconds.",
    },
    {
      title: "Verify with DigiLocker",
      text: "Securely fetch your Aadhaar details via DigiLocker for instant KYC verification.",
    },
    {
      title: "Add PAN & Bank Details",
      text: "Confirm your PAN, link your primary bank account and verify using a quick penny drop.",
    },
    {
      title: "Upload Documents",
      text: "Upload your signature and any additional documents required as per regulations.",
    },
    {
      title: "E-Sign Application",
      text: "Complete e-sign using Aadhaar OTP to open your Demat & trading account digitally.",
    },
    {
      title: "Fund & Start Investing",
      text: "Add funds, place your first order and start investing with ₹0 account opening charges.",
    },
  ];

  // ============ HERO SLIDER IMAGES ============
  const heroSlides = [
    {
      src: Hero1,
      alt: "The joy of investing with RiseUp",
    },
    {
      src: Hero2,
      alt: "Track your investments with RiseUp",
    },
    {
      src: Hero3,
      alt: "The joy of investing with RiseUp",
    },
    {
      src: Hero4,
      alt: "Track your investments with RiseUp",
    },
  ];

  const [heroSlideIndex, setHeroSlideIndex] = useState(0);
  const [activeTestimonial, setActiveTestimonial] = useState(0);

  // ============ LOGIN / ACTIVE USERS COUNTER ============
  const { isSignedIn } = useUser();

  const [loginCount, setLoginCount] = useState(() => {
    if (typeof window === "undefined") return 0;
    const saved = window.localStorage.getItem("riseup_login_count");
    return saved ? parseInt(saved, 10) || 0 : 0;
  });

  useEffect(() => {
    if (typeof window === "undefined") return;

    if (isSignedIn) {
      const alreadyIncremented = window.sessionStorage.getItem(
        "riseup_login_incremented"
      );

      if (!alreadyIncremented) {
        setLoginCount((prev) => {
          const next = prev + 1;
          window.localStorage.setItem("riseup_login_count", String(next));
          return next;
        });
        window.sessionStorage.setItem("riseup_login_incremented", "true");
      }
    } else {
      // allow increment again on next successful login
      window.sessionStorage.removeItem("riseup_login_incremented");
    }
  }, [isSignedIn]);

  // ============ SCROLL ANIMATIONS ============
  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("show");
          }
        });
      },
      { threshold: 0.3 }
    );

    const elements = document.querySelectorAll(
      ".market-section, .third-hero, .demat-journey, .testimonials-section, .stats-section"
    );
    elements.forEach((el) => observer.observe(el));

    return () => {
      elements.forEach((el) => observer.unobserve(el));
      observer.disconnect();
    };
  }, []);

  // ============ AUTO-ROTATE TESTIMONIALS ============
  useEffect(() => {
    const intervalId = setInterval(() => {
      setActiveTestimonial((prev) => (prev + 1) % testimonials.length);
    }, 6000); // 6 seconds

    return () => clearInterval(intervalId);
  }, [testimonials.length]);

  const goPrevTestimonial = () => {
    setActiveTestimonial(
      (prev) => (prev - 1 + testimonials.length) % testimonials.length
    );
  };

  const goNextTestimonial = () => {
    setActiveTestimonial((prev) => (prev + 1) % testimonials.length);
  };

  // ============ AUTO-ROTATE HERO SLIDER ============
  useEffect(() => {
    const sliderInterval = setInterval(() => {
      setHeroSlideIndex((prev) => (prev + 1) % heroSlides.length);
    }, 2000); // 2 seconds

    return () => clearInterval(sliderInterval);
  }, [heroSlides.length]);

  return (
    <div className="app">
      {/* ===== NAVBAR (shared) ===== */}
      <Navbar />

      {/* ===== HERO SECTION ===== */}
      <main className="hero">
        {/* LEFT: text */}
        <div className="hero-left">
          <h1>
            <span className="hero-line-one">Invest&nbsp;Smartly</span>
            <br />
            <span className="hero-line-two">With&nbsp;RISEUP</span>
          </h1>

          <p>Built for a Smart India</p>

          <SignedOut>
            <SignInButton mode="modal">
              <button className="primary-btn">Get Started</button>
            </SignInButton>
          </SignedOut>

          <SignedIn>
            <button
              className="primary-btn"
              onClick={() => navigate("/dashboard")}
            >
              Go to Dashboard
            </button>
          </SignedIn>
        </div>

        {/* RIGHT: automatic image slider */}
        <div className="hero-right">
          <div className="hero-slider">
            <div
              key={heroSlideIndex}
              className="hero-slide hero-slide-animated"
            >
              <img
                src={heroSlides[heroSlideIndex].src}
                alt={heroSlides[heroSlideIndex].alt}
                className="hero-slider-img"
              />
            </div>
          </div>
        </div>
      </main>

      {/* ===== INDIAN MARKETS SECTION ===== */}
      <section className="market-section">
        <div className="market-left">
          <h2>Indian markets at your fingertips.</h2>
          <p className="market-subtitle">
            Long-term or short-term, high risk or low risk. Be the kind of
            investor you want to be.
          </p>

          <div className="market-cards">
            {/* Stocks & Intraday -> NEW PAGE */}
            <div
              className="market-card"
              onClick={() => navigate("/stocks-intraday")}
            >
              <div className="market-card-icon">
                <img
                  src={stockIcon}
                  alt="Stocks & Intraday"
                  className="market-icon-img"
                />
              </div>
              <span className="market-card-title">Stocks & Intraday</span>
              <span className="market-card-arrow">›</span>
            </div>

            {/* Mutual Funds & SIPs -> NEW PAGE */}
            <div
              className="market-card"
              onClick={() => navigate("/mutual-funds")}
            >
              <div className="market-card-icon">
                <img
                  src={mutualFundIcon}
                  alt="Mutual funds & SIPs"
                  className="market-icon-img"
                />
              </div>
              <span className="market-card-title">Mutual funds & SIPs</span>
              <span className="market-card-arrow">›</span>
            </div>

            {/* Futures & Options -> NEW PAGE */}
            <div
              className="market-card"
              onClick={() => navigate("/Futureandoption")}
            >
              <div className="market-card-icon">
                <img
                  src={fnoIcon}
                  alt="Futures & Options"
                  className="market-icon-img"
                />
              </div>
              <span className="market-card-title">Futures & Options</span>
              <span className="market-card-arrow">›</span>
            </div>

            {/* Commodities -> NEW PAGE */}
            <div
              className="market-card"
              onClick={() => navigate("/commodities")}
            >
              <div className="market-card-icon">
                <img
                  src={commoditiesIcon}
                  alt="Commodities"
                  className="market-icon-img"
                />
              </div>
              <span className="market-card-title">Commodities</span>
              <span className="market-card-arrow">›</span>
            </div>
          </div>
        </div>

        <div className="market-right">
          <img
            src={MarketHeroImage}
            alt="Investment illustration"
            className="market-image"
          />
        </div>
      </section>

      {/* ===== THIRD HEROIC SECTION ===== */}
      <section className="third-hero">
        <h2 className="third-hero-title">
          One Platform for Seamless User Experience
        </h2>

        <div className="third-hero-grid">
          <div className="third-hero-card">
            <div className="tri-shape">
              <img src={quickIcon} alt="Quick Account" />
            </div>
            <p className="third-hero-label">Quick Account Opening Process</p>
          </div>

          <div className="third-hero-card">
            <div className="tri-shape">
              <img src={secureIcon} alt="Robust & Secure" />
            </div>
            <p className="third-hero-label">Robust & Secure Platforms</p>
          </div>

          <div className="third-hero-card">
            <div className="tri-shape">
              <img src={pledgeIcon} alt="Pledge Money" />
            </div>
            <p className="third-hero-label">Provide Pledge Money for Trading</p>
          </div>

          <div className="third-hero-card">
            <div className="tri-shape">
              <img src={digitalIcon} alt="Digital Platform" />
            </div>
            <p className="third-hero-label">Seamless Digital Platform</p>
          </div>
        </div>
      </section>

      {/* ===== DEMAT JOURNEY SECTION ===== */}
      <section className="demat-journey">
        <h2 className="demat-title">Your Demat Account Journey</h2>
        <p className="demat-subtitle">
          Follow these 6 simple steps to open your Demat &amp; trading account
          with RiseUp — completely online and with ₹0 account opening charges.
        </p>

        <div className="demat-wrapper">
          <div className="demat-line" />

          <div className="demat-step-row">
            {dematSteps.map((step, index) => (
              <div className="demat-step-col" key={index}>
                <div className="demat-step-circle">{index + 1}</div>
                <div className="demat-step-stick" />
                <div className="demat-step-card">
                  <h3>{step.title}</h3>
                  <p>{step.text}</p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <p className="demat-zero-fee">
          <span>₹0</span> account opening charges • Instant DigiLocker
          verification • 100% paperless onboarding
        </p>
      </section>

      {/* ===== STATS SECTION ===== */}
      <section className="stats-section">
        <div className="stats-container">
          <div className="stats-left">
            <h2 className="stats-title">Our Stats</h2>
            <p className="stats-subtitle">
              We help you start and grow your investing journey with a modern
              Demat and trading platform.
            </p>
          </div>

          <div className="stats-right">
            <div className="stat-item">
              <div className="stat-number">5L+</div>
              <div className="stat-caption">Stock Applicants</div>
            </div>

            <div className="stat-item">
              <div className="stat-number">
                {loginCount}
                {loginCount > 0 ? "+" : ""}
              </div>
              <div className="stat-caption">Active Users (logins)</div>
            </div>

            <div className="stat-item">
              <div className="stat-number">1L+</div>
              <div className="stat-caption">Orders Executed</div>
            </div>
          </div>
        </div>
      </section>

      {/* ===== HAPPY CUSTOMERS ===== */}
      <section className="testimonials-section">
        <h2 className="testimonials-title">Happy Customers</h2>
        <p className="testimonials-subtitle">
          What investors across India say about RiseUp
        </p>

        <div className="testimonial-slider">
          <button
            className="testimonial-nav-btn left"
            onClick={goPrevTestimonial}
            aria-label="Previous testimonial"
          >
            ‹
          </button>

          <div
            key={activeTestimonial}
            className="testimonial-card testimonial-card-animated"
          >
            <div className="testimonial-photo-wrap">
              <img
                src={testimonials[activeTestimonial].image}
                alt={testimonials[activeTestimonial].name}
                className="testimonial-photo"
              />
            </div>

            <div className="testimonial-content">
              <p className="testimonial-name">
                {testimonials[activeTestimonial].name},{" "}
                <span>{testimonials[activeTestimonial].location}</span>
              </p>
              <p className="testimonial-feedback">
                {testimonials[activeTestimonial].feedback}
              </p>
            </div>
          </div>

          <button
            className="testimonial-nav-btn right"
            onClick={goNextTestimonial}
            aria-label="Next testimonial"
          >
            ›
          </button>
        </div>

        <div className="testimonial-dots">
          {testimonials.map((_, idx) => (
            <span
              key={idx}
              className={`testimonial-dot ${
                idx === activeTestimonial ? "active" : ""
              }`}
              onClick={() => setActiveTestimonial(idx)}
            />
          ))}
        </div>
      </section>

      {/* ===== FOOTER ===== */}
      <footer className="footer">
        <div className="footer-wave" />

        <div className="footer-inner">
          <div className="footer-col footer-brand">
            <div className="footer-logo-row">
              <div className="footer-logo-icon">📈</div>
              <span className="footer-logo-text">RiseUp</span>
            </div>
            <p className="footer-tagline">
              Smart investing and Demat services you can access from anywhere,
              built for a Smart India.
            </p>

            <div className="footer-social-row">
              <a href="#" className="footer-social-icon" aria-label="Instagram">
                <span>IG</span>
              </a>
              <a href="#" className="footer-social-icon" aria-label="LinkedIn">
                <span>in</span>
              </a>
              <a href="#" className="footer-social-icon" aria-label="YouTube">
                <span>▶</span>
              </a>
            </div>
          </div>

          <div className="footer-col">
            <h4 className="footer-col-title">Our Policies</h4>
            <ul className="footer-links">
              <li>
                <a href="#" className="footer-link">
                  Privacy Policy
                </a>
              </li>
              <li>
                <a href="#" className="footer-link">
                  Terms &amp; Conditions
                </a>
              </li>
              <li>
                <a href="#" className="footer-link">
                  Brokerage &amp; Charges
                </a>
              </li>
              <li>
                <a href="#" className="footer-link">
                  Investor Grievance
                </a>
              </li>
            </ul>
          </div>

          <div className="footer-col">
            <h4 className="footer-col-title">Contact Us</h4>

            <div className="footer-contact-row">
              <span className="footer-contact-icon">📍</span>
              <span className="footer-contact-text">
                PUNE, MAHARASHTRA, INDIA
              </span>
            </div>

            <div className="footer-contact-row">
              <span className="footer-contact-icon">📞</span>
              <a href="tel:+919999999999" className="footer-link">
                +91 99999 99999
              </a>
            </div>

            <div className="footer-contact-row">
              <span className="footer-contact-icon">✉️</span>
              <a
                href="mailto:support@riseup.in"
                className="footer-link footer-email"
              >
                support@riseup.in
              </a>
            </div>

            <div className="footer-contact-row">
              <span className="footer-contact-icon">🕒</span>
              <span className="footer-contact-text">
                Mon – Sat, 9:00 AM – 7:00 PM
              </span>
            </div>
          </div>
        </div>

        <div className="footer-bottom">
          <span>
            © {new Date().getFullYear()} RiseUp. All rights reserved.
          </span>
          <span className="footer-built">
            Built with <span className="footer-heart">♥</span> by RiseUp
          </span>
        </div>
      </footer>
    </div>
  );
}

export default Mainpage;
