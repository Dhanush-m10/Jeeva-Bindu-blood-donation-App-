package com.jeevabindu.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jeevabindu.app.R
import com.jeevabindu.app.data.ChatMessage
import com.jeevabindu.app.data.Donor
import com.jeevabindu.app.data.DonorStatus
import com.jeevabindu.app.data.EmergencyRequest
import com.jeevabindu.app.data.HospitalStaff
import com.jeevabindu.app.data.Responder
import com.jeevabindu.app.data.Urgency
import com.jeevabindu.app.data.bloodGroups
import com.jeevabindu.app.data.departments
import com.jeevabindu.app.data.genderOptions
import com.jeevabindu.app.data.hospitals
import com.jeevabindu.app.data.talukaLocations
import com.jeevabindu.app.ui.theme.JeevaBinduColors

private object Routes {
    const val Auth = "auth"
    const val DonorRegistration = "donor_registration"
    const val HospitalRegistration = "hospital_registration"
    const val DonorDashboard = "donor_dashboard"
    const val HospitalDashboard = "hospital_dashboard"
    const val DonorProfile = "donor_profile"
    const val EmergencyDetail = "emergency_detail"
    const val Responders = "responders"
}

@Composable
fun JeevaBinduApp(viewModel: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val state = viewModel.uiState.value
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Auth,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.Auth) {
                AuthScreen(
                    onVerifyPhone = viewModel::verifyPhoneOtp,
                    onDonor = { navController.navigate(Routes.DonorRegistration) },
                    onHospital = { navController.navigate(Routes.HospitalRegistration) },
                    onExistingDonor = {
                        navController.navigate(Routes.DonorDashboard) {
                            popUpTo(Routes.Auth) { inclusive = true }
                        }
                    },
                    onExistingHospital = {
                        navController.navigate(Routes.HospitalDashboard) {
                            popUpTo(Routes.Auth) { inclusive = true }
                        }
                    },
                    isNewUser = state.isNewUser,
                    donor = state.donor,
                    hospital = state.hospital
                )
            }
            composable(Routes.DonorRegistration) {
                DonorRegistrationScreen(state.phoneNumber, viewModel::registerDonor) {
                    navController.navigate(Routes.DonorDashboard) {
                        popUpTo(Routes.Auth) { inclusive = true }
                    }
                }
            }
            composable(Routes.HospitalRegistration) {
                HospitalRegistrationScreen(state.phoneNumber, viewModel::registerHospital) {
                    navController.navigate(Routes.HospitalDashboard) {
                        popUpTo(Routes.Auth) { inclusive = true }
                    }
                }
            }
            composable(Routes.DonorDashboard) {
                DonorDashboardScreen(
                    donor = state.donor ?: return@composable,
                    requests = state.requests,
                    onOpenDetail = { navController.navigate("${Routes.EmergencyDetail}/${it.requestId}") },
                    onOpenProfile = { navController.navigate(Routes.DonorProfile) },
                    onLogout = {
                        viewModel.logout()
                        navController.navigate(Routes.Auth) { popUpTo(0) }
                    },
                    chatMessages = state.chatMessages,
                    onAskJeeva = viewModel::askJeeva
                )
            }
            composable(Routes.HospitalDashboard) {
                HospitalDashboardScreen(
                    hospital = state.hospital ?: return@composable,
                    requests = state.requests,
                    onPost = viewModel::postEmergency,
                    onResponders = { navController.navigate("${Routes.Responders}/${it.requestId}") },
                    onLogout = {
                        viewModel.logout()
                        navController.navigate(Routes.Auth) { popUpTo(0) }
                    }
                )
            }
            composable(Routes.DonorProfile) {
                DonorProfileScreen(
                    donor = state.donor ?: return@composable,
                    onBack = navController::popBackStack,
                    onMarkDonated = viewModel::markDonated,
                    onLogout = {
                        viewModel.logout()
                        navController.navigate(Routes.Auth) { popUpTo(0) }
                    }
                )
            }
            composable(
                route = "${Routes.EmergencyDetail}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request = state.requests.firstOrNull { it.requestId == requestId }
                if (request != null) {
                    EmergencyDetailScreen(
                        donor = state.donor ?: return@composable,
                        request = request,
                        onBack = navController::popBackStack,
                        onComing = { viewModel.respondToEmergency(request) }
                    )
                }
            }
            composable(
                route = "${Routes.Responders}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request = state.requests.firstOrNull { it.requestId == requestId }
                if (request != null) {
                    ResponderScreen(
                        request = request,
                        responders = state.responders,
                        onBack = navController::popBackStack,
                        onReveal = viewModel::revealResponderPhone,
                        onConfirm = viewModel::confirmResponder
                    )
                }
            }
        }
    }
}

