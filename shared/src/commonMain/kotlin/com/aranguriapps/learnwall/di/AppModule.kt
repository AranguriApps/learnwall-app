package com.aranguriapps.learnwall.di

import com.aranguriapps.learnwall.BuildKonfig
import com.aranguriapps.learnwall.data.local.AppPreferences
import com.aranguriapps.learnwall.data.remote.createLearnWallSupabaseClient
import com.aranguriapps.learnwall.data.repository.AuthRepositoryImpl
import com.aranguriapps.learnwall.data.repository.EntryRepositoryImpl
import com.aranguriapps.learnwall.data.repository.FeedRepositoryImpl
import com.aranguriapps.learnwall.data.repository.FollowRepositoryImpl
import com.aranguriapps.learnwall.data.repository.PeopleRepositoryImpl
import com.aranguriapps.learnwall.data.repository.ProfileRepositoryImpl
import com.aranguriapps.learnwall.data.repository.ReviewRepositoryImpl
import com.aranguriapps.learnwall.data.repository.StatsRepositoryImpl
import com.aranguriapps.learnwall.data.repository.StudyGuideRepositoryImpl
import com.aranguriapps.learnwall.data.repository.SubjectRepositoryImpl
import com.aranguriapps.learnwall.domain.recall.RecallQueueLoader
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.FeedRepository
import com.aranguriapps.learnwall.domain.repository.FollowRepository
import com.aranguriapps.learnwall.domain.repository.PeopleRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.ReviewRepository
import com.aranguriapps.learnwall.domain.repository.StatsRepository
import com.aranguriapps.learnwall.domain.repository.StudyGuideRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.ui.screens.auth.AuthViewModel
import com.aranguriapps.learnwall.ui.screens.auth.DemoCredentials
import com.aranguriapps.learnwall.ui.screens.compendium.CompendiumViewModel
import com.aranguriapps.learnwall.ui.screens.entry.NewEntryViewModel
import com.aranguriapps.learnwall.ui.screens.feed.FeedViewModel
import com.aranguriapps.learnwall.ui.screens.onboarding.CreateProfileViewModel
import com.aranguriapps.learnwall.ui.screens.onboarding.FirstSubjectViewModel
import com.aranguriapps.learnwall.ui.screens.profile.ProfileViewModel
import com.aranguriapps.learnwall.ui.screens.ranking.RankingViewModel
import com.aranguriapps.learnwall.ui.screens.recall.RecallViewModel
import com.aranguriapps.learnwall.ui.screens.search.SearchViewModel
import com.aranguriapps.learnwall.ui.screens.settings.SettingsViewModel
import com.aranguriapps.learnwall.ui.screens.splash.SplashViewModel
import com.aranguriapps.learnwall.ui.screens.studyguide.StudyGuideViewModel
import com.aranguriapps.learnwall.ui.screens.subject.SubjectViewModel
import com.aranguriapps.learnwall.ui.screens.today.TodayViewModel
import com.russhwolf.settings.Settings
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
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
        singleOf(::EntryRepositoryImpl) bind EntryRepository::class
        singleOf(::StatsRepositoryImpl) bind StatsRepository::class
        singleOf(::ReviewRepositoryImpl) bind ReviewRepository::class
        singleOf(::FeedRepositoryImpl) bind FeedRepository::class
        singleOf(::FollowRepositoryImpl) bind FollowRepository::class
        singleOf(::PeopleRepositoryImpl) bind PeopleRepository::class
        singleOf(::StudyGuideRepositoryImpl) bind StudyGuideRepository::class
        single { AppPreferences(Settings()) }
        factoryOf(::RecallQueueLoader)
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
        viewModelOf(::SettingsViewModel)
        viewModelOf(::NewEntryViewModel)
        viewModel { TodayViewModel(get(), get(), get(), get(), get()) }
        viewModel { RecallViewModel(get(), get(), get(), get()) }
        viewModelOf(::FeedViewModel)
        viewModelOf(::SearchViewModel)
        viewModelOf(::RankingViewModel)
        viewModel { params -> SubjectViewModel(params.get(), get(), get(), get(), get()) }
        viewModel { params -> CompendiumViewModel(params.get(), get(), get()) }
        viewModel { params -> StudyGuideViewModel(params.get(), get(), get(), get()) }
        viewModel { params -> ProfileViewModel(params.getOrNull(), get(), get(), get(), get(), get(), get()) }
    }

val appModules: List<Module> = listOf(dataModule, viewModelModule)
