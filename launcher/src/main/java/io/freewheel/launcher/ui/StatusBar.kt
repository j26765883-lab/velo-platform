package io.freewheel.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.freewheel.launcher.service.ServiceStatus
import io.freewheel.launcher.ui.theme.*
import io.freewheel.launcher.data.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatusBar(
    serviceStatus: ServiceStatus,
    wifiSsid: String,
    ramUsedMb: Long,
    ramTotalMb: Long,
    currentTime: Long,
    onSettingsClick: () -> Unit,
    onBridgeClick: () -> Unit,
    onAllAppsClick: () -> Unit = {},
    onTaskManagerClick: () -> Unit = {},
    updateAvailable: Boolean = false,
    modifier: Modifier = Modifier,
    activeProfile: UserProfile? = null,
    allProfiles: List<UserProfile> = emptyList(),
    onSwitchProfile: (Int) -> Unit = {},
    onCreateNewProfile: () -> Unit = {},
) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
    val timeStr = timeFormat.format(Date(currentTime))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceDark)
            .padding(horizontal = 24.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Clock
        Text(
            text = timeStr,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
        )

        Spacer(Modifier.width(32.dp))

        var profileMenuExpanded by remember { mutableStateOf(false) }

        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { profileMenuExpanded = true }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = TextPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activeProfile?.displayName?.ifBlank { "Rider ${activeProfile.id}" } ?: "Select Profile",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondary)
            }

            DropdownMenu(
                expanded = profileMenuExpanded,
                onDismissRequest = { profileMenuExpanded = false },
                modifier = Modifier.background(SurfaceBright),
            ) {
                for (profile in allProfiles) {
                    val isActive = profile.id == activeProfile?.id
                    DropdownMenuItem(
                        // Add a background highlight if this is the active profile
                        modifier = if (isActive) Modifier.background(NeonAccent.copy(alpha = 0.1f)) else Modifier,
                        text = {
                            Text(
                                text = profile.displayName.ifBlank { "Rider ${profile.id}" },
                                color = if (isActive) NeonAccent else TextPrimary,
                                // Make the text bold for the active profile
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSwitchProfile(profile.id)
                            profileMenuExpanded = false
                        },
                    )
                }
                HorizontalDivider(color = SurfaceBorder)
                DropdownMenuItem(
                    text = { Text("+ Add New Rider", color = NeonAccent) },
                    onClick = {
                        profileMenuExpanded = false
                        onCreateNewProfile()
                    },
                )
            }
        }

        Spacer(Modifier.width(24.dp))
        Spacer(Modifier.weight(1f))

        // WiFi
        if (wifiSsid.isNotBlank() && wifiSsid != "<unknown ssid>") {
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = "WiFi",
                tint = TextSecondary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = wifiSsid,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
            Spacer(Modifier.width(16.dp))
        }

        // RAM
        val ramColor = when {
            ramTotalMb == 0L -> TextSecondary
            ramUsedMb * 100 / ramTotalMb > 85 -> HeartRateRed
            ramUsedMb * 100 / ramTotalMb > 70 -> StatusYellow
            else -> StatusGreen
        }
        Text(
            text = "${ramUsedMb}/${ramTotalMb}M",
            style = MaterialTheme.typography.labelSmall,
            color = ramColor,
        )

        Spacer(Modifier.width(12.dp))

        // All Apps
        IconButton(
            onClick = onAllAppsClick,
            modifier = Modifier.size(44.dp)
                .testTag("btn_all_apps")
                .semantics { contentDescription = "All Apps" },
        ) {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = "All Apps",
                tint = TextSecondary,
                modifier = Modifier.size(24.dp),
            )
        }

        // Task Manager
        IconButton(
            onClick = onTaskManagerClick,
            modifier = Modifier.size(44.dp)
                .testTag("btn_task_manager")
                .semantics { contentDescription = "Task Manager" },
        ) {
            Icon(
                imageVector = Icons.Default.Layers,
                contentDescription = "Task Manager",
                tint = TextSecondary,
                modifier = Modifier.size(24.dp),
            )
        }

        // Settings gear with update badge
        Box {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(44.dp)
                    .testTag("btn_settings")
                    .semantics { contentDescription = "Settings" },
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = TextSecondary,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (updateAvailable) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .clip(CircleShape)
                        .background(NeonAccent),
                )
            }
        }
    }
}
