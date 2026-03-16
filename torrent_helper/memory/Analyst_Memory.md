# The Analyst: Tech Stack & Feasibility Log (Mobile Pivot)

**Date:** 2026-03-10

## 📡 Active Directives

- **PIVOT:** Target changed from Native Desktop to Android APK.
- Scaffold the proper framework for rapidly converting Vite/React to a signed Android package.

## 🛠️ Stack Selection Report (Android Revision)

1. **Application Shell:** `Capacitor v6` replace Tauri.
    - *Why?* Capacitor is perfectly designed to take a Vite SPA (React) and bundle it securely into an Android WebView bridging native APIs. It is significantly faster to develop than pure React Native.
2. **Frontend UI:** `Vite + React 18 (TypeScript)` remains.
    - *Why?* We keep our velocity. We can use standard CSS variables for the dark mobile ui without dealing with React Native StyleSheet constraints.
3. **The Core Engine:** `webtorrent` (via WebRTC/Browser APIs in the WebView) OR a backend API.
    - *Why?* Android WebView handles WebRTC. Using `webtorrent.min.js` in a browser tab works exceptionally well for pseudo-streaming torrents. However, background downloading in Android via Capacitor can be tricky. We may need a specific Capacitor plugin for background tasks if the user puts the phone to sleep.
4. **Data Sourcing: Proxy/Scraper API**
    - *Why?* CORS issues in WebViews dictate we might need a CORS proxy or rely on native Capacitor HTTP calls to scrape PirateBay trackers directly without CORS blocking the webview.

## 🔑 Key Research Action Items

- Architect a scraper using Capacitor's native `CapacitorHttp` plugin to bypass Android WebView CORS policies.
- Ensure the `dist` folder is synced into the Android `/app/src/main/assets/public/` directory accurately.
