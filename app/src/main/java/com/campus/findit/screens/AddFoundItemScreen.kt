package com.campus.findit.screens

import androidx.compose.runtime.Composable
import com.campus.findit.model.ItemStatus
import com.campus.findit.viewmodel.FindItViewModel

@Composable
fun AddFoundItemScreen(
    viewModel: FindItViewModel,
    onNavigateBack: () -> Unit,
    onSavedSuccess: (String) -> Unit
) {
    ItemFormScreen(
        viewModel = viewModel,
        initialStatus = ItemStatus.FOUND,
        editItemId = null,
        onNavigateBack = onNavigateBack,
        onSavedSuccess = onSavedSuccess
    )
}
