package com.example.insta


import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.example.insta.presentation.screen.scr.LoginScreen
import com.example.insta.presentation.screen.scr.MainScreen
import com.example.insta.presentation.screen.scr.SignUpScreen
import com.example.insta.presentation.screen.scr.SplashScreen
import com.example.insta.presentation.screen.viewModel.AuthViewModel
import com.example.insta.presentation.theme.InstaTheme
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InstaTheme {
                App()
            }
        }
    }
}


sealed interface Routes {
    @Serializable
    data object Home : Routes

    @Serializable
    data object Search : Routes

    @Serializable
    data object Login : Routes

    @Serializable
    data object SignUp : Routes

    @Serializable
    data object Splash : Routes

    @Serializable
    data class Profile(val userId: String? = null) : Routes

    @Serializable
    data object AddPost : Routes

    @Serializable
    data object EditProfile : Routes

    @Serializable
    data object Notification : Routes

    @Serializable
    data object Main : Routes

    @Serializable
    data object Reels : Routes

    @Serializable
    data class Followers(val userId: String) : Routes

    @Serializable
    data object Following : Routes

    @Serializable
    data class Comments(val postId: String) : Routes

    @Serializable
    data object Setting: Routes

    @Serializable
    data object SendMessage : Routes
    @Serializable
    data class Chat(val userId: String) : Routes

    @Serializable
    data object AddStory: Routes

    @Serializable
    data class StoryDetail(val storyId: String) : Routes

//    @Serializable
//    data class ImageCrop(val uri: String) : Routes
}


@Composable
fun App() {
    val backStack = remember { mutableStateListOf<Any>(Routes.Splash) }
    val authViewModel: AuthViewModel = koinViewModel()
    NavDisplay(
        backStack = backStack,
        transitionSpec = { // Define custom transitions for screen changes
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        },
        entryDecorators = listOf(
            rememberSceneSetupNavEntryDecorator(),
            rememberSavedStateNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = {
            if (backStack.size > 1) backStack.removeAt(
                backStack.lastIndex
            )
        },
        entryProvider = { key ->
            when (key) {

                is Routes.Splash -> NavEntry(key) {
                    SplashScreen(
                        viewModel = authViewModel,
                        onNavigateToLogin = { backStack.add(Routes.Login) },
                        onNavigateToMain = { backStack.add(Routes.Main) }
                    )
                }

                is Routes.Login -> NavEntry(key) {
                    LoginScreen(
                        viewModel = authViewModel,
                        onNavigateToMain = { backStack.add(Routes.Main) },
                        onNavigateToSignUp = { backStack.add(Routes.SignUp) }
                    )
                }

                is Routes.SignUp -> NavEntry(key) {
                    SignUpScreen(
                        viewModel = authViewModel,
                        onNavigateToLogin = { backStack.add(Routes.Login) }
                    )
                }


                is Routes.Main -> NavEntry(key) {
                    MainScreen(backStack)
                }

                else -> NavEntry(key) { Text(text = "${key.javaClass.simpleName}") }
            }
        }
    )
}





