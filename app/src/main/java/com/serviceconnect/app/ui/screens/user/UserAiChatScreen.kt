package com.serviceconnect.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.serviceconnect.app.network.RetrofitClient
import kotlinx.coroutines.launch

// Simple message data model
data class ChatMessage(val text: String, val isUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserAiChatScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 1. Initialize API & Classifier
    // Using '.apiService' as defined in your RetrofitClient object
    val apiService = remember { RetrofitClient.apiService }
    val intentClassifier = remember { IntentClassifier(apiService) }

    // 2. Chat State
    var messages by remember { mutableStateOf(listOf(
        ChatMessage("Hi! I'm ProFix AI. Ask me for a Cleaner, Electrician, Plumber, or describe your issue (e.g., 'My fan is broken').", false)
    )) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // 3. SERVICE MAPPING
    // Keys match exactly what your Python script prints (Case Sensitive)
    val serviceMap = mapOf(
        "Cleaner" to Pair(1, "Cleaner"),
        "Electrician" to Pair(2, "Electrician"),
        "Painter" to Pair(3, "Painter"),
        "Salon" to Pair(4, "Salon"),
        "Carpenter" to Pair(5, "Carpenter"),
        "Mechanic" to Pair(6, "Mechanic")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ProFix AI Support", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D9997))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8F9FA))
        ) {
            // --- Chat History ---
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { msg ->
                    ChatBubble(message = msg)
                }
                if (isLoading) {
                    item {
                        Text(
                            text = "Thinking...",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }

            // --- Input Area ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type here...") },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0D9997),
                        unfocusedBorderColor = Color.LightGray
                    ),
                    maxLines = 1,
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !isLoading) {
                            val userText = inputText
                            messages = messages + ChatMessage(userText, true)
                            inputText = ""
                            isLoading = true

                            // 4. NETWORK CALL (Using Coroutines)
                            scope.launch {
                                // Call server-side intent classification
                                val intent = intentClassifier.classify(userText)
                                isLoading = false

                                handleAiAction(intent, serviceMap, navController, userId) { reply ->
                                    messages = messages + ChatMessage(reply, false)
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D9997)),
                    enabled = !isLoading
                ) {
                    Icon(Icons.Default.Send, "Send", tint = Color.White)
                }
            }
        }
    }
}

// 5. LOGIC HANDLER
fun handleAiAction(
    intent: String,
    serviceMap: Map<String, Pair<Int, String>>,
    navController: NavController,
    userId: Int,
    onReply: (String) -> Unit
) {
    // A. Check if it matches a known Service (e.g., "Electrician")
    if (serviceMap.containsKey(intent)) {
        val (id, name) = serviceMap[intent]!!
        onReply("I understood you need a $name. Showing top-rated providers now...")

        // Navigate to your Provider List Screen
        navController.navigate("providers_list/$userId/$id/$name")
    }
    // B. Handle the specific "Not Trained" message from Python
    else if (intent.contains("trained for Profix AI", ignoreCase = true)) {
        onReply("I am sorry, but I am trained for Profix AI related services only. Please try asking for a Plumber, Electrician, or Mechanic.")
    }
    // C. Handle Fallback "General Repair"
    else if (intent.equals("General Repair", ignoreCase = true)) {
        val (id, name) = serviceMap["Mechanic"]!!
        onReply("It sounds like a general repair issue. Let me show you our mechanics.")
        navController.navigate("providers_list/$userId/$id/$name")
    }
    // D. Handle Fallback "Software Support"
    else if (intent.equals("Software Support", ignoreCase = true)) {
        onReply("It seems like a software issue. Unfortunately, we specialize in home services, but I can show you Electricians who might help with wiring.")
        val (id, name) = serviceMap["Electrician"]!!
        navController.navigate("providers_list/$userId/$id/$name")
    }
    // E. Completely Unknown
    else if (intent == "unknown") {
        onReply("I'm not sure what you mean. Try saying 'Plumber', 'Fan broken', or 'Need a haircut'.")
    }
    else {
        // Fallback for unexpected strings
        onReply("I heard '$intent', but I don't have a service for that yet.")
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isUser) Color(0xFF0D9997) else Color.White,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isUser) 16.dp else 2.dp,
                bottomEnd = if (message.isUser) 2.dp else 16.dp
            ),
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp),
                color = if (message.isUser) Color.White else Color.Black,
                fontSize = 15.sp
            )
        }
    }
}