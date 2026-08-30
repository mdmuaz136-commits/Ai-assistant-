package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatTopBar(
    isDarkMode: Boolean,
    hasMessages: Boolean,
    showNewChatDialog: Boolean,
    showClearHistoryDialog: Boolean,
    isVoiceWakeActive: Boolean,
    onVoiceWakeClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onConfirmNewChat: () -> Unit,
    onDismissNewChatDialog: () -> Unit,
    onClearHistoryClick: () -> Unit,
    onConfirmClearHistory: () -> Unit,
    onDismissClearHistoryDialog: () -> Unit,
    onExportChatClick: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        TopAppBar(
            modifier = Modifier.testTag("chat_top_bar"),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Assistant Logo",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Newton",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2E7D32))
                            )
                            Text(
                                text = "অনলাইন • এআই সহকারী",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            actions = {
                // Voice Wake button
                IconButton(
                    onClick = onVoiceWakeClick,
                    modifier = Modifier.testTag("voice_wake_action_button")
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = Icons.Default.Hearing,
                            contentDescription = "Background Voice Wake",
                            tint = if (isVoiceWakeActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isVoiceWakeActive) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4CAF50))
                            )
                        }
                    }
                }

                // Settings & AI Persona Button
                IconButton(
                    onClick = onOpenSettingsClick,
                    modifier = Modifier.testTag("open_settings_action_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "সেটিংস ও পারসোনা",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Theme toggle quick button
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // New Chat action button
                FilledTonalButton(
                    onClick = onNewChatClick,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("new_chat_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Chat",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "নতুন",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Overflow Menu
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("more_options_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.testTag("top_app_bar_dropdown_menu")
                    ) {
                        DropdownMenuItem(
                            text = { Text("সেটিংস ও পারসোনা (Settings)") },
                            onClick = {
                                menuExpanded = false
                                onOpenSettingsClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier = Modifier.testTag("menu_item_settings")
                        )

                        DropdownMenuItem(
                            text = { Text("চ্যাট হিস্টোরি এক্সপোর্ট (.txt)") },
                            onClick = {
                                menuExpanded = false
                                onExportChatClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier = Modifier.testTag("menu_item_export_chat")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "সকল হিস্টোরি মুছুন (Clear All)",
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onClearHistoryClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            modifier = Modifier.testTag("menu_item_clear_all_history")
                        )
                    }
                }
            }
        )
    }

    // New Chat Confirmation Dialog
    if (showNewChatDialog) {
        AlertDialog(
            onDismissRequest = onDismissNewChatDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "নতুন চ্যাট শুরু করবেন?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (hasMessages) {
                        "নতুন চ্যাট শুরু করলে বর্তমান কথোপকথনের হিস্টোরি মুছে যাবে। আপনি কি নিশ্চিত?"
                    } else {
                        "একটি নতুন ফ্রেশ কনভারসেশন শুরু করুন।"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmNewChat,
                    modifier = Modifier.testTag("confirm_new_chat_button")
                ) {
                    Text(
                        text = "হ্যাঁ, শুরু করুন",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissNewChatDialog) {
                    Text(
                        text = "বাতিল",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    // Clear All History Confirmation Dialog
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = onDismissClearHistoryDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = "সকল চ্যাট হিস্টোরি মুছে ফেলবেন?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "এই অপশনটি নির্বাচন করলে Room ডেটাবেস থেকে পূর্ববর্তী সকল কথোপকথন স্থায়ীভাবে মুছে যাবে।"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmClearHistory,
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text(
                        text = "মুছে ফেলুন",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissClearHistoryDialog) {
                    Text(
                        text = "বাতিল",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}
