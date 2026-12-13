package id.chiroot.android

import id.chiroot.android.core.model.AdminAccessState
import id.chiroot.android.core.model.PlayerMode
import id.chiroot.android.core.model.SessionState
import id.chiroot.android.core.model.ThemeMode
import id.chiroot.android.core.model.UserPreferences
import id.chiroot.android.core.session.AdminAccessRepository
import id.chiroot.android.core.session.SessionRepository
import id.chiroot.android.core.settings.SettingsRepository
import id.chiroot.android.feature.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(UserPreferences())

        override val preferences: Flow<UserPreferences> = state

        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }

        override suspend fun setPlayerMode(mode: PlayerMode) {
            state.value = state.value.copy(
                playback = state.value.playback.copy(playerMode = mode),
            )
        }

        override suspend fun setCoverArtInPlayer(enabled: Boolean) {
            state.value = state.value.copy(
                playback = state.value.playback.copy(coverArtInPlayer = enabled),
            )
        }

        override suspend fun setAutoPlay(enabled: Boolean) {
            state.value = state.value.copy(
                playback = state.value.playback.copy(autoPlay = enabled),
            )
        }

        override suspend fun setDisablePreloader(disabled: Boolean) {
            state.value = state.value.copy(
                playback = state.value.playback.copy(disablePreloader = disabled),
            )
        }
    }

    private class FakeSessionRepository : SessionRepository {
        override val sessionState = MutableStateFlow<SessionState>(SessionState.SignedOut)
    }

    private class FakeAdminAccessRepository : AdminAccessRepository {
        override val adminAccess =
            MutableStateFlow<AdminAccessState>(AdminAccessState.Unknown)
    }

    private fun createViewModel(): SettingsViewModel = SettingsViewModel(
        sessionRepository = FakeSessionRepository(),
        adminAccessRepository = FakeAdminAccessRepository(),
        settingsRepository = FakeSettingsRepository(),
    )

    @Test
    fun themeChange_updatesUiState() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        // stateIn(WhileSubscribed) only emits while collected; subscribe first.
        val collectJob = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.onThemeModeChange(ThemeMode.Light)
        advanceUntilIdle()

        assertEquals(ThemeMode.Light, viewModel.uiState.value.preferences.themeMode)
        collectJob.cancel()
    }

    @Test
    fun playerModeChange_updatesUiState() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val collectJob = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.onPlayerModeChange(PlayerMode.Gramophone)
        advanceUntilIdle()

        assertEquals(
            PlayerMode.Gramophone,
            viewModel.uiState.value.preferences.playback.playerMode,
        )
        collectJob.cancel()
    }

    @Test
    fun playbackToggles_updateUiState() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val collectJob = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.onCoverArtInPlayerChange(false)
        viewModel.onAutoPlayChange(false)
        viewModel.onDisablePreloaderChange(true)
        advanceUntilIdle()

        val playback = viewModel.uiState.value.preferences.playback
        assertEquals(false, playback.coverArtInPlayer)
        assertEquals(false, playback.autoPlay)
        assertEquals(true, playback.disablePreloader)
        collectJob.cancel()
    }

    @Test
    fun defaultState_isSignedOutWithUnknownAdmin() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        assertEquals(SessionState.SignedOut, viewModel.uiState.value.sessionState)
        assertEquals(AdminAccessState.Unknown, viewModel.uiState.value.adminAccess)
        assertEquals(ThemeMode.Dark, viewModel.uiState.value.preferences.themeMode)
    }
}