@Composable
private fun GradientBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(JeevaBinduColors.SurgicalWhite, JeevaBinduColors.LightCobalt)
                )
            )
    ) {
        content()
    }
}

@Composable
private fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = JeevaBinduColors.CobaltBlue
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(32.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceDropdown(
    label: String,
    value: String,
    options: List<String>,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        onChange(it)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BloodBadge(text: String, modifier: Modifier = Modifier, large: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(if (large) 28.dp else 12.dp),
        color = JeevaBinduColors.BloodTypeBackground,
        modifier = modifier
    ) {
        Text(
            text = text,
            color = JeevaBinduColors.BloodTypeText,
            fontWeight = FontWeight.Bold,
            fontSize = if (large) 42.sp else 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                horizontal = if (large) 28.dp else 14.dp,
                vertical = if (large) 20.dp else 8.dp
            )
        )
    }
}

@Composable
private fun AuthScreen(
    onVerifyPhone: (String, String, (Boolean, String) -> Unit) -> Unit,
    onDonor: () -> Unit,
    onHospital: () -> Unit,
    onExistingDonor: () -> Unit,
    onExistingHospital: () -> Unit,
    isNewUser: Boolean,
    donor: Donor?,
    hospital: HospitalStaff?
) {
    var message by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(donor, hospital) {
        if (donor != null) onExistingDonor()
        else if (hospital != null) onExistingHospital()
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_blood_drop),
                contentDescription = "Jeeva-Bindu blood drop logo",
                modifier = Modifier.size(120.dp)
            )
            Text("Jeeva-Bindu", style = MaterialTheme.typography.displayLarge)
            Text(
                "Saving Lives One Alert at a Time",
                color = JeevaBinduColors.SlateGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
            )

            if (donor == null && hospital == null && !isNewUser) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Phone verification", fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                            label = { Text("Mobile number") },
                            prefix = { Text("+91 ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                        if (otpSent) {
                            OutlinedTextField(
                                value = otp,
                                onValueChange = { otp = it.filter(Char::isDigit).take(6) },
                                label = { Text("6 digit OTP") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = JeevaBinduColors.CobaltBlue,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            AppButton(
                                text = if (otpSent) "Verify OTP" else "Send OTP",
                                onClick = {
                                    if (!otpSent) {
                                        if (phone.length == 10) {
                                            otpSent = true
                                            otp = "123456"
                                            message = "Demo OTP filled. Replace with Firebase Phone Auth for production."
                                        } else {
                                            message = "Enter a valid 10 digit phone number"
                                        }
                                    } else {
                                        isLoading = true
                                        onVerifyPhone(phone, otp) { success, msg ->
                                            isLoading = false
                                            message = msg
                                            if (!success) otpSent = true
                                        }
                                    }
                                },
                                enabled = if (otpSent) otp.length == 6 else phone.length == 10,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (message.isNotBlank()) {
                Text(
                    message,
                    color = JeevaBinduColors.EmergencyRed,
                    modifier = Modifier.padding(top = 10.dp),
                    textAlign = TextAlign.Center
                )
            }

            if (isNewUser) {
                Spacer(Modifier.height(22.dp))
                Text("Phone verified. Select your role:", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                RoleCard(
                    title = "I want to DONATE blood",
                    subtitle = "Register as a verified local donor",
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = JeevaBinduColors.EmergencyRed) },
                    onClick = onDonor
                )
                Spacer(Modifier.height(10.dp))
                RoleCard(
                    title = "I'm posting for a HOSPITAL",
                    subtitle = "Create emergency blood requests",
                    icon = { Icon(Icons.Default.LocalHospital, contentDescription = null, tint = JeevaBinduColors.CobaltBlue) },
                    onClick = onHospital
                )
            }
        }
    }
}

@Composable
private fun RoleCard(title: String, subtitle: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = JeevaBinduColors.LightCobalt, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) { icon() }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = JeevaBinduColors.BorderGrey, maxLines = 2)
            }
        }
    }
}

