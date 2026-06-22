package com.plcoding.androidstatemanagement.counter

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.plcoding.androidstatemanagement.retain.RetainedStateHolder
import com.plcoding.androidstatemanagement.retain.retainRetainedStateHolder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class CounterStateHolder(
    initialCount: Int
) : RetainedStateHolder() {

    var count by mutableIntStateOf(initialCount)
        private set

    var secondsAlive by mutableIntStateOf(0)
        private set

    init {
        stateHolderScope.launch {
            while (true) {
                delay(1_000.milliseconds)
                secondsAlive++
            }
        }
    }

    fun increment() { count++ }
    fun decrement() { count-- }

    override fun onCleared() {
        println("CounterStateHolder retired (onCleared) at count=$count")
    }

    companion object {
        const val KEY_COUNT = "count"
    }
}

@Composable
fun rememberCounterStateHolder(): CounterStateHolder = retainRetainedStateHolder(
    key = "counter",
    save = { holder -> Bundle().apply { putInt(CounterStateHolder.KEY_COUNT, holder.count) } },
    create = { restored ->
        CounterStateHolder(initialCount = restored?.getInt(CounterStateHolder.KEY_COUNT) ?: 0)
    },
)
