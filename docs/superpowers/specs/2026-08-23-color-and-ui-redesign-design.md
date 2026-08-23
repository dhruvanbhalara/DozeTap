# Design Spec: Color System, UI, Widget & Tile Visual Overhaul for DozeTap

## 1. Overview & Goals
This document specifies the refined color architecture, surface elevation system, component micro-interactions, App Widget, and Quick Settings Tile visual designs for **DozeTap** (Android Screen Timeout & Keep-Awake Utility).

### Primary Goals:
- **Refined Emerald Aurora Palette**: Deepen perceived lightness ramps across Light, Dark (Obsidian Slate-Teal), and AMOLED (Pitch Black #000000) modes.
- **Strict Semantic Color System**: Distinct functional color semantics for Standard Active Timeout, Indefinite Keep-Screen-On (Infinity), Warning/Permission Missing, Destructive/Error, and Info/Neutral status.
- **Elevated Visual Hierarchy & Depth**: 5-tier surface containers, subtle border outlines, ambient dual-layer aura breathing glows, and neo-glassmorphic accents.
- **Tactile Micro-Interactions**: Spring physics (`DampingRatioMediumBouncy`) on chips/buttons, haptic ticks, and smooth 300ms interpolated theme switches.
- **Glance App Widget Visual Overhaul**: Native vector iconography (replacing emojis), responsive emerald/cyan tonal styling matching M3 GlanceTheme, and high-contrast AMOLED surface support across 1x1, 2x1, 4x1, and 4x4 sizes.
- **Quick Settings Tile Canvas Polish**: Pixel-perfect anti-aliased circular text badge rendering with high-DPI font metric centering, dynamic infinity (`∞`) wake-lock iconography, and clear active/inactive state handling.
- **Accessibility & Contrast**: 100% WCAG 2.1 AA (and AAA where applicable) contrast compliance across all text and icon pairs in all themes.

---

## 2. Color System Architecture

### 2.1 Emerald Aurora Palette Tokens

```
+------------------------------------------------------------------------------------+
|                                    COLOR SYSTEM                                    |
+--------------------------+----------------------------+----------------------------+
| Role                     | Light Theme (#F8FAFC)      | Dark Theme (#0B1512)       | AMOLED Theme (#000000)   |
+--------------------------+----------------------------+----------------------------+
| Primary                  | #059669 (Dark Emerald)     | #34D399 (Luminous Mint)    | #34D399 (Luminous Mint)  |
| OnPrimary                | #FFFFFF                    | #022C22                    | #022C22                  |
| PrimaryContainer         | #D1FAE5 (Mint Wash)        | #064E3B (Forest Teal)      | #063D2E (Deep Forest)    |
| OnPrimaryContainer       | #064E3B                    | #D1FAE5                    | #A7F3D0                  |
| Secondary                | #0D9488 (Teal)             | #2DD4BF (Bright Teal)      | #2DD4BF (Bright Teal)    |
| OnSecondary              | #FFFFFF                    | #022C22                    | #022C22                  |
| SecondaryContainer       | #CCFBF1                    | #134E4A                    | #0E3B38                  |
| OnSecondaryContainer     | #134E4A                    | #CCFBF1                    | #99F6E4                  |
| Tertiary (Keep-Awake)    | #0284C7 (Deep Cyan)        | #38BDF8 (Neon Cyan)        | #38BDF8 (Neon Cyan)      |
| OnTertiary               | #FFFFFF                    | #07364B                    | #07364B                  |
| TertiaryContainer        | #E0F2FE                    | #075985                    | #084364                  |
| OnTertiaryContainer      | #075985                    | #E0F2FE                    | #BAE6FD                  |
| Background               | #F8FAFC (Cool Slate)       | #0B1512 (Obsidian Teal)    | #000000 (Pure Black)     |
| Surface                  | #FFFFFF                    | #142420 (Slate Teal)       | #0E1714 (Charcoal Mint)  |
| SurfaceContainerLow      | #F1F5F9                    | #0E1A17                    | #070D0B                  |
| SurfaceContainer         | #FFFFFF                    | #142420                    | #0E1714                  |
| SurfaceContainerHigh     | #F1F5F9                    | #1D332D                    | #162420                  |
| SurfaceContainerHighest  | #E2E8F0                    | #264239                    | #1E312B                  |
| Outline                  | #CBD5E1                    | #2D4D44                    | #28463E                  |
| OutlineVariant           | #E2E8F0                    | #1F3831                    | #1A302A                  |
| Error                    | #DC2626                    | #F87171                    | #F87171                  |
| ErrorContainer           | #FEE2E2                    | #7F1D1D                    | #5A1212                  |
+--------------------------+----------------------------+----------------------------+
```

### 2.2 Semantic & Status Tokens (`DozeTapSemanticColors`)
- **`success` / `onSuccess` / `successContainer`**: `#10B981` / `#FFFFFF` / `#D1FAE5` (Light), `#34D399` / `#062016` / `#064E3B` (Dark & AMOLED).
- **`activeKeepScreenOn` / `onActiveKeepScreenOn` / `activeKeepScreenOnContainer`**: `#0284C7` / `#FFFFFF` / `#E0F2FE` (Light), `#38BDF8` / `#07364B` / `#075985` (Dark & AMOLED).
- **`warning` / `onWarning` / `warningContainer`**: `#D97706` / `#FFFFFF` / `#FEF3C7` (Light), `#FBBF24` / `#451A03` / `#78350F` (Dark & AMOLED).
- **`info` / `onInfo` / `infoContainer`**: `#0284C7` / `#FFFFFF` / `#E0F2FE` (Light), `#38BDF8` / `#07364B` / `#075985` (Dark & AMOLED).

---

## 3. UI Component Specifications

### 3.1 Main Dashboard (`HomeScreen.kt`)

#### 1. Hero Status Card & Breathing Aura
- **Geometry**: 24dp rounded corners (`RoundedCornerShape(24.dp)`), `SurfaceContainer` fill, with 1dp `OutlineVariant` stroke.
- **Ambient Breathing Glow**:
  - `infiniteRepeatable` tween animation over 2400ms (`FastOutSlowInEasing`, `RepeatMode.Reverse`).
  - Standard Mode: Radial gradient glow with primary emerald tint (alpha pulsating 0.12f to 0.28f, scale 1.0f to 1.10f).
  - Keep-Screen-On (Infinity) Mode: Luminous cyan glow (`#38BDF8`) with faster breathing (1800ms) signaling wake-lock.
- **Current Timeout Display**:
  - `AnimatedContent` for numerical/label transitions when timeout changes.
  - Large display typography (`headlineMedium`, `FontWeight.Bold`), accompanied by a status pill chip.
- **Keep Awake Action CTA**:
  - Prominent toggle button with spring scale compression on press (`0.96f` scale factor), filled with `PrimaryContainer` when active or `SurfaceVariant` when inactive.

#### 2. Timeout Preset Chips Grid
- **Geometry**: 24dp rounded pill cards (`RoundedCornerShape(24.dp)`), `Arrangement.spacedBy(10.dp)`.
- **Selected State**: `PrimaryContainer` fill + 1.5dp `Primary` outline stroke + bold text + check badge.
- **Unselected State**: `SurfaceContainerLow` fill + 1dp `OutlineVariant` stroke + regular text.
- **Tactile Interaction**:
  - Spring-driven press animation (`Spring.DampingRatioMediumBouncy`, `Spring.StiffnessLow`).
  - Haptic tick feedback (`HapticFeedbackType.LongPress` or `TextHandleMove`).

#### 3. Quick Setup & Permission Warning Banner
- **Geometry**: 20dp rounded corners, `ErrorContainer` (or `WarningContainer`) with 1dp accent stroke.
- **Actions**: Dual-action layout with primary "Grant Permission" and secondary "One-tap Shizuku" (when available).

---

### 3.2 Settings Screen (`SettingsScreen.kt`)

#### 1. Grouped Settings Categories
- **Categorized Cards**:
  - Sections: *Quick Settings Tile*, *Appearance & Display*, *Behavior & Haptics*, *About & System*.
  - Container: `SurfaceContainerLow` with 16dp rounded corners and subtle dividers between items.
- **Icon Container Badges**:
  - 40x40dp rounded squares (`RoundedCornerShape(12.dp)`) with `PrimaryContainer` or `SecondaryContainer` fill and tinted icons.

#### 2. Theme Selection Modal Bottom Sheet
- **Preview Options**:
  - *Follow System* (Dynamic Android Monet + OS dark mode sync)
  - *Light Theme* (Emerald Clean Slate)
  - *Dark Theme* (Obsidian Emerald Teal)
  - *AMOLED Pitch Black* (Pure #000000 OLED saver)
- **Selection Mechanics**:
  - Interactive radio cards with active outline and animated check indicator.

---

## 4. App Widget & Quick Settings Tile Visual Polish

### 4.1 Glance AppWidget (`DozeTapGlanceWidget.kt`)

#### 1. Visual Style & Palette Integration
- **M3 Dynamic & Emerald Tonal Surfaces**:
  - High-contrast container backgrounds (`GlanceTheme.colors.widgetBackground` / `primaryContainer` / `surfaceVariant`).
  - Distinct active preset highlighting: Active preset pill gets `primary` fill + `onPrimary` text, while inactive presets get clean `surfaceVariant` with readable `onSurfaceVariant` (WCAG AA compliant).
- **Native Vector Glyphs (Replacing Emojis)**:
  - Replace raw text emojis ("⏱", "🔄", "☕") with native Android drawable resources / vector icons (`R.drawable.ic_timer`, `R.drawable.ic_sync`, `R.drawable.ic_keep_awake` or crisp Material vector drawables) via Glance `Image(provider = ImageProvider(resId))`.
- **Responsive Layout Sizes**:
  - **1x1 (Small Square - 100x80dp)**: Large bold timeout label + crisp timer icon badge in `primaryContainer` with 24dp rounded corners.
  - **2x1 (Medium Rect - 180x80dp)**: Horizontal card with "Screen Timeout" caption, prominent status text, and circular quick-cycle action button.
  - **4x1 (Large Rect - 260x80dp)**: Multi-preset quick-select bar (15s, 1m, 5m, 10m) + dedicated keep-awake toggle button with cyan accent when active.
  - **4x4 (Extra Large Grid - 240x200dp)**: Complete grid of all available timeout presets with app header and active state indicator.

### 4.2 Quick Settings Tile Canvas Polish (`DozeTapTileService.kt`)

#### 1. Pixel-Perfect Anti-Aliased Icon Drawing
- **Canvas Rendering Engine**:
  - Density-aware circular badge with calibrated stroke width (`2.5f * density`).
  - High-precision font vertical metric centering using `(fontMetrics.descent + fontMetrics.ascent) / 2f`.
  - Typeface: Bold condensed system font with anti-aliasing and subpixel text positioning.
- **Infinity (`∞`) & Special Wake-Lock Treatment**:
  - When in "Keep Screen On" / "Never" mode, renders a clean, bold mathematical infinity glyph (`∞`) with balanced horizontal centering and slightly thicker stroke to indicate active indefinite wake-lock.
- **Tile Subtitle & State Synchronization**:
  - `tile.state = Tile.STATE_ACTIVE` when screen timeout is managed.
  - Subtitle updates dynamically on API 29+ (Android 10+) showing active duration (e.g. "1 min", "5 mins", "Indefinite").

---

## 5. Animation, Motion & Transitions

### 5.1 Theme Transition Interpolation
- `Theme.kt` applies `animateColorAsState` across all 25+ color tokens with `tween(durationMillis = 300, easing = FastOutSlowInEasing)` to prevent abrupt color jumps when switching themes.

### 5.2 Screen Transitions (`NavHost`)
- Navigation between `Home` and `Settings`:
  - Enter: `slideInVertically(initialOffsetY = { 80 }) + fadeIn(tween(300))`
  - Exit: `slideOutVertically(targetOffsetY = { -40 }) + fadeOut(tween(250))`
  - Pop Enter / Exit: Fluid mirror reverse transitions.

---

## 6. Testing & Verification Plan

1. **Unit & Palette Tests**:
   - Verify all color tokens compile cleanly and have correct hex values.
   - Test `DozeTapSemanticColors` mapping for Light, Dark, and AMOLED modes.
2. **UI, Widget & Tile Verification**:
   - Verify `HomeScreen` renders correctly in Light, Dark, and AMOLED themes.
   - Verify `SettingsScreen` grouped cards and theme bottom sheet render correctly.
   - Verify `DozeTapGlanceWidget` renders crisp layouts in 1x1, 2x1, 4x1, and 4x4 sizes.
   - Verify `createTileTextIcon` generates crisp, anti-aliased bitmaps for all presets including "15s", "1m", "5m", "10m", "30m", and "∞".
   - Verify WCAG AA contrast (≥ 4.5:1 for body text, ≥ 3.0:1 for large text and UI controls).
3. **Build & Instrumentation Tests**:
   - Run `./gradlew assembleDebug` and `./gradlew test` to ensure 0 build or test regressions.
