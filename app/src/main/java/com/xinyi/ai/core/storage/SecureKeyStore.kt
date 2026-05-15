package com.xinyi.ai.core.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.xinyi.ai.core.ai.ProviderId
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 使用 AES-256-GCM 加密存储用户 API Key。底层是 `EncryptedSharedPreferences`，
 * 主密钥托管在 Android Keystore (StrongBox 优先)，绕过文件抓取攻击。
 *
 * Key 命名规范：`provider_<ProviderId.name>`，便于扩展更多厂商。
 */
@Singleton
class SecureKeyStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val _changes = MutableStateFlow(snapshot())
    val keys: StateFlow<Map<ProviderId, String>> = _changes.asStateFlow()

    fun getKey(provider: ProviderId): String? =
        prefs.getString(prefKey(provider), null)?.takeIf { it.isNotBlank() }

    fun setKey(provider: ProviderId, value: String) {
        prefs.edit().putString(prefKey(provider), value.trim()).apply()
        _changes.value = snapshot()
    }

    fun clearKey(provider: ProviderId) {
        prefs.edit().remove(prefKey(provider)).apply()
        _changes.value = snapshot()
    }

    fun hasKey(provider: ProviderId): Boolean = !getKey(provider).isNullOrBlank()

    private fun prefKey(provider: ProviderId) = "provider_${provider.name}"

    private fun snapshot(): Map<ProviderId, String> = buildMap {
        ProviderId.entries.forEach { p ->
            getKey(p)?.let { put(p, it) }
        }
    }

    companion object {
        const val FILE_NAME = "xinyi_secure_keys"
    }
}
