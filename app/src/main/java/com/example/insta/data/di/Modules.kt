package com.example.insta.data.di


import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.insta.common.ImageUtils
import com.example.insta.data.repositoryImpl.AuthRepositoryImpl
import com.example.insta.data.repositoryImpl.PostRepositoryImpl
import com.example.insta.data.repositoryImpl.StoryRepositoryImpl
import com.example.insta.data.repositoryImpl.UserPreferencesManager
import com.example.insta.data.repositoryImpl.UserRepositoryImpl
import com.example.insta.domain.AuthRepository
import com.example.insta.domain.PostRepository
import com.example.insta.domain.StoryRepository
import com.example.insta.domain.UserRepository
import com.example.insta.presentation.screen.viewModel.AuthViewModel
import com.example.insta.presentation.screen.viewModel.ChatViewModel
import com.example.insta.presentation.screen.viewModel.PostViewModel
import com.example.insta.presentation.screen.viewModel.StoryViewModel
import com.example.insta.presentation.screen.viewModel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module


private const val USER_PREFERENCES = "user_pre"
val appModule = module {
    single {
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler(produceNewData = { emptyPreferences() }),
            migrations = listOf(SharedPreferencesMigration(get(), USER_PREFERENCES)),
            scope = CoroutineScope(Dispatchers.IO), // Changed to IO for file ops
            produceFile = { get<Context>().preferencesDataStoreFile(USER_PREFERENCES) }
        )
    }
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { UserPreferencesManager(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<PostRepository> { PostRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    single<StoryRepository> { StoryRepositoryImpl(get()) }

    viewModel { AuthViewModel(get(), get()) }

    viewModel { ChatViewModel(get(), get()) }
    viewModel { PostViewModel(get()) }
    viewModel { UserViewModel(get()) }
    viewModel { StoryViewModel(get()) }
}