@Composable
private fun DonorRegistrationScreen(
    initialPhone: String,
    onRegister: (Donor, () -> Unit) -> Unit,
    onDone: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("18") }
    var bloodGroup by remember { mutableStateOf(bloodGroups.first()) }
    var gender by remember { mutableStateOf(genderOptions.first()) }
    var location by remember { mutableStateOf(talukaLocations.first()) }
    var pinCode by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(initialPhone.filter(Char::isDigit).takeLast(10)) }
    val ageValue = age.toIntOrNull() ?: 0
    val nameValid = name.trim().length >= 3 && name.trim().all { it.isLetter() || it.isWhitespace() }
    val valid = nameValid && ageValue in 18..65 && pinCode.length == 6 && phone.length == 10

    FormScreen(title = "Donor Registration", subtitle = "Complete your profile") {
        Text("Step 1 of 1", color = JeevaBinduColors.CobaltBlue, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
            label = { Text("Contact Phone") },
            prefix = { Text("+91 ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = age,
            onValueChange = { age = it.filter(Char::isDigit).take(2) },
            label = { Text("Age") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        ChoiceDropdown("Blood Group", bloodGroup, bloodGroups, { bloodGroup = it })
        Spacer(Modifier.height(12.dp))
        GenderSelector(gender, { gender = it })
        Spacer(Modifier.height(12.dp))
        ChoiceDropdown("Location", location, talukaLocations, { location = it })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = pinCode,
            onValueChange = { pinCode = it.filter(Char::isDigit).take(6) },
            label = { Text("Pin Code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(20.dp))
        Text("Your phone number is kept private.", color = JeevaBinduColors.BorderGrey, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        AppButton(
            text = "Register as Donor",
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onRegister(
                    Donor(
                        phoneNumber = "+91$phone",
                        name = name.trim(),
                        age = ageValue,
                        bloodGroup = bloodGroup,
                        gender = gender,
                        location = location,
                        pinCode = pinCode
                    ),
                    onDone
                )
            }
        )
    }
}

@Composable
private fun GenderSelector(value: String, onChange: (String) -> Unit) {
    Text("Gender", fontWeight = FontWeight.SemiBold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        genderOptions.forEach { option ->
            Row(
                modifier = Modifier.clickable { onChange(option) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = value == option, onClick = { onChange(option) })
                Text(option)
            }
        }
    }
}

@Composable
private fun HospitalRegistrationScreen(
    initialPhone: String,
    onRegister: (HospitalStaff, (Boolean, String) -> Unit) -> Unit,
    onDone: () -> Unit
) {
    var hospitalName by remember { mutableStateOf(hospitals.first()) }
    var staffName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf(departments.first()) }
    var location by remember { mutableStateOf(talukaLocations.first()) }
    var phone by remember { mutableStateOf(initialPhone.filter(Char::isDigit).takeLast(10)) }
    var verificationCode by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val valid = staffName.length >= 3 && phone.length == 10 && verificationCode.length == 6

    FormScreen(title = "Hospital Registration", subtitle = "Authorized staff only") {
        ChoiceDropdown("Hospital Name", hospitalName, hospitals, { hospitalName = it })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = staffName,
            onValueChange = { staffName = it },
            label = { Text("Staff Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
            label = { Text("Hospital Contact") },
            prefix = { Text("+91 ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        ChoiceDropdown("Department", department, departments, { department = it })
        Spacer(Modifier.height(12.dp))
        ChoiceDropdown("Location / Address", location, talukaLocations, { location = it })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = verificationCode,
            onValueChange = { verificationCode = it.filter(Char::isDigit).take(6) },
            label = { Text("Hospital verification code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        
        if (error.isNotBlank()) {
            Text(error, color = JeevaBinduColors.EmergencyRed, modifier = Modifier.padding(top = 10.dp))
        }
        Spacer(Modifier.height(18.dp))
        AppButton(
            text = "Register Hospital Staff",
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (verificationCode != "112233") {
                    error = "Unauthorized - Contact Administrator"
                } else {
                    val staff = HospitalStaff(
                        phoneNumber = "+91$phone",
                        hospitalName = hospitalName,
                        staffName = staffName.trim(),
                        department = department,
                        location = location
                    )
                    onRegister(staff) { ok, message ->
                        if (ok) onDone() else error = message
                    }
                }
            }
        )
    }
}

@Composable
private fun FormScreen(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(subtitle, color = JeevaBinduColors.BorderGrey, modifier = Modifier.padding(bottom = 20.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DonorDashboardScreen(
    donor: Donor,
    requests: List<EmergencyRequest>,
    onOpenDetail: (EmergencyRequest) -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit,
    chatMessages: List<ChatMessage>,
    onAskJeeva: (String) -> Unit
) {
    var showChat by remember { mutableStateOf(false) }
    val matching = requests.filter { it.status == "ACTIVE" }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Jeeva-Bindu") },
                navigationIcon = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Open donor profile")
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showChat = true },
                icon = { Icon(Icons.Default.Chat, contentDescription = null) },
                text = { Text("Jeeva AI") },
                containerColor = JeevaBinduColors.CobaltBlue,
                contentColor = Color.White
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(JeevaBinduColors.SurgicalWhite)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DonorStatusAvatar(donor)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Hello, ${donor.name}", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            if (donor.status == DonorStatus.Available) "Ready to donate" else "${donor.daysRemaining} days left",
                            color = if (donor.status == DonorStatus.Available) JeevaBinduColors.ReadyGreen else JeevaBinduColors.EmergencyRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("Active Alerts", matching.size.toString(), Modifier.weight(1f))
                    StatCard("Donations", donor.donationCount.toString(), Modifier.weight(1f))
                    StatCard("Local Donors", "148", Modifier.weight(1f))
                }
            }
            if (matching.isEmpty()) {
                item { EmptyEmergencyState() }
            } else {
                items(matching, key = { it.requestId }) {
                    EmergencyRequestCard(it, onClick = { onOpenDetail(it) })
                }
            }
        }
    }

    if (showChat) {
        JeevaAiSheet(
            messages = chatMessages,
            onAsk = onAskJeeva,
            onDismiss = { showChat = false }
        )
    }
}

@Composable
private fun DonorStatusAvatar(donor: Donor) {
    val color = if (donor.status == DonorStatus.Available) JeevaBinduColors.ReadyGreen else JeevaBinduColors.EmergencyRed
    Box(contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier
                .size(82.dp)
                .border(4.dp, color, CircleShape),
            shape = CircleShape,
            color = Color.White
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    donor.name.firstOrNull()?.uppercase() ?: "D",
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = JeevaBinduColors.CobaltBlue
                )
            }
        }
        if (donor.status == DonorStatus.Ineligible) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = JeevaBinduColors.EmergencyRed,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(top = 62.dp)
            ) {
                Text("${donor.daysRemaining}d", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier, shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = JeevaBinduColors.CobaltBlue)
            Text(label, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
private fun EmergencyRequestCard(request: EmergencyRequest, onClick: () -> Unit) {
    val borderColor = if (request.urgency == Urgency.Critical) JeevaBinduColors.EmergencyRed else Color.Transparent
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalHospital, contentDescription = null, tint = JeevaBinduColors.CobaltBlue)
                Spacer(Modifier.width(8.dp))
                Text(request.hospitalName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (request.urgency == Urgency.Critical) CriticalBadge()
            }
            BloodBadge(request.bloodGroup)
            InfoRow(request)
            AppButton("VIEW DETAILS", onClick, Modifier.fillMaxWidth().height(52.dp))
        }
    }
}

@Composable
private fun CriticalBadge() {
    Surface(shape = RoundedCornerShape(24.dp), color = JeevaBinduColors.EmergencyRed) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("CRITICAL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun InfoRow(request: EmergencyRequest) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        IconText(Icons.Default.LocationOn, "${request.distanceKm} km")
        IconText(Icons.Default.AccessTime, "${request.postedMinutesAgo} mins")
        IconText(Icons.Default.People, "${request.responderCount} donors")
    }
}

@Composable
private fun IconText(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = JeevaBinduColors.BorderGrey, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = JeevaBinduColors.BorderGrey, fontSize = 13.sp)
    }
}

@Composable
private fun EmptyEmergencyState() {
    OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = JeevaBinduColors.ReadyGreen, modifier = Modifier.size(56.dp))
            Text("No emergencies right now.", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Text("You're a hero on standby.", color = JeevaBinduColors.BorderGrey, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HospitalDashboardScreen(
    hospital: HospitalStaff,
    requests: List<EmergencyRequest>,
    onPost: (String, Int, Urgency, String, String) -> Unit,
    onResponders: (EmergencyRequest) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(hospital.hospitalName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(JeevaBinduColors.SurgicalWhite)
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Post Request") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Active Requests") })
            }
            if (selectedTab == 0) {
                PostRequestForm(hospital, onPost)
            } else {
                ActiveRequestsList(requests.filter { it.status == "ACTIVE" }, onResponders)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmergencyDetailScreen(
    donor: Donor,
    request: EmergencyRequest,
    onBack: () -> Unit,
    onComing: () -> Unit
) {
    val context = LocalContext.current
    var confirmed by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Emergency Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(JeevaBinduColors.SurgicalWhite)
                .padding(padding)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BloodBadge(request.bloodGroup, large = true)
            Text(request.hospitalName, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (request.urgency == Urgency.Critical) JeevaBinduColors.EmergencyRed else JeevaBinduColors.CobaltBlue
            ) {
                Text(
                    if (request.urgency == Urgency.Critical) "CRITICAL EMERGENCY" else "Standard Request",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            DetailGrid(request)
            MapPlaceholder(request)

            if (request.notes.isNotBlank()) {
                OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Notes", fontWeight = FontWeight.Bold)
                        Text(request.notes, color = JeevaBinduColors.BorderGrey)
                    }
                }
            }

            if (donor.status == DonorStatus.Available) {
                AppButton(
                    text = if (confirmed) "RESPONSE SENT" else "I'M COMING",
                    onClick = {
                        onComing()
                        showConfirm = true
                        confirmed = true
                    },
                    enabled = !confirmed,
                    color = JeevaBinduColors.ReadyGreen,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                AppButton(
                    text = "You donated recently (${donor.daysRemaining} days left)",
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    color = JeevaBinduColors.IneligibleGrey
                )
                Text("Eligible again on ${donor.nextEligibleDate}", color = JeevaBinduColors.BorderGrey)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${request.hospitalPhone}")))
                    },
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Call")
                }
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${request.bloodGroup} blood needed at ${request.hospitalName}, ${request.location}.")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share alert"))
                    },
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            confirmButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Done") }
            },
            title = { Text("Thank you") },
            text = { Text("Hospital staff will contact you shortly.") }
        )
    }
}

