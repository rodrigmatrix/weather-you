package com.rodrigmatrix.weatheryou.core.viewmodel

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ViewModelBaseTest {

    private data class CounterState(val count: Int = 0) : ViewState
    private sealed interface CounterEffect : ViewEffect {
        data class Ping(val id: Int) : CounterEffect
    }

    private class TestViewModel : ViewModel<CounterState, CounterEffect>(CounterState()) {
        fun increment() = setState { it.copy(count = it.count + 1) }
        fun emitEffect(id: Int) = setEffect { CounterEffect.Ping(id) }
    }

    @Test
    fun `buffers effects emitted before collection without silently dropping them`() = runBlocking {
        val vm = TestViewModel()
        vm.emitEffect(1)
        vm.emitEffect(2)
        vm.emitEffect(3)

        vm.viewEffect.test {
            assertEquals(CounterEffect.Ping(1), awaitItem())
            assertEquals(CounterEffect.Ping(2), awaitItem())
            assertEquals(CounterEffect.Ping(3), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `concurrent setState calls are atomic and do not lose updates`() = runBlocking {
        val vm = TestViewModel()
        val jobs = (1..200).map {
            async(Dispatchers.Default) {
                vm.increment()
            }
        }
        jobs.awaitAll()
        assertEquals(200, vm.viewState.value.count)
    }
}
