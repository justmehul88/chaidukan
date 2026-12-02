package com.chaidukan.stock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.chaidukan.stock.allitems.AllItemsScreen
import com.chaidukan.stock.history.HistoryScreen
import com.chaidukan.stock.home.HomeScreen
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chaidukan.stock.data.SettingsRepository
import com.chaidukan.stock.setting.SettingScreen
import com.chaidukan.stock.ui.BottomBar
import com.chaidukan.stock.ui.LocalStrings
import com.chaidukan.stock.ui.stringsFor
import com.chaidukan.stock.ui.ChaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ChaiTheme { App() } }
    }
}

@Composable
fun App() {
    val context = LocalContext.current
    val settings by remember { SettingsRepository.get(context) }.settings.collectAsStateWithLifecycle()
    val strings = stringsFor(settings.appLanguage)
    var tab by rememberSaveable { mutableIntStateOf(0) }
    CompositionLocalProvider(LocalStrings provides strings) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = { BottomBar(selected = tab, onSelect = { tab = it }) },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (tab) {
                    0 -> HomeScreen()
                    1 -> AllItemsScreen()
                    2 -> HistoryScreen()
                    else -> SettingScreen()
                }
            }
        }
    }
}
