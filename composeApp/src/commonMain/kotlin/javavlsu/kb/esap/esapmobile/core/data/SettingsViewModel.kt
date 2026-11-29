package javavlsu.kb.esap.esapmobile.core.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import javavlsu.kb.esap.esapmobile.core.domain.network.NetworkManager
import javavlsu.kb.esap.esapmobile.core.util.IoDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val networkManager: NetworkManager
): ViewModel() {
    val baseUrl = MutableStateFlow<String?>(null)
    val isDarkMode = networkManager.isDarkModeFlow

    init {
        viewModelScope.launch {
            val url = withContext(IoDispatcher) { networkManager.getBaseUrl() }
            baseUrl.value = url
        }
    }

    fun setBaseUrl(newBaseUrl: String) {
        viewModelScope.launch(IoDispatcher) {
            networkManager.setBaseUrl(newBaseUrl)
        }
    }

    fun setIsDarkMode(dark: Boolean?) {
        viewModelScope.launch(IoDispatcher) {
            networkManager.setIsDarkMode(dark)
        }
    }
}