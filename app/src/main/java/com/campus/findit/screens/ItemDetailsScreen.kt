package com.campus.findit.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.campus.findit.model.CampusLocation
import com.campus.findit.model.ItemCategory
import com.campus.findit.model.ItemStatus
import com.campus.findit.ui.components.DateFormatter
import com.campus.findit.ui.components.EmptyStateView
import com.campus.findit.ui.components.StatusBadge
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.OutlineSubtle
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.RecoveredContainer
import com.campus.findit.ui.theme.RecoveredGreen
import com.campus.findit.ui.theme.SkyAccent
import com.campus.findit.ui.theme.SurfaceVariantSoft
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.ui.theme.TextPrimary
import com.campus.findit.ui.theme.TextSecondary
import com.campus.findit.viewmodel.FindItViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(
    itemId: Int,
    viewModel: FindItViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val itemFlow = remember(itemId) { viewModel.observeItemById(itemId) }
    val item by itemFlow.collectAsStateWithLifecycle(initialValue = null)

    var showContactSheet by remember { mutableStateOf(false) }
    var showMapInfoDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = OffWhiteBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Item Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    item?.let { current ->
                        IconButton(
                            onClick = {
                                viewModel.toggleBookmark(current)
                                onShowMessage(
                                    if (current.isBookmarked) "Removed from Saved Items"
                                    else "Saved to your bookmarks"
                                )
                            }
                        ) {
                            Icon(
                                imageVector = if (current.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (current.isBookmarked) NavyPrimary else TextSecondary
                            )
                        }
                        IconButton(
                            onClick = {
                                val shareText = buildString {
                                    append("FindIt Campus Alert (${current.status}): ${current.name}\n")
                                    append("Location: ${current.campusLocation}\n")
                                    append("Details: ${current.description}\n")
                                    append("Contact ${current.posterName}: ${current.posterContact}")
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share FindIt Post"))
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share item",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhiteSurface,
                    titleContentColor = NavyPrimary
                )
            )
        },
        bottomBar = {
            item?.let { current ->
                Surface(
                    color = PureWhiteSurface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (current.isOwnedByCurrentUser) {
                            OutlinedButton(
                                onClick = { onNavigateToEdit(current.id) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit")
                            }
                            Button(
                                onClick = {
                                    viewModel.toggleClaimedStatus(current)
                                    onShowMessage(
                                        if (current.isClaimed) "Marked as active again"
                                        else "Marked as recovered!"
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (current.isClaimed) NavyPrimary else RecoveredGreen
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (current.isClaimed) "Reopen Post" else "Mark as Recovered",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = { showContactSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Icon(
                                    imageVector = if (current.posterContact.contains("@")) {
                                        Icons.Rounded.Email
                                    } else {
                                        Icons.Rounded.Phone
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (current.status == ItemStatus.LOST.value) {
                                        "Contact Owner"
                                    } else {
                                        "Contact Finder"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val currentItem = item
        if (currentItem == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyStateView(
                    title = "Item not found",
                    subtitle = "This listing may have been removed by the poster.",
                    actionLabel = "Go Back",
                    onActionClick = onNavigateBack
                )
            }
            return@Scaffold
        }

        val category = ItemCategory.fromLabel(currentItem.category)
        val locationInfo = CampusLocation.fromName(currentItem.campusLocation)
        val isLost = currentItem.status == ItemStatus.LOST.value

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Item Image or Styled Category Header
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = category.containerColor,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!currentItem.imageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = currentItem.imageUri,
                            contentDescription = currentItem.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.8f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = category.label,
                                    tint = category.accentColor,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No photo attached • ${category.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = category.accentColor
                            )
                        }
                    }

                    StatusBadge(
                        status = currentItem.status,
                        isClaimed = currentItem.isClaimed,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    )
                }
            }

            // 2. Title, Category, and Claimed Notice
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = category.containerColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = category.accentColor
                            )
                        }
                    }

                    if (currentItem.isClaimed) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RecoveredContainer
                        ) {
                            Text(
                                text = "Recovered / Claimed",
                                style = MaterialTheme.typography.labelSmall,
                                color = RecoveredGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = currentItem.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // 3. Description & Additional Details Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteSurface,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentItem.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                    if (currentItem.additionalDetails.isNotBlank()) {
                        HorizontalDivider(color = OutlineSubtle)
                        Text(
                            text = "Additional Details",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Text(
                            text = currentItem.additionalDetails,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // 4. Campus Location Tag Card (Structured for future Campus Map SDK integration)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteSurface,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NavyPrimary.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Campus Location",
                            tint = NavyPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Campus Location Tag • ${locationInfo.zoneCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = currentItem.campusLocation,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = locationInfo.mapHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    TextButton(onClick = { showMapInfoDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "Zone info",
                            tint = SkyAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Zone", color = SkyAccent)
                    }
                }
            }

            // 5. Dates Grid (Date Posted & Date Lost/Found)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DateInfoCard(
                    icon = Icons.Rounded.Schedule,
                    label = "Date Posted",
                    value = DateFormatter.formatDate(currentItem.datePosted),
                    modifier = Modifier.weight(1f)
                )
                DateInfoCard(
                    icon = Icons.Rounded.CalendarMonth,
                    label = if (isLost) "Date Lost" else "Date Found",
                    value = DateFormatter.formatDate(currentItem.dateLostOrFound),
                    modifier = Modifier.weight(1f)
                )
            }

            // 6. Poster Contact Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteSurface,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val initials = currentItem.posterName.trim()
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "ST" }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLost) "Posted by Owner" else "Posted by Finder",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = currentItem.posterName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentItem.posterContact,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    IconButton(
                        onClick = {
                            copyToClipboard(context, currentItem.posterContact)
                            onShowMessage("Contact copied to clipboard")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Contact",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Contact Action Bottom Sheet
        if (showContactSheet) {
            val isEmail = currentItem.posterContact.contains("@")
            ModalBottomSheet(
                onDismissRequest = { showContactSheet = false },
                containerColor = PureWhiteSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Contact ${currentItem.posterName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentItem.posterContact,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )

                    if (isEmail) {
                        Button(
                            onClick = {
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:${currentItem.posterContact}")
                                    putExtra(Intent.EXTRA_SUBJECT, "FindIt Campus: ${currentItem.name}")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Hi ${currentItem.posterName},\n\nI saw your ${currentItem.status.lowercase()} post for \"${currentItem.name}\" on FindIt."
                                    )
                                }
                                runCatching { context.startActivity(emailIntent) }
                                    .onFailure { onShowMessage("No email app installed on device") }
                                showContactSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Email")
                        }
                    } else {
                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${currentItem.posterContact}")
                                }
                                runCatching { context.startActivity(dialIntent) }
                                    .onFailure { onShowMessage("Unable to open phone dialer") }
                                showContactSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Phone, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Call Student")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            copyToClipboard(context, currentItem.posterContact)
                            onShowMessage("Contact info copied to clipboard")
                            showContactSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Contact Info")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Campus Zone Coordinates Info Dialog (Map-Ready Architecture Preview)
        if (showMapInfoDialog) {
            val lat = currentItem.locationLat ?: locationInfo.latitude
            val lng = currentItem.locationLng ?: locationInfo.longitude
            AlertDialog(
                onDismissRequest = { showMapInfoDialog = false },
                title = {
                    Text(
                        text = "${locationInfo.displayName} (${locationInfo.zoneCode})",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = locationInfo.mapHint)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceVariantSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Campus Pin: ${"%.4f".format(lat)}, ${"%.4f".format(lng)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Text(
                            text = "Tip: You can also check the nearest security desk or Student Activity Center Lost & Found counter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(locationInfo.displayName)})")
                            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                            runCatching { context.startActivity(mapIntent) }
                                .onFailure { onShowMessage("No Maps app found to open coordinates") }
                            showMapInfoDialog = false
                        }
                    ) {
                        Text("Open in Maps")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMapInfoDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

@Composable
private fun DateInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("FindIt Contact", text))
}
