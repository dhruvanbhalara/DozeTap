# Color System, UI, Widget & Tile Visual Overhaul Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Elevate DozeTap's visual identity, color ramps, surface hierarchy, Glance AppWidget, and Quick Settings Tile into a flagship, high-contrast, WCAG AA/AAA compliant experience with expressive animations and fluid micro-interactions.

**Architecture:** Refined Material 3 semantic color tokens with Emerald Aurora palette across Light, Dark (Obsidian Slate-Teal), and AMOLED (#000000) modes. Smooth 300ms animated color state transitions, dual-layer ambient aura glows, spring-physics preset chips, native vector glyph Glance widgets, and pixel-perfect Quick Settings tile canvas rendering.

**Tech Stack:** Jetpack Compose, Material 3, Glance AppWidget, Android TileService, Coroutines, StateFlow, Hilt, JUnit 4, Robolectric / Compose UI Testing.

## Global Constraints

- Android API Floor: `minSdk = 26` (Android 8.0 Oreo), `targetSdk = 34` (Android 14).
- Theme Support: Follow System (Monet Dynamic Color on Android 12+), Light, Dark, and AMOLED Black.
- Accessibility: 100% WCAG 2.1 AA (≥ 4.5:1 for body text, ≥ 3.0:1 for large text/icons) across all themes.
- No third-party animation or UI library dependencies outside established AndroidX / Jetpack Compose libraries.

---

### Task 1: Color System & Semantic Palette Refinement

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/theme/Color.kt`
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/theme/DozeTapSemanticColors.kt`
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/theme/Theme.kt`
- Create: `app/src/test/java/com/dhruvanbhalara/dozetap/ui/theme/ColorThemeTest.kt`

**Interfaces:**
- Produces: `LightColorScheme`, `DarkColorScheme`, `AmoledColorScheme`, `DozeTapSemanticColors`, `LocalDozeTapSemanticColors`, `DozeTapTheme`.

- [ ] **Step 1: Write unit tests for color tokens and semantic colors**

```kotlin
// app/src/test/java/com/dhruvanbhalara/dozetap/ui/theme/ColorThemeTest.kt
package com.dhruvanbhalara.dozetap.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ColorThemeTest {

    @Test
    fun lightThemeColors_areDefinedWithHighContrast() {
        assertEquals(Color(0xFF059669), LightPrimary)
        assertEquals(Color(0xFFFFFFFF), LightOnPrimary)
        assertEquals(Color(0xFFF8FAFC), LightBackground)
        assertEquals(Color(0xFFFFFFFF), LightSurface)
    }

    @Test
    fun darkThemeColors_areDefinedWithEmeraldAuroraRamp() {
        assertEquals(Color(0xFF34D399), DarkPrimary)
        assertEquals(Color(0xFF022C22), DarkOnPrimary)
        assertEquals(Color(0xFF0B1512), DarkBackground)
        assertEquals(Color(0xFF142420), DarkSurface)
    }

    @Test
    fun amoledThemeColors_usePitchBlackBackground() {
        assertEquals(Color(0xFF000000), AmoledBackground)
        assertEquals(Color(0xFF0E1714), AmoledSurface)
        assertEquals(Color(0xFF34D399), DarkPrimary)
    }

    @Test
    fun semanticColors_mapCorrectlyAcrossThemes() {
        val lightSemantic = LightSemanticColors
        val darkSemantic = DarkSemanticColors
        val amoledSemantic = AmoledSemanticColors

        assertNotNull(lightSemantic.activeKeepScreenOn)
        assertNotNull(darkSemantic.activeKeepScreenOn)
        assertNotNull(amoledSemantic.activeKeepScreenOn)
        assertEquals(Color(0xFF0284C7), lightSemantic.activeKeepScreenOn)
        assertEquals(Color(0xFF38BDF8), darkSemantic.activeKeepScreenOn)
    }
}
```

- [ ] **Step 2: Run test to verify it fails or validates current definitions**

Run: `./gradlew test --tests "com.dhruvanbhalara.dozetap.ui.theme.ColorThemeTest"`

- [ ] **Step 3: Update `Color.kt`, `DozeTapSemanticColors.kt`, and `Theme.kt` with refined token ramps**

Update `Color.kt` to ensure complete Emerald Aurora tonal ramps:
- Light: Primary `#059669`, OnPrimary `#FFFFFF`, PrimaryContainer `#D1FAE5`, Background `#F8FAFC`, Surface `#FFFFFF`, SurfaceContainer `#FFFFFF`, Outline `#CBD5E1`.
- Dark: Primary `#34D399`, OnPrimary `#022C22`, PrimaryContainer `#064E3B`, Background `#0B1512`, Surface `#142420`, SurfaceContainer `#142420`, Outline `#2D4D44`.
- AMOLED: Background `#000000`, Surface `#0E1714`, SurfaceContainer `#0E1714`, SurfaceContainerLow `#070D0B`, Outline `#28463E`.
- Semantic: `activeKeepScreenOn` = `#0284C7` (Light) / `#38BDF8` (Dark/AMOLED), `warning` = `#D97706` / `#FBBF24`, `success` = `#059669` / `#34D399`.

- [ ] **Step 4: Run unit tests to verify they pass**

Run: `./gradlew test --tests "com.dhruvanbhalara.dozetap.ui.theme.ColorThemeTest"`
Expected: PASS

- [ ] **Step 5: Commit color system refinement**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/theme/Color.kt \
        app/src/main/java/com/dhruvanbhalara/dozetap/ui/theme/DozeTapSemanticColors.kt \
        app/src/main/java/com/dhruvanbhalara/dozetap/ui/theme/Theme.kt \
        app/src/test/java/com/dhruvanbhalara/dozetap/ui/theme/ColorThemeTest.kt
git commit -m "feat(ui): refine Emerald Aurora color ramps and semantic tokens"
```

---

### Task 2: Vector Drawables & Visual Asset Creation

**Files:**
- Create: `app/src/main/res/drawable/ic_timer.xml`
- Create: `app/src/main/res/drawable/ic_sync.xml`
- Create: `app/src/main/res/drawable/ic_keep_awake.xml`
- Create: `app/src/main/res/drawable/ic_infinity.xml`

**Interfaces:**
- Produces: Vector drawable resources for Glance widgets and notification/status views.

- [ ] **Step 1: Create crisp vector drawables for Timer, Sync, Keep Awake, and Infinity**

```xml
<!-- app/src/main/res/drawable/ic_timer.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M15,1H9v2h6V1zM11,14h2V8h-2V14zM19.03,7.39l1.42,-1.42c-0.45,-0.51 -0.9,-0.97 -1.41,-1.41L17.62,6.0c-1.55,-1.26 -3.5,-2 -5.62,-2C6.48,4 2,8.48 2,14c0,5.52 4.48,10 10,10s10,-4.48 10,-10C22,11.51 20.84,9.22 19.03,7.39zM12,22c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8s8,3.58 8,8S16.42,22 12,22z"/>
</vector>
```

```xml
<!-- app/src/main/res/drawable/ic_sync.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,4V1L8,5l4,4V6c3.31,0 6,2.69 6,6c0,1.01 -0.25,1.97 -0.7,2.8l1.46,1.46C19.54,15.03 20,13.57 20,12c0,-4.42 -3.58,-8 -8,-8zM12,18c-3.31,0 -6,-2.69 -6,-6c0,-1.01 0.25,-1.97 0.7,-2.8L5.24,7.74C4.46,8.97 4,10.43 4,12c0,4.42 3.58,8 8,8v3l4,-4l-4,-4V18z"/>
</vector>
```

```xml
<!-- app/src/main/res/drawable/ic_keep_awake.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,3H4v10c0,2.21 1.79,4 4,4h6c2.21,0 4,-1.79 4,-4v-3h2c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zm0,5h-2V5h2v3zM4,19h16v2H4z"/>
</vector>
```

```xml
<!-- app/src/main/res/drawable/ic_infinity.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M18.6,6.62c-1.44,0 -2.8,0.56 -3.77,1.53L12,10.98l-2.83,-2.83C8.2,7.18 6.84,6.62 5.4,6.62C2.42,6.62 0,9.04 0,12.02c0,2.98 2.42,5.4 5.4,5.4c1.44,0 2.8,-0.56 3.77,-1.53L12,13.06l2.83,2.83c0.97,0.97 2.33,1.53 3.77,1.53c2.98,0 5.4,-2.42 5.4,-5.4C24,9.04 21.58,6.62 18.6,6.62zM5.4,15.42c-1.87,0 -3.4,-1.53 -3.4,-3.4s1.53,-3.4 3.4,-3.4c0.91,0 1.77,0.36 2.41,1l2.42,2.4l-2.42,2.4C7.17,15.06 6.31,15.42 5.4,15.42zM18.6,15.42c-0.91,0 -1.77,-0.36 -2.41,-1l-2.42,-2.4l2.42,-2.4c0.64,-0.64 1.5,-1 2.41,-1c1.87,0 3.4,1.53 3.4,3.4S20.47,15.42 18.6,15.42z"/>
</vector>
```

- [ ] **Step 2: Build resources to verify XML validity**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit vector drawables**

```bash
git add app/src/main/res/drawable/ic_timer.xml \
        app/src/main/res/drawable/ic_sync.xml \
        app/src/main/res/drawable/ic_keep_awake.xml \
        app/src/main/res/drawable/ic_infinity.xml
git commit -m "feat(ui): add crisp vector drawables for widgets and status icons"
```

---

### Task 3: Quick Settings Tile Canvas & Infinity Icon Rendering Overhaul

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/service/DozeTapTileService.kt`
- Create: `app/src/test/java/com/dhruvanbhalara/dozetap/service/DozeTapTileServiceTest.kt`

**Interfaces:**
- Produces: `createTileTextIcon(context: Context, labelText: String): Icon`, `requestDozeTapTileUpdate(context: Context)`.

- [ ] **Step 1: Write unit test for Tile Icon generator**

```kotlin
// app/src/test/java/com/dhruvanbhalara/dozetap/service/DozeTapTileServiceTest.kt
package com.dhruvanbhalara.dozetap.service

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DozeTapTileServiceTest {

    @Test
    fun createTileTextIcon_generatesValidIconForPresetAndInfinity() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val icon15s = createTileTextIcon(context, "15s")
        val iconInfinity = createTileTextIcon(context, "Never")

        assertNotNull(icon15s)
        assertNotNull(iconInfinity)
    }
}
```

- [ ] **Step 2: Run test to verify it executes with Robolectric**

Run: `./gradlew test --tests "com.dhruvanbhalara.dozetap.service.DozeTapTileServiceTest"`

- [ ] **Step 3: Update `DozeTapTileService.kt` with anti-aliasing, font metric centering, and dynamic subtitles**

Implement refined canvas drawing in `createTileTextIcon`:
- Antialiasing flags (`Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG`).
- Mathematical vertical centering `(size / 2f) - ((fontMetrics.descent + fontMetrics.ascent) / 2f)`.
- Dynamic subtitle assignment on Android 10+ (`tile.subtitle = current.displayLabel`).
- Active tile state `Tile.STATE_ACTIVE`.

- [ ] **Step 4: Run unit test to verify it passes**

Run: `./gradlew test --tests "com.dhruvanbhalara.dozetap.service.DozeTapTileServiceTest"`
Expected: PASS

- [ ] **Step 5: Commit tile service enhancements**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/service/DozeTapTileService.kt \
        app/src/test/java/com/dhruvanbhalara/dozetap/service/DozeTapTileServiceTest.kt
git commit -m "feat(tile): enhance Quick Settings tile canvas rendering and font centering"
```

---

### Task 4: Glance AppWidget UI & Color Palette Overhaul

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidget.kt`
- Create: `app/src/test/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidgetTest.kt`

**Interfaces:**
- Produces: `DozeTapGlanceWidget`, `SmallWidgetLayout`, `MediumWidgetLayout`, `LargeWidgetLayout`, `ExtraLargeWidgetLayout`.

- [ ] **Step 1: Write unit tests for Glance widget entry point and configuration**

```kotlin
// app/src/test/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidgetTest.kt
package com.dhruvanbhalara.dozetap.widget

import org.junit.Assert.assertNotNull
import org.junit.Test

class DozeTapGlanceWidgetTest {

    @Test
    fun widget_instantiatesCorrectly() {
        val widget = DozeTapGlanceWidget()
        assertNotNull(widget.sizeMode)
    }
}
```

- [ ] **Step 2: Update `DozeTapGlanceWidget.kt` with vector drawables and refined tonal styling**

Replace emojis with native `Image(provider = ImageProvider(R.drawable.*))` and refine layout geometry:
- **Small (1x1)**: `Image(provider = ImageProvider(R.drawable.ic_timer))` with prominent bold label.
- **Medium (2x1)**: Status typography + circular action button with `Image(provider = ImageProvider(R.drawable.ic_sync))`.
- **Large (4x1)**: Active preset highlighting with `primary` container + keep-awake toggle with `Image(provider = ImageProvider(R.drawable.ic_keep_awake))`.
- **Extra Large (4x4)**: Complete preset grid with clean header and rounded pill buttons.

- [ ] **Step 3: Run tests and assemble debug build**

Run: `./gradlew test --tests "com.dhruvanbhalara.dozetap.widget.DozeTapGlanceWidgetTest"`
Expected: PASS

- [ ] **Step 4: Commit Glance widget overhaul**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidget.kt \
        app/src/test/java/com/dhruvanbhalara/dozetap/widget/DozeTapGlanceWidgetTest.kt
git commit -m "feat(widget): overhaul Glance widget with native vector drawables and M3 tonal surfaces"
```

---

### Task 5: HomeScreen Hero Status Card, Breathing Aura & Preset Chips Polish

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt`
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/components/PermissionBanner.kt`
- Modify: `app/src/androidTest/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreenTest.kt`

**Interfaces:**
- Produces: `HomeScreen(viewModel: HomeViewModel, onNavigateToSettings: () -> Unit)`

- [ ] **Step 1: Update `HomeScreen.kt` with dual-layer breathing aura, spring micro-interactions, and status glow**

- Ambient breathing aura:
  - Cyan-Jade glow (`#38BDF8` / `activeKeepScreenOn`) when Keep-Screen-On is active.
  - Emerald glow (`#34D399` / `primary`) when standard timeout is active.
- Preset Chips:
  - Spring scale compression on press (`0.95f` scale factor).
  - Selected state with `PrimaryContainer` + 1.5dp `Primary` outline.
- Permission Banner:
  - Elevated warning card with crisp contrast and haptic tactile buttons.

- [ ] **Step 2: Run unit and compile checks**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit HomeScreen visual overhaul**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/home/HomeScreen.kt \
        app/src/main/java/com/dhruvanbhalara/dozetap/ui/components/PermissionBanner.kt
git commit -m "feat(ui): refine HomeScreen hero status card, breathing aura, and preset chips"
```

---

### Task 6: SettingsScreen, Grouped Cards, & Theme Picker Polish

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/settings/SettingsScreen.kt`
- Modify: `app/src/androidTest/java/com/dhruvanbhalara/dozetap/ui/screens/settings/SettingsScreenTest.kt`

**Interfaces:**
- Produces: `SettingsScreen(viewModel: SettingsViewModel, onNavigateBack: () -> Unit)`

- [ ] **Step 1: Update `SettingsScreen.kt` with sectioned surface cards and visual theme picker**

- Grouped surface cards:
  - Wrap sections (*Quick Settings Tile*, *Appearance & Theme*, *Behavior & Haptics*, *About & System*) in `SurfaceContainerLow` with 16dp rounded corners and subtle dividers.
  - Icon container badges with 40x40dp rounded squares (`RoundedCornerShape(12.dp)`).
- Theme Bottom Sheet:
  - Interactive radio cards for *Follow System*, *Light Theme*, *Dark Theme*, and *AMOLED Pitch Black*.

- [ ] **Step 2: Run unit and compile checks**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit SettingsScreen visual polish**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/ui/screens/settings/SettingsScreen.kt
git commit -m "feat(ui): polish SettingsScreen grouped cards and interactive theme modal bottom sheet"
```

---

### Task 7: NavHost Transitions & End-to-End Build & Test Verification

**Files:**
- Modify: `app/src/main/java/com/dhruvanbhalara/dozetap/MainActivity.kt`

- [ ] **Step 1: Verify NavHost fluid screen transitions and system bar styling**

Ensure `MainActivity.kt` handles edge-to-edge transparent system bars and fluid 300ms slide/fade screen transitions.

- [ ] **Step 2: Run full test suite and debug build verification**

Run: `./gradlew test assembleDebug`
Expected: BUILD SUCCESSFUL & ALL TESTS PASS

- [ ] **Step 3: Commit final integration verification**

```bash
git add app/src/main/java/com/dhruvanbhalara/dozetap/MainActivity.kt
git commit -m "feat(ui): verify end-to-end screen transitions and theme styling"
```
