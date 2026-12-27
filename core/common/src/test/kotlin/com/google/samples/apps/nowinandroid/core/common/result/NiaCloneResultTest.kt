package com.google.samples.apps.nowinandroid.core.common.result

import app.cash.turbine.test
import com.example.common.result.NiaCloneResult
import com.example.common.result.asResult
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class NiaCloneResultTest {

    @Test
    fun `verify result with error`() = runTest {
        flow {
            emit(1)
            throw Exception("Failed to emit")
        }.asResult().test {
            assertEquals(NiaCloneResult.Loading, awaitItem())
            assertEquals(NiaCloneResult.Success(1), awaitItem())
            assertEquals("Failed to emit", (awaitItem() as NiaCloneResult.Error).message)
            awaitComplete()
        }
    }

}