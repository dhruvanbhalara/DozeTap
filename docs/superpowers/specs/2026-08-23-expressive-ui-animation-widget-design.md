# Expressive UI, Dynamic Motion, Dial Gauge & Glance Widget Overhaul Design

## 1. Vision & Architecture

Elevate DozeTap into a flagship-tier Android experience blending **Material 3 Expressive**, **Emerald Aurora Neo-Glassmorphism**, fluid **Spring Physics**, custom **Canvas Dial Gauge** visualizations, rich **Tactile Haptic Feedback**, and a comprehensive **Glance AppWidget Suite**.

---

## 2. Component Design & Visual System

### A. HomeScreen: Dynamic Circular Dial Gauge & Hero Experience
1. **Interactive Circular Dial Gauge**:
   - Custom `Canvas` drawing a 240° circular arc track with discrete glowing tick marks for all presets (`15s`, `30s`, `1m`, `2m`, `5m`, `10m`, `30m`, `∞`).
   - A dynamic progress sweep arc rendered with `Brush.sweepGradient` (Emerald `#10B981` to Sky Teal `#06B6D4`) that animates smoothly using spring physics (`dampingRatio = 0.75f, stiffness = 250f`).
   - Dual-layer ambient breathing aura pulsing behind the dial in Keep-Awake mode.
2. **Directional Kinetic Number Ticker**:
   - `AnimatedContent` with vertical sliding and fading: numbers slide up when increasing timeout, and slide down when decreasing timeout.
3. **Tactile Haptic Feedback**:
   - `LocalHapticFeedback.current` integrated into every preset tap, keep-awake toggle, and tile/widget quick setup click.
4. **Morphing Squircle Preset Cards**:
   - Animated corner radius (16dp unselected → 22dp selected) and dynamic linear gradient border on active selection.
   - Spring-based micro-bounce on tap (`scale = 0.95f` on press → spring to `1.0f`).
5. **Keep-Awake Floating Hero Pill**:
   - High-contrast animated container with rotating icon physics and dynamic status text.

---

### B. SettingsScreen: Luxury Surface Hierarchy & Live Theme Previews
1. **Grouped Surface Container Cards**:
   - High-tier M3 `surfaceContainer` hierarchy with 20dp corner radii and subtle 1dp border (`outlineVariant.copy(alpha = 0.35f)`).
2. **Live Visual Theme Preview Cards (Modal Bottom Sheet)**:
   - Visual mockups for Light, Dark, and AMOLED themes rendered directly inside the theme selection bottom sheet with live color palettes and selection indicators.
3. **Language Selection Bottom Sheet**:
   - Visual language tiles with localized titles and checkmark badges.
4. **Interactive Tactile Rows**:
   - Spring micro-press scaling and haptic responses on every setting row.

---

### C. Glance AppWidget Suite (1x1, 2x1, 4x1, 4x4)
1. **1x1 Compact Circle Widget**:
   - High-contrast circular container with crisp vector icon (`ic_timer` / `ic_infinity`) and large legible timeout label.
2. **2x1 Dynamic Split Pill**:
   - Dual-column card: left side displays active timeout status; right side houses quick-cycle and keep-awake action buttons.
3. **4x1 Segmented Preset Bar**:
   - Horizontal pill bar with active highlight capsule for each preset and dedicated keep-awake action.
4. **4x4 Full Dashboard Widget**:
   - Comprehensive home dashboard with hero status card, 4-column preset grid, and quick-action utility row.

---

### D. Quick Settings Tile Canvas Engine
- Anti-aliased high-DPI bitmap rendering with mathematical infinity (`∞`) centering, subpixel text rendering, and LRU icon caching.

---

### E. Motion & Navigation
- Shared-axis fluid slide & fade transitions (`slideInHorizontally` + `fadeIn`, `slideOutHorizontally` + `fadeOut`) with fast-out-slow-in easing.
