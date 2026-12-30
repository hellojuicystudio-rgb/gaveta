// SPDX-License-Identifier: GPL-3.0-only

package com.hellojuicystudio.gaveta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GavetaTheme {
                GavetaHomeScreen()
            }
        }
    }
}
