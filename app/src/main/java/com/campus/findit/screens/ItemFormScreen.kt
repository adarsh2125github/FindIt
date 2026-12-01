package com.campus.findit.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import android.net.Uri
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import java.io.File
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.campus.findit.data.ImageStorageHelper
import com.campus.findit.model.Item
import com.campus.findit.model.ItemCategory
import com.campus.findit.model.ItemStatus
import com.campus.findit.ui.components.CampusLocationDropdown
import com.campus.findit.ui.components.CategoryDropdown
import com.campus.findit.ui.components.DateFormatter
import com.campus.findit.ui.theme.FoundTeal
import com.campus.findit.ui.theme.LostRed
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.OutlineSubtle
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.ui.theme.TextPrimary
import com.campus.findit.viewmodel.FindItViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemFormScreen(
    viewModel: FindItViewModel,
    initialStatus: ItemStatus,
    editItemId: Int? = null,
    onNavigateBack: () -> Unit,
    onSavedSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val isEditMode = editItemId != null
    var existingItem by remember { mutableStateOf<Item?>(null) }

    var status by remember { mutableStateOf(initialStatus.value) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ItemCategory.ELECTRONICS.label) }
    var campusLocation by remember { mutableStateOf(userProfile.defaultLocation) }
    var dateLostOrFound by remember { mutableStateOf<Long?>(System.currentTimeMillis()) }
    var additionalDetails by remember { mutableStateOf("") }
    var posterName by remember { mutableStateOf(userProfile.name) }
    var posterContact by remember { mutableStateOf(userProfile.contact) }
    var imageUri by remember { mutableStateOf<String?>(null) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var descError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var posterNameError by remember { mutableStateOf<String?>(null) }
    var contactError by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }

    // Populate form when editing an existing Room item
    LaunchedEffect(editItemId) {
        if (editItemId != null) {
            val loaded = viewModel.getItemByIdOnce(editItemId)
            if (loaded != null) {
                existingItem = loaded
                status = loaded.status
                name = loaded.name
                description = loaded.description
                category = loaded.category
                campusLocation = loaded.campusLocation
                dateLostOrFound = loaded.dateLostOrFound ?: loaded.datePosted
                additionalDetails = loaded.additionalDetails
                posterName = loaded.posterName
                posterContact = loaded.posterContact
                imageUri = loaded.imageUri
            }
        }
    }

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val persistedPath = ImageStorageHelper.copyImageToAppStorage(context, uri)
                imageUri = persistedPath ?: uri.toString()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraFile?.let { file ->
                imageUri = Uri.fromFile(file).toString()
            }
        }
    }

    val isLost = status == ItemStatus.LOST.value
    val accentColor = if (isLost) LostRed else FoundTeal
    val screenTitle = when {
        isEditMode -> "Edit Post"
        isLost -> "Report Lost Item"
        else -> "Report Found Item"
    }

    Scaffold(
        containerColor = OffWhiteBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = screenTitle,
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhiteSurface,
                    titleContentColor = NavyPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Toggle Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhiteSurface,
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Listing Type",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = isLost,
                            onClick = { status = ItemStatus.LOST.value },
                            label = { Text("Lost Item") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LostRed,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !isLost,
                            onClick = { status = ItemStatus.FOUND.value },
                            label = { Text("Found Item") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FoundTeal,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Photo Upload / Gallery Picker Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteSurface,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
            ) {
                if (!imageUri.isNullOrBlank()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Selected item photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            onClick = { imageUri = null },
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Tap image to replace photo",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "Add Photo",
                                tint = accentColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add Item Photo",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gallery")
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val (file, contentUri) = ImageStorageHelper.createCameraImageFileAndUri(context)
                                        pendingCameraFile = file
                                        cameraLauncher.launch(contentUri)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Camera")
                            }
                        }
                    }
                }
            }

            // Item Name
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text("Item Name *") },
                placeholder = { Text(if (isLost) "e.g., Silver MacBook Charger" else "e.g., Blue Student ID Card") },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Item Category Dropdown
            CategoryDropdown(
                selectedCategory = category,
                onCategorySelected = { category = it }
            )

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    descError = null
                },
                label = { Text("Description *") },
                placeholder = { Text("Color, brand, stickers, or identifying marks...") },
                isError = descError != null,
                supportingText = descError?.let { { Text(it) } },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Campus Location Dropdown
            CampusLocationDropdown(
                selectedLocation = campusLocation,
                onLocationSelected = { selected ->
                    if (selected != null) {
                        campusLocation = selected
                        locationError = null
                    }
                },
                includeAllOption = false,
                label = if (isLost) "Where was it lost? *" else "Where was it found? *",
                isError = locationError != null,
                errorMessage = locationError
            )

            // Date Picker Row
            Surface(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                color = PureWhiteSurface,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Select Date",
                            tint = NavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isLost) "Date Lost" else "Date Found",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = DateFormatter.formatDate(dateLostOrFound),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                }
            }

            // Additional Details
            OutlinedTextField(
                value = additionalDetails,
                onValueChange = { additionalDetails = it },
                label = { Text("Additional Details (Optional)") },
                placeholder = { Text("Room number, exact desk, drop-off counter, or notes...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Contact Section
            Text(
                text = "Contact Information",
                style = MaterialTheme.typography.titleSmall,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )

            OutlinedTextField(
                value = posterName,
                onValueChange = {
                    posterName = it
                    posterNameError = null
                },
                label = { Text("Your Name *") },
                leadingIcon = {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = NavyPrimary)
                },
                isError = posterNameError != null,
                supportingText = posterNameError?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = posterContact,
                onValueChange = {
                    posterContact = it
                    contactError = null
                },
                label = { Text("Phone Number or Campus Email *") },
                leadingIcon = {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = NavyPrimary)
                },
                isError = contactError != null,
                supportingText = contactError?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Submit & Cancel Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        var hasError = false
                        if (name.trim().length < 2) {
                            nameError = "Please enter an item name"
                            hasError = true
                        }
                        if (description.trim().length < 6) {
                            descError = "Please add a short description (at least 6 characters)"
                            hasError = true
                        }
                        if (campusLocation.isBlank()) {
                            locationError = "Please select a campus location"
                            hasError = true
                        }
                        if (posterName.isBlank()) {
                            posterNameError = "Please enter your name"
                            hasError = true
                        }
                        if (posterContact.trim().length < 5) {
                            contactError = "Please provide a valid phone number or email"
                            hasError = true
                        }

                        if (!hasError) {
                            val current = existingItem
                            if (isEditMode && current != null) {
                                viewModel.updateExistingItem(
                                    existingItem = current,
                                    name = name,
                                    description = description,
                                    category = category,
                                    imageUri = imageUri,
                                    status = status,
                                    campusLocation = campusLocation,
                                    dateLostOrFound = dateLostOrFound,
                                    additionalDetails = additionalDetails,
                                    posterName = posterName,
                                    posterContact = posterContact,
                                    onUpdated = {
                                        onSavedSuccess("Post updated successfully")
                                    }
                                )
                            } else {
                                viewModel.createItem(
                                    name = name,
                                    description = description,
                                    category = category,
                                    imageUri = imageUri,
                                    status = status,
                                    campusLocation = campusLocation,
                                    dateLostOrFound = dateLostOrFound,
                                    additionalDetails = additionalDetails,
                                    posterName = posterName,
                                    posterContact = posterContact,
                                    onSaved = {
                                        val msg = if (isLost) "Lost item posted to FindIt" else "Found item posted to FindIt"
                                        onSavedSuccess(msg)
                                    }
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                ) {
                    Text(
                        text = if (isEditMode) "Save Changes" else "Publish Post",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateLostOrFound ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateLostOrFound = datePickerState.selectedDateMillis ?: dateLostOrFound
                        showDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = PureWhiteSurface,
    unfocusedContainerColor = PureWhiteSurface,
    focusedBorderColor = NavyPrimary,
    unfocusedBorderColor = OutlineSubtle
)
