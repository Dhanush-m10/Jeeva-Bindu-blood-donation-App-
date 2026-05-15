package com.jeevabindu.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import java.time.LocalDate
import java.util.Locale

class JeevaRepository {
    private val firestore by lazy { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }
    private val auth by lazy { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    private val messaging by lazy { runCatching { FirebaseMessaging.getInstance() }.getOrNull() }

    fun getCurrentUserId(): String? = auth?.currentUser?.uid
    fun getCurrentUserEmail(): String? = auth?.currentUser?.email

    fun signInWithGoogle(idToken: String, onResult: (Boolean, String) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth?.signInWithCredential(credential)
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, "Signed in successfully")
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Sign in failed")
                }
            }
    }

    fun fetchUserProfile(uid: String, onResult: (Donor?, HospitalStaff?) -> Unit) {
        val db = firestore ?: run { onResult(null, null); return }
        db.collection("users").document(uid).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val role = doc.getString("role")
                if (role == "donor") {
                    db.collection("donors").document(uid).get().addOnSuccessListener { dDoc ->
                        val donorMapped = Donor(
                            phoneNumber = dDoc.getString("phoneNumber") ?: "",
                            name = dDoc.getString("name") ?: "",
                            age = dDoc.getLong("age")?.toInt() ?: 18,
                            bloodGroup = dDoc.getString("bloodGroup") ?: "O+",
                            gender = dDoc.getString("gender") ?: "Male",
                            location = dDoc.getString("location") ?: "Kolar",
                            pinCode = dDoc.getString("pinCode") ?: "",
                            donationCount = dDoc.getLong("donationCount")?.toInt() ?: 0
                        )
                        onResult(donorMapped, null)
                    }
                } else if (role == "hospital") {
                    db.collection("hospitals").document(uid).get().addOnSuccessListener { hDoc ->
                        val hospital = HospitalStaff(
                            phoneNumber = hDoc.getString("phoneNumber") ?: "",
                            hospitalName = hDoc.getString("hospitalName") ?: "",
                            staffName = hDoc.getString("staffName") ?: "",
                            department = hDoc.getString("department") ?: "",
                            location = hDoc.getString("location") ?: ""
                        )
                        onResult(null, hospital)
                    }
                } else onResult(null, null)
            } else onResult(null, null)
        }.addOnFailureListener { onResult(null, null) }
    }

    fun observeEmergencyRequests(onUpdate: (List<EmergencyRequest>) -> Unit) {
        firestore?.collection("emergencyRequests")
            ?.whereEqualTo("status", "ACTIVE")
            ?.orderBy("postedAt", Query.Direction.DESCENDING)
            ?.addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                val requests = snapshot.documents.mapNotNull { doc ->
                    val postedAt = doc.getTimestamp("postedAt")?.toDate()?.time ?: System.currentTimeMillis()
                    val diff = (System.currentTimeMillis() - postedAt) / 60000
                    val urgencyStr = doc.getString("urgency")?.lowercase(Locale.ROOT)?.replaceFirstChar { 
                        if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() 
                    } ?: "Normal"
                    
                    EmergencyRequest(
                        requestId = doc.id,
                        hospitalName = doc.getString("hospitalName") ?: "",
                        bloodGroup = doc.getString("bloodGroup") ?: "",
                        unitsNeeded = doc.getLong("unitsNeeded")?.toInt() ?: 1,
                        urgency = runCatching { Urgency.valueOf(urgencyStr) }.getOrDefault(Urgency.Normal),
                        notes = doc.getString("notes") ?: "",
                        location = doc.getString("location") ?: "",
                        postedMinutesAgo = diff.toInt(),
                        responderCount = doc.getLong("responderCount")?.toInt() ?: 0,
                        distanceKm = 1.0,
                        status = doc.getString("status") ?: "ACTIVE"
                    )
                }
                onUpdate(requests)
            }
    }

    fun registerDonor(donor: Donor, onDone: () -> Unit) {
        val db = firestore ?: run { onDone(); return }
        val uid = auth?.currentUser?.uid ?: donor.phoneNumber
        val payload = hashMapOf(
            "name" to donor.name, "age" to donor.age, "bloodGroup" to donor.bloodGroup,
            "gender" to donor.gender, "location" to donor.location, "pinCode" to donor.pinCode,
            "phoneNumber" to donor.phoneNumber, "status" to "AVAILABLE", "donationCount" to 0,
            "role" to "donor", "registrationDate" to FieldValue.serverTimestamp()
        )
        db.collection("donors").document(uid).set(payload)
        db.collection("users").document(uid).set(mapOf("role" to "donor", "registrationComplete" to true))
        subscribeToTopic(donor.bloodGroup, donor.location)
        onDone()
    }

    fun registerHospital(staff: HospitalStaff, onDone: (Boolean, String) -> Unit) {
        val db = firestore ?: run { onDone(true, "Hospital registered locally"); return }
        val uid = auth?.currentUser?.uid ?: staff.phoneNumber
        val payload = hashMapOf(
            "hospitalName" to staff.hospitalName, "staffName" to staff.staffName,
            "department" to staff.department, "location" to staff.location,
            "phoneNumber" to staff.phoneNumber,
            "registrationDate" to FieldValue.serverTimestamp(), "role" to "hospital"
        )
        db.collection("hospitals").document(uid).set(payload)
        db.collection("users").document(uid).set(mapOf("role" to "hospital", "registrationComplete" to true))
        onDone(true, "Hospital registered")
    }

    fun postEmergency(request: EmergencyRequest, onDone: () -> Unit) {
        val db = firestore ?: run { onDone(); return }
        val payload = hashMapOf(
            "hospitalName" to request.hospitalName, "bloodGroup" to request.bloodGroup,
            "unitsNeeded" to request.unitsNeeded, "urgency" to request.urgency.name.uppercase(),
            "notes" to request.notes, "location" to request.location,
            "postedAt" to FieldValue.serverTimestamp(), "status" to "ACTIVE",
            "responderCount" to 0, "responders" to emptyList<String>()
        )
        db.collection("emergencyRequests").add(payload)
        onDone()
    }

    fun respondToEmergency(requestId: String, donor: Donor, onDone: () -> Unit) {
        val uid = auth?.currentUser?.uid ?: donor.phoneNumber
        firestore?.collection("emergencyRequests")?.document(requestId)?.update(
            mapOf("responderCount" to FieldValue.increment(1), "responders" to FieldValue.arrayUnion(uid))
        )
        onDone()
    }

    fun markDonated(donor: Donor): Donor {
        val today = LocalDate.now()
        val next = today.plusDays(90)
        val db = firestore ?: return donor.copy(status = DonorStatus.Ineligible, lastDonationDate = today, nextEligibleDate = next, donationCount = donor.donationCount + 1)
        val uid = auth?.currentUser?.uid ?: donor.phoneNumber
        db.collection("donors").document(uid).update(
            mapOf("lastDonationDate" to today.toString(), "nextEligibleDate" to next.toString(), "status" to "INELIGIBLE", "donationCount" to FieldValue.increment(1))
        )
        return donor.copy(status = DonorStatus.Ineligible, lastDonationDate = today, nextEligibleDate = next, donationCount = donor.donationCount + 1)
    }

    fun signOut() { auth?.signOut() }

    fun sampleResponders() = listOf(
        Responder("donor_1", "Arjun Kumar", "+919900001111", 1.2, 5),
        Responder("donor_2", "Meera S", "+919900002222", 2.0, 9),
        Responder("donor_3", "Ravi N", "+919900003333", 3.4, 16, confirmed = true)
    )

    fun sampleRequests() = listOf(
        EmergencyRequest(
            requestId = "sample_o_positive",
            hospitalName = "Kolar District Hospital",
            bloodGroup = "O+",
            unitsNeeded = 3,
            urgency = Urgency.Critical,
            notes = "Accident case in emergency ward. Donors who can arrive within 30 minutes preferred.",
            location = "Kolar",
            postedMinutesAgo = 12,
            responderCount = 3,
            distanceKm = 2.3
        ),
        EmergencyRequest(
            requestId = "sample_ab_negative",
            hospitalName = "R L Jalappa Hospital",
            bloodGroup = "AB-",
            unitsNeeded = 1,
            urgency = Urgency.Normal,
            notes = "Scheduled transfusion support required today.",
            location = "Tamaka",
            postedMinutesAgo = 38,
            responderCount = 1,
            distanceKm = 5.1
        )
    )

    private fun subscribeToTopic(bloodGroup: String, location: String) {
        val topic = "${bloodGroup}_${location}".replace("+", "pos").replace("-", "neg")
        messaging?.subscribeToTopic(topic)
    }
}
