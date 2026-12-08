package com.pustovit.marky.feature.tasks.presentation

import com.pustovit.marky.feature.tasks.domain.LocalDates
import com.pustovit.marky.feature.tasks.presentation.day.DayViewModel
import com.pustovit.marky.feature.tasks.presentation.daylist.DayListViewModel
import com.pustovit.marky.feature.tasks.presentation.task.TaskClock
import com.pustovit.marky.feature.tasks.presentation.task.TaskIds
import com.pustovit.marky.feature.tasks.presentation.task.TaskViewModel
import kotlin.time.Clock
import kotlin.uuid.Uuid
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tasksPresentationModule = module {
    singleOf(::SystemLocalDates) { bind<LocalDates>() }
    single<TaskClock> { TaskClock { Clock.System.now().toEpochMilliseconds() } }
    single<TaskIds> { TaskIds { Uuid.random().toString() } }
    viewModelOf(::DayListViewModel)
    viewModelOf(::DayViewModel)
    viewModelOf(::TaskViewModel)
}
