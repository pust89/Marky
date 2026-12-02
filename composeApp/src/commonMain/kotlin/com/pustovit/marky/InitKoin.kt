package com.pustovit.marky

import com.pustovit.marky.core.database.databaseModule
import com.pustovit.marky.feature.notes.data.notesDataModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            databaseModule,
            notesDataModule,
        )
    }
}
