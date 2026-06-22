package com.plcoding.androidstatemanagement.retain

import androidx.compose.runtime.retain.RetainObserver
import androidx.compose.runtime.retain.retain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Base class for a state holder that behaves like a `ViewModel` without *being* one.
 *
 * It is meant to be created inside a [retain] block (see [retainRetainedStateHolder]). Because
 * it implements [RetainObserver], the Compose runtime drives its lifecycle:
 *
 * - The instance is created once and **retained** across configuration changes (rotation) and
 *   across a screen being pushed down the back stack — it is the same live object, with its
 *   [stateHolderScope] and any running coroutines still alive.
 * - When the owning back stack entry is permanently removed (popped), the retained value is
 *   *retired*: [onRetired] fires, [stateHolderScope] is cancelled, and [onCleared] is invoked. This is the
 *   exact analogue of `ViewModel.onCleared()`.
 *
 * What this base class deliberately does NOT handle is **process death** — retained values live in
 * memory only, so they are gone when the OS kills the process. Restoring across process death is a
 * separate, serialization-based concern handled by [retainRetainedStateHolder]'s `save`/`create`
 * hooks (backed by `rememberSaveable`).
 *
 * Never hold a `Context`, `Activity`, or `View` here — a retained value outlives Activity
 * recreation and would leak it.
 */
abstract class RetainedStateHolder : RetainObserver {

    val stateHolderScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    protected open fun onCleared() = Unit

    final override fun onRetired() {
        stateHolderScope.cancel()
        onCleared()
    }

    override fun onUnused() {
        stateHolderScope.cancel()
    }

    override fun onRetained() = Unit
    override fun onEnteredComposition() = Unit
    override fun onExitedComposition() = Unit
}
