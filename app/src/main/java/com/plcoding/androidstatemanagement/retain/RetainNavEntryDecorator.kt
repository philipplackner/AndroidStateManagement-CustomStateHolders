package com.plcoding.androidstatemanagement.retain

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.RetainedValuesStoreRegistry
import androidx.compose.runtime.retain.retainRetainedValuesStoreRegistry
import androidx.navigation3.runtime.NavEntryDecorator

/**
 * A Navigation 3 [NavEntryDecorator] that ties [androidx.compose.runtime.retain.retain] (and any
 * [RetainedStateHolder]) to the lifetime of a back stack entry.
 *
 * This is the piece that turns the generic "retain a value" primitive into a real `ViewModelStore`
 * per back stack entry:
 *
 * - It holds a single [RetainedValuesStoreRegistry] that itself survives configuration changes
 *   (via [retainRetainedValuesStoreRegistry]). Think of it as the `ViewModelStore` *owner*.
 * - For every visible entry it installs a **child store keyed by the entry's `contentKey`**, so any
 *   `retain { }` inside that entry resolves into a store unique to that entry. When the entry is
 *   merely pushed down the back stack (not composed), its child store — and therefore its retained
 *   holders — stays alive in the registry.
 * - When an entry is **popped**, [NavEntryDecorator.onPop] fires and we [RetainedValuesStoreRegistry.clearChild]
 *   for that key. That retires the entry's retained values, triggering [RetainedStateHolder.onCleared].
 *
 * Add it to [androidx.navigation3.ui.NavDisplay]'s `entryDecorators`, typically together with
 * `rememberSaveableStateHolderNavEntryDecorator()` (which scopes `rememberSaveable` per entry for
 * process-death restoration).
 */
@Composable
fun <T : Any> rememberRetainNavEntryDecorator(): NavEntryDecorator<T> {
    val registry = retainRetainedValuesStoreRegistry()
    return remember(registry) {
        NavEntryDecorator(
            onPop = { contentKey -> registry.clearChild(contentKey) },
            decorate = { entry ->
                registry.LocalRetainedValuesStoreProvider(entry.contentKey) {
                    entry.Content()
                }
            },
        )
    }
}