@Composable
private fun DetailGrid(request: EmergencyRequest) {
    OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.fillMaxWidth()) {
                DetailCell("Distance", "${request.distanceKm} km", Icons.Default.LocationOn, Modifier.weight(1f))
                DetailCell("Time Posted", "${request.postedMinutesAgo} mins ago", Icons.Default.AccessTime, Modifier.weight(1f))
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth()) {
                DetailCell("Units", "${request.unitsNeeded} units", Icons.Default.Favorite, Modifier.weight(1f))
                DetailCell("Responders", "${request.responderCount} people", Icons.Default.People, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetailCell(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = JeevaBinduColors.CobaltBlue)
        Text(label, color = JeevaBinduColors.BorderGrey, fontSize = 13.sp)
        Text(value, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MapPlaceholder(request: EmergencyRequest) {
    OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().height(200.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(JeevaBinduColors.LightCobalt),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = JeevaBinduColors.EmergencyRed, modifier = Modifier.size(42.dp))
                Text(request.location, fontWeight = FontWeight.Bold)
                Text("Open with Google Maps after API key setup", color = JeevaBinduColors.BorderGrey)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ResponderScreen(
    request: EmergencyRequest,
    responders: List<Responder>,
    onBack: () -> Unit,
    onReveal: (String) -> Unit,
    onConfirm: (String) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    val filtered = responders.filter {
        filter == "All" || (filter == "Confirmed" && it.confirmed) || (filter == "Coming" && !it.confirmed)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Responders") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(JeevaBinduColors.SurgicalWhite)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        BloodBadge(request.bloodGroup)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("${request.unitsNeeded} units needed", fontWeight = FontWeight.Bold)
                            Text("${responders.size} total responders", color = JeevaBinduColors.BorderGrey)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Coming", "Confirmed").forEach {
                        FilterChip(selected = filter == it, onClick = { filter = it }, label = { Text(it) })
                    }
                }
            }
            items(filtered, key = { it.donorId }) { responder ->
                ResponderCard(responder, request, onReveal, onConfirm)
            }
        }
    }
}

