package com.aranguriapps.learnwall.di

import com.aranguriapps.learnwall.BuildKonfig
import com.aranguriapps.learnwall.data.remote.createLearnWallSupabaseClient
import com.aranguriapps.learnwall.data.repository.AuthRepositoryImpl
import com.aranguriapps.learnwall.data.repository.ProfileRepositoryImpl
import com.aranguriapps.learnwall.data.repository.SubjectRepositoryImpl
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.ui.screens.auth.AuthViewModel
import com.aranguriapps.learnwall.ui.screens.auth.DemoCredentials
import com.aranguriapps.learnwall.ui.screens.home.HomeViewModel
import com.aranguriapps.learnwall.ui.screens.onboarding.CreateProfileViewModel
import com.aranguriapps.learnwall.ui.screens.onboarding.FirstSubjectViewModel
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
        singleOf(::SubjectRepositoryImpl) bind SubjectRepository::class
    }

private val viewModelModule =
    module {
        viewModelOf(::SplashViewModel)
        viewModel { params ->
            AuthViewModel(
                isSignUp = params.get(),
                authRepository = get(),
                demoCredentials = DemoCredentials(BuildKonfig.DEMO_EMAIL, BuildKonfig.DEMO_PASSWORD),
            )
        }
        viewModel { CreateProfileViewModel(profileRepository = get()) }
        viewModelOf(::FirstSubjectViewModel)
        viewModelOf(::HomeViewModel)
    }

val appModules: List<Module> = listOf(dataModule, viewModelModule)
