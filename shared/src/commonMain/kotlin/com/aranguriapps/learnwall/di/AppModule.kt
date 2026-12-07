package com.aranguriapps.learnwall.di

import com.aranguriapps.learnwall.data.remote.createLearnWallSupabaseClient
import com.aranguriapps.learnwall.data.repository.AuthRepositoryImpl
import com.aranguriapps.learnwall.data.repository.ProfileRepositoryImpl
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.ui.screens.auth.AuthViewModel
import com.aranguriapps.learnwall.ui.screens.home.HomeViewModel
import com.aranguriapps.learnwall.ui.screens.onboarding.CreateProfileViewModel
import com.aranguriapps.learnwall.ui.screens.splash.SplashViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

private val dataModule =
    module {
        single { createLearnWallSupabaseClient() }
        singleOf(::AuthRepositoryImpl) bind AuthRepository::class
        singleOf(::ProfileRepositoryImpl) bind ProfileRepository::class
    }

private val viewModelModule =
    module {
        viewModelOf(::SplashViewModel)
        viewModel { params -> AuthViewModel(isSignUp = params.get(), authRepository = get()) }
        viewModel { CreateProfileViewModel(profileRepository = get()) }
        viewModelOf(::HomeViewModel)
    }

val appModules: List<Module> = listOf(dataModule, viewModelModule)
