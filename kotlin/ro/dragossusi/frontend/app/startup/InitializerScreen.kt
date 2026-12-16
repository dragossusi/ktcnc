package ro.dragossusi.frontend.app.startup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.kodein.di.compose.rememberInstance
import ro.dragossusi.initializer.Initializer

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InitializerScreen(onInitialise: () -> Unit, modifier: Modifier = Modifier) {
    val initializer: Initializer by rememberInstance("app")
    val stepNumber = initializer.currentStepNumber.collectAsState().value
    val stepCount = initializer.stepCount
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        errorMessage = null
        try {
            initializer.initialise()
            delay(500L)
            onInitialise()
        } catch (e: Throwable) {
            errorMessage = e.message ?: e::class.simpleName ?: "Initialisation failed"
        }
    }

    Surface {
        Column(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (errorMessage != null) {
                Text("Initialisation failed", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = { attempt++ }) {
                    Text("Retry")
                }
            } else {
                Text("Initialising", style = MaterialTheme.typography.titleMedium)
                Text("Step $stepNumber/$stepCount")
                CircularWavyProgressIndicator()
            }
        }
    }
}
