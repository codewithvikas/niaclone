package com.example.common.result

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

sealed interface NiaCloneResult<out T> {
    data class Success<out T>(val data: T) : NiaCloneResult<T>
    data class Error(val message: String, val cause: Throwable) : NiaCloneResult<Nothing>
    data object Loading : NiaCloneResult<Nothing>
}

fun <T> Flow<T>.asResult(): Flow<NiaCloneResult<T>> =
    map<T, NiaCloneResult<T>> {
        NiaCloneResult.Success(data = it)
    }
        .onStart {
            emit(NiaCloneResult.Loading)
        }
        .catch {
            emit((NiaCloneResult.Error(message = it.message ?: "Unknow Error", cause = it)))
        }