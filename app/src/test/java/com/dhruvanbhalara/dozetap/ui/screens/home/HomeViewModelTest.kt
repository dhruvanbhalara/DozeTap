package com.dhruvanbhalara.dozetap.ui.screens.home

import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.domain.usecase.GetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.SetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.ToggleKeepScreenOnUseCase
import com.dhruvanbhalara.dozetap.fakes.FakePlatformSystemManager
import com.dhruvanbhalara.dozetap.fakes.FakePreferencesRepository
import com.dhruvanbhalara.dozetap.fakes.FakeShizukuRepository
import com.dhruvanbhalara.dozetap.fakes.FakeTimeoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Unit tests for [HomeViewModel]. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createHomeViewModel(
        timeoutRepo: FakeTimeoutRepository,
        prefsRepo: FakePreferencesRepository,
        shizukuRepo: FakeShizukuRepository = FakeShizukuRepository(),
        platformManager: FakePlatformSystemManager = FakePlatformSystemManager()
    ): HomeViewModel {
        return HomeViewModel(
            timeoutRepository = timeoutRepo,
            preferencesRepository = prefsRepo,
            shizukuRepository = shizukuRepo,
            getScreenTimeoutUseCase = GetScreenTimeoutUseCase(timeoutRepo),
            setScreenTimeoutUseCase = SetScreenTimeoutUseCase(timeoutRepo, prefsRepo),
            toggleKeepScreenOnUseCase = ToggleKeepScreenOnUseCase(timeoutRepo, prefsRepo),
            platformSystemManager = platformManager
        )
    }

    /** Verifies that initial uiState properly loads system timeout from repository. */
    @Test
    fun `initial uiState loads current system timeout`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.TWO_MIN)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.TWO_MIN, viewModel.uiState.value.currentSystemTimeout)
        assertEquals(TimeoutOption.TWO_MIN, viewModel.uiState.value.selectedOption)
    }

    /** Verifies that selecting a timeout option updates selectedOption state in uiState. */
    @Test
    fun `selectTimeoutOption updates selected option in uiState`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectTimeoutOption(TimeoutOption.TEN_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.TEN_MIN, viewModel.uiState.value.selectedOption)
    }

    /** Verifies that refreshing state re-queries system permission and timeout. */
    @Test
    fun `refreshState updates write permission status`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canWriteSettings)

        timeoutRepo.canWrite = false
        viewModel.refreshState()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canWriteSettings)
    }

    /** Verifies Shizuku availability updates in uiState when Shizuku repository is present. */
    @Test
    fun `uiState reflects Shizuku running and permission status`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository(isRunning = true, isGranted = false)
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isShizukuRunning)
        assertFalse(viewModel.uiState.value.isShizukuPermissionGranted)
    }

    /** Verifies attempting Shizuku grant when Shizuku service is stopped emits warning toast effect. */
    @Test
    fun `grantPermissionWithShizuku emits toast effect when Shizuku not running`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository(isRunning = false)
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.grantPermissionWithShizuku()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(emittedEffect is HomeUiEffect.ShowToast)
        val toast = emittedEffect as HomeUiEffect.ShowToast
        assertTrue(toast.message.contains("Shizuku is not running"))
    }

    /** Verifies successful Shizuku permission grant updates permission state and emits toast. */
    @Test
    fun `grantPermissionWithShizuku grants write settings when Shizuku permission authorized`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository(isRunning = true, isGranted = true)
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.grantPermissionWithShizuku()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(emittedEffect is HomeUiEffect.ShowToast)
        val toast = emittedEffect as HomeUiEffect.ShowToast
        assertTrue(toast.message.contains("granted via Shizuku"))
    }

    /** Verifies applyTimeout requests write settings permission effect when permission missing. */
    @Test
    fun `applyTimeout emits permission request effect when WRITE_SETTINGS missing`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.applyTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(HomeUiEffect.RequestWriteSettingsPermission, emittedEffect)
    }

    /** Verifies applyTimeout successfully updates system timeout when permission granted. */
    @Test
    fun `applyTimeout updates timeout settings when WRITE_SETTINGS granted`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.FIFTEEN_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectTimeoutOption(TimeoutOption.FIVE_MIN)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.applyTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.FIVE_MIN, timeoutRepo.getCurrentTimeout())
    }

    /** Verifies toggleKeepScreenOn switches to NEVER option when active. */
    @Test
    fun `toggleKeepScreenOn enables keep awake NEVER option`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.FIFTEEN_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleKeepScreenOn()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.NEVER, timeoutRepo.getCurrentTimeout())
        assertTrue(viewModel.uiState.value.isKeepScreenOnActive)
    }

    /** Verifies toggleKeepScreenOn restores previous timeout when already in NEVER mode. */
    @Test
    fun `toggleKeepScreenOn restores previous timeout when currently NEVER`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.FIFTEEN_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleKeepScreenOn()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(TimeoutOption.NEVER, timeoutRepo.getCurrentTimeout())

        viewModel.toggleKeepScreenOn()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(TimeoutOption.FIFTEEN_SEC, timeoutRepo.getCurrentTimeout())
        assertFalse(viewModel.uiState.value.isKeepScreenOnActive)
    }

    /** Verifies restorePreviousTimeout restores previous system timeout option. */
    @Test
    fun `restorePreviousTimeout restores previous option state`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.FIFTEEN_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        timeoutRepo.setTimeout(TimeoutOption.TEN_MIN)
        viewModel.restorePreviousTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.FIFTEEN_SEC, timeoutRepo.getCurrentTimeout())
    }

    /** Verifies onAddTileClicked emits quick settings tile dialog instructions effect. */
    @Test
    fun `onAddTileClicked emits ShowAddTileInstructions effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.onAddTileClicked()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(HomeUiEffect.ShowAddTileInstructions, emittedEffect)
    }

    /** Verifies onAddWidgetClicked emits RequestAddWidget effect. */
    @Test
    fun `onAddWidgetClicked emits RequestAddWidget effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.onAddWidgetClicked()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(HomeUiEffect.RequestAddWidget, emittedEffect)
    }

    /** Verifies grantPermissionWithShizuku auto-updates canWriteSettings to true when granted. */
    @Test
    fun `grantPermissionWithShizuku updates canWriteSettings to true and hides banner`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository(isRunning = true, isGranted = true, shouldGrantSucceed = true)
        shizukuRepo.onGrantAction = { timeoutRepo.canWrite = true }
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canWriteSettings)

        viewModel.grantPermissionWithShizuku()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canWriteSettings)
    }

    /** Verifies selecting timeout preset when write permission is missing emits RequestWriteSettingsPermission effect. */
    @Test
    fun `selectTimeoutOption when write permission missing emits RequestWriteSettingsPermission effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.selectTimeoutOption(TimeoutOption.FIVE_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(HomeUiEffect.RequestWriteSettingsPermission, emittedEffect)
    }

    /** Verifies toggling keep screen on when write permission is missing emits RequestWriteSettingsPermission effect. */
    @Test
    fun `toggleKeepScreenOn when write permission missing emits RequestWriteSettingsPermission effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.toggleKeepScreenOn()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(HomeUiEffect.RequestWriteSettingsPermission, emittedEffect)
    }

    /** Verifies applyTimeout with explicit targetOption applies target immediately and refreshes widgets. */
    @Test
    fun `applyTimeout with explicit target applies specified option and refreshes widgets`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val platformManager = FakePlatformSystemManager()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, platformManager = platformManager)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.applyTimeout(TimeoutOption.ONE_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.ONE_MIN, timeoutRepo.getCurrentTimeout())
        assertEquals(TimeoutOption.ONE_MIN, viewModel.uiState.value.selectedOption)
        assertEquals(1, platformManager.refreshWidgetsCount)
        assertTrue(emittedEffect is HomeUiEffect.ShowToast)
        assertEquals("Screen timeout set to 1 Minute", (emittedEffect as HomeUiEffect.ShowToast).message)
    }

    /** Verifies applyTimeout emits failure toast when repository update fails. */
    @Test
    fun `applyTimeout emits failure toast when repository update fails`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, shouldSetTimeoutSucceed = false)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        val effects = mutableListOf<HomeUiEffect>()
        val job = backgroundScope.launch(testDispatcher) {
            viewModel.uiEffect.collect { effects.add(it) }
        }

        viewModel.applyTimeout(TimeoutOption.TWO_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        job.cancel()
        assertEquals(1, effects.size)
        val effect = effects.firstOrNull()
        assertTrue(effect is HomeUiEffect.ShowToast)
        assertEquals("Failed to change screen timeout", (effect as HomeUiEffect.ShowToast).message)
    }

    /** Verifies restorePreviousTimeout emits info toast when no previous timeout is stored. */
    @Test
    fun `restorePreviousTimeout emits info toast when no previous timeout exists`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        val effects = mutableListOf<HomeUiEffect>()
        val job = backgroundScope.launch(testDispatcher) {
            viewModel.uiEffect.collect { effects.add(it) }
        }

        viewModel.restorePreviousTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        job.cancel()
        assertEquals(1, effects.size)
        val effect = effects.firstOrNull()
        assertTrue(effect is HomeUiEffect.ShowToast)
        assertEquals("No previous timeout to restore", (effect as HomeUiEffect.ShowToast).message)
    }

    /** Verifies restorePreviousTimeout emits RequestWriteSettingsPermission effect when permission is missing. */
    @Test
    fun `restorePreviousTimeout when write permission missing emits RequestWriteSettingsPermission effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.restorePreviousTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(HomeUiEffect.RequestWriteSettingsPermission, emittedEffect)
    }

    /** Verifies restorePreviousTimeout refreshes widgets and emits success toast when previous timeout exists. */
    @Test
    fun `restorePreviousTimeout refreshes widgets and emits success toast`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = true, initialTimeout = TimeoutOption.FIFTEEN_SEC)
        val prefsRepo = FakePreferencesRepository()
        val platformManager = FakePlatformSystemManager()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, platformManager = platformManager)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        timeoutRepo.setTimeout(TimeoutOption.TEN_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.restorePreviousTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.FIFTEEN_SEC, timeoutRepo.getCurrentTimeout())
        assertEquals(TimeoutOption.FIFTEEN_SEC, viewModel.uiState.value.selectedOption)
        assertEquals(1, platformManager.refreshWidgetsCount)
        assertTrue(emittedEffect is HomeUiEffect.ShowToast)
        assertEquals("Restored previous timeout: 15 Seconds", (emittedEffect as HomeUiEffect.ShowToast).message)
    }

    /** Verifies grantPermissionWithShizuku requests permission code 1001 when Shizuku service is running but not granted. */
    @Test
    fun `grantPermissionWithShizuku requests permission when service running but not granted`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository(isRunning = true, isGranted = false)
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        viewModel.grantPermissionWithShizuku()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1001, shizukuRepo.lastRequestedCode)
    }

    /** Verifies grantPermissionWithShizuku emits failure toast when grant operation fails. */
    @Test
    fun `grantPermissionWithShizuku emits failure toast when grant operation fails`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val shizukuRepo = FakeShizukuRepository(isRunning = true, isGranted = true, shouldGrantSucceed = false)
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, shizukuRepo)

        var emittedEffect: HomeUiEffect? = null
        backgroundScope.launch {
            viewModel.uiEffect.collect { emittedEffect = it }
        }

        viewModel.grantPermissionWithShizuku()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(emittedEffect is HomeUiEffect.ShowToast)
        assertEquals("Failed to grant permission via Shizuku", (emittedEffect as HomeUiEffect.ShowToast).message)
    }

    /** Verifies refreshState asynchronously polls and detects permission when granted in settings. */
    @Test
    fun `refreshState polls and detects write settings permission granted asynchronously`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(canWrite = false)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canWriteSettings)

        viewModel.refreshState()
        timeoutRepo.canWrite = true
        testDispatcher.scheduler.advanceTimeBy(150)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canWriteSettings)
    }

    /** Verifies platform manager interaction helper methods delegate correctly. */
    @Test
    fun `platform helper methods delegate to PlatformSystemManager`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val platformManager = FakePlatformSystemManager()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo, platformManager = platformManager)

        assertFalse(platformManager.isAddTileCalled)
        assertTrue(viewModel.requestAddTileNative())
        assertTrue(platformManager.isAddTileCalled)

        assertFalse(platformManager.isAddWidgetCalled)
        assertTrue(viewModel.requestAddWidget())
        assertTrue(platformManager.isAddWidgetCalled)

        val intent = viewModel.getWriteSettingsPermissionIntent()
        org.junit.Assert.assertNotNull(intent)
    }

    /** Verifies uiState updates reactively when preferences change. */
    @Test
    fun `uiState updates reactively when preferences change`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.vibrateOnChange)
        prefsRepo.setVibrateOnChangeEnabled(false)
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.vibrateOnChange)

        prefsRepo.addRecentTimeout(TimeoutOption.TEN_MIN)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.recentTimeouts.contains(TimeoutOption.TEN_MIN))
    }

    /** Verifies uiState updates reactively when system timeout changes externally while in foreground. */
    @Test
    fun `uiState updates reactively when system timeout changes externally while in foreground`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createHomeViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.THIRTY_SEC, viewModel.uiState.value.selectedOption)
        assertEquals(TimeoutOption.THIRTY_SEC, viewModel.uiState.value.currentSystemTimeout)

        viewModel.selectTimeoutOption(TimeoutOption.FIVE_MIN)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(TimeoutOption.FIVE_MIN, viewModel.uiState.value.selectedOption)

        timeoutRepo.setTimeout(TimeoutOption.ONE_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.ONE_MIN, viewModel.uiState.value.currentSystemTimeout)
        assertEquals(TimeoutOption.ONE_MIN, viewModel.uiState.value.selectedOption)
    }
}
