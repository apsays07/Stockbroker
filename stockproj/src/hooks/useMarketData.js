/**
 * useMarketData.js
 * Fetches live Indian stock market data via Vite proxy → Yahoo Finance.
 * Falls back to realistic simulated ticking prices if the fetch fails.
 */
import { useState, useEffect, useRef, useCallback } from "react";

// ── Symbol map ─────────────────────────────────────────────────────────────
const SYMBOLS = {
  // Indices
  NIFTY50:    "^NSEI",
  SENSEX:     "^BSESN",
  BANKNIFTY:  "^NSEBANK",
  MIDCPNIFTY: "^NSEMDCP50",
  FINNIFTY:   "^CNXFIN",

  // Stocks (NSE)
  RELIANCE:   "RELIANCE.NS",
  TCS:        "TCS.NS",
  INFY:       "INFY.NS",
  HDFCBANK:   "HDFCBANK.NS",
  ICICIBANK:  "ICICIBANK.NS",
  TATASTEEL:  "TATASTEEL.NS",
  SBIN:       "SBIN.NS",
  WIPRO:      "WIPRO.NS",
  JIOFIN:     "JIOFIN.NS",
  TECHM:      "TECHM.NS",
  HCLTECH:    "HCLTECH.NS",
  MM:         "M&M.NS",
  SUZLON:     "SUZLON.NS",
  TATAMOTORS: "TATAMOTORS.NS",
  ADANIENT:   "ADANIENT.NS",
  ONGC:       "ONGC.NS",
  NTPC:       "NTPC.NS",
  POWERGRID:  "POWERGRID.NS",
  APOLLOHOSP: "APOLLOHOSP.NS",
  CUMMINSIND: "CUMMINSIND.NS",
  ABB:        "ABB.NS",
  SIEMENS:    "SIEMENS.NS",
};

// ── Static fallback base prices (used when market is closed / API fails) ───
const BASE_PRICES = {
  NIFTY50:    24225.50,
  SENSEX:     77772.18,
  BANKNIFTY:  57864.35,
  MIDCPNIFTY: 14731.60,
  FINNIFTY:   26705.80,
  RELIANCE:   2850,
  TCS:        4250,
  INFY:       1620,
  HDFCBANK:   1720,
  ICICIBANK:  1340,
  TATASTEEL:   165,
  SBIN:        843,
  WIPRO:       542,
  JIOFIN:      246,
  TECHM:      1620,
  HCLTECH:    1900,
  MM:         3210,
  SUZLON:       57.5,
  TATAMOTORS: 1020,
  ADANIENT:   3280,
  ONGC:        178,
  NTPC:        352,
  POWERGRID:   292,
  APOLLOHOSP: 7200,
  CUMMINSIND: 6030,
  ABB:        7220,
  SIEMENS:    3880,
};

// ── Helpers ────────────────────────────────────────────────────────────────
function fmt2(n) { return Math.round(n * 100) / 100; }

/** Deterministic micro-noise so prices feel alive without randomness */
function tick(base, key, t) {
  const seed = key.split("").reduce((h, c) => (h * 31 + c.charCodeAt(0)) | 0, 0);
  const phase = (seed % 100) / 100;
  const amp   = base * 0.0007;                     // ±0.07 % per tick — feels live
  return fmt2(base + amp * Math.sin(t * 0.7 + phase * 6.28));
}

/** Fetch a single Yahoo Finance quote via the Vite proxy */
async function fetchQuote(yfSymbol) {
  const url = `/yf-api/v8/finance/chart/${encodeURIComponent(yfSymbol)}?interval=1m&range=1d`;
  const resp = await fetch(url, { cache: "no-store" });
  if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
  const json = await resp.json();
  const meta = json?.chart?.result?.[0]?.meta;
  if (!meta) throw new Error("no meta");
  const ltp      = meta.regularMarketPrice   ?? meta.previousClose ?? 0;
  const prevClose = meta.chartPreviousClose  ?? meta.previousClose ?? ltp;
  const change   = fmt2(ltp - prevClose);
  const pct      = prevClose ? fmt2((change / prevClose) * 100) : 0;
  return { ltp: fmt2(ltp), change, pct, prevClose: fmt2(prevClose) };
}

// ── Main Hook ──────────────────────────────────────────────────────────────
export default function useMarketData() {
  const [prices, setPrices]         = useState({});   // key → { ltp, change, pct }
  const [isLive, setIsLive]         = useState(false); // true = got real data
  const [lastUpdated, setLastUpdated] = useState(null);
  const tickRef  = useRef(0);
  const timerRef = useRef(null);

  // ── Initialize with base prices immediately ────────────────────────────
  useEffect(() => {
    const initial = {};
    Object.entries(BASE_PRICES).forEach(([k, base]) => {
      initial[k] = { ltp: base, change: 0, pct: 0, prevClose: base };
    });
    setPrices(initial);
  }, []);

  // ── Try to fetch live data ─────────────────────────────────────────────
  const fetchAll = useCallback(async () => {
    const keys   = Object.keys(SYMBOLS);
    const results = await Promise.allSettled(
      keys.map(k => fetchQuote(SYMBOLS[k]).then(v => [k, v]))
    );

    let anySuccess = false;
    const updated  = {};
    results.forEach(r => {
      if (r.status === "fulfilled") {
        const [k, v] = r.value;
        updated[k] = v;
        anySuccess = true;
      }
    });

    if (anySuccess) {
      setPrices(prev => {
        const next = { ...prev };
        Object.entries(updated).forEach(([k, v]) => { next[k] = v; });
        return next;
      });
      setIsLive(true);
      setLastUpdated(new Date());
    }
  }, []);

  // ── Simulated tick (fallback / supplement) ─────────────────────────────
  const simulate = useCallback(() => {
    tickRef.current += 1;
    const t = tickRef.current;
    setPrices(prev => {
      const next = { ...prev };
      Object.entries(BASE_PRICES).forEach(([k, base]) => {
        if (!prev[k] || !isLive) {
          // full simulation
          const prevClose = prev[k]?.prevClose ?? base;
          const ltp       = tick(prevClose, k, t);
          const change    = fmt2(ltp - prevClose);
          const pct       = fmt2((change / prevClose) * 100);
          next[k]         = { ltp, change, pct, prevClose };
        } else {
          // live data received — add realistic micro jitter every 2 s
          const prevLTP   = prev[k].ltp;
          const prevClose = prev[k].prevClose;
          // Mix two sine waves at different frequencies for a realistic wobble
          const jitter = prevLTP * (
            0.00025 * Math.sin(t * 1.7 + k.charCodeAt(0)) +
            0.00015 * Math.sin(t * 2.9 + k.charCodeAt(1) ?? 0)
          );
          const ltp    = fmt2(prevLTP + jitter);
          const change = fmt2(ltp - prevClose);
          const pct    = fmt2((change / prevClose) * 100);
          next[k]      = { ltp, change, pct, prevClose };
        }
      });
      return next;
    });
  }, [isLive]);

  useEffect(() => {
    // Initial live fetch
    fetchAll();

    // Re-fetch every 60 s
    const fetchInterval = setInterval(fetchAll, 60_000);

    // Simulate tick every 2 s for live UI feel
    timerRef.current = setInterval(simulate, 2_000);

    return () => {
      clearInterval(fetchInterval);
      clearInterval(timerRef.current);
    };
  }, [fetchAll, simulate]);

  return { prices, isLive, lastUpdated };
}
