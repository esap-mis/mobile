package javavlsu.kb.esap.esapmobile.core.domain.network

import com.russhwolf.settings.Settings
import com.russhwolf.settings.StorageSettings
import org.koin.dsl.module

class WebTokenManager : TokenManager {
    private val settings: Settings by lazy { StorageSettings() }
    private val tokenManager by lazy { DefaultTokenManager(settings) }

    override fun getToken(): String? = tokenManager.getToken()
    override suspend fun saveToken(token: String) = tokenManager.saveToken(token)
    override suspend fun deleteToken() = tokenManager.deleteToken()
    override fun getRefreshToken(): String? = tokenManager.getRefreshToken()
    override suspend fun saveRefreshToken(token: String) = tokenManager.saveRefreshToken(token)
    override suspend fun deleteRefreshToken() = tokenManager.deleteRefreshToken()
    override fun getRoles(): String? = tokenManager.getRoles()
    override suspend fun saveRoles(roles: String) = tokenManager.saveRoles(roles)
    override suspend fun deleteRoles() = tokenManager.deleteRoles()
}

actual val tokenManagerModule = module {
    single<TokenManager> { WebTokenManager() }
}
