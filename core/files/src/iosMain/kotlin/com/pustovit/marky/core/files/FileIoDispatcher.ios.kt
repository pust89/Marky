package com.pustovit.marky.core.files

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal actual val fileIoDispatcher: CoroutineDispatcher = Dispatchers.Default