@Composable
private fun ResponderCard(
    responder: Responder,
    request: EmergencyRequest,
    onReveal: (String) -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current
    ElevatedCard(shape = RoundedCornerShape(12.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = JeevaBinduColors.CobaltBlue)
                Spacer(Modifier.width(8.dp))
                Text(responder.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (responder.confirmed) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = JeevaBinduColors.ReadyGreen)
                }
            }
            IconText(Icons.Default.Call, if (responder.phoneRevealed) responder.phoneNumber else "Hidden - click to reveal")
            IconText(Icons.Default.LocationOn, "${responder.distanceKm} km away")
            IconText(Icons.Default.AccessTime, "Responded ${responder.respondedMinutesAgo} mins ago")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onReveal(responder.donorId) },
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null)
                }
                OutlinedButton(
                    onClick = {
                        val message = "Hello ${responder.name}, thank you for responding to our ${request.bloodGroup} blood request at ${request.hospitalName}. Can you reach within 30 minutes?"
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${responder.phoneNumber.filter(Char::isDigit)}?text=${Uri.encode(message)}")))
                    },
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("WhatsApp") }
                Button(
                    onClick = { onConfirm(responder.donorId) },
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Confirm") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DonorProfileScreen(
    donor: Donor,
    onBack: () -> Unit,
    onMarkDonated: () -> Unit,
    onLogout: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Donor Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Person, contentDescription = null) }, label = { Text("Profile") })
                NavigationBarItem(selected = false, onClick = onLogout, icon = { Icon(Icons.Default.Logout, contentDescription = null) }, label = { Text("Logout") })
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(JeevaBinduColors.SurgicalWhite)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DonorStatusAvatar(donor)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(donor.name, style = MaterialTheme.typography.headlineMedium)
                        BloodBadge(donor.bloodGroup)
                    }
                }
            }
            item { StatusCard(donor) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Donations", "${donor.donationCount} times", Modifier.weight(1f))
                    StatCard("Rank", "#23 in ${donor.location}", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Last", donor.lastDonationDate?.toString() ?: "None", Modifier.weight(1f))
                    StatCard("Next", donor.nextEligibleDate?.toString() ?: "Anytime", Modifier.weight(1f))
                }
            }
            item {
                OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Donation History", fontWeight = FontWeight.Bold)
                        Text("No recent hospital-confirmed entries in this preview.", color = JeevaBinduColors.BorderGrey)
                    }
                }
            }
            item {
                AppButton(
                    "MARK DONATED TODAY",
                    onClick = { showDialog = true },
                    enabled = donor.status == DonorStatus.Available,
                    color = JeevaBinduColors.ReadyGreen,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Settings", fontWeight = FontWeight.Bold)
                        SettingsLine("Enable push notifications", true)
                        SettingsLine("Available for emergency calls", donor.status == DonorStatus.Available)
                        TextButton(onClick = {}) { Text("Change location") }
                        TextButton(onClick = {}) { Text("Update blood group") }
                    }
                }
            }
        }
    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    onMarkDonated()
                    showDialog = false
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } },
            title = { Text("Did you donate blood today?") },
            text = { Text("This will mark you ineligible for 90 days.") }
        )
    }
}

