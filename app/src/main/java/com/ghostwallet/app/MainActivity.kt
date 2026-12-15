package com.ghostwallet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ghostwallet.app.navigation.GhostWalletNavHost
import com.ghostwallet.app.ui.theme.GhostBackground
import com.ghostwallet.app.ui.theme.GhostWalletTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GhostWalletTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = GhostBackground
                ) {
                    GhostWalletNavHost()
                }
            }
        }
    }
}
