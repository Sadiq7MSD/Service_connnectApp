package com.serviceconnect.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.serviceconnect.app.network.*
import com.serviceconnect.app.ui.theme.*
import kotlinx.coroutines.launch
import android.util.Patterns

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderRegisterScreen(navController: NavController) {
    // --- Form State ---
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var selectedService by remember { mutableStateOf(1) }
    var hourlyRate by remember { mutableStateOf("") }
    var experienceYears by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") } // Optional field

    // --- Error State ---
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    var hourlyRateError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var cityError by remember { mutableStateOf<String?>(null) }
    var pincodeError by remember { mutableStateOf<String?>(null) }

    // --- UI State ---
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) } // For Service Dropdown

    val scope = rememberCoroutineScope()

    val services = listOf(
        1 to "Cleaner",
        2 to "Electrician",
        3 to "Painter",
        4 to "Salon",
        5 to "Carpenter",
        6 to "Mechanic"
    )

    // --- Success Dialog ---
    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green500, modifier = Modifier.size(48.dp)) },
            title = { Text("Registration Submitted!", fontWeight = FontWeight.Bold) },
            text = { Text("Your registration is pending approval. You'll be able to login once an admin approves your account.") },
            confirmButton = {
                Button(
                    onClick = { navController.navigate("provider_login") { popUpTo("provider_register") { inclusive = true } } },
                    colors = ButtonDefaults.buttonColors(containerColor = Blue500)
                ) { Text("Go to Login") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A2E))) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF2A2A3E), Color(0xFF1A1A2E))))
        ) {
            IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.padding(8.dp)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text("Join as Provider", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Start earning today", fontSize = 16.sp, color = Gray400)
            }
        }

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp)) {

            // 1. FULL NAME (Letters Only)
            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    if (it.matches(Regex("^[a-zA-Z ]*$"))) {
                        fullName = it
                        nameError = null
                    }
                },
                label = { Text("Full Name", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = Gray400) },
                modifier = Modifier.fillMaxWidth(),
                isError = nameError != null,
                supportingText = { nameError?.let { Text(it, color = Red500) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 2. EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; emailError = null },
                label = { Text("Email", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Email, null, tint = Gray400) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = emailError != null,
                supportingText = { emailError?.let { Text(it, color = Red500) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 3. PHONE (10 Digits)
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                        phone = it
                        phoneError = null
                    }
                },
                label = { Text("Phone", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = Gray400) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = phoneError != null,
                supportingText = { phoneError?.let { Text(it, color = Red500) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 4. SERVICE DROPDOWN
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = services.find { it.first == selectedService }?.second ?: "",
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Service Type", color = Gray400) },
                    leadingIcon = { Icon(Icons.Default.Category, null, tint = Gray400) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    services.forEach { (id, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = { selectedService = id; expanded = false }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // 5. HOURLY RATE & EXPERIENCE
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = hourlyRate,
                    onValueChange = { hourlyRate = it; hourlyRateError = null },
                    label = { Text("Hourly Rate (₹)", color = Gray400) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = hourlyRateError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = experienceYears,
                    onValueChange = { experienceYears = it },
                    label = { Text("Experience (yrs)", color = Gray400) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
            }
            if (hourlyRateError != null) {
                Text(hourlyRateError!!, color = Red500, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))

            // 6. DESCRIPTION
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("About You (Optional)", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Description, null, tint = Gray400) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 7. ADDRESS
            OutlinedTextField(
                value = address,
                onValueChange = { address = it; addressError = null },
                label = { Text("Address", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Home, null, tint = Gray400) },
                modifier = Modifier.fillMaxWidth(),
                isError = addressError != null,
                supportingText = { addressError?.let { Text(it, color = Red500) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 8. CITY & PINCODE (Mandatory)
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it; cityError = null },
                    label = { Text("City", color = Gray400) },
                    modifier = Modifier.weight(1f),
                    isError = cityError != null,
                    supportingText = { if (cityError != null) Text(cityError!!, color = Red500) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
                Spacer(modifier = Modifier.width(12.dp))

                // PINCODE (Auto-fix Logic)
                OutlinedTextField(
                    value = pincode,
                    onValueChange = { input ->
                        val sanitized = input.filter { it.isDigit() }
                        pincode = sanitized.take(6)
                        if (pincode.length == 6) pincodeError = null
                    },
                    label = { Text("Pincode", color = Gray400) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = pincodeError != null,
                    supportingText = { if (pincodeError != null) Text(pincodeError!!, color = Red500) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // 9. AADHAAR (Optional)
            OutlinedTextField(
                value = aadhaar,
                onValueChange = { aadhaar = it },
                label = { Text("Aadhaar (Optional)", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Badge, null, tint = Gray400) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 10. PASSWORD (No Spaces)
            OutlinedTextField(
                value = password,
                onValueChange = { input ->
                    if (!input.contains(" ")) {
                        password = input
                        passwordError = null
                    }
                },
                label = { Text("Password", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Gray400) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null, tint = Gray400
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = passwordError != null,
                supportingText = { passwordError?.let { Text(it, color = Red500) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 11. CONFIRM PASSWORD (No Spaces + Eye)
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { input ->
                    if (!input.contains(" ")) {
                        confirmPassword = input
                        confirmPasswordError = null
                    }
                },
                label = { Text("Confirm Password", color = Gray400) },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Gray400) },
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null, tint = Gray400
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = confirmPasswordError != null,
                supportingText = { confirmPasswordError?.let { Text(it, color = Red500) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // SUBMIT BUTTON
            Button(
                onClick = {
                    // --- VALIDATION LOGIC ---
                    var isValid = true

                    // Name
                    if (fullName.isBlank()) { nameError = "Required"; isValid = false }
                    else if (!fullName.matches(Regex("^[a-zA-Z ]+$"))) { nameError = "Letters only"; isValid = false }

                    // Email
                    if (email.isBlank()) { emailError = "Required"; isValid = false }
                    else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailError = "Invalid email"; isValid = false }

                    // Phone
                    if (phone.length != 10) { phoneError = "10 digits required"; isValid = false }

                    // Address / City / Pincode
                    if (address.isBlank()) { addressError = "Required"; isValid = false }
                    if (city.isBlank()) { cityError = "Required"; isValid = false }
                    if (pincode.length != 6) { pincodeError = "6 digits"; isValid = false }

                    // Rates
                    if (hourlyRate.isBlank()) { hourlyRateError = "Required"; isValid = false }

                    // Password
                    if (password.length < 6) { passwordError = "Min 6 chars"; isValid = false }
                    if (password != confirmPassword) { confirmPasswordError = "Mismatch"; isValid = false }

                    if (!isValid) return@Button

                    // Submit
                    isLoading = true
                    scope.launch {
                        try {
                            val response = RetrofitClient.apiService.registerProvider(
                                ProviderRegisterRequest(
                                    full_name = fullName, email = email, phone = phone, password = password,
                                    service_id = selectedService, hourly_rate = hourlyRate.toDoubleOrNull() ?: 0.0,
                                    experience_years = experienceYears.toIntOrNull() ?: 0, description = description,
                                    address = address, city = city, pincode = pincode, aadhaar = aadhaar
                                )
                            )
                            if (response.isSuccessful && response.body()?.success == true) {
                                showSuccess = true
                            } else {
                                passwordError = response.body()?.message ?: "Registration failed"
                            }
                        } catch (e: Exception) {
                            passwordError = "Network error: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue500),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(Modifier.size(24.dp), Color.White)
                else Text("Submit Registration", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Already registered? ", color = Gray400)
                Text("Sign In", color = Blue500, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { navController.popBackStack() })
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Helper for consistent Dark Mode colors
@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Blue500,
    unfocusedBorderColor = Color(0xFF3A3A4E),
    focusedContainerColor = Color(0xFF2A2A3E),
    unfocusedContainerColor = Color(0xFF2A2A3E),
    errorBorderColor = Red500,
    errorLabelColor = Red500
)