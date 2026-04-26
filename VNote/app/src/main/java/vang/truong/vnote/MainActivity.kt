package vang.truong.vnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import vang.truong.vnote.ui.navigation.NavGraph
import vang.truong.vnote.ui.theme.VNoteTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VNoteTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
