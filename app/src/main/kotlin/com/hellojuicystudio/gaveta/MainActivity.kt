// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.hellojuicystudio.gaveta.data.DefaultFilePreviewLoader
import com.hellojuicystudio.gaveta.data.DefaultStorageRepository
import com.hellojuicystudio.gaveta.data.GitHubReleaseRepository
import com.hellojuicystudio.gaveta.ui.GavetaApp
import com.hellojuicystudio.gaveta.ui.GavetaViewModel
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {
    private val viewModel: GavetaViewModel by viewModels {
        GavetaViewModel.Factory(
            storageRepository = DefaultStorageRepository(applicationContext, Dispatchers.IO),
            releaseRepository = GitHubReleaseRepository(Dispatchers.IO),
            previewLoader = DefaultFilePreviewLoader(applicationContext, Dispatchers.IO),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            GavetaApp(viewModel = viewModel)
        }
    }
}
