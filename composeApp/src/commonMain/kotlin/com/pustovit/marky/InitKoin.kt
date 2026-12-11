package com.pustovit.marky

import com.pustovit.marky.core.data.coreDataModule
import com.pustovit.marky.core.database.databaseModule
import com.pustovit.marky.feature.notes.data.notesDataModule
import com.pustovit.marky.feature.notes.presentation.notesPresentationModule
import com.pustovit.marky.feature.search.data.searchDataModule
import com.pustovit.marky.feature.search.presentation.searchPresentationModule
import com.pustovit.marky.feature.tasks.data.tasksDataModule
import com.pustovit.marky.feature.tasks.presentation.tasksPresentationModule
import com.pustovit.marky.feature.pinlock.data.pinDataModule
import com.pustovit.marky.feature.pinlock.presentation.pinPresentationModule
import com.pustovit.marky.feature.settings.settingsModule
import com.pustovit.marky.feature.weather.presentation.weatherPresentationModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            databaseModule,
            coreDataModule,
            notesDataModule,
            notesPresentationModule,
            searchDataModule,
            searchPresentationModule,
            tasksDataModule,
            tasksPresentationModule,
            weatherPresentationModule,
            pinDataModule,
            pinPresentationModule,
            settingsModule,
        )
    }
}
