package com.plcoding.androidstatemanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.plcoding.androidstatemanagement.counter.rememberCounterStateHolder
import com.plcoding.androidstatemanagement.retain.rememberRetainNavEntryDecorator
import com.plcoding.androidstatemanagement.ui.theme.AndroidStateManagementTheme
import kotlinx.serialization.Serializable

@Serializable
data object CounterRoute : NavKey

@Serializable
data object SecondRoute : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidStateManagementTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavDisplay(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(CounterRoute)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberRetainNavEntryDecorator<NavKey>(),
        ),
        entryProvider = entryProvider {
            entry<CounterRoute> {
                CounterScreen(onOpenSecondScreen = { backStack.add(SecondRoute) })
            }
            entry<SecondRoute> {
                SecondScreen(onBack = { backStack.removeLastOrNull() })
            }
        },
    )
}

@Composable
fun CounterScreen(onOpenSecondScreen: () -> Unit) {
    val holder = rememberCounterStateHolder()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text("count = ${holder.count}", style = MaterialTheme.typography.headlineMedium)
        Text(
            "seconds alive = ${holder.secondsAlive} ",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = holder::increment) { Text("Increment") }
        Button(onClick = holder::decrement) { Text("Decrement") }
        Button(onClick = onOpenSecondScreen) { Text("Open second screen (push Counter down)") }
    }
}

@Composable
fun SecondScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text("Second screen", style = MaterialTheme.typography.titleLarge)
        Text(
            "The Counter screen is now below this on the back stack. Its holder is retained, not cleared.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = onBack) { Text("Back to Counter") }
    }
}
