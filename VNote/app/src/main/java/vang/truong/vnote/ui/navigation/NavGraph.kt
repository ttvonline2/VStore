package vang.truong.vnote.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import vang.truong.vnote.ui.editor.NoteEditorScreen
import vang.truong.vnote.ui.notelist.NoteListScreen
import vang.truong.vnote.ui.settings.SettingsScreen
import vang.truong.vnote.ui.tags.TagsScreen
import vang.truong.vnote.ui.trash.TrashScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.NOTE_LIST) {

        composable(Routes.NOTE_LIST) {
            NoteListScreen(
                onNoteClick = { noteId -> navController.navigate(Routes.noteEditor(noteId)) },
                onCreateNote = { navController.navigate(Routes.noteEditor()) },
                onNavigateToTrash = { navController.navigate(Routes.TRASH) },
                onNavigateToTags = { navController.navigate(Routes.TAGS) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(
            route = Routes.NOTE_EDITOR,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) {
            NoteEditorScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TRASH) {
            TrashScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TAGS) {
            TagsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
