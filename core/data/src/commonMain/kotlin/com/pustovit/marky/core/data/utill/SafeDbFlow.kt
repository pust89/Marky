package com.pustovit.marky.core.data.utill

import androidx.sqlite.SQLiteException
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

inline fun <T> safeDbFlow(crossinline block: () -> Flow<T>): Flow<Result<T, DataError.Local>> {
    return flow {
        emitAll(block.invoke())
    }
        .map<T, Result<T, DataError.Local>> {
            Result.Success(it)
        }
        .catch { error ->
            if (error is CancellationException) throw error
            val result: Result<T, DataError.Local> = if (error is SQLiteException) {
                Result.Error(sqliteErrorToDataError(error.message))
            } else {
                Result.Error(DataError.Local.UNKNOWN)
            }
            this.emit(result)
        }
}