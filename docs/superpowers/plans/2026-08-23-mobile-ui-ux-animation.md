# DozeTap Mobile UI/UX & Expressive Animation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Elevate DozeTap's UI/UX into an expressive, fluid, and delightful mobile experience using native Jetpack Compose spring physics, ambient breathing aura for active states, tactile micro-interactions, and smooth navigation transitions.

**Architecture:** Maintain clean MVI/MVVM architecture with ViewModels exposing unidirectional StateFlow and SharedFlow UI effects. Enhance UI composable leaves (`HomeScreen`, `SettingsScreen`, `PermissionBanner`, `MainActivity`) with physics-based spring animations, `AnimatedVisibility`, `AnimatedContent`, and `rememberInfiniteTransition` without adding third-party dependencies.

**Tech Stack:** Android Jetpack Compose, Material 3, Kotlin Coroutines & Flow, Hilt DI, Gradle Version Catalogs.

## Global Constraints

- **Zero 3rd-Party Animation Libraries**: Use only native `androidx.compose.animation` and `androidx.compose.ui.graphics` APIs.
- **Hardware Acceleration**: Animate strictly via `graphicsLayer` (transform, scale, alpha, rotation) and `animateColorAsState` to guarantee 60/120 FPS.
- **Multi-Theme Fidelity**: Support Light, Dark Slate, and Pure AMOLED Black (`#000000`) without hardcoded or broken contrast colors.
- **Backward Compatibility**: Maintain functional behavior on Android API 26 through 35+.

---

### Task 1: Smooth Animated Permission Banner (`PermissionBanner.kt`)

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/components/PermissionBanner.kt`
- Test: Unit tests in `app/src/test/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeViewModelTest.kt`

**Interfaces:**
- Consumes: `onRequestPermission: () -> Unit`, `isShizukuRunning: Boolean`, `onRequestShizukuPermission: (() -> Unit)?`
- Produces: Polished, responsive `PermissionBanner` with tactile buttons and high-contrast errorContainer styling.

- [ ] **Step 1: Inspect and refine PermissionBanner with tactile touch interactions and clean elevation**

Update `PermissionBanner.kt` to ensure clean rounded corners (24.dp), crisp typography, haptic feedback on button clicks, and tactile press scaling for the action buttons.

- [ ] **Step 2: Verify compilation and unit tests**

Run: `./gradlew :app:compileDevDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit Task 1**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/components/PermissionBanner.kt
git commit -m "feat(ui): refine PermissionBanner styling and tactile button interactions"
```

---

### Task 2: Dashboard Hero Status Visualizer & Ambient Breathing Aura (`HomeScreen.kt`)

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt`

**Interfaces:**
- Consumes: `uiState.isKeepScreenOnActive`, `uiState.currentSystemTimeout`, `viewModel.toggleKeepScreenOn()`
- Produces: Ambient breathing pulse glow, spring-bouncy central dial scaling, and animated flip toggle button.

- [ ] **Step 1: Implement ambient breathing aura animation and spring dial physics**

In `HomeScreen.kt`:
1. Add `rememberInfiniteTransition` to animate an ambient outer halo ring when `uiState.isKeepScreenOnActive` is true (scale: `1.0f` to `1.22f`, alpha: `0.35f` to `0.0f`).
2. Wrap the central dial in a layered `Box` with the breathing aura behind it.
3. Use `AnimatedContent` for the status text and label with vertical slide + fade transitions.
4. Enhance the Keep Awake toggle button with spring rotation (`0f` to `360f`) and interactive color state.

- [ ] **Step 2: Verify compilation**

Run: `./gradlew :app:compileDevDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit Task 2**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt
git commit -m "feat(ui): add ambient breathing aura and spring physics to hero status visualizer"
```

---

### Task 3: Quick Presets Grid Spring Interactions & Quick Setup Cards (`HomeScreen.kt`)

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt`

**Interfaces:**
- Consumes: `TimeoutOption.DEFAULT_PRESETS`, `uiState.selectedOption`, `viewModel.selectTimeoutOption()`, `viewModel.applyTimeout()`
- Produces: Tactile press-squish (`0.92f`), smooth border and container morphs, distinct infinity styling for "Never", and animated quick setup CTAs.

- [ ] **Step 1: Implement spring touch physics and animated selection indicators for presets**

In `HomeScreen.kt`:
1. Collect `isPressed` state from `MutableInteractionSource` for each preset card and apply spring-based scale animation (`targetValue = if (isCardPressed) 0.92f else 1.0f`).
2. Animate border width, border color, and container color on selection.
3. Provide distinct visual accenting for "Never" (Infinity) card using `Icons.Rounded.AllInclusive`.
4. Refine the Quick Setup card with pill action buttons (`Add QS Tile` & `Add Widget`) with icon tap bounce.

- [ ] **Step 2: Verify compilation and tests**

Run: `./gradlew :app:compileDevDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit Task 3**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt
git commit -m "feat(ui): add spring touch physics to presets grid and refine quick setup actions"
```

---

### Task 4: Settings Screen Groups & Sheet Transitions (`SettingsScreen.kt`)

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/settings/SettingsScreen.kt`

**Interfaces:**
- Consumes: `SettingsViewModel`, `uiState` (theme, language, vibration, tile labels)
- Produces: Polished grouped surface cards, animated bottom sheet pickers, and smooth switch toggles.

- [ ] **Step 1: Refine Settings grouped containers, list item press states, and modal sheets**

In `SettingsScreen.kt`:
1. Refine `SettingsGroupContainer` with 16dp rounded corners, 1dp outline border, and surface container coloring.
2. Add subtle press ripple and item dividers between grouped settings.
3. Enhance `ModalBottomSheet` pickers for Default Timeout, Theme Mode, and Language with smooth selection feedback.

- [ ] **Step 2: Verify compilation**

Run: `./gradlew :app:compileDevDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit Task 4**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/settings/SettingsScreen.kt
git commit -m "feat(ui): polish settings grouped cards, modal bottom sheets, and item interactions"
```

---

### Task 5: Fluid Navigation & Theme Consistency (`MainActivity.kt`)

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/MainActivity.kt`

**Interfaces:**
- Consumes: `NavHost`, `DozeTapDestinations`
- Produces: Smooth horizontal slide + fade transitions between Dashboard and Settings.

- [ ] **Step 1: Refine NavHost enter/exit transitions**

In `MainActivity.kt`:
1. Configure enter/exit transitions for `NavHost`:
   - `enterTransition`: `slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300))`
   - `exitTransition`: `slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))`
   - `popEnterTransition`: `slideInHorizontally(initialOffsetX = { -it / 4 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300))`
   - `popExitTransition`: `slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))`

- [ ] **Step 2: Verify compilation**

Run: `./gradlew :app:compileDevDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit Task 5**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/MainActivity.kt
git commit -m "feat(ui): enhance NavHost screen transitions with fluid slide and fade"
```

---

### Task 6: Full Test Suite & Build Verification

**Files:**
- Test: `app/src/test/java/com/dhruvanbhalara/dozetap/**/*Test.kt`

- [ ] **Step 1: Run unit test suite**

Run: `./gradlew testDevDebugUnitTest`
Expected: All tests PASS

- [ ] **Step 2: Assemble debug build**

Run: `./gradlew assembleDevDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit any remaining refinements**

```bash
git status
# If clean, proceed to final report
```
