package net.reacollege.reacheckin.presentation.list

import android.icu.util.Calendar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import net.reacollege.reacheckin.presentation.components.BackgroundImage
import net.reacollege.reacheckin.presentation.components.UserCard

/**
 * Displays a list of users with their check-in status for a specific location and room.
 *
 * The screen provides real-time updates via WebSocket and includes pull-to-refresh functionality.
 * It automatically refreshes the user list daily at 8:30 AM and detects connection loss with
 * manual reconnection options. When the connection is restored after being lost, it automatically
 * refreshes the data.
 *
 * Key features:
 * - Displays users filtered by location and room (or all users if filters are null)
 * - Real-time check-in status updates through WebSocket connection
 * - Pull-to-refresh gesture to manually refresh the user list
 * - Automatic daily refresh at 8:30 AM
 * - Connection loss detection with manual reconnection dialog
 * - Automatic refresh when connection is restored after being lost
 * - Toggle user check-in status by clicking on user cards
 *
 * @param userViewModel The view model managing user data, WebSocket connection, and business logic
 * @param locationName The name of the location to filter users by, or null to show all locations
 * @param room The name of the room to filter users by, or null to show all rooms
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListUsersScreen(
    userViewModel: ListUsersViewModel,
    locationName: String? = null,
    room: String? = null
) {
    val isConnected by userViewModel.isWebSocketConnected.collectAsState()
    var showPopup by remember { mutableStateOf(false) }
    var previousConnectionState by remember { mutableStateOf(isConnected) }

    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundImage()

        LaunchedEffect(isConnected) {
            if (!isConnected) {
                delay(2000)
                if (!isConnected) {
                    showPopup = true
                }
            } else {
                if (!previousConnectionState && showPopup) {
                    userViewModel.refreshAllUsers()
                }
                showPopup = false
            }
            previousConnectionState = isConnected
        }

        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = isRefreshing && !showPopup,
            onRefresh = {
                if (!showPopup) {
//                println("Refresh triggered")
                    isRefreshing = true
                    userViewModel.refreshAllUsers {
//                    println("Refresh completed")
                        isRefreshing = false
                    }
                }
            },
            state = pullToRefreshState
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                val displayLocation = locationName ?: "Alle Locaties"
                val displayRoom = room ?: "Alle Lokalen"
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    text = "$displayLocation: $displayRoom",
                    style = TextStyle(fontSize = 32.sp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 180.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    items(userViewModel.users.value.count()) { index ->
                        UserCard(
                            userViewModel.users.value[index],
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clickable {
                                userViewModel.toggleUserCheck(index)
                            })
                    }
                }
            }

            if (showPopup) {
                AlertDialog(
                    onDismissRequest = { }, // There is no escape
                    title = { Text("Connectie Verloren") },
                    text = { Text("WebSocket verbinding is verbroken.") },
                    confirmButton = {
                        Button(
                            onClick = { userViewModel.manualReconnect() }
                        ) {
                            Text("Opnieuw Verbinden")
                        }
                    }
                )
            }

            LaunchedEffect(Unit) {
                while (true) {
                    val now = Calendar.getInstance()
                    val nextRefresh = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 8)
                        set(Calendar.MINUTE, 30)
                        if (before(now)) add(Calendar.DAY_OF_MONTH, 1)

                    }
                    delay(nextRefresh.timeInMillis - now.timeInMillis)
                    userViewModel.refreshAllUsers()
                    delay(24 * 60 * 60 * 1000L)
                }
            }
        }
    }
}
