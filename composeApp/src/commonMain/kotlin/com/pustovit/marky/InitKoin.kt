package com.pustovit.marky

import com.pustovit.marky.core.data.coreDataModule
import com.pustovit.marky.core.database.databaseModule
import com.pustovit.marky.feature.notes.data.notesDataModule
import com.pustovit.marky.feature.notes.presentation.notesPresentationModule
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
        )
    }
}
