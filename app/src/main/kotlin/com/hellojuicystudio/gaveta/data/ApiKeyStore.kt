// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class ApiKeyProvider(
    val storageKey: String,
    val defaultLabel: String,
    val hintText: String,
) {
    GEMINI(
        storageKey = "gemini",
        defaultLabel = "Gemini (Google AI)",
        hintText = "Chave de acesso do Google AI Studio",
    ),
    OPENAI(
        storageKey = "openai",
        defaultLabel = "OpenAI (ChatGPT)",
        hintText = "Chave de acesso da plataforma OpenAI",
    ),
    OPENROUTER(
        storageKey = "openrouter",
        defaultLabel = "OpenRouter",
        hintText = "Chave de acesso da conta OpenRouter",
    ),
    OTHER(
        storageKey = "other",
        defaultLabel = "Outro",
        hintText = "Provedor personalizado com nome editável",
    ),
}

data class ApiKeySummary(
    val provider: ApiKeyProvider,
    val customName: String = "",
    val isConfigured: Boolean = false,
    val maskedPreview: String? = null,
) {
    val displayName: String
        get() =
            if (provider == ApiKeyProvider.OTHER && customName.isNotBlank()) {
                customName
            } else {
                provider.defaultLabel
            }
}

sealed interface ApiKeyStoreResult<out T> {
    data class Success<T>(
        val data: T,
    ) : ApiKeyStoreResult<T>

    data class Error(
        val message: String,
    ) : ApiKeyStoreResult<Nothing>
}

/**
 * Local encrypted storage for user-supplied API keys.
 * Uses AES-GCM with a key stored in Android Keystore and persists only ciphertext and IV
 * (plus the non-secret custom display name for the "Outro" provider).
 * Never stores plaintext keys, never uses EncryptedSharedPreferences, and never logs key material.
 */