@Composable
private fun StatusCard(donor: Donor) {
    val available = donor.status == DonorStatus.Available
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (available) Color(0xFFE8F8EE) else Color(0xFFFFEBEE)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (available) Icons.Default.CheckCircle else Icons.Default.AccessTime,
                contentDescription = null,
                tint = if (available) JeevaBinduColors.ReadyGreen else JeevaBinduColors.EmergencyRed,
                modifier = Modifier.size(38.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (available) "Ready to Donate" else "Recovery Period", fontWeight = FontWeight.Bold)
                Text(
                    if (available) "You can donate blood anytime" else "Next eligible date: ${donor.nextEligibleDate}",
                    color = JeevaBinduColors.BorderGrey
                )
            }
            if (!available) {
                CircularProgressIndicator(
                    progress = { ((90 - donor.daysRemaining).coerceIn(0, 90)) / 90f },
                    modifier = Modifier.size(44.dp),
                    color = JeevaBinduColors.ReadyGreen
                )
            }
        }
    }
}

@Composable
private fun SettingsLine(label: String, enabled: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (enabled) JeevaBinduColors.ReadyGreen else JeevaBinduColors.IneligibleGrey
        ) {
            Text(if (enabled) "On" else "Off", color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JeevaAiSheet(
    messages: List<ChatMessage>,
    onAsk: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var question by remember { mutableStateOf("") }
    val suggestions = listOf(
        "Who can donate blood?",
        "How often can I donate?",
        "What to eat before donating?",
        "Can I donate during medication?"
    )

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 620.dp)
                .padding(16.dp)
        ) {
            Text("Jeeva AI Assistant", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                suggestions.take(2).forEach { suggestion ->
                    AssistChip(onClick = { onAsk(suggestion) }, label = { Text(suggestion, maxLines = 1) })
                }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    ChatBubble(message)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Ask Jeeva") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onAsk(question)
                        question = ""
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (message.fromUser) JeevaBinduColors.CobaltBlue else JeevaBinduColors.LightCobalt,
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            Text(
                message.text,
                color = if (message.fromUser) Color.White else JeevaBinduColors.SlateGrey,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun PostRequestForm(
    hospital: HospitalStaff,
    onPost: (String, Int, Urgency, String, String) -> Unit
) {
    var bloodGroup by remember { mutableStateOf(bloodGroups.first()) }
    var units by remember { mutableIntStateOf(1) }
    var urgency by remember { mutableStateOf(Urgency.Normal) }
    var notes by remember { mutableStateOf("") }
    var location by remember { mutableStateOf(hospital.location) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ChoiceDropdown("Blood Group", bloodGroup, bloodGroups, { bloodGroup = it })
        UnitStepper(units = units, onMinus = { if (units > 1) units-- }, onPlus = { if (units < 10) units++ })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(selected = urgency == Urgency.Normal, onClick = { urgency = Urgency.Normal }, label = { Text("Normal") })
            FilterChip(selected = urgency == Urgency.Critical, onClick = { urgency = Urgency.Critical }, label = { Text("Critical") })
        }
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it.take(200) },
            label = { Text("Additional Notes") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        ChoiceDropdown("Hospital Location", location, talukaLocations, { location = it })
        AppButton(
            text = "POST EMERGENCY",
            modifier = Modifier.fillMaxWidth(),
            color = if (urgency == Urgency.Critical) JeevaBinduColors.EmergencyRed else JeevaBinduColors.CobaltBlue,
            onClick = { onPost(bloodGroup, units, urgency, notes, location) }
        )
    }
}

@Composable
private fun UnitStepper(units: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    OutlinedCard(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Units Needed", fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMinus) { Icon(Icons.Default.Remove, contentDescription = "Decrease units") }
                Text(units.toString(), fontWeight = FontWeight.Bold, fontSize = 24.sp, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                IconButton(onClick = onPlus) { Icon(Icons.Default.Add, contentDescription = "Increase units") }
            }
        }
    }
}

@Composable
private fun ActiveRequestsList(requests: List<EmergencyRequest>, onResponders: (EmergencyRequest) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(requests, key = { it.requestId }) { request ->
            ElevatedCard(shape = RoundedCornerShape(12.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BloodBadge(request.bloodGroup)
                        Spacer(Modifier.width(12.dp))
                        Text("${request.unitsNeeded} Units", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        if (request.urgency == Urgency.Critical) CriticalBadge()
                    }
                    IconText(Icons.Default.AccessTime, "Posted ${request.postedMinutesAgo} mins ago")
                    IconText(Icons.Default.People, "${request.responderCount} donors responded")
                    AppButton("VIEW RESPONDERS", { onResponders(request) }, Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = {},
                        shape = RoundedCornerShape(32.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("MARK FULFILLED") }
                }
            }
        }
    }
}
