package javavlsu.kb.esap.esapmobile.core.domain.network

import com.russhwolf.settings.Settings
import com.russhwolf.settings.StorageSettings
import kotlinx.coroutines.flow.StateFlow
import org.koin.dsl.module

class WebNetworkManager : NetworkManager {
    private val settings: Settings by lazy { StorageSettings() }
    private val networkManager by lazy { DefaultNetworkManager(settings) }

    override fun getBaseUrl(): String = networkManager.getBaseUrl()
    override fun setBaseUrl(newBaseUrl: String) = networkManager.setBaseUrl(newBaseUrl)
    override fun getIsDarkMode(): Boolean? = networkManager.getIsDarkMode()
    override fun setIsDarkMode(isDarkMode: Boolean?) = networkManager.setIsDarkMode(isDarkMode)
    override val isDarkModeFlow: StateFlow<Boolean?>
        get() = networkManager.isDarkModeFlow
}

actual val networkManagerModule = module {
    single<NetworkManager> { WebNetworkManager() }
}
