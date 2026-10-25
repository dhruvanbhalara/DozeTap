package com.dhruvanbhalara.dozetap.ui.screens.tile

import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.domain.usecase.GetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.SetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.fakes.FakePlatformSystemManager
import com.dhruvanbhalara.dozetap.fakes.FakePreferencesRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Unit tests for [TilePresetViewModel]. */
@OptIn(ExperimentalCoroutinesApi::class)
class TilePresetViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        timeoutRepo: FakeTimeoutRepository,
        prefsRepo: FakePreferencesRepository,
        platformManager: FakePlatformSystemManager = FakePlatformSystemManager()
    ): TilePresetViewModel {
        return TilePresetViewModel(
            getScreenTimeoutUseCase = GetScreenTimeoutUseCase(timeoutRepo),
            setScreenTimeoutUseCase = SetScreenTimeoutUseCase(timeoutRepo, prefsRepo),
            preferencesRepository = prefsRepo,
            platformSystemManager = platformManager
        )
    }

    @Test
    fun `initial uiState contains current timeout, all presets, and user preferences`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.ONE_MIN)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.ONE_MIN, viewModel.uiState.value.currentTimeout)
        assertEquals(TimeoutOption.DEFAULT_PRESETS, viewModel.uiState.value.presets)
        assertEquals(8, viewModel.uiState.value.presets.size)
        assertTrue(viewModel.uiState.value.vibrateOnChange)
    }

    @Test
    fun `selectPreset applies timeout, updates tile and widgets, and emits Dismiss effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val platformManager = FakePlatformSystemManager()
        val viewModel = createViewModel(timeoutRepo, prefsRepo, platformManager)

        val effects = mutableListOf<TilePresetUiEffect>()
        backgroundScope.launch { viewModel.uiEffect.collect { effects.add(it) } }

        viewModel.selectPreset(TimeoutOption.FIVE_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.FIVE_MIN, timeoutRepo.getCurrentTimeout())
        assertEquals(1, platformManager.requestTileStateUpdateCount)
        assertEquals(1, platformManager.refreshWidgetsCount)
        assertEquals(listOf(TilePresetUiEffect.Dismiss), effects)
    }

    @Test
    fun `openFullApp emits OpenFullApp effect`() = runTest {
        val timeoutRepo = FakeTimeoutRepository()
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createViewModel(timeoutRepo, prefsRepo)

        val effects = mutableListOf<TilePresetUiEffect>()
        backgroundScope.launch { viewModel.uiEffect.collect { effects.add(it) } }

        viewModel.openFullApp()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(TilePresetUiEffect.OpenFullApp), effects)
    }

    @Test
    fun `dismiss emits Dismiss effect without changing timeout`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createViewModel(timeoutRepo, prefsRepo)

        val effects = mutableListOf<TilePresetUiEffect>()
        backgroundScope.launch { viewModel.uiEffect.collect { effects.add(it) } }

        viewModel.dismiss()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(TilePresetUiEffect.Dismiss), effects)
        assertEquals(TimeoutOption.THIRTY_SEC, timeoutRepo.getCurrentTimeout())
    }

    @Test
    fun `uiState updates reactively when system timeout changes externally`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.THIRTY_SEC)
        val prefsRepo = FakePreferencesRepository()
        val viewModel = createViewModel(timeoutRepo, prefsRepo)

        backgroundScope.launch { viewModel.uiState.collect {} }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.THIRTY_SEC, viewModel.uiState.value.currentTimeout)

        timeoutRepo.setTimeout(TimeoutOption.TEN_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimeoutOption.TEN_MIN, viewModel.uiState.value.currentTimeout)
    }

    @Test
    fun `selectPreset still emits Dismiss when timeout setting write fails`() = runTest {
        val timeoutRepo = FakeTimeoutRepository(initialTimeout = TimeoutOption.THIRTY_SEC, shouldSetTimeoutSucceed = false)
        val prefsRepo = FakePreferencesRepository()
        val platformManager = FakePlatformSystemManager()
        val viewModel = createViewModel(timeoutRepo, prefsRepo, platformManager)

        val effects = mutableListOf<TilePresetUiEffect>()
        backgroundScope.launch { viewModel.uiEffect.collect { effects.add(it) } }

        viewModel.selectPreset(TimeoutOption.TWO_MIN)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, platformManager.requestTileStateUpdateCount)
        assertEquals(0, platformManager.refreshWidgetsCount)
        assertEquals(listOf(TilePresetUiEffect.Dismiss), effects)
    }
}
