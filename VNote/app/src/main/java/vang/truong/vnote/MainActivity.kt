package vang.truong.vnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import vang.truong.vnote.data.sync.SyncManager
import vang.truong.vnote.ui.navigation.NavGraph
import vang.truong.vnote.ui.theme.VNoteTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var syncManager: SyncManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VNoteTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
        // Trigger sync on launch (P6-05: not forced — only syncs if signed in and online)
        lifecycleScope.launch {
            syncManager.sync(this@MainActivity)
        }
    }
}
