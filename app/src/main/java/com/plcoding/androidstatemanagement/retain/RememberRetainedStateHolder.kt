package com.plcoding.androidstatemanagement.retain

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry

/**
 * Creates a [RetainedStateHolder] that survives **all three** state-loss events, with no `ViewModel`:
 *
 * 1. **Configuration change (rotation)** — handled by [retain]: the live object is kept in the
 *    surrounding [androidx.compose.runtime.retain.RetainedValuesStore].
 * 2. **Back stack movement** — when this holder is created under a per-entry retained store (see
 *    [rememberRetainNavEntryDecorator]), pushing another screen on top keeps this one's holder alive;
 *    popping this entry retires it ([RetainedStateHolder.onCleared]).
 * 3. **Process death** — handled by the [LocalSaveableStateRegistry]: [save] is registered as a
 *    *provider* that the system calls synchronously during `onSaveInstanceState`, and [create] rebuilds
 *    a holder from the restored [Bundle] when the in-memory one is gone.
 *
 * The persistence is **pull-based**, exactly like `SavedStateHandle`: at save time the registry calls
 * [save] and reads the holder's *current* state. There is no asynchronous mirror that could lag behind
 * the real value or race with the save, and it does not depend on a coroutine/effect still running.
 *
 * Note: anything that mutates state *after* `onSaveInstanceState` (e.g. a background coroutine running
 * while the app is stopped) cannot be captured here — that is a property of `savedInstanceState`, not
 * of this wrapper. Such state belongs in durable storage (DataStore/Room).
 *
 * @param key stable key for this holder within the surrounding save registry (unique per back stack
 *   entry). Needed because we talk to the registry directly instead of relying on call-site position.
 * @param save read the holder's persistable state into a [Bundle]. Called synchronously at save time.
 * @param create build the holder, seeding it from [restored] state, or from scratch when `null`.
 */
@Composable
inline fun <reified T : RetainedStateHolder> retainRetainedStateHolder(
    key: String,
    crossinline save: (holder: T) -> Bundle,
    crossinline create: (restored: Bundle?) -> T,
): T {
    val registry = LocalSaveableStateRegistry.current

    val holder = retain { create(registry?.consumeRestored(key) as? Bundle) }

    DisposableEffect(registry, key, holder) {
        val entry = registry?.registerProvider(key) {
            // Runs at process death
            save(holder)
        }
        onDispose { entry?.unregister() }
    }

    return holder
}
