package com.campus.findit.model

data class UserProfile(
    val name: String = "Alex Rivera",
    val studentId: String = "CS2026-0418",
    val department: String = "Computer Science & Engineering",
    val contact: String = "alex.rivera@campus.edu",
    val defaultLocation: String = CampusLocation.LIBRARY.displayName
) {
    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "ST" }
}
