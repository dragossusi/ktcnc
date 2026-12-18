package com.mindovercnc.linuxcnc.screen.notifications.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.domain.model.Message
import com.mindovercnc.linuxcnc.screen.notifications.NotificationsComponent

@Composable
fun NotificationsScreen(
    component: NotificationsComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()
    val lastMessage = state.messageList.lastOrNull() ?: return

    Box(modifier = modifier) {
        when (lastMessage.level) {
            Message.Level.ERROR -> {
                AlertDialog(
                    onDismissRequest = component::dismissLastMessage,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    title = { Text("Machine Error") },
                    text = { Text(lastMessage.text) },
                    confirmButton = {
                        TextButton(onClick = component::dismissLastMessage) {
                            Text("Dismiss")
                        }
                    },
                )
            }

            Message.Level.WARNING, Message.Level.INFO -> {
                val isWarning = lastMessage.level == Message.Level.WARNING
                Snackbar(
                    modifier = Modifier.padding(12.dp)
                        .widthIn(max = 420.dp)
                        .align(Alignment.BottomEnd),
                    containerColor =
                        if (isWarning) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor =
                        if (isWarning) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                    action = {
                        TextButton(onClick = component::dismissLastMessage) {
                            Text("Dismiss")
                        }
                    },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(text = lastMessage.text)
                    }
                }
            }

            Message.Level.DEBUG -> Unit
        }
    }
}
