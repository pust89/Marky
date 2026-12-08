package com.pustovit.marky.feature.tasks.data

import com.pustovit.marky.feature.tasks.domain.TaskRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val tasksDataModule = module {
    singleOf(::TaskRepositoryImpl) { bind<TaskRepository>() }
}
