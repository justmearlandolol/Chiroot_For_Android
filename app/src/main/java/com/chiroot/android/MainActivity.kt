package com.chiroot.android

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.chiroot.android.feature.shell.ChirootApp
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.theme.ChirootColors
import com.chiroot.android.ui.theme.ChirootTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Android's "Remove animations" accessibility setting sets the animator scale
        // to 0. The whole app reads this so skeletons and the recap render statically.
        val reduceMotion = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
        setContent {
            ChirootTheme {
                CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ChirootColors.Black),
                        color = ChirootColors.Black
                    ) {
                        ChirootApp()
                    }
                }
            }
        }
    }
}
