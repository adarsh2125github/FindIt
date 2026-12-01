package com.campus.findit.model

/**
 * Predefined campus locations with zone codes and placeholder coordinates
 * structured so Google Maps / OpenStreetMap campus pins can be plugged in later.
 */
enum class CampusLocation(
    val displayName: String,
    val zoneCode: String,
    val mapHint: String,
    val latitude: Double,
    val longitude: Double
) {
    LIBRARY(
        displayName = "Library",
        zoneCode = "ZONE-A",
        mapHint = "Central Library & Quiet Reading Floors",
        latitude = 31.2554,
        longitude = 75.7049
    ),
    ACADEMIC_BLOCK(
        displayName = "Academic Block",
        zoneCode = "ZONE-B",
        mapHint = "Lecture Halls, Seminar Rooms & Faculty Wing",
        latitude = 31.2562,
        longitude = 75.7058
    ),
    HOSTEL(
        displayName = "Hostel",
        zoneCode = "ZONE-C",
        mapHint = "Residential Hostels & Common Lounges",
        latitude = 31.2531,
        longitude = 75.7024
    ),
    CAFETERIA(
        displayName = "Cafeteria",
        zoneCode = "ZONE-D",
        mapHint = "Central Food Court & Coffee Kiosks",
        latitude = 31.2546,
        longitude = 75.7063
    ),
    SPORTS_COMPLEX(
        displayName = "Sports Complex",
        zoneCode = "ZONE-E",
        mapHint = "Indoor Arena, Gym & Outdoor Courts",
        latitude = 31.2520,
        longitude = 75.7071
    ),
    PARKING_AREA(
        displayName = "Parking Area",
        zoneCode = "ZONE-F",
        mapHint = "Student Two-Wheeler & Main Gate Parking",
        latitude = 31.2575,
        longitude = 75.7032
    ),
    STUDENT_ACTIVITY_CENTER(
        displayName = "Student Activity Center",
        zoneCode = "ZONE-G",
        mapHint = "Clubs, Auditorium & Student Welfare Hall",
        latitude = 31.2540,
        longitude = 75.7041
    ),
    LABS(
        displayName = "Labs",
        zoneCode = "ZONE-H",
        mapHint = "Computer Labs, Robotics & Engineering Labs",
        latitude = 31.2568,
        longitude = 75.7069
    ),
    OTHER(
        displayName = "Other",
        zoneCode = "ZONE-X",
        mapHint = "Walkways, Shuttles & General Campus Grounds",
        latitude = 31.2550,
        longitude = 75.7050
    );

    companion object {
        fun fromName(name: String): CampusLocation =
            entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: OTHER
    }
}
