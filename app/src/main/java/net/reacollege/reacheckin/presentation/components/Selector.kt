package net.reacollege.reacheckin.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Selector displays a dropdown button that opens an alert dialog with selectable items.
 * The selector automatically prepends "Alle" (All) to the provided items list.
 * Uses an OutlinedButton for a button-like appearance.
 *
 * Display behavior:
 * - Shows "Loading..." when `isLoading` is true
 * - Shows `selectedItem` if provided
 * - Shows `placeholder` if no selectedItem is set (default behavior)
 * - Shows the selected item from the dropdown after user selection
 *
 * @param items List of items to display in the dropdown (excluding "Alle" which is auto-added)
 * @param isLoading Whether the dropdown is in a loading state
 * @param onItemSelected Callback invoked when a user selects an item from the dropdown
 * @param selectedItem The currently selected item to display
 * @param placeholder Text to display when no item is selected (default: "Laden...")
 */
@Composable
fun Selector(
    items: List<String> = emptyList(),
    isLoading: Boolean = false,
    onItemSelected: (String) -> Unit = {},
    selectedItem: String? = null,
    placeholder: String = "Laden..."
) {
    val isDialogVisible = remember { mutableStateOf(false) }
    val contentDropdown = listOf("Alle") + items

    Column(
        modifier = Modifier.height(50.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            OutlinedButton(
                onClick = {isDialogVisible.value = true},
                modifier = Modifier.height(50.dp)
            ) {
                val displayText = when {
                    isLoading -> "Loading..."
                    selectedItem != null -> selectedItem
                    contentDropdown.isEmpty() -> placeholder
                    else -> placeholder
                }
                Text(
                    text = displayText,
                    fontSize = 20.sp
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Open selection dialogue"
                )
            }

            if (isDialogVisible.value) {
                AlertDialog(
                    onDismissRequest = { isDialogVisible.value = false },
                    title = { Text("Select an option") },
                    text = {
                        Column {
                            contentDropdown.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onItemSelected(item)
                                            isDialogVisible.value = false
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = item == selectedItem,
                                        onClick = {
                                            onItemSelected(item)
                                            isDialogVisible.value = false
                                        }
                                    )
                                    Text(
                                        text = item,
                                        modifier = Modifier.padding(start = 8.dp),
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { isDialogVisible.value = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
