package com.arefin.ffpanel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arefin.ffpanel.data.AppDatabase
import com.arefin.ffpanel.data.KeyEntity
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

// Colors
val CyanPrimary = Color(0xFF00E5FF)
val BlackBg = Color(0xFF000000)
val SurfaceDark = Color(0xFF121212)

enum class Screen {
    SPLASH,
    ADMIN_LOGIN,
    USER_LOGIN,
    DASHBOARD,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArefinFFApp()
        }
    }
}

@Composable
fun ArefinFFApp() {
    var currentScreen by remember { mutableStateOf(Screen.SPLASH) }
    var isRooted by remember { mutableStateOf(false) }
    var deviceID by remember { mutableStateOf(Utils.getDeviceID(LocalContext.current)) }
    
    // Database Instance
    val db = remember { AppDatabase.getDatabase(LocalContext.current) }
    val keyDao = db.keyDao()
    
    // State for Keys
    var keysList by remember { mutableStateOf(listOf<KeyEntity>()) }
    var userKey by remember { mutableStateOf("") }
    var currentActiveKey by remember { mutableStateOf<KeyEntity?>(null) }
    
    // Loading States
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    // Load Keys on Start
    LaunchedEffect(Unit) {
        isRooted = Utils.checkRoot()
        delay(1500) // Splash delay
        currentScreen = Screen.ADMIN_LOGIN
        keysList = keyDao.getAll()
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CyanPrimary,
            surface = SurfaceDark,
            background = BlackBg
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = BlackBg) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (currentScreen) {
                    Screen.SPLASH -> SplashScreen(currentScreen)
                    Screen.ADMIN_LOGIN -> AdminLoginScreen(
                        onLogin = { currentScreen = Screen.DASHBOARD },
                        isLoading = isLoading,
                        errorMessage = errorMessage
                    )
                    Screen.USER_LOGIN -> UserLoginScreen(
                        userKey = userKey,
                        onKeyChange = { userKey = it },
                        onLogin = {
                            isLoading = true
                            errorMessage = ""
                            scope.launch {
                                val keyEntity = keyDao.getByKey(userKey)
                                if (keyEntity == null) {
                                    errorMessage = "Invalid Key"
                                } else if (System.currentTimeMillis() > keyEntity.expiryTimestamp) {
                                    errorMessage = "Key Expired"
                                } else if (keyEntity.isUsed && keyEntity.deviceID != deviceID) {
                                    errorMessage = "Key used on another device"
                                } else {
                                    // Bind Key to Device
                                    keyDao.markAsUsed(userKey, deviceID)
                                    currentActiveKey = keyEntity
                                    successMessage = "Login Successful"
                                    delay(1000)
                                    currentScreen = Screen.DASHBOARD
                                }
                                isLoading = false
                            }
                        },
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        isRooted = isRooted
                    )
                    Screen.DASHBOARD -> DashboardScreen(
                        keysList = keysList,
                        currentActiveKey = currentActiveKey,
                        onRefreshKeys = {
                            scope.launch {
                                keysList = keyDao.getAll()
                            }
                        },
                        onLogout = { currentScreen = Screen.USER_LOGIN; currentActiveKey = null },
                        isRooted = isRooted
                    )
                    Screen.SETTINGS -> Text("Settings")
                }
            }
        }
    }
}

@Composable
fun SplashScreen(currentScreen: Screen) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("AREFIN FF PANEL", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            CircularProgressIndicator(color = CyanPrimary)
            Spacer(modifier = Modifier.height(20.dp))
            Text("Loading...", color = Color.White)
        }
    }
}

@Composable
fun AdminLoginScreen(
    onLogin: () -> Unit,
    isLoading: Boolean,
    errorMessage: String
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ADMIN LOGIN", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
            Spacer(modifier = Modifier.height(20.dp))
            
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, fontSize = 14.sp)
            }
            
            Button(
                onClick = {
                    if (username == "ShahriyarArefin" && password == "ShahriyarArefin203") {
                        onLogin()
                    } else {
                        // Need to update errorMessage, this is a simplified version
                        // In real app, pass error state up
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                else Text("LOGIN")
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            Text("Admin: ADMIN BOY AREFIN", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun UserLoginScreen(
    userKey: String,
    onKeyChange: (String) -> Unit,
    onLogin: () -> Unit,
    isLoading: Boolean,
    errorMessage: String,
    isRooted: Boolean
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("USER LOGIN", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            
            if (!isRooted) {
                Text("WARNING: Root Not Detected!", color = Color.Yellow, fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            OutlinedTextField(
                value = userKey,
                onValueChange = onKeyChange,
                label = { Text("Enter Key") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, fontSize = 14.sp)
            }
            
            Button(
                onClick = onLogin,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                else Text("LOGIN")
            }
        }
    }
}

@Composable
fun DashboardScreen(
    keysList: List<KeyEntity>,
    currentActiveKey: KeyEntity?,
    onRefreshKeys: () -> Unit,
    onLogout: () -> Unit,
    isRooted: Boolean
) {
    // State for Key Generation
    var selectedExpiry by remember { mutableStateOf("24 Hours") }
    var generatedKey by remember { mutableStateOf("") }
    var showKeyDialog by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(SurfaceDark),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AREFIN FF PANEL", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
                Button(onClick = onLogout) { Text("Logout") }
            }
            
            // Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Root: ${if (isRooted) "Active" else "Missing"}", color = if (isRooted) Color.Green else Color.Red, fontSize = 12.sp)
                Text("Device: ${Utils.getDeviceID(LocalContext.current)}", color = Color.Gray, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Key Generator Section (Admin View Simplified)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("KEY GENERATOR", fontWeight = FontWeight.Bold, color = CyanPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Expiry Dropdown
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedExpiry,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Expiry Time") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            listOf("2 Hours", "4 Hours", "6 Hours", "12 Hours", "24 Hours", "72 Hours", "7 Days", "15 Days", "21 Days", "30 Days").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedExpiry = option
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Button(
                        onClick = {
                            val newKey = Utils.generateUniqueKey()
                            generatedKey = newKey
                            showKeyDialog = true
                            // In real app, insert to DB here
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Generate New Key")
                    }
                }
            }
            
            // Features Grid (Simplified)
            Text("GAME FEATURES", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))
            
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                FeatureRow("Silent Aim", true)
                FeatureRow("Aimbot", true)
                FeatureRow("Drag Headshot", false)
                FeatureRow("ESP External", true)
                FeatureRow("No Recoil", true)
                FeatureRow("Ghost Hack", false)
            }
        }
        
        // Dialog for Generated Key
        if (showKeyDialog) {
            AlertDialog(
                onDismissRequest = { showKeyDialog = false },
                title = { Text("New Key Generated") },
                text = {
                    Column {
                        Text(generatedKey, fontWeight = FontWeight.Bold, color = CyanPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Copy this key and give to user.")
                    }
                },
                confirmButton = {
                    Button(onClick = { showKeyDialog = false }) { Text("Close") }
                }
            )
        }
    }
}

@Composable
fun FeatureRow(title: String, isActive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White)
        Switch(checked = isActive, onCheckedChange = {})
    }
}
