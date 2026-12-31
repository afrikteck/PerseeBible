package com.afrikteck.perseebible

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.afrikteck.perseebible.ui.BibleApp
import com.afrikteck.perseebible.ui.theme.PerseeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PerseeTheme {
                BibleApp()
            }
        }
    }
}
