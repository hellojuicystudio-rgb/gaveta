// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Acesso a todas as pastas do armazenamento compartilhado, sem root.
 *
 * Android 11+ (API 30+): permissão especial "Acesso a todos os arquivos"
 * ([Manifest.permission.MANAGE_EXTERNAL_STORAGE]), concedida pelo usuário na
 * tela de configurações do sistema — não é uma permissão de runtime comum.
 *
 * Android 10 e abaixo (API <= 29): permissões clássicas de runtime
 * [Manifest.permission.READ_EXTERNAL_STORAGE] e, até a API 28,
 * [Manifest.permission.WRITE_EXTERNAL_STORAGE]. Na API 29 o manifesto declara
 * `requestLegacyExternalStorage` para manter a navegação por caminho.
 */
object AllFilesAccess {
    /** `true` quando o fluxo de concessão é a tela de configurações (API 30+). */
    val usesSettingsScreen: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    /** Permissões de runtime a pedir nas versões antigas; vazio na API 30+. */
    val legacyRuntimePermissions: Array<String>
        get() =
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                    emptyArray()
                }

                Build.VERSION.SDK_INT <= Build.VERSION_CODES.P -> {
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    )
                }

                else -> {
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                }
            }

    // isExternalStorageManager é API 30+; usesSettingsScreen é exatamente essa guarda.
    @SuppressLint("NewApi")
    fun hasAccess(context: Context): Boolean =
        if (usesSettingsScreen) {
            Environment.isExternalStorageManager()
        } else {
            legacyRuntimePermissions.all { permission ->
                ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
            }
        }

    /**
     * Intent para a tela "Acesso a todos os arquivos" já focada neste app.
     * Alguns fabricantes não expõem a tela por app; quem chama deve capturar
     * `ActivityNotFoundException` e tentar [allFilesSettingsIntent].
     * Só chamado quando [usesSettingsScreen] (API 30+).
     */
    @SuppressLint("NewApi")
    fun appSettingsIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        )

    /**
     * Intent genérica com a lista de apps que podem ter acesso total.
     * Só chamado quando [usesSettingsScreen] (API 30+).
     */
    @SuppressLint("NewApi")
    fun allFilesSettingsIntent(): Intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
}
