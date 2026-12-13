package id.chiroot.android.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.chiroot.android.core.model.AdminAccessState
import id.chiroot.android.core.model.PlayerMode
import id.chiroot.android.core.model.SessionState
import id.chiroot.android.core.model.ThemeMode
import id.chiroot.android.core.model.UserPreferences
import id.chiroot.android.core.session.AdminAccessRepository
import id.chiroot.android.core.session.SessionRepository
import id.chiroot.android.core.settings.SettingsRepository
import id.chiroot.android.di.AppGraph
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val sessionState: SessionState = SessionState.SignedOut,
    val adminAccess: AdminAccessState = AdminAccessState.Unknown,
    val preferences: UserPreferences = UserPreferences(),
)

/**
 * Settings state holder. Preferences are persisted locally via DataStore.
 * Session/admin state is read-only here: this phase has no real auth, so
 * logout / switch-account actions remain placeholder UI in the screen layer.
 */
class SettingsViewModel(
    sessionRepository: SessionRepository,
    adminAccessRepository: AdminAccessRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        sessionRepository.sessionState,
        adminAccessRepository.adminAccess,
        settingsRepository.preferences,
    ) { sessionState, adminAccess, preferences ->
        SettingsUiState(
            sessionState = sessionState,
            adminAccess = adminAccess,
            preferences = preferences,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onPlayerModeChange(mode: PlayerMode) {
        viewModelScope.launch { settingsRepository.setPlayerMode(mode) }
    }

    fun onCoverArtInPlayerChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCoverArtInPlayer(enabled) }
    }

    fun onAutoPlayChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoPlay(enabled) }
    }

    fun onDisablePreloaderChange(disabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDisablePreloader(disabled) }
    }

    companion object {
        fun factory(graph: AppGraph): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: androidx.lifecycle.ViewModelProvider.CreationExtras,
                ): T {
                    return SettingsViewModel(
                        sessionRepository = graph.sessionRepository,
                        adminAccessRepository = graph.adminAccessRepository,
                        settingsRepository = graph.settingsRepository,
                    ) as T
                }
            }
    }
}
