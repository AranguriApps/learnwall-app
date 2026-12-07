package com.aranguriapps.learnwall.di

import com.aranguriapps.learnwall.data.remote.createLearnWallSupabaseClient
import com.aranguriapps.learnwall.data.repository.AuthRepositoryImpl
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private val dataModule =
    module {
        single { createLearnWallSupabaseClient() }
        singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    }

private val viewModelModule = module { }

val appModules: List<Module> = listOf(dataModule, viewModelModule)
