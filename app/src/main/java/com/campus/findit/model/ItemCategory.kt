package com.campus.findit.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ItemCategory(
    val label: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
) {
    ELECTRONICS(
        label = "Electronics",
        icon = Icons.Rounded.Devices,
        accentColor = Color(0xFF1D4ED8),
        containerColor = Color(0xFFDBEAFE)
    ),
    BOOKS(
        label = "Books",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        accentColor = Color(0xFF7C3AED),
        containerColor = Color(0xFFEDE9FE)
    ),
    WALLETS(
        label = "Wallets",
        icon = Icons.Rounded.AccountBalanceWallet,
        accentColor = Color(0xFFB45309),
        containerColor = Color(0xFFFEF3C7)
    ),
    ID_CARDS(
        label = "ID Cards",
        icon = Icons.Rounded.Badge,
        accentColor = Color(0xFF0F766E),
        containerColor = Color(0xFFCCFBF1)
    ),
    KEYS(
        label = "Keys",
        icon = Icons.Rounded.Key,
        accentColor = Color(0xFFC2410C),
        containerColor = Color(0xFFFFEDD5)
    ),
    CLOTHING(
        label = "Clothing",
        icon = Icons.Rounded.Checkroom,
        accentColor = Color(0xFFBE185D),
        containerColor = Color(0xFFFCE7F3)
    ),
    ACCESSORIES(
        label = "Accessories",
        icon = Icons.Rounded.Watch,
        accentColor = Color(0xFF4338CA),
        containerColor = Color(0xFFE0E7FF)
    ),
    OTHERS(
        label = "Others",
        icon = Icons.Rounded.Category,
        accentColor = Color(0xFF475569),
        containerColor = Color(0xFFF1F5F9)
    );

    companion object {
        fun fromLabel(label: String): ItemCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: OTHERS
    }
}
