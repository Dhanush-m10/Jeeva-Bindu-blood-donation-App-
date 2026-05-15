package com.jeevabindu.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class UserRole { Donor, Hospital }
enum class DonorStatus { Available, Ineligible }
enum class Urgency { Normal, Critical }

data class Donor(
    val phoneNumber: String,
    val name: String,
    val age: Int,
    val bloodGroup: String,
    val gender: String,
    val location: String,
    val pinCode: String,
    val status: DonorStatus = DonorStatus.Available,
    val donationCount: Int = 0,
    val lastDonationDate: LocalDate? = null,
    val nextEligibleDate: LocalDate? = null
) {
    val daysRemaining: Int
        get() = nextEligibleDate?.let {
            ChronoUnit.DAYS.between(LocalDate.now(), it).coerceAtLeast(0).toInt()
        } ?: 0
}

data class HospitalStaff(
    val phoneNumber: String,
    val hospitalName: String,
    val staffName: String,
    val department: String,
    val location: String,
    val activeRequests: Int = 0
)

data class EmergencyRequest(
    val requestId: String,
    val hospitalName: String,
    val bloodGroup: String,
    val unitsNeeded: Int,
    val urgency: Urgency,
    val notes: String,
    val location: String,
    val postedMinutesAgo: Int,
    val status: String = "ACTIVE",
    val responderCount: Int = 0,
    val distanceKm: Double = 2.3,
    val hospitalPhone: String = "+919876543210"
)

data class Responder(
    val donorId: String,
    val name: String,
    val phoneNumber: String,
    val distanceKm: Double,
    val respondedMinutesAgo: Int,
    val confirmed: Boolean = false,
    val phoneRevealed: Boolean = false
)

data class ChatMessage(
    val text: String,
    val fromUser: Boolean
)

val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
val genderOptions = listOf("Male", "Female", "Other")
val departments = listOf("Emergency", "Blood Bank", "ICU", "General Ward")
val talukaLocations = listOf("Kolar", "Mulbagal", "Malur", "Bangarpet", "Srinivaspur", "KGF")
val hospitals = listOf("Kolar District Hospital", "R L Jalappa Hospital", "SNR Hospital", "Malur Government Hospital")
