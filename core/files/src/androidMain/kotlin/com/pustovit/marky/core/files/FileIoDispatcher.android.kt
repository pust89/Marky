package com.pustovit.marky.core.files

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal actual val fileIoDispatcher: CoroutineDispatcher = Dispatchers.IO
