package com.campus.findit.database

import com.campus.findit.model.CampusLocation
import com.campus.findit.model.Item
import com.campus.findit.model.ItemCategory
import com.campus.findit.model.ItemStatus

object SampleDataSeeder {

    fun getInitialDemoItems(currentUserName: String, currentUserContact: String): List<Item> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 86_400_000L

        return listOf(
            Item(
                name = "Apple AirPods Pro (2nd Gen)",
                description = "White charging case with a matte navy silicone cover and small silver carabiner attached.",
                category = ItemCategory.ELECTRONICS.label,
                status = ItemStatus.LOST.value,
                campusLocation = CampusLocation.LIBRARY.displayName,
                datePosted = now - (2 * hour),
                dateLostOrFound = now - (4 * hour),
                posterName = currentUserName,
                posterContact = currentUserContact,
                isClaimed = false,
                additionalDetails = "Left near the 2nd floor silent study desk #18 after evening revision.",
                isBookmarked = false,
                isOwnedByCurrentUser = true,
                locationLat = CampusLocation.LIBRARY.latitude,
                locationLng = CampusLocation.LIBRARY.longitude
            ),
            Item(
                name = "Student University ID Card",
                description = "Laminated campus ID card in a transparent vertical sleeve with a dark blue university lanyard.",
                category = ItemCategory.ID_CARDS.label,
                status = ItemStatus.FOUND.value,
                campusLocation = CampusLocation.CAFETERIA.displayName,
                datePosted = now - (5 * hour),
                dateLostOrFound = now - (6 * hour),
                posterName = "Maya Nair",
                posterContact = "+91 98765 43210",
                isClaimed = false,
                additionalDetails = "Found on the table next to the espresso kiosk. Currently kept safely with me.",
                isBookmarked = true,
                isOwnedByCurrentUser = false,
                locationLat = CampusLocation.CAFETERIA.latitude,
                locationLng = CampusLocation.CAFETERIA.longitude
            ),
            Item(
                name = "Casio fx-991EX Scientific Calculator",
                description = "Black ClassWiz calculator with a tiny neon green sticker on the sliding hard case.",
                category = ItemCategory.ELECTRONICS.label,
                status = ItemStatus.FOUND.value,
                campusLocation = CampusLocation.ACADEMIC_BLOCK.displayName,
                datePosted = now - (9 * hour),
                dateLostOrFound = now - (10 * hour),
                posterName = "Rohan Kulkarni",
                posterContact = "rohan.k@campus.edu",
                isClaimed = false,
                additionalDetails = "Found in Room B-304 front bench right after the Linear Algebra quiz.",
                isBookmarked = false,
                isOwnedByCurrentUser = false,
                locationLat = CampusLocation.ACADEMIC_BLOCK.latitude,
                locationLng = CampusLocation.ACADEMIC_BLOCK.longitude
            ),
            Item(
                name = "Tan Leather Bi-Fold Wallet",
                description = "Compact tan leather wallet containing metro card, library slip, and a few receipts.",
                category = ItemCategory.WALLETS.label,
                status = ItemStatus.LOST.value,
                campusLocation = CampusLocation.PARKING_AREA.displayName,
                datePosted = now - (14 * hour),
                dateLostOrFound = now - (15 * hour),
                posterName = "Kabir Malhotra",
                posterContact = "+91 91234 56780",
                isClaimed = false,
                additionalDetails = "Probably slipped out while unlocking my scooter near Gate 2 bay.",
                isBookmarked = true,
                isOwnedByCurrentUser = false,
                locationLat = CampusLocation.PARKING_AREA.latitude,
                locationLng = CampusLocation.PARKING_AREA.longitude
            ),
            Item(
                name = "Hostel Room Keys + Silver Keyring",
                description = "Set of 3 metallic keys with a braided red keychain and a small locker tag.",
                category = ItemCategory.KEYS.label,
                status = ItemStatus.FOUND.value,
                campusLocation = CampusLocation.SPORTS_COMPLEX.displayName,
                datePosted = now - (1 * day),
                dateLostOrFound = now - (1 * day),
                posterName = currentUserName,
                posterContact = currentUserContact,
                isClaimed = false,
                additionalDetails = "Picked up beside the outdoor basketball court bleachers around 6 PM.",
                isBookmarked = false,
                isOwnedByCurrentUser = true,
                locationLat = CampusLocation.SPORTS_COMPLEX.latitude,
                locationLng = CampusLocation.SPORTS_COMPLEX.longitude
            ),
            Item(
                name = "Introduction to Algorithms (CLRS) Textbook",
                description = "Hardcover 4th Edition with yellow sticky tabs on Dynamic Programming and Graph chapters.",
                category = ItemCategory.BOOKS.label,
                status = ItemStatus.LOST.value,
                campusLocation = CampusLocation.LABS.displayName,
                datePosted = now - (1 * day + 4 * hour),
                dateLostOrFound = now - (1 * day + 6 * hour),
                posterName = "Ananya Verma",
                posterContact = "ananya.v@campus.edu",
                isClaimed = false,
                additionalDetails = "Left near workstation #12 in Systems Lab 3. Name written inside front cover.",
                isBookmarked = false,
                isOwnedByCurrentUser = false,
                locationLat = CampusLocation.LABS.latitude,
                locationLng = CampusLocation.LABS.longitude
            ),
            Item(
                name = "Navy Pullover Hoodie (Size M)",
                description = "Cotton fleece university crest hoodie with white drawstrings.",
                category = ItemCategory.CLOTHING.label,
                status = ItemStatus.FOUND.value,
                campusLocation = CampusLocation.STUDENT_ACTIVITY_CENTER.displayName,
                datePosted = now - (2 * day),
                dateLostOrFound = now - (2 * day),
                posterName = "Dev Patel",
                posterContact = "dev.patel@campus.edu",
                isClaimed = true,
                additionalDetails = "Left backstage after the robotics club showcase. Successfully returned to owner.",
                isBookmarked = false,
                isOwnedByCurrentUser = false,
                locationLat = CampusLocation.STUDENT_ACTIVITY_CENTER.latitude,
                locationLng = CampusLocation.STUDENT_ACTIVITY_CENTER.longitude
            ),
            Item(
                name = "Matte Black Analog Wristwatch",
                description = "Minimalist round-dial watch with dark grey mesh strap.",
                category = ItemCategory.ACCESSORIES.label,
                status = ItemStatus.LOST.value,
                campusLocation = CampusLocation.HOSTEL.displayName,
                datePosted = now - (2 * day + 8 * hour),
                dateLostOrFound = now - (2 * day + 10 * hour),
                posterName = "Siddharth Rao",
                posterContact = "+91 99887 76655",
                isClaimed = false,
                additionalDetails = "Misplaced in Block C ground-floor TV lounge or laundry area.",
                isBookmarked = false,
                isOwnedByCurrentUser = false,
                locationLat = CampusLocation.HOSTEL.latitude,
                locationLng = CampusLocation.HOSTEL.longitude
            ),
            Item(
                name = "Insulated Steel Water Bottle (750ml)",
                description = "Forest green double-wall bottle with a hackathon sticker near the base.",
                category = ItemCategory.OTHERS.label,
                status = ItemStatus.FOUND.value,
                campusLocation = CampusLocation.ACADEMIC_BLOCK.displayName,
                datePosted = now - (3 * day),
                dateLostOrFound = now - (3 * day),
                posterName = currentUserName,
                posterContact = currentUserContact,
                isClaimed = true,
                additionalDetails = "Found outside Auditorium 1. Claimed and verified by student.",
                isBookmarked = false,
                isOwnedByCurrentUser = true,
                locationLat = CampusLocation.ACADEMIC_BLOCK.latitude,
                locationLng = CampusLocation.ACADEMIC_BLOCK.longitude
            )
        )
    }
}