class ApiKeyStore(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun loadSummaries(): ApiKeyStoreResult<List<ApiKeySummary>> =
        withContext(ioDispatcher) {
            var hadCryptoError = false
            val list =
                ApiKeyProvider.entries.map { provider ->
                    val customName =
                        if (provider == ApiKeyProvider.OTHER) {
                            prefs.getString(KEY_OTHER_CUSTOM_NAME, "").orEmpty()
                        } else {
                            ""
                        }
                    val ctB64 = prefs.getString(ciphertextKey(provider), null)
                    val ivB64 = prefs.getString(ivKey(provider), null)
                    if (ctB64.isNullOrEmpty() || ivB64.isNullOrEmpty()) {
                        ApiKeySummary(
                            provider = provider,
                            customName = customName,
                            isConfigured = false,
                            maskedPreview = null,
                        )
                    } else {
                        val masked = decryptToMaskedPreview(ctB64, ivB64)
                        if (masked == null) {
                            hadCryptoError = true
                            ApiKeySummary(
                                provider = provider,
                                customName = customName,
                                isConfigured = true,
                                maskedPreview = MASK_BULLETS,
                            )
                        } else {
                            ApiKeySummary(
                                provider = provider,
                                customName = customName,
                                isConfigured = true,
                                maskedPreview = masked,
                            )
                        }
                    }
                }
            if (hadCryptoError) {
                ApiKeyStoreResult.Error(GENERIC_CRYPTO_ERROR)
            } else {
                ApiKeyStoreResult.Success(list)
            }
        }

    suspend fun saveKey(
        provider: ApiKeyProvider,
        rawKey: String,
        customName: String = "",
    ): ApiKeyStoreResult<List<ApiKeySummary>> =
        withContext(ioDispatcher) {
            val trimmed = rawKey.trim()
            if (trimmed.isEmpty()) {
                return@withContext ApiKeyStoreResult.Error("Informe uma chave válida antes de salvar.")
            }

            val encrypted =
                encrypt(trimmed)
                    ?: return@withContext ApiKeyStoreResult.Error(GENERIC_CRYPTO_ERROR)

            val editor =
                prefs
                    .edit()
                    .putString(ciphertextKey(provider), encrypted.ciphertextBase64)
                    .putString(ivKey(provider), encrypted.ivBase64)
            if (provider == ApiKeyProvider.OTHER) {
                editor.putString(KEY_OTHER_CUSTOM_NAME, customName.trim())
            }
            val committed = editor.commit()
            if (!committed) {
                return@withContext ApiKeyStoreResult.Error(GENERIC_CRYPTO_ERROR)
            }
            loadSummariesInternal()
        }

    suspend fun deleteKey(provider: ApiKeyProvider): ApiKeyStoreResult<List<ApiKeySummary>> =
        withContext(ioDispatcher) {
            val editor =
                prefs
                    .edit()
                    .remove(ciphertextKey(provider))
                    .remove(ivKey(provider))
            if (provider == ApiKeyProvider.OTHER) {
                editor.remove(KEY_OTHER_CUSTOM_NAME)
            }
            val committed = editor.commit()
            if (!committed) {
                return@withContext ApiKeyStoreResult.Error(GENERIC_CRYPTO_ERROR)
            }
            loadSummariesInternal()
        }

    private fun loadSummariesInternal(): ApiKeyStoreResult<List<ApiKeySummary>> {
        val list =
            ApiKeyProvider.entries.map { provider ->
                val customName =
                    if (provider == ApiKeyProvider.OTHER) {
                        prefs.getString(KEY_OTHER_CUSTOM_NAME, "").orEmpty()
                    } else {
                        ""
                    }
                val ctB64 = prefs.getString(ciphertextKey(provider), null)
                val ivB64 = prefs.getString(ivKey(provider), null)
                if (ctB64.isNullOrEmpty() || ivB64.isNullOrEmpty()) {
                    ApiKeySummary(
                        provider = provider,
                        customName = customName,
                        isConfigured = false,
                        maskedPreview = null,
                    )
                } else {
                    val masked = decryptToMaskedPreview(ctB64, ivB64) ?: MASK_BULLETS
                    ApiKeySummary(
                        provider = provider,
                        customName = customName,
                        isConfigured = true,
                        maskedPreview = masked,
                    )
                }
            }
        return ApiKeyStoreResult.Success(list)
    }

    private fun encrypt(plaintext: String): EncryptedPayload? {
        val plaintextBytes = plaintext.toByteArray(StandardCharsets.UTF_8)
        return try {
            val secretKey = getOrCreateSecretKey() ?: return null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv ?: return null
            val ciphertext = cipher.doFinal(plaintextBytes)
            EncryptedPayload(
                ciphertextBase64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP),
                ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP),
            )
        } catch (_: Throwable) {
            null
        } finally {
            plaintextBytes.fill(0)
        }
    }

    private fun decryptToMaskedPreview(
        ciphertextBase64: String,
        ivBase64: String,
    ): String? {
        var decryptedBytes: ByteArray? = null
        var decryptedChars: CharArray? = null
        return try {
            val secretKey = getExistingSecretKey() ?: return null
            val ciphertext = Base64.decode(ciphertextBase64, Base64.NO_WRAP)
            val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            decryptedBytes = cipher.doFinal(ciphertext)
            val decoded = String(decryptedBytes, StandardCharsets.UTF_8)
            decryptedChars = decoded.toCharArray()
            val length = decryptedChars.size
            if (length > 4) {
                MASK_BULLETS + String(decryptedChars, length - 4, 4)
            } else {
                MASK_BULLETS
            }
        } catch (_: Throwable) {
            null
        } finally {
            decryptedBytes?.fill(0)
            decryptedChars?.fill('\u0000')
        }
    }

    private fun getExistingSecretKey(): SecretKey? =
        try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        } catch (_: Throwable) {
            null
        }

    private fun getOrCreateSecretKey(): SecretKey? =
        try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
            if (existing != null) {
                existing
            } else {
                val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                val spec =
                    KeyGenParameterSpec
                        .Builder(
                            KEYSTORE_ALIAS,
                            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                        ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(AES_KEY_SIZE_BITS)
                        .setRandomizedEncryptionRequired(true)
                        .build()
                generator.init(spec)
                generator.generateKey()
            }
        } catch (_: Throwable) {
            null
        }

    private fun ciphertextKey(provider: ApiKeyProvider): String = "${provider.storageKey}_ct"

    private fun ivKey(provider: ApiKeyProvider): String = "${provider.storageKey}_iv"

    private data class EncryptedPayload(
        val ciphertextBase64: String,
        val ivBase64: String,
    )

    companion object {
        const val PREFS_NAME = "gaveta_api_keys_secure"
        private const val KEY_OTHER_CUSTOM_NAME = "other_custom_name"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEYSTORE_ALIAS = "gaveta_api_keys_aes_gcm_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val AES_KEY_SIZE_BITS = 256
        private const val MASK_BULLETS = "••••••••"
        private const val GENERIC_CRYPTO_ERROR =
            "Não foi possível acessar o armazenamento protegido deste aparelho. Nenhuma chave foi salva em texto aberto."
    }
}
