package com.pustovit.marky

import com.pustovit.marky.core.data.coreDataModule
import com.pustovit.marky.core.database.databaseModule
import com.pustovit.marky.feature.notes.data.note.notesDataModule
import com.pustovit.marky.feature.notes.presentation.notesPresentationModule
import com.pustovit.marky.feature.search.data.searchDataModule
import com.pustovit.marky.feature.search.presentation.searchPresentationModule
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
        )
    }
}
