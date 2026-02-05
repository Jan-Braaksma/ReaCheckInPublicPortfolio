package net.reacollege.reacheckin.presentation.select

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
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
import androidx.navigation.NavController
import net.reacollege.reacheckin.presentation.components.BackgroundImage
import net.reacollege.reacheckin.presentation.components.Selector
import net.reacollege.reacheckin.utils.Screen

/**
 * SelectRoomScreen provides a user interface for selecting a location and room before viewing the user list.
 * The screen displays two cascading dropdowns where the room selection depends on the chosen location.
 *
 * Key features:
 * - Location dropdown with "Alle" (All) option to view all locations
 * - Room dropdown that updates based on selected location
 * - Pull-to-refresh functionality to reload available locations and rooms
 * - Navigation to UsersListScreen with selected filters
 *
 * Workflow:
 * 1. User selects a location from the first dropdown
 * 2. Room dropdown updates to show rooms available in that location
 * 3. User selects a room (or keeps "Alle" for all rooms)
 * 4. "Verder" button navigates to UsersListScreen with the selected filters
 *
 * @param navController Navigation controller for navigating to the UsersListScreen
 * @param viewModel ViewModel managing location and room data, selection state, and filtering logic
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
//@Preview
fun SelectRoomScreen(navController: NavController, viewModel: SelectRoomViewModel) {

    val locations by viewModel.locations
    val selectedLocationName by viewModel.selectedLocationName
    val selectedRoom by viewModel.selectedRoom
    val availableRooms = remember(selectedLocationName, locations) {
        viewModel.getAvailableRooms()
    }

    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundImage()

        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = isRefreshing,
            onRefresh = {
//            println("Refresh triggered")
                isRefreshing = true
                viewModel.refreshLocations {
//                println("Refresh completed")
                    isRefreshing = false
                }
            },
            state = pullToRefreshState
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = ("Selecteer Locatie & Lokaal"),
                    style = TextStyle(fontSize = 32.sp),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp)
                        .padding(horizontal = 16.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Selector(
                        items = locations.map { it.name },
                        selectedItem = selectedLocationName,
                        onItemSelected = { viewModel.selectLocation(it) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Selector(
                        items = availableRooms,
                        selectedItem = selectedRoom,
                        onItemSelected = { viewModel.selectRoom(it) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = {
                        val locationId = viewModel.getSelectedLocationId()
                        val room = viewModel.getSelectedRoom()
                        val locationName = viewModel.selectedLocationName.value

                        navController.navigate(
                            Screen.UsersListScreen.createRoute(
                                locationId,
                                room,
                                locationName
                            )
                        )
                    }) {
                        Text(
                            text= "Verder",
                            fontSize = 20.sp
                        )
                    }
                }
            }
        }
    }
}
