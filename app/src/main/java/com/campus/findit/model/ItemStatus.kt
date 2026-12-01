package com.campus.findit.model

enum class ItemStatus(val value: String, val displayLabel: String) {
    LOST("LOST", "Lost"),
    FOUND("FOUND", "Found");

    companion object {
        fun fromValue(value: String): ItemStatus =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: LOST
    }
}
