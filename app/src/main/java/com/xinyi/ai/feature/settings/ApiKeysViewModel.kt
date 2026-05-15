package com.xinyi.ai.feature.settings

import androidx.lifecycle.ViewModel
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.storage.SecureKeyStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ApiKeysViewModel @Inject constructor(
    private val keyStore: SecureKeyStore,
) : ViewModel() {

    val configuredKeys: StateFlow<Map<ProviderId, String>> = keyStore.keys

    fun save(provider: ProviderId, value: String) {
        if (value.isBlank()) keyStore.clearKey(provider) else keyStore.setKey(provider, value)
    }

    fun clear(provider: ProviderId) = keyStore.clearKey(provider)
}
