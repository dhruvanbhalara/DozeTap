# DozeTap Mobile UI/UX & Expressive Animation Design Specification

## Overview
DozeTap is a high-performance, battery-conscious Android utility that provides instant screen timeout control, Quick Settings tiles, and a Home Screen Glance widget. This design specification details the comprehensive UI/UX overhaul and expressive motion architecture to transform the application into a fluid, delightful, and user-friendly mobile experience using Jetpack Compose and Material 3 Expressive guidelines.

---

## 1. Core Visual Architecture & Design Principles

* **Fluid Spring Physics**: Replace linear or stiff animations with physics-based spring curves (`Spring.DampingRatioMediumBouncy`, `Spring.StiffnessMediumLow`) for natural weight and responsiveness.
* **Ambient "Alive" State**: When Keep Awake is active, provide an ambient breathing glow/pulse halo that visually communicates active wake-lock without overwhelming the UI.
* **Tactile Micro-Interactions**: Implement interactive press feedback (`scale = 0.92f` on touch) and haptic ticks across all interactive surfaces.
* **AMOLED & Multi-Theme Harmony**: Ensure all animations, borders, and aura glow effects render seamlessly across Light, Dark Slate, and Pure AMOLED Black (`#000000`) color schemes.
* **Zero External Bloat**: Utilize native Jetpack Compose animation primitives (`animateFloatAsState`, `animateColorAsState`, `AnimatedContent`, `rememberInfiniteTransition`, `graphicsLayer`) with zero additional 3rd-party vector/animation dependencies.

---

## 2. Component Specifications

### 2.1 Dashboard Hero & Status Visualizer (`HomeScreen.kt`)
* **Hero Surface Container**:
  * Shape: `MaterialTheme.shapes.extraLarge` (28dp rounded corners).
  * Background Color: Morphing smoothly via `animateColorAsState` between `surfaceContainerHigh` (inactive) and `primaryContainer` (active Keep-Awake).
  * Border: `1dp` border with `outlineVariant` (40% opacity).
* **Ambient Breathing Aura Pulse**:
  * Active state triggers a continuous ambient outer ring animation using `rememberInfiniteTransition()`.
  * Animated properties: `scale` smoothly oscillates from `1.0f` to `1.22f`, while `alpha` fades from `0.35f` to `0.0f`.
  * Renders behind the circular dial on a dedicated `Box` layer with zero layout reflows.
* **Central Status Dial**:
  * Shape: `CircleShape` with `112dp` size.
  * Interactive spring scale: Pops to `1.08f` on Keep-Awake activation.
  * Display Typography: `AnimatedContent` with vertical slide + fade transitions between timeout labels ("15s", "30s", "1m", "5m", "Never", "Awake").
* **Keep-Awake Toggle Button**:
  * Full-width `FilledTonalButton` with `CircleShape`.
  * Icon rotation: 360° spring flip between `Nightlight` (idle) and `CheckCircle` (active).
  * Haptic feedback: Triggered on click (`HapticFeedbackType.TextHandleMove`).

### 2.2 Quick Presets Grid (`HomeScreen.kt`)
* **Grid Layout**: Symmetrical 4-column `FlowRow` containing 8 presets: `15s`, `30s`, `1m`, `2m`, `5m`, `10m`, `30m`, `Never`.
* **Preset Card Interaction & Physics**:
  * Height: `80dp`, Shape: `MaterialTheme.shapes.large` (16dp).
  * Press Feedback: `animateFloatAsState` on `isPressed` with spring physics (`scale = 0.92f`).
  * Active Selection State:
    * Background: `primaryContainer`.
    * Border: `2dp` solid `primary` color.
    * Icon: Spring scale-in transition to `Icons.Rounded.CheckCircle`.
  * Special "Never" (Infinity) Preset:
    * Tinted with tertiary/error accent and `Icons.Rounded.AllInclusive` icon to clearly signal indefinite screen awake.

### 2.3 Quick Access Setup Card (`HomeScreen.kt`)
* **Pill Action Buttons**: Dual `OutlinedButton` triggers for:
  1. `Add Quick Settings Tile` (`Icons.Rounded.Add`)
  2. `Add Glance Widget` (`Icons.Rounded.Widgets`)
* **Interaction**: Native pinned request API with fallback alert dialog if restricted by launcher. Smooth fade-in and tactile press animations.

### 2.4 Animated Permission Banner (`PermissionBanner.kt`)
* **Smooth Mount/Unmount**: Wrapped in `AnimatedVisibility` with `expandVertically() + fadeIn()` and `shrinkVertically() + fadeOut()`, preventing sudden layout jumps when `WRITE_SETTINGS` permission is granted.
* **Dual Action Buttons**: Shizuku 1-tap grant (with animated bolt icon) and direct System Settings deep-link.

### 2.5 Settings Screen & Dialogs (`SettingsScreen.kt`)
* **Settings Group Containers**: High-contrast grouped card containers with `16dp` radii and subtle outline borders.
* **Modal Bottom Sheets**: Animated expand/collapse for Default Timeout, Dark Mode Config (Follow System, Light, Dark Slate, Pure AMOLED), and App Language.
* **Smooth Switches**: Animated switch track and thumb state for Dynamic Colors, Tile Labels, and Haptic Vibration.

### 2.6 Navigation Transitions (`MainActivity.kt`)
* **NavHost Transition Spec**:
  * Forward navigation (Home → Settings): `slideInHorizontally(initialOffsetX = { it / 4 }) + fadeIn(tween(250))` together with exit fade.
  * Back navigation (Settings → Home): `slideOutHorizontally(targetOffsetX = { it / 4 }) + fadeOut(tween(200))`.

---

## 3. Data Flow & State Management

* Unidirectional Data Flow (UDF) via Kotlin Coroutines `StateFlow` and `SharedFlow` UI effects.
* Retains existing robust ViewModels (`HomeViewModel`, `SettingsViewModel`) and repository interfaces (`ISettingsRepository`, `IPreferencesRepository`).
* Zero state loss during theme changes or device orientation configuration changes.

---

## 4. Error Handling & Edge Cases

* **Permission Revocation**: Dynamically expands `PermissionBanner` with animated height change.
* **Shizuku Service Unavailable**: Automatically switches Shizuku 1-tap button to informational dialog.
* **Launcher Widget Pinning Unsupported**: Automatically shows toast instructions fallback without crashing.

---

## 5. Verification & Testing Strategy

* **Unit Tests**: Validate `HomeViewModel` and `SettingsViewModel` state emissions with Turbine and Kotlinx Coroutines Test.
* **Visual Theme Testing**: Ensure all animations, glowing pulse halos, and borders render cleanly across Light, Dark, and Pure AMOLED black modes.
* **Performance Check**: Verify that infinite pulse animations are isolated within `graphicsLayer` modifiers to ensure 0 GPU overdraw and constant 60/120 FPS.
