package com.campus.findit.data

import android.content.Context
import com.campus.findit.model.CampusLocation
import com.campus.findit.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private fun loadProfile(): UserProfile {
        return UserProfile(
            name = prefs.getString(KEY_NAME, "Alex Rivera") ?: "Alex Rivera",
            studentId = prefs.getString(KEY_STUDENT_ID, "CS2026-0418") ?: "CS2026-0418",
            department = prefs.getString(KEY_DEPT, "Computer Science & Engineering")
                ?: "Computer Science & Engineering",
            contact = prefs.getString(KEY_CONTACT, "alex.rivera@campus.edu")
                ?: "alex.rivera@campus.edu",
            defaultLocation = prefs.getString(
                KEY_DEFAULT_LOCATION,
                CampusLocation.LIBRARY.displayName
            ) ?: CampusLocation.LIBRARY.displayName
        )
    }

    fun updateProfile(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_NAME, profile.name.trim())
            .putString(KEY_STUDENT_ID, profile.studentId.trim())
            .putString(KEY_DEPT, profile.department.trim())
            .putString(KEY_CONTACT, profile.contact.trim())
            .putString(KEY_DEFAULT_LOCATION, profile.defaultLocation)
            .apply()
        _profile.value = profile
    }

    fun hasSeededInitialData(): Boolean = prefs.getBoolean(KEY_SEEDED, false)

    fun markInitialDataSeeded() {
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "findit_user_prefs"
        private const val KEY_NAME = "user_name"
        private const val KEY_STUDENT_ID = "user_student_id"
        private const val KEY_DEPT = "user_department"
        private const val KEY_CONTACT = "user_contact"
        private const val KEY_DEFAULT_LOCATION = "user_default_location"
        private const val KEY_SEEDED = "has_seeded_demo_data"
    }
}
