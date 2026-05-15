package com.jeevabindu.app.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.ChatMessage
import com.jeevabindu.app.data.Donor
import com.jeevabindu.app.data.DonorStatus
import com.jeevabindu.app.data.EmergencyRequest
import com.jeevabindu.app.data.HospitalStaff
import com.jeevabindu.app.data.JeevaRepository
import com.jeevabindu.app.data.Responder
import com.jeevabindu.app.data.Urgency
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppUiState(
    val email: String = "",
    val phoneNumber: String = "",
    val donor: Donor? = null,
    val hospital: HospitalStaff? = null,
    val requests: List<EmergencyRequest> = emptyList(),
    val responders: List<Responder> = emptyList(),
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage("Hello, I am Jeeva. Ask me about blood donation eligibility or preparation.", false)
    ),
    val toastMessage: String? = null,
    val isNewUser: Boolean = false,
    val isLoading: Boolean = true
)

class AppViewModel : ViewModel() {
    private val repository = JeevaRepository()

    var uiState = mutableStateOf(AppUiState())
        private set

    init {
        // Load samples immediately to ensure UI has something to draw
        uiState.value = uiState.value.copy(
            requests = repository.sampleRequests(),
            responders = repository.sampleResponders()
        )
        
        refreshData()
    }

    private fun refreshData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Non-blocking observation
                repository.observeEmergencyRequests { updatedRequests ->
                    viewModelScope.launch(Dispatchers.Main) {
                        uiState.value = uiState.value.copy(requests = updatedRequests)
                    }
                }
                
                val uid = repository.getCurrentUserId()
                if (uid != null) {
                    repository.fetchUserProfile(uid) { donor, hospital ->
                        viewModelScope.launch(Dispatchers.Main) {
                            uiState.value = uiState.value.copy(
                                donor = donor,
                                hospital = hospital,
                                email = repository.getCurrentUserEmail() ?: "",
                                isNewUser = donor == null && hospital == null,
                                isLoading = false
                            )
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        uiState.value = uiState.value.copy(isLoading = false)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState.value = uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    fun handleGoogleSignIn(idToken: String, onDone: (Boolean, String) -> Unit) {
        repository.signInWithGoogle(idToken) { success, message ->
            if (success) {
                repository.getCurrentUserId()?.let { loadProfileDirectly(it) }
            }
            onDone(success, message)
        }
    }

    private fun loadProfileDirectly(uid: String) {
        repository.fetchUserProfile(uid) { donor, hospital ->
            uiState.value = uiState.value.copy(
                donor = donor,
                hospital = hospital,
                email = repository.getCurrentUserEmail() ?: "",
                isNewUser = donor == null && hospital == null
            )
        }
    }

    fun verifyPhoneOtp(phoneNumber: String, otp: String, onDone: (Boolean, String) -> Unit) {
        val cleanedPhone = phoneNumber.filter(Char::isDigit).takeLast(10)
        if (cleanedPhone.length != 10) {
            onDone(false, "Enter a valid 10 digit phone number")
            return
        }
        if (otp.length != 6) {
            onDone(false, "Enter the 6 digit OTP")
            return
        }

        val formattedPhone = "+91$cleanedPhone"
        uiState.value = uiState.value.copy(
            phoneNumber = formattedPhone,
            isNewUser = uiState.value.donor == null && uiState.value.hospital == null
        )
        onDone(true, "Phone verified")
    }

    fun registerDonor(donor: Donor, onDone: () -> Unit) {
        repository.registerDonor(donor) {
            uiState.value = uiState.value.copy(donor = donor, phoneNumber = donor.phoneNumber, isNewUser = false)
            onDone()
        }
    }

    fun registerHospital(staff: HospitalStaff, onDone: (Boolean, String) -> Unit) {
        repository.registerHospital(staff) { ok, message ->
            if (ok) uiState.value = uiState.value.copy(hospital = staff, phoneNumber = staff.phoneNumber, isNewUser = false)
            onDone(ok, message)
        }
    }

    fun postEmergency(bloodGroup: String, units: Int, urgency: Urgency, notes: String, location: String) {
        val hospital = uiState.value.hospital ?: return
        val request = EmergencyRequest(
            requestId = "",
            hospitalName = hospital.hospitalName,
            bloodGroup = bloodGroup,
            unitsNeeded = units,
            urgency = urgency,
            notes = notes,
            location = location,
            postedMinutesAgo = 0,
            responderCount = 0,
            distanceKm = 1.0
        )
        repository.postEmergency(request) {
            val localRequest = request.copy(
                requestId = "local_${System.currentTimeMillis()}",
                postedMinutesAgo = 0
            )
            uiState.value = uiState.value.copy(
                requests = listOf(localRequest) + uiState.value.requests,
                toastMessage = "Alert sent to nearby donors"
            )
        }
    }

    fun respondToEmergency(request: EmergencyRequest) {
        val donor = uiState.value.donor ?: return
        repository.respondToEmergency(request.requestId, donor) {
            uiState.value = uiState.value.copy(toastMessage = "Thank you. Hospital staff can contact you shortly.")
        }
    }

    fun markDonated() {
        val donor = uiState.value.donor ?: return
        uiState.value = uiState.value.copy(
            donor = repository.markDonated(donor),
            toastMessage = "Donation recorded. You will be eligible again after 90 days."
        )
    }

    fun revealResponderPhone(donorId: String) {
        uiState.value = uiState.value.copy(
            responders = uiState.value.responders.map {
                if (it.donorId == donorId) it.copy(phoneRevealed = true) else it
            }
        )
    }

    fun confirmResponder(donorId: String) {
        uiState.value = uiState.value.copy(
            responders = uiState.value.responders.map {
                if (it.donorId == donorId) it.copy(confirmed = true) else it
            }
        )
    }

    fun askJeeva(question: String) {
        if (question.isBlank()) return
        val answer = when {
            question.contains("how often", ignoreCase = true) ->
                "Most healthy donors should wait about 90 days before donating whole blood again."
            else -> "Healthy adults aged 18 to 65 may usually donate."
        }
        uiState.value = uiState.value.copy(
            chatMessages = uiState.value.chatMessages + ChatMessage(question, true) + ChatMessage(answer, false)
        )
    }

    fun logout() {
        repository.signOut()
        uiState.value = uiState.value.copy(email = "", donor = null, hospital = null, isNewUser = false)
    }

    fun clearToast() {
        uiState.value = uiState.value.copy(toastMessage = null)
    }
}
