# The Architect: Memory Log & Mobile Concepts

**Date:** 2026-03-10

## 💡 Active Directives

- **PIVOT:** Target is now a unified Android Mobile application. The Desktop layout is officially scrapped.
- Maintain the "Dark Lab / Premium Hacker" aesthetic, but translate it to a 6-inch vertical screen. Touch targets must be 44px minimum.

## 📌 Mobile Core Feature Outline

1. **The Hero Search Bar:** Positioned slightly below the top app bar for thumb reachability. Needs to query PB equivalents.
2. **Bottom Navigation Bar:** Tab 1 (Search Engine), Tab 2 (Active Downloads), Tab 3 (Library/Player).
3. **Card-Based Torrent Results:** Data grids don't work well on mobile. Search results must be formatted as touchable "Cards" showing the Torrent Name, Size (bold), Seed/Leech badges, and upload date.
4. **One-Tap Magnet Handler:** Clicking a card should slide up a bottom sheet asking to "Download" or "Stream". No complex configuration needed for the user.

## 🎨 Theme Tokens

- Dark mode background: `#0f0f13` (true black/grey).
- Cards: `#1c1c21` with subtle border outlining `#333`.
- Primary Accents: Electric Blue `#007aff` and Neon Green `#39d353` for "Healthy" torrents.
