package com.campus.findit.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.findit.model.UserProfile
import com.campus.findit.ui.components.CampusLocationDropdown
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.NavyPrimaryLight
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.OutlineSubtle
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.RecoveredContainer
import com.campus.findit.ui.theme.RecoveredGreen
import com.campus.findit.ui.theme.SkyAccent
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.ui.theme.TextPrimary
import com.campus.findit.ui.theme.TextSecondary
import com.campus.findit.viewmodel.FindItViewModel

@Composable
fun ProfileScreen(
    viewModel: FindItViewModel,
    onNavigateToMyPosts: () -> Unit,
    onNavigateToSaved: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val myPosts by viewModel.myPosts.collectAsStateWithLifecycle()
    val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }

    val recoveredMyPosts = myPosts.count { it.isClaimed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Student Identity Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(NavyPrimary, NavyPrimaryLight)))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.initials,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile.department,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "ID: ${profile.studentId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { showEditDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Student Profile")
                }
            }
        }

        // 2. Live Activity Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard(
                value = myPosts.size.toString(),
                label = "My Posts",
                accent = NavyPrimary,
                onClick = onNavigateToMyPosts,
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                value = recoveredMyPosts.toString(),
                label = "Recovered",
                accent = RecoveredGreen,
                onClick = onNavigateToMyPosts,
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                value = savedItems.size.toString(),
                label = "Saved",
                accent = SkyAccent,
                onClick = onNavigateToSaved,
                modifier = Modifier.weight(1f)
            )
        }

        // 3. Student Details Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhiteSurface,
            border = BorderStroke(1.dp, OutlineSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Student Contact & Preferences",
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                ProfileInfoRow(Icons.Rounded.Email, "Contact Info", profile.contact)
                HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                ProfileInfoRow(Icons.Rounded.Badge, "Student ID", profile.studentId)
                HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                ProfileInfoRow(Icons.Rounded.School, "Department", profile.department)
                HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                ProfileInfoRow(Icons.Rounded.LocationOn, "Default Campus Zone", profile.defaultLocation)
            }
        }

        // 4. Storage & Sync Architecture Status Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhiteSurface,
            border = BorderStroke(1.dp, OutlineSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Storage & Sync Engine",
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RecoveredContainer
                    ) {
                        Text(
                            text = "Offline-First Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = RecoveredGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                ProfileInfoRow(
                    icon = Icons.Rounded.Storage,
                    label = "Local Room Database",
                    value = "${allItems.size} campus items stored locally"
                )
                ProfileInfoRow(
                    icon = Icons.Rounded.CloudDone,
                    label = "Cloud Sync Architecture",
                    value = "Firebase Firestore hook ready in Repository"
                )

                OutlinedButton(
                    onClick = {
                        viewModel.reloadDemoData()
                        onShowMessage("Added campus demo items to Room database")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Load Sample Campus Items")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showEditDialog) {
        EditProfileDialog(
            currentProfile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                viewModel.updateUserProfile(updated)
                showEditDialog = false
                onShowMessage("Student profile updated")
            }
        )
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NavyPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var studentId by remember { mutableStateOf(currentProfile.studentId) }
    var department by remember { mutableStateOf(currentProfile.department) }
    var contact by remember { mutableStateOf(currentProfile.contact) }
    var defaultLocation by remember { mutableStateOf(currentProfile.defaultLocation) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Student Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; showError = false },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it },
                    label = { Text("Student ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it; showError = false },
                    label = { Text("Email or Phone *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                CampusLocationDropdown(
                    selectedLocation = defaultLocation,
                    onLocationSelected = { if (it != null) defaultLocation = it },
                    includeAllOption = false,
                    label = "Default Campus Zone"
                )
                if (showError) {
                    Text(
                        text = "Name and contact info are required.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || contact.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            UserProfile(
                                name = name.trim(),
                                studentId = studentId.trim(),
                                department = department.trim(),
                                contact = contact.trim(),
                                defaultLocation = defaultLocation
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
