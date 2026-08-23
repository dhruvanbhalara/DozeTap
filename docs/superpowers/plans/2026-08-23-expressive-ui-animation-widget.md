# Expressive UI, Dynamic Motion, Dial Gauge & Glance Widget Overhaul Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Overhaul DozeTap with an interactive Canvas circular dial gauge, directional kinetic number ticker, tactile haptic feedback engine, live visual theme preview cards, and an enhanced 1x1, 2x1, 4x1, 4x4 Glance AppWidget suite.

**Architecture:** M3 Expressive design tokens, custom Compose Canvas dial rendering with sweeping gradient arcs and spring physics, `AnimatedContent` kinetic tickers, `LocalHapticFeedback` tactile triggers, and responsive Glance AppWidget layouts.

**Tech Stack:** Kotlin, Jetpack Compose (M3, Animation, Graphics, Canvas), Glance AppWidget (Material 3), Android Quick Settings TileService, Hilt, Coroutines, JUnit 4.

## Global Constraints
- Target Java 17, Android SDK min 26, target 35.
- Keep all unit tests passing with `./gradlew :app:testDevDebugUnitTest`.
- Ensure zero hardcoded colors; use `MaterialTheme.colorScheme` and `LocalDozeTapSemanticColors`.
- Adhere to WCAG 2.1 AA/AAA contrast ratios across Light, Dark, and AMOLED modes.

---

### Task 1: Dial Gauge Math & Progress Helper Utility
**Files:**
- Create: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/util/DialGaugeHelper.kt`
- Test: `app/src/test/java/com/dhruvanbhalara/dozetap/ui/util/DialGaugeHelperTest.kt`

- [ ] **Step 1: Write the failing unit tests for dial progress and angle calculations**
- [ ] **Step 2: Run test to verify failure**
- [ ] **Step 3: Implement `DialGaugeHelper` calculating normalized progress (0f..1f) and sweep angles for presets**
- [ ] **Step 4: Run test to verify it passes**
- [ ] **Step 5: Commit**

---

### Task 2: Interactive Dial Gauge Composable with Spring Physics & Dynamic Arc
**Files:**
- Create: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/components/DialGauge.kt`
- Test: `app/src/test/java/com/dhruvanbhalara/dozetap/ui/components/DialGaugeTest.kt`

- [ ] **Step 1: Write test verifying dial state model and tick positions**
- [ ] **Step 2: Implement `DialGauge` Composable with custom Canvas drawing background arc, glowing gradient sweep, tick markers, and ambient breathing aura**
- [ ] **Step 3: Verify build and test**
- [ ] **Step 4: Commit**

---

### Task 3: Directional Kinetic Ticker & Tactile Micro-Interactions in HomeScreen
**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt`
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/components/PermissionBanner.kt`

- [ ] **Step 1: Integrate `DialGauge` into HomeScreen hero section**
- [ ] **Step 2: Implement directional kinetic number ticker with `AnimatedContent` (sliding up on increase, sliding down on decrease)**
- [ ] **Step 3: Integrate `LocalHapticFeedback` across preset cards, keep-awake pill, and quick setup buttons**
- [ ] **Step 4: Run `./gradlew :app:testDevDebugUnitTest` to verify stability**
- [ ] **Step 5: Commit**

---

### Task 4: Live Visual Theme Preview Cards in Settings Modal Bottom Sheet
**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/settings/SettingsScreen.kt`

- [ ] **Step 1: Build `ThemePreviewCard` composable displaying realistic Light, Dark, and AMOLED mini-mockups**
- [ ] **Step 2: Update Theme Selection Modal Bottom Sheet to render side-by-side interactive theme preview cards**
- [ ] **Step 3: Add haptic feedback and spring micro-press interactions to all settings list items**
- [ ] **Step 4: Run `./gradlew :app:testDevDebugUnitTest` to verify stability**
- [ ] **Step 5: Commit**

---

### Task 5: Glance AppWidget Suite Polish (1x1, 2x1, 4x1, 4x4)
**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidget.kt`
- Test: `app/src/test/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidgetTest.kt`

- [ ] **Step 1: Polish 1x1 circular widget layout with dual ring container**
- [ ] **Step 2: Polish 2x1 split pill layout with distinct cycle and keep-awake action controls**
- [ ] **Step 3: Polish 4x1 segmented preset bar with active highlight container**
- [ ] **Step 4: Polish 4x4 full dashboard widget with hero status card and 2x4 preset grid**
- [ ] **Step 5: Run tests and commit**

---

### Task 6: End-to-End Build, Test Verification & Device Deployment
**Files:**
- Test: All project tests (`./gradlew test`)

- [ ] **Step 1: Run full test suite across all flavors**
- [ ] **Step 2: Assemble signed release APK (`./gradlew assembleProdRelease`)**
- [ ] **Step 3: Install release APK on connected Android device via adb**
- [ ] **Step 4: Launch and verify on device**
- [ ] **Step 5: Commit and summarize deliverable**
