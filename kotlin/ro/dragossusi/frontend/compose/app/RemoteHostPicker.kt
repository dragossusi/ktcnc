package app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RemoteHostPicker(
    onHostPick: (host: String, grpcPort: Int, rpcPort: Int) -> Unit,
    initialHost: String = "localhost",
    initialGrpcPort: Int = 50051,
    initialRpcPort: Int = 8080,
    modifier: Modifier = Modifier,
) {
    val (host, setHost) = remember { mutableStateOf(initialHost) }
    val (grpcPortText, setGrpcPortText) = remember { mutableStateOf(initialGrpcPort.toString()) }
    val (rpcPortText, setRpcPortText) = remember { mutableStateOf(initialRpcPort.toString()) }

    val grpcPort = grpcPortText.toIntOrNull()
    val rpcPort = rpcPortText.toIntOrNull()
    val isValid = host.isNotBlank() && grpcPort != null && rpcPort != null

    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        OutlinedTextField(
            value = host,
            onValueChange = setHost,
            label = { Text("Host") },
            singleLine = true,
        )
        OutlinedTextField(
            value = grpcPortText,
            onValueChange = setGrpcPortText,
            label = { Text("gRPC Port (linuxcnc-grpc)") },
            singleLine = true,
        )
        OutlinedTextField(
            value = rpcPortText,
            onValueChange = setRpcPortText,
            label = { Text("RPC Port (ktcnc-server)") },
            singleLine = true,
        )
        Button(
            onClick = { onHostPick(host.trim(), grpcPort!!, rpcPort!!) },
            enabled = isValid,
        ) {
            Text("Continue")
        }
    }
}
