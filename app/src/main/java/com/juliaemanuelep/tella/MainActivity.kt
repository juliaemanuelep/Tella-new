package com.juliaemanuelep.tella

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.juliaemanuelep.tella.navigation.TellaApp
import com.juliaemanuelep.tella.ui.theme.TellaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TellaTheme {
                TellaApp()
            }
        }
    }
}
