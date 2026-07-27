import React from "react";
import Sidebar from "./Sidebar";

function Navbar({ activeTab, onSelectTab }) {
  return <Sidebar activeTab={activeTab} onSelectTab={onSelectTab} />;
}

export default Navbar;
