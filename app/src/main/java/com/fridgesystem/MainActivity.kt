package com.fridgesystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.fridgesystem.navigation.AppNavGraph
import com.fridgesystem.data.sync.InventorySyncPreferences
import com.fridgesystem.ui.common.LanguageManager
import com.fridgesystem.ui.common.ProvideAppStrings
import com.fridgesystem.ui.theme.FridgeSystemTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageManager.initialize(this)
        InventorySyncPreferences.initialize(this)
        enableEdgeToEdge()
        setContent {
            val language by LanguageManager.language.collectAsState()
            FridgeSystemTheme {
                ProvideAppStrings(language = language) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        AppNavGraph(navController = rememberNavController())
                    }
                }
            }
        }
    }
}
