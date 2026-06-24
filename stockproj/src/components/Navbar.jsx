import React from "react";
import "./Navbar.css";
import StocksIllustration from "../assets/stocks-illustration.png";
import FnoIllustration from "../assets/fno.png";
import MfIllustration from "../assets/mf.png";
import IpoIllustration from "../assets/ipo.png";

import {
  SignedIn,
  SignedOut,
  SignInButton,
  UserButton,
} from "@clerk/clerk-react";

function Navbar() {
  return (
    <nav className="navbar">
      {/* Left side (logo + nav) */}
      <div className="nav-left">
        <div
          className="logo"
          onClick={() => (window.location.href = "/")}
          style={{ cursor: "pointer" }}
        >
          RiseUp
        </div>

        <ul className="nav-links">
          {/* STOCK */}
          <li className="nav-item stock-item">
            Stock
            <div className="stock-mega-menu">
              <div className="stock-menu-left">
                <div className="stock-menu-image">
                  <img src={StocksIllustration} alt="Invest in stocks" />
                </div>
                <div className="stock-menu-left-text">
                  <h3>Invest in Stocks →</h3>
                  <p>
                    Invest in stocks, ETFs and IPOs with fast orders. Track
                    returns and view live P&amp;L.
                  </p>
                </div>
              </div>

              <div className="stock-menu-col">
                <h4>Intraday</h4>
                <p>Monitor top intraday performers.</p>

                <h4>ETFs</h4>
                <p>Get the best of mutual funds with stock flexibility.</p>

                <h4>IPO</h4>
                <p>Track ongoing and upcoming IPOs.</p>

                <h4>MTFs</h4>
                <p>Buy now, pay later with margin trading.</p>
              </div>

              <div className="stock-menu-col">
                <h4>Stock Screener</h4>
                <p>Filter based on RSI, PE ratio and more.</p>

                <h4>Stock Events</h4>
                <p>Dividends, bonus, buybacks and more.</p>

                <h4>Demat Account</h4>
                <p>Begin your stock market journey.</p>

                <h4>Share Market Today</h4>
                <p>Live updates from markets.</p>
              </div>
            </div>
          </li>

          {/* F&O */}
          <li className="nav-item fno-item">
            F&amp;O
            <div className="fno-mega-menu">
              <div className="stock-menu-left">
                <div className="stock-menu-image">
                  <img src={FnoIllustration} alt="Trade in F&O" />
                </div>
                <div className="stock-menu-left-text">
                  <h3>Trade in Futures &amp; Options →</h3>
                  <p>
                    Trade in F&amp;O using terminal. View charts, indicators,
                    P&amp;L and watchlists.
                  </p>
                </div>
              </div>

              <div className="stock-menu-col">
                <h4>Indices</h4>
                <p>Track markets globally.</p>

                <h4>Terminal</h4>
                <p>Charts, orders, positions in one place.</p>

                <h4>Option chain</h4>
                <p>Analyse and create baskets easily.</p>
              </div>

              <div className="stock-menu-col">
                <h4>Pledge</h4>
                <p>Get extra balance for trading.</p>

                <h4>Commodities</h4>
                <p>Trade in Crude Oil, Gold, Silver and more.</p>

                <h4>API trading</h4>
                <p>Automate trading via APIs.</p>
              </div>
            </div>
          </li>

          {/* MUTUAL FUND */}
          <li className="nav-item mf-item">
            Mutual Fund
            <div className="mf-mega-menu">
              <div className="stock-menu-left">
                <div className="stock-menu-image">
                  <img src={MfIllustration} alt="Invest in Mutual Funds" />
                </div>
                <div className="stock-menu-left-text">
                  <h3>Invest in Mutual Funds →</h3>
                  <p>
                    Invest in direct mutual funds at zero charges via lump sum
                    or SIPs.
                  </p>
                </div>
              </div>

              <div className="stock-menu-col">
                <h4>Fund Houses</h4>
                <p>Know about AMCs and fund managers.</p>

                <h4>NFOs</h4>
                <p>Track active NFOs easily.</p>

                <h4>RiseUp Picks</h4>
                <p>Curated funds for your goals.</p>
              </div>

              <div className="stock-menu-col">
                <h4>Funds Screener</h4>
                <p>Filter funds by risk and returns.</p>

                <h4>Track Funds</h4>
                <p>Import and track investments.</p>

                <h4>Compare Funds</h4>
                <p>Compare performance and risk.</p>
              </div>
            </div>
          </li>

          {/* IPO */}
          <li className="nav-item ipo-item">
            IPO
            <div className="ipo-mega-menu">
              <div className="stock-menu-left">
                <div className="stock-menu-image">
                  <img src={IpoIllustration} alt="Invest in IPOs" />
                </div>
                <div className="stock-menu-left-text">
                  <h3>Invest in IPOs →</h3>
                  <p>
                    Discover and apply to IPOs in a few taps. Track allotment
                    and listing gains.
                  </p>
                </div>
              </div>

              <div className="stock-menu-col">
                <h4>Upcoming IPOs</h4>
                <p>See issue dates and price bands.</p>

                <h4>Ongoing IPOs</h4>
                <p>Apply instantly using UPI.</p>

                <h4>Past IPOs</h4>
                <p>Check performance and returns.</p>
              </div>
            </div>
          </li>

          {/* MORE */}
          <li className="nav-item more-item">
            More
            <div className="more-mega-menu">
              <div className="more-menu-col">
                <h4>SIP calculator</h4>
                <p>Estimate SIP returns.</p>

                <h4>Brokerage calculator</h4>
                <p>Estimate trading charges.</p>

                <h4>Margin calculator</h4>
                <p>Know required margin.</p>
              </div>
            </div>
          </li>
        </ul>
      </div>

      {/* Right side */}
      <div className="nav-right">
        <div className="search-container">
          <input
            type="text"
            className="search-input"
            placeholder="Search stocks, funds, IPOs..."
          />
        </div>

        <SignedOut>
          <SignInButton mode="modal">
            <button className="login-btn">Login / Signup</button>
          </SignInButton>
        </SignedOut>

        <SignedIn>
          <UserButton afterSignOutUrl="/" />
        </SignedIn>
      </div>
    </nav>
  );
}

export default Navbar;
