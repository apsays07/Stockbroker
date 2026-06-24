// src/App.jsx
import React from "react";
import { Routes, Route } from "react-router-dom";

import Mainpage from "./components/Mainpage";
import Dashboard from "./components/Dashboard";
import StocksIntradayPage from "./components/Stockandintraday"; // stocks & intraday page
import MutualFunds from "./components/Mutualfund"; // mutual funds page
import Futureandoption from "./components/Futureandoption"; // Futures & Options page
import Commodities from "./components/Commodities"; // Futures & Options page
import TopMoversPage from "./components/TopMovers";
import Bonds from "./components/Bonds";
import Etfs from "./components/Etfs";
import IpoDashboard from "./components/IpoDashboard";

import { SignedIn, SignedOut, RedirectToSignIn } from "@clerk/clerk-react";

function App() {
  return (
    <Routes>
      {/* ===== PUBLIC ROUTES ===== */}
      <Route path="/" element={<Mainpage />} />
      <Route path="/stocks-intraday" element={<StocksIntradayPage />} />
      <Route path="/mutual-funds" element={<MutualFunds />} />
      <Route
        path="/Futureandoption"
        element={<Futureandoption />}
      />
      <Route path="/Commodities" element={<Commodities />} />
      <Route path="/top-movers" element={<TopMoversPage />} />
      <Route path="/bonds" element={<Bonds />} />
      <Route path="/etfs" element={<Etfs />} />
      <Route path="/ipo-dashboard" element={<IpoDashboard />} />
      

      {/* ===== PROTECTED ROUTE (Dashboard) ===== */}
      <Route
        path="/dashboard"
        element={
          <>
            <SignedIn>
              <Dashboard />
            </SignedIn>
            <SignedOut>
              <RedirectToSignIn />
            </SignedOut>
          </>
        }
      />
    </Routes>
  );
}

export default App;

