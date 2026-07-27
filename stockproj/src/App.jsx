// src/App.jsx
import React from "react";
import { Routes, Route } from "react-router-dom";

import Mainpage from "./components/Mainpage";
import Dashboard from "./components/Dashboard";
import StocksIntradayPage from "./components/Stockandintraday";
import MutualFunds from "./components/Mutualfund";
import Futureandoption from "./components/Futureandoption";
import Commodities from "./components/Commodities";
import TopMoversPage from "./components/TopMovers";
import Bonds from "./components/Bonds";
import Etfs from "./components/Etfs";
import IpoDashboard from "./components/IpoDashboard";

import HoldingsPage from "./components/HoldingsPage";
import PositionsPage from "./components/PositionsPage";
import OrdersPage from "./components/OrdersPage";
import WatchlistPage from "./components/WatchlistPage";
import FundsPage from "./components/FundsPage";
import ReportsPage from "./components/ReportsPage";
import ProfilePage from "./components/ProfilePage";
import SettingsPage from "./components/SettingsPage";

function App() {
  return (
    <Routes>
      {/* ===== PUBLIC & APP ROUTES ===== */}
      <Route path="/" element={<Mainpage />} />
      <Route path="/dashboard" element={<Dashboard />} />
      <Route path="/stocks-intraday" element={<StocksIntradayPage />} />
      <Route path="/mutual-funds" element={<MutualFunds />} />
      <Route path="/Futureandoption" element={<Futureandoption />} />
      <Route path="/Commodities" element={<Commodities />} />
      <Route path="/top-movers" element={<TopMoversPage />} />
      <Route path="/bonds" element={<Bonds />} />
      <Route path="/etfs" element={<Etfs />} />
      <Route path="/ipo-dashboard" element={<IpoDashboard />} />

      {/* ===== PORTFOLIO & ACCOUNT SECTION PAGES ===== */}
      <Route path="/holdings" element={<HoldingsPage />} />
      <Route path="/positions" element={<PositionsPage />} />
      <Route path="/orders" element={<OrdersPage />} />
      <Route path="/watchlist" element={<WatchlistPage />} />
      <Route path="/funds" element={<FundsPage />} />
      <Route path="/reports" element={<ReportsPage />} />
      <Route path="/profile" element={<ProfilePage />} />
      <Route path="/settings" element={<SettingsPage />} />
    </Routes>
  );
}

export default App;
