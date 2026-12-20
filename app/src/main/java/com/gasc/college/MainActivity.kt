@file:OptIn(ExperimentalMaterial3Api::class)

package com.gasc.college

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

private val GascNavy = Color(0xFF0F2942)
private val GascTeal = Color(0xFF0D9488)
private val GascBg = Color(0xFFF1F5F9)
private val GascError = Color(0xFFB91C1C)
private val GascSuccess = Color(0xFF15803D)

private val GascColors = lightColorScheme(
    primary = GascNavy,
    onPrimary = Color.White,
    secondary = GascTeal,
    onSecondary = Color.White,
    background = GascBg,
    surface = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

private enum class AppScreen { SPLASH, LOGIN, REGISTER, DASHBOARD }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = GascColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = GascBg) {
                    GascApp()
                }
            }
        }
    }
}

@Composable
private fun GascApp() {
    val context = LocalContext.current
    val store = remember { SessionStore(context) }
    val scope = rememberCoroutineScope()

    var screen by remember { mutableStateOf(AppScreen.SPLASH) }
    var session by remember { mutableStateOf<AuthSession?>(null) }
    var profile by remember { mutableStateOf<Profile?>(null) }
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var bannerIsError by remember { mutableStateOf(false) }

    suspend fun completeSignIn(newSession: AuthSession) {
        val warnings = SupabaseApi.syncPendingAfterLogin(store, newSession)
        val profRes = SupabaseApi.fetchProfile(newSession.accessToken, newSession.userId)
        val loaded = profRes.getOrElse {
            store.clearSession()
            bannerMessage = it.message ?: "Profile load aagala."
            bannerIsError = true
            screen = AppScreen.LOGIN
            return
        }
        if (loaded.status != "active") {
            SupabaseApi.signOut(newSession.accessToken)
            store.clearSession()
            bannerMessage = if (loaded.status == "rejected") {
                "Unga registration approve aagala. Admin-a contact pannunga."
            } else {
                "Unga account Admin approval-kku wait pannudhu."
            }
            bannerIsError = true
            screen = AppScreen.LOGIN
            return
        }
        if (loaded.role !in listOf("student", "faculty", "hod", "admin")) {
            SupabaseApi.signOut(newSession.accessToken)
            store.clearSession()
            bannerMessage = "Account role configure aagala."
            bannerIsError = true
            screen = AppScreen.LOGIN
            return
        }
        store.saveSession(newSession)
        session = newSession
        profile = loaded
        if (warnings.isNotEmpty()) {
            bannerMessage = warnings.joinToString(" | ")
            bannerIsError = true
        } else {
            bannerMessage = null
        }
        screen = AppScreen.DASHBOARD
    }

    LaunchedEffect(Unit) {
        val valid = SupabaseApi.ensureValidSession(store)
        if (valid == null) {
            screen = AppScreen.LOGIN
        } else {
            completeSignIn(valid)
        }
    }

    when (screen) {
        AppScreen.SPLASH -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GascNavy),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "GASC",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "MELVENGATAPURAM",
                        color = Color(0xFF5EEAD4),
                        fontSize = 13.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }

        AppScreen.LOGIN -> {
            LoginScreen(
                initialMessage = bannerMessage,
                initialIsError = bannerIsError,
                onLoginSuccess = { s ->
                    scope.launch { completeSignIn(s) }
                },
                onGoRegister = {
                    bannerMessage = null
                    screen = AppScreen.REGISTER
                }
            )
        }

        AppScreen.REGISTER -> {
            RegisterScreen(
                store = store,
                onGoLogin = { msg, isErr ->
                    bannerMessage = msg
                    bannerIsError = isErr
                    screen = AppScreen.LOGIN
                },
                onImmediateLogin = { s ->
                    scope.launch { completeSignIn(s) }
                }
            )
        }

        AppScreen.DASHBOARD -> {
            val activeSession = session
            val activeProfile = profile
            if (activeSession == null || activeProfile == null) {
                screen = AppScreen.LOGIN
            } else {
                DashboardScreen(
                    session = activeSession,
                    profile = activeProfile,
                    topNotice = bannerMessage,
                    topNoticeIsError = bannerIsError,
                    onClearTopNotice = { bannerMessage = null },
                    onRefreshProfile = {
                        scope.launch {
                            val fresh = SupabaseApi.ensureValidSession(store) ?: run {
                                store.clearSession()
                                session = null
                                profile = null
                                screen = AppScreen.LOGIN
                                return@launch
                            }
                            session = fresh
                            SupabaseApi.fetchProfile(fresh.accessToken, fresh.userId)
                                .onSuccess { profile = it }
                                .onFailure {
                                    bannerMessage = it.message
                                    bannerIsError = true
                                }
                        }
                    },
                    onLogout = {
                        scope.launch {
                            SupabaseApi.signOut(activeSession.accessToken)
                            store.clearSession()
                            session = null
                            profile = null
                            bannerMessage = null
                            screen = AppScreen.LOGIN
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StatusBanner(message: String?, isError: Boolean) {
    if (message.isNullOrBlank()) return
    Surface(
        color = if (isError) Color(0xFFFEE2E2) else Color(0xFFDCFCE7),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = message,
            color = if (isError) GascError else GascSuccess,
            fontSize = 13.sp,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun SectionCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GascNavy
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            content()
        }
    }
}

@Composable
private fun DropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color(0xFF0F172A),
                disabledBorderColor = Color(0xFF94A3B8),
                disabledLabelColor = Color(0xFF475569),
                disabledTrailingIconColor = Color(0xFF475569)
            )
        )
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DateField(
    label: String,
    value: String,
    onDatePicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    fun openPicker() {
        val cal = Calendar.getInstance()
        val parts = value.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                cal.set(y, (m - 1).coerceIn(0, 11), d.coerceIn(1, 31))
            }
        }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                onDatePicked(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("YYYY-MM-DD") },
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { openPicker() }
        )
    }
}

@Composable
private fun KeyValueRow(key: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(key, fontSize = 13.sp, color = Color(0xFF475569), modifier = Modifier.weight(0.45f))
        Text(
            value.ifBlank { "-" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF0F172A),
            modifier = Modifier.weight(0.55f)
        )
    }
    HorizontalDivider(color = Color(0xFFE2E8F0))
}

@Composable
private fun StatusPill(text: String, bg: Color = Color(0xFFCCFBF1), fg: Color = GascNavy) {
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun LoginScreen(
    initialMessage: String?,
    initialIsError: Boolean,
    onLoginSuccess: (AuthSession) -> Unit,
    onGoRegister: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPwd by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf(initialMessage) }
    var isErr by remember { mutableStateOf(initialIsError) }
    var showPublicNotices by remember { mutableStateOf(false) }

    LaunchedEffect(initialMessage, initialIsError) {
        msg = initialMessage
        isErr = initialIsError
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = GascNavy,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("GASC", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "MELVENGATAPURAM, RANIPET",
                    color = Color(0xFF5EEAD4),
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("College Management Portal", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SectionCard(title = "Portal Login") {
            StatusBanner(msg, isErr)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email ID") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPwd = !showPwd }) {
                        Icon(
                            if (showPwd) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        msg = "Email matrum Password podunga."
                        isErr = true
                        return@Button
                    }
                    loading = true
                    msg = null
                    scope.launch {
                        SupabaseApi.signIn(email, password)
                            .onSuccess { onLoginSuccess(it) }
                            .onFailure {
                                msg = it.message ?: "Login failed."
                                isErr = true
                            }
                        loading = false
                    }
                },
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onGoRegister) {
                    Text("New Registration →", color = GascNavy, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = { showPublicNotices = true }) {
                    Text("Notice Board", color = GascTeal)
                }
            }
        }
    }

    if (showPublicNotices) {
        PublicNoticesDialog(onDismiss = { showPublicNotices = false })
    }
}

@Composable
private fun PublicNoticesDialog(onDismiss: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        SupabaseApi.fetchNotices(null, 20)
            .onSuccess { notices = it }
            .onFailure { error = it.message }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("College Notices", color = GascNavy, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (loading) {
                    CircularProgressIndicator()
                } else if (error != null) {
                    Text(error ?: "", color = GascError)
                } else if (notices.isEmpty()) {
                    Text("No notices published yet.")
                } else {
                    notices.forEach { n ->
                        Text(n.title, fontWeight = FontWeight.Bold, color = GascNavy)
                        Text(n.noticeDate, fontSize = 11.sp, color = GascTeal)
                        if (n.body.isNotBlank()) {
                            Text(n.body, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun RegisterScreen(
    store: SessionStore,
    onGoLogin: (String?, Boolean) -> Unit,
    onImmediateLogin: (AuthSession) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var role by remember { mutableStateOf("student") }
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var department by remember { mutableStateOf(SupabaseConfig.DEPARTMENTS.first()) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Student fields
    var dob by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var universityRegNo by remember { mutableStateOf("") }
    var degree by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("1") }
    var academicYear by remember { mutableStateOf("2026-2027") }
    var admissionYear by remember { mutableStateOf("2026") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var physicallyChallenged by remember { mutableStateOf("No") }
    var visuallyChallenged by remember { mutableStateOf("No") }
    var bloodGroup by remember { mutableStateOf("") }

    // Faculty field
    var designation by remember { mutableStateOf("") }

    // Photo & Face
    var pickedPhoto by remember { mutableStateOf<PendingPhoto?>(null) }
    var photoLabel by remember { mutableStateOf("No photo selected (optional, max 5 MB)") }
    var capturedDescriptor by remember { mutableStateOf<List<Double>?>(null) }
    var showFaceDialog by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                SupabaseApi.readAndValidatePhoto(context, uri)
                    .onSuccess {
                        pickedPhoto = it
                        photoLabel = "Photo ready (${it.bytes.size / 1024} KB)"
                    }
                    .onFailure {
                        pickedPhoto = null
                        photoLabel = it.message ?: "Invalid photo."
                        msg = it.message
                        isErr = true
                    }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Registration", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascNavy),
                actions = {
                    TextButton(onClick = { onGoLogin(null, false) }) {
                        Text("Login", color = Color(0xFF5EEAD4))
                    }
                }
            )
        }
    ) { innerPad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard(title = "Role Select Pannunga") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("student" to "Student", "faculty" to "Faculty", "hod" to "HOD").forEach { (rKey, rLabel) ->
                        FilterChip(
                            selected = role == rKey,
                            onClick = {
                                role = rKey
                                msg = null
                            },
                            label = { Text(rLabel) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (role == "student") {
                        "Student: Email confirm pannitu udaney login pannalam."
                    } else {
                        "${role.uppercase(Locale.US)}: Email confirm + Admin approval piragu login pannalam."
                    },
                    fontSize = 12.sp,
                    color = Color(0xFF475569)
                )
            }

            SectionCard(title = "Profile Details") {
                StatusBanner(msg, isErr)

                OutlinedButton(
                    onClick = { photoPicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(photoLabel)
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (role == "student") {
                    DateField(
                        label = "Date of Birth *",
                        value = dob,
                        onDatePicked = { dob = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                DropdownField("Gender *", gender, SupabaseConfig.GENDERS, { gender = it })
                Spacer(modifier = Modifier.height(8.dp))

                if (role == "student") {
                    OutlinedTextField(
                        value = rollNumber, onValueChange = { rollNumber = it },
                        label = { Text("Roll Number *") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = universityRegNo, onValueChange = { universityRegNo = it },
                        label = { Text("University Registration Number *") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DropdownField("Degree *", degree, SupabaseConfig.DEGREES, { degree = it })
                    Spacer(modifier = Modifier.height(8.dp))
                }

                DropdownField("Department *", department, SupabaseConfig.DEPARTMENTS, { department = it })
                Spacer(modifier = Modifier.height(8.dp))

                if (role == "faculty") {
                    OutlinedTextField(
                        value = designation, onValueChange = { designation = it },
                        label = { Text("Designation * (e.g. Assistant Professor)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (role == "student") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownField(
                            "Semester *",
                            semester,
                            SupabaseConfig.SEMESTERS,
                            { semester = it },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = admissionYear,
                            onValueChange = { admissionYear = it.filter(Char::isDigit).take(4) },
                            label = { Text("Admission Year *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = academicYear, onValueChange = { academicYear = it },
                        label = { Text("Academic Year * (e.g. 2026-2027)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = mobile, onValueChange = { mobile = it },
                    label = { Text("Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email ID *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                if (role == "student") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fatherName, onValueChange = { fatherName = it },
                        label = { Text("Father Name *") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motherName, onValueChange = { motherName = it },
                        label = { Text("Mother Name *") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = address, onValueChange = { address = it },
                        label = { Text("Residential Address *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownField(
                            "Physically Challenged",
                            physicallyChallenged,
                            SupabaseConfig.YES_NO,
                            { physicallyChallenged = it },
                            modifier = Modifier.weight(1f)
                        )
                        DropdownField(
                            "Visually Challenged",
                            visuallyChallenged,
                            SupabaseConfig.YES_NO,
                            { visuallyChallenged = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bloodGroup, onValueChange = { bloodGroup = it },
                        label = { Text("Blood Group (e.g. O+)") }, modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password * (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password *") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (role == "student") {
                SectionCard(title = "Face Biometric Registration (Mandatory)") {
                    if (capturedDescriptor != null) {
                        StatusBanner("Face captured (128D ready)! Registration submit pannalam.", false)
                    } else {
                        Text(
                            "Submit panna munna camera open panni unga face-a capture pannunga.",
                            fontSize = 13.sp,
                            color = Color(0xFF475569)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showFaceDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = GascNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (capturedDescriptor != null) "Recapture Face (128D)" else "Start Camera & Capture Face")
                    }
                }
            }

            Button(
                onClick = {
                    val cleanEmail = email.trim().lowercase(Locale.US)
                    if (name.isBlank() || gender.isBlank() || mobile.isBlank() || cleanEmail.isBlank() || department.isBlank()) {
                        msg = "All required (*) fields fill pannunga."
                        isErr = true
                        return@Button
                    }
                    if (password.length < 6) {
                        msg = "Password kammiyaaga 6 characters irukkanum."
                        isErr = true
                        return@Button
                    }
                    if (password != confirmPassword) {
                        msg = "Password matrum Confirm Password match aagala."
                        isErr = true
                        return@Button
                    }
                    if (role == "faculty" && designation.isBlank()) {
                        msg = "Faculty designation podunga."
                        isErr = true
                        return@Button
                    }
                    if (role == "student") {
                        if (dob.isBlank() || rollNumber.isBlank() || universityRegNo.isBlank() ||
                            degree.isBlank() || academicYear.isBlank() || admissionYear.isBlank() ||
                            fatherName.isBlank() || motherName.isBlank() || address.isBlank()
                        ) {
                            msg = "Ella Student (*) fields-um fill pannunga."
                            isErr = true
                            return@Button
                        }
                        if (capturedDescriptor == null || capturedDescriptor?.size != 128) {
                            msg = "Face verification mandatory! Mughatha capture pannitu submit pannunga."
                            isErr = true
                            return@Button
                        }
                    }

                    val metadata = mutableMapOf(
                        "role" to role,
                        "name" to name.trim(),
                        "gender" to gender,
                        "mobile" to mobile.trim(),
                        "department" to department
                    )
                    if (role == "faculty") {
                        metadata["designation"] = designation.trim()
                    }
                    if (role == "student") {
                        metadata["dob"] = dob
                        metadata["rollNumber"] = rollNumber.trim()
                        metadata["universityRegNo"] = universityRegNo.trim()
                        metadata["degree"] = degree
                        metadata["semester"] = semester
                        metadata["academicYear"] = academicYear.trim()
                        metadata["admissionYear"] = admissionYear.trim()
                        metadata["fatherName"] = fatherName.trim()
                        metadata["motherName"] = motherName.trim()
                        metadata["address"] = address.trim()
                        metadata["physicallyChallenged"] = physicallyChallenged
                        metadata["visuallyChallenged"] = visuallyChallenged
                        if (bloodGroup.isNotBlank()) metadata["bloodGroup"] = bloodGroup.trim()
                    }

                    capturedDescriptor?.let { store.savePendingFace(cleanEmail, it) }
                    if (role == "student" && bloodGroup.isNotBlank()) {
                        store.savePendingBlood(cleanEmail, bloodGroup.trim())
                    }
                    pickedPhoto?.let { store.savePendingPhoto(cleanEmail, it) }

                    loading = true
                    msg = null
                    scope.launch {
                        SupabaseApi.signUp(cleanEmail, password, metadata)
                            .onSuccess { out ->
                                val s = out.session
                                if (s != null) {
                                    if (role == "student") {
                                        onImmediateLogin(s)
                                    } else {
                                        SupabaseApi.syncPendingAfterLogin(store, s)
                                        SupabaseApi.signOut(s.accessToken)
                                        onGoLogin(
                                            "Registration submitted! Admin approval piragu login pannalam.",
                                            false
                                        )
                                    }
                                } else {
                                    val info = if (role == "student") {
                                        "Account create aayiduchu! Email inbox (Spam folder-um) la vara confirmation link-a click pannitu Login pannunga. Face & Photo login aana udane auto sync aagum."
                                    } else {
                                        "Registration submitted! Email confirm pannunga; Admin approve pannuna piragu login pannalam."
                                    }
                                    onGoLogin(info, false)
                                }
                            }
                            .onFailure {
                                msg = it.message ?: "Registration failed."
                                isErr = true
                            }
                        loading = false
                    }
                },
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Submit Registration", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showFaceDialog) {
        FaceScannerDialog(
            mode = FaceScanMode.ENROLL,
            onDismiss = { showFaceDialog = false },
            onEnrolled = { desc ->
                capturedDescriptor = desc
                showFaceDialog = false
                msg = "Face captured (128D)! Ippo Submit Registration click pannunga."
                isErr = false
            }
        )
    }
}

@Composable
private fun DashboardScreen(
    session: AuthSession,
    profile: Profile,
    topNotice: String?,
    topNoticeIsError: Boolean,
    onClearTopNotice: () -> Unit,
    onRefreshProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val role = profile.role
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = when (role) {
        "student" -> listOf("Home", "Attendance", "Timetable", "Leave")
        "admin" -> listOf("Overview", "Attendance", "Timetable", "Leave", "Manage")
        else -> listOf("Home", "Attendance", "Timetable", "Leave", "Notices")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("GASC College", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${role.uppercase(Locale.US)} · ${profile.department.ifBlank { "Portal" }}",
                            color = Color(0xFF5EEAD4),
                            fontSize = 11.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascNavy),
                actions = {
                    IconButton(onClick = onRefreshProfile) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { idx, label ->
                    val icon = when (label) {
                        "Home" -> Icons.Default.Home
                        "Overview" -> Icons.Default.AdminPanelSettings
                        "Attendance" -> Icons.Default.HowToReg
                        "Timetable" -> Icons.Default.CalendarMonth
                        "Leave" -> Icons.Default.EventNote
                        "Notices" -> Icons.Default.Campaign
                        else -> Icons.Default.Settings
                    }
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { innerPad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPad)
        ) {
            if (!topNotice.isNullOrBlank()) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            StatusBanner(topNotice, topNoticeIsError)
                        }
                        TextButton(onClick = onClearTopNotice) { Text("OK") }
                    }
                }
            }

            when (tabs[selectedTab]) {
                "Home" -> HomeTab(session, profile)
                "Overview" -> AdminOverviewTab(session, profile)
                "Attendance" -> {
                    if (role == "student") {
                        StudentAttendanceTab(session, profile, onRefreshProfile)
                    } else {
                        StaffAttendanceTab(session, profile)
                    }
                }
                "Timetable" -> TimetableTab(session, profile)
                "Leave" -> LeaveTab(session, profile)
                "Notices" -> NoticesTab(session)
                "Manage" -> AdminManageTab(session, profile)
            }
        }
    }
}

@Composable
private fun ProfileBannerCard(session: AuthSession, profile: Profile) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(profile.photoPath) {
        if (profile.photoPath.isNotBlank()) {
            val signed = SupabaseApi.getSignedPhotoUrl(session.accessToken, profile.photoPath)
            if (!signed.isNullOrBlank()) {
                bitmap = SupabaseApi.downloadBitmap(signed)
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GascNavy),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = Color(0xFF5EEAD4),
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(profile.name.ifBlank { profile.email }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("${profile.department} · ${profile.email}", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(profile.role.uppercase(Locale.US), Color(0xFF14B8A6), Color.White)
                    if (profile.role == "student") {
                        StatusPill(
                            if (profile.hasFaceDescriptor) "Face Enrolled" else "Face Pending",
                            if (profile.hasFaceDescriptor) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                            if (profile.hasFaceDescriptor) GascSuccess else Color(0xFF92400E)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTab(session: AuthSession, profile: Profile) {
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var deptInfo by remember { mutableStateOf<DepartmentItem?>(null) }
    var directory by remember { mutableStateOf<List<StudentDirectoryItem>>(emptyList()) }
    var directoryError by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    LaunchedEffect(profile.id) {
        SupabaseApi.fetchNotices(session.accessToken, 5).onSuccess { notices = it }
        SupabaseApi.fetchDepartments(session.accessToken).onSuccess { list ->
            deptInfo = list.firstOrNull { it.departmentName == profile.department }
        }
        if (profile.role in listOf("faculty", "hod")) {
            SupabaseApi.fetchDepartmentStudentDirectory(session.accessToken)
                .onSuccess { directory = it; directoryError = null }
                .onFailure { directoryError = it.message }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProfileBannerCard(session, profile)

        if (profile.role == "student") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Roll No", profile.rollNumber.ifBlank { "-" }, Modifier.weight(1f))
                StatCard("Semester", profile.semester.ifBlank { "-" }, Modifier.weight(1f))
                StatCard("Year", profile.academicYear.ifBlank { "-" }, Modifier.weight(1f))
            }

            SectionCard(title = "Personal Details") {
                KeyValueRow("Date of Birth", profile.dob)
                KeyValueRow("Gender", profile.gender)
                KeyValueRow("Univ. Reg No", profile.universityRegNo)
                KeyValueRow("Degree", profile.degree)
                KeyValueRow("Admission Year", profile.admissionYear)
                KeyValueRow("Mobile", profile.mobile)
                KeyValueRow("Father Name", profile.fatherName)
                KeyValueRow("Mother Name", profile.motherName)
                KeyValueRow("Blood Group", profile.bloodGroup)
                KeyValueRow("Address", profile.address)
            }

            deptInfo?.let { d ->
                SectionCard(title = "My Department: ${d.departmentName}") {
                    Text("HOD: ${d.hodDisplayName.ifBlank { "Not assigned" }}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    if (d.overview.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(d.overview, fontSize = 13.sp, color = Color(0xFF475569))
                    }
                }
            }

            SectionCard(title = "Latest Notices") {
                if (notices.isEmpty()) {
                    Text("No published notices.", fontSize = 13.sp, color = Color(0xFF64748B))
                } else {
                    notices.forEach { n ->
                        Text(n.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GascNavy)
                        Text(n.noticeDate, fontSize = 11.sp, color = GascTeal)
                        if (n.body.isNotBlank()) Text(n.body, fontSize = 13.sp)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        } else {
            SectionCard(title = "Professional Details") {
                KeyValueRow("Name", profile.name)
                KeyValueRow("Role", profile.role.uppercase(Locale.US))
                KeyValueRow("Department", profile.department)
                if (profile.designation.isNotBlank()) KeyValueRow("Designation", profile.designation)
                KeyValueRow("Gender", profile.gender)
                KeyValueRow("Mobile", profile.mobile)
                KeyValueRow("Email", profile.email)
            }

            SectionCard(title = "Department Student Directory (${directory.size})") {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search name or roll number") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (directoryError != null) {
                    Text(directoryError ?: "", color = GascError, fontSize = 13.sp)
                } else {
                    val filtered = directory.filter {
                        search.isBlank() ||
                            it.name.contains(search, ignoreCase = true) ||
                            it.rollNumber.contains(search, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        Text("Students kidaikkala.", fontSize = 13.sp, color = Color(0xFF64748B))
                    } else {
                        filtered.forEach { st ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(st.email, fontSize = 11.sp, color = Color(0xFF64748B))
                                }
                                StatusPill(st.rollNumber.ifBlank { "-" })
                            }
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GascNavy)
            Text(label, fontSize = 11.sp, color = Color(0xFF64748B))
        }
    }
}

@Composable
private fun StudentAttendanceTab(
    session: AuthSession,
    profile: Profile,
    onRefreshProfile: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var showVerifyDialog by remember { mutableStateOf(false) }
    var showEnrollDialog by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var statusIsErr by remember { mutableStateOf(false) }

    var faceRows by remember { mutableStateOf<List<FaceAttendanceRow>>(emptyList()) }
    var faceErr by remember { mutableStateOf<String?>(null) }
    var sessionRows by remember { mutableStateOf<List<AttendanceRecordRow>>(emptyList()) }
    var sessionErr by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    suspend fun reload() {
        loading = true
        SupabaseApi.fetchStudentFaceAttendance(session.accessToken, profile.id)
            .onSuccess { faceRows = it; faceErr = null }
            .onFailure { faceErr = it.message }
        SupabaseApi.fetchStudentSessionAttendance(session.accessToken, profile.id)
            .onSuccess { sessionRows = it; sessionErr = null }
            .onFailure { sessionErr = it.message }
        loading = false
    }

    LaunchedEffect(profile.id) { reload() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "Face Verification Attendance") {
            StatusBanner(statusMsg, statusIsErr)
            Text(
                "Daily window: 9:30 AM – 10:30 AM IST. Distance < ${SupabaseConfig.FACE_MATCH_THRESHOLD} irundhaal PRESENT mark aagum.",
                fontSize = 12.sp,
                color = Color(0xFF475569)
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (profile.hasFaceDescriptor) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GascSuccess, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Face enrolled (128D)", color = GascSuccess, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { showVerifyDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Face, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verify Face & Mark PRESENT", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    "Unga profile-la 128D face descriptor innum save aagala. Modhala enroll pannunga.",
                    fontSize = 13.sp,
                    color = GascError
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { showEnrollDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = GascNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Face, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enroll Face Now (128D)")
                }
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        SectionCard(title = "Face-Verified Records (attendance)") {
            if (faceErr != null) {
                Text(faceErr ?: "", color = GascError, fontSize = 12.sp)
            } else if (faceRows.isEmpty()) {
                Text("Face attendance records innum illa.", fontSize = 13.sp, color = Color(0xFF64748B))
            } else {
                faceRows.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(r.attendanceDate, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                "${r.verificationStatus} · dist: ${r.matchDistance ?: "-"}",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        StatusPill(
                            r.status,
                            if (r.status.equals("PRESENT", true)) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                            if (r.status.equals("PRESENT", true)) GascSuccess else GascError
                        )
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                }
            }
        }

        SectionCard(title = "Session Attendance (attendance_records)") {
            if (sessionErr != null) {
                Text(sessionErr ?: "", color = GascError, fontSize = 12.sp)
            } else {
                val present = sessionRows.count { it.status.equals("present", ignoreCase = true) }
                val pct = if (sessionRows.isNotEmpty()) (present * 100) / sessionRows.size else 0
                Text(
                    "$pct% Present ($present / ${sessionRows.size})",
                    fontWeight = FontWeight.Bold,
                    color = GascNavy,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (sessionRows.isEmpty()) {
                    Text("Session attendance records innum illa.", fontSize = 13.sp, color = Color(0xFF64748B))
                } else {
                    sessionRows.forEach { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.sessionDate, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            val isPres = r.status.equals("present", true)
                            StatusPill(
                                r.status.uppercase(Locale.US),
                                if (isPres) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                if (isPres) GascSuccess else GascError
                            )
                        }
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                    }
                }
            }
        }
    }

    if (showEnrollDialog) {
        FaceScannerDialog(
            mode = FaceScanMode.ENROLL,
            onDismiss = { showEnrollDialog = false },
            onEnrolled = { desc ->
                showEnrollDialog = false
                scope.launch {
                    SupabaseApi.saveMyFaceDescriptor(session.accessToken, profile.id, desc)
                        .onSuccess {
                            statusMsg = "Face biometric profile-la save aayiduchu!"
                            statusIsErr = false
                            onRefreshProfile()
                        }
                        .onFailure {
                            statusMsg = it.message
                            statusIsErr = true
                        }
                }
            }
        )
    }

    if (showVerifyDialog) {
        FaceScannerDialog(
            mode = FaceScanMode.VERIFY,
            storedDescriptor = profile.faceDescriptor,
            onDismiss = { showVerifyDialog = false },
            onVerified = { dist ->
                showVerifyDialog = false
                scope.launch {
                    SupabaseApi.markFaceAttendance(session.accessToken, dist)
                        .onSuccess {
                            statusMsg = "Face verified (distance: $dist). Attendance PRESENT mark aayiduchu!"
                            statusIsErr = false
                            reload()
                        }
                        .onFailure {
                            statusMsg = it.message
                            statusIsErr = true
                        }
                }
            }
        )
    }
}

@Composable
private fun StaffAttendanceTab(session: AuthSession, profile: Profile) {
    val scope = rememberCoroutineScope()
    val today = remember { DateUtil.todayIst() }
    val deptFilter = if (profile.role == "admin") "" else profile.department

    var sessions by remember { mutableStateOf<List<AttendanceSession>>(emptyList()) }
    var selectedSession by remember { mutableStateOf<AttendanceSession?>(null) }
    var roster by remember { mutableStateOf<List<RosterStudentItem>>(emptyList()) }
    val recordByStudent = remember { mutableStateMapOf<String, AttendanceRecordRow>() }
    val pendingStatus = remember { mutableStateMapOf<String, String>() }
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    var deleteTarget by remember { mutableStateOf<AttendanceRecordRow?>(null) }
    var deleteReason by remember { mutableStateOf("") }

    suspend fun loadSessions() {
        loading = true
        SupabaseApi.fetchAttendanceSessions(session.accessToken, today, deptFilter)
            .onSuccess { sessions = it }
            .onFailure { msg = it.message; isErr = true }
        loading = false
    }

    suspend fun openRoster(s: AttendanceSession) {
        selectedSession = s
        roster = emptyList()
        recordByStudent.clear()
        pendingStatus.clear()
        SupabaseApi.fetchAttendanceRoster(session.accessToken, s)
            .onSuccess { roster = it }
            .onFailure { msg = it.message; isErr = true }
        SupabaseApi.fetchSessionRecords(session.accessToken, s.id)
            .onSuccess { list ->
                list.forEach { r ->
                    recordByStudent[r.studentId] = r
                    pendingStatus[r.studentId] = r.status.lowercase(Locale.US).ifBlank { "present" }
                }
            }
            .onFailure { msg = it.message; isErr = true }
    }

    LaunchedEffect(profile.id) { loadSessions() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "Today's Attendance ($today IST)") {
            StatusBanner(msg, isErr)
            Text(
                "Daily attendance automatic-a 9:30 AM – 10:30 AM IST open/close aagum.",
                fontSize = 12.sp,
                color = Color(0xFF475569)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { scope.launch { loadSessions() } }) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Refresh Today's Sessions")
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (sessions.isEmpty()) {
            SectionCard {
                Text("Indha date-kku ($today) automatic sessions illa.", fontSize = 13.sp, color = Color(0xFF64748B))
            }
        } else {
            sessions.forEach { s ->
                SectionCard(title = "${s.department} · Year ${s.academicYear} · Sem ${s.semester}") {
                    Button(
                        onClick = { scope.launch { openRoster(s) } },
                        colors = ButtonDefaults.buttonColors(containerColor = GascNavy)
                    ) {
                        Text("View / Correct Records")
                    }
                    if (selectedSession?.id == s.id) {
                        Spacer(modifier = Modifier.height(10.dp))
                        if (roster.isEmpty()) {
                            Text("Matching students illa.", fontSize = 13.sp, color = Color(0xFF64748B))
                        } else {
                            roster.forEach { st ->
                                val curr = pendingStatus[st.id] ?: "present"
                                val existing = recordByStudent[st.id]
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Text("${st.name} (${st.rollNumber.ifBlank { "-" }})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilterChip(
                                            selected = curr == "present",
                                            onClick = { pendingStatus[st.id] = "present" },
                                            label = { Text("Present", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = curr == "absent",
                                            onClick = { pendingStatus[st.id] = "absent" },
                                            label = { Text("Absent", fontSize = 11.sp) }
                                        )
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    SupabaseApi.upsertAttendanceRecord(
                                                        session.accessToken, s.id, st.id, curr, profile.id
                                                    ).onSuccess {
                                                        msg = "${st.name}: $curr saved."
                                                        isErr = false
                                                        openRoster(s)
                                                    }.onFailure {
                                                        msg = it.message
                                                        isErr = true
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = GascTeal)
                                        ) {
                                            Text("Save", fontSize = 11.sp)
                                        }
                                        if (existing != null) {
                                            IconButton(onClick = {
                                                deleteTarget = existing
                                                deleteReason = ""
                                            }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GascError)
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFE2E8F0))
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Record Reason") },
            text = {
                OutlinedTextField(
                    value = deleteReason,
                    onValueChange = { deleteReason = it },
                    label = { Text("Reason (min 5 characters)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val rec = deleteTarget ?: return@TextButton
                    if (deleteReason.trim().length < 5) {
                        msg = "Minimum 5 characters reason thevai."
                        isErr = true
                        return@TextButton
                    }
                    scope.launch {
                        SupabaseApi.softDeleteAttendanceRecord(
                            session.accessToken, rec.id, profile.id, deleteReason
                        ).onSuccess {
                            msg = "Attendance record deleted."
                            isErr = false
                            selectedSession?.let { openRoster(it) }
                        }.onFailure {
                            msg = it.message
                            isErr = true
                        }
                        deleteTarget = null
                    }
                }) { Text("Delete", color = GascError) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TimetableTab(session: AuthSession, profile: Profile) {
    val scope = rememberCoroutineScope()
    val isManager = profile.role in listOf("admin", "hod")
    val deptFilter = if (profile.role == "admin") "" else profile.department

    var entries by remember { mutableStateOf<List<TimetableEntry>>(emptyList()) }
    var dayFilter by remember { mutableIntStateOf(0) } // 0 = All
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    // Manager form
    var fDept by remember { mutableStateOf(profile.department.ifBlank { SupabaseConfig.DEPARTMENTS.first() }) }
    var fYear by remember { mutableStateOf("2026-2027") }
    var fSem by remember { mutableStateOf("1") }
    var fSection by remember { mutableStateOf("A") }
    var fDayLabel by remember { mutableStateOf("Monday") }
    var fPeriodNum by remember { mutableStateOf("1") }
    var fPeriodLabel by remember { mutableStateOf("Period 1") }
    var fStart by remember { mutableStateOf("09:30") }
    var fEnd by remember { mutableStateOf("10:30") }
    var fSubject by remember { mutableStateOf("") }
    var fFaculty by remember { mutableStateOf("") }
    var fRoom by remember { mutableStateOf("") }

    suspend fun load() {
        loading = true
        SupabaseApi.fetchTimetable(session.accessToken, deptFilter)
            .onSuccess { entries = it }
            .onFailure { msg = it.message; isErr = true }
        loading = false
    }

    LaunchedEffect(profile.id) { load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isManager) {
            SectionCard(title = "Add Timetable Entry") {
                StatusBanner(msg, isErr)
                DropdownField(
                    "Department",
                    fDept,
                    SupabaseConfig.DEPARTMENTS,
                    { fDept = it },
                    enabled = profile.role == "admin"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fYear, onValueChange = { fYear = it },
                        label = { Text("Academic Year") }, modifier = Modifier.weight(1f)
                    )
                    DropdownField("Semester", fSem, SupabaseConfig.SEMESTERS, { fSem = it }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fSection, onValueChange = { fSection = it },
                        label = { Text("Section") }, modifier = Modifier.weight(0.8f)
                    )
                    DropdownField(
                        "Day",
                        fDayLabel,
                        SupabaseConfig.DAYS.map { it.second },
                        { fDayLabel = it },
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fPeriodNum,
                        onValueChange = { fPeriodNum = it.filter(Char::isDigit).take(2) },
                        label = { Text("Period #") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = fPeriodLabel, onValueChange = { fPeriodLabel = it },
                        label = { Text("Period Label") }, modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fStart, onValueChange = { fStart = it },
                        label = { Text("Start (HH:mm)") }, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fEnd, onValueChange = { fEnd = it },
                        label = { Text("End (HH:mm)") }, modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = fSubject, onValueChange = { fSubject = it },
                    label = { Text("Subject *") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fFaculty, onValueChange = { fFaculty = it },
                        label = { Text("Faculty Name *") }, modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = fRoom, onValueChange = { fRoom = it },
                        label = { Text("Room") }, modifier = Modifier.weight(0.8f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val pNum = fPeriodNum.toIntOrNull()
                        val dNum = SupabaseConfig.DAYS.firstOrNull { it.second == fDayLabel }?.first ?: 1
                        if (pNum == null || pNum <= 0 || fSubject.isBlank() || fFaculty.isBlank()) {
                            msg = "Period #, Subject, Faculty Name check pannunga."
                            isErr = true
                            return@Button
                        }
                        scope.launch {
                            SupabaseApi.insertTimetableEntry(
                                token = session.accessToken,
                                createdBy = profile.id,
                                department = fDept,
                                academicYear = fYear,
                                semester = fSem,
                                section = fSection,
                                dayOfWeek = dNum,
                                periodNum = pNum,
                                periodLabel = fPeriodLabel,
                                startTime = fStart,
                                endTime = fEnd,
                                subject = fSubject,
                                facultyName = fFaculty,
                                room = fRoom
                            ).onSuccess {
                                msg = "Timetable entry saved!"
                                isErr = false
                                fSubject = ""
                                fFaculty = ""
                                fRoom = ""
                                load()
                            }.onFailure {
                                msg = it.message
                                isErr = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Timetable Entry")
                }
            }
        } else {
            StatusBanner(msg, isErr)
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = dayFilter == 0,
                onClick = { dayFilter = 0 },
                label = { Text("All") }
            )
            SupabaseConfig.DAYS.forEach { (num, label) ->
                FilterChip(
                    selected = dayFilter == num,
                    onClick = { dayFilter = num },
                    label = { Text(label.take(3)) }
                )
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val filtered = entries.filter { dayFilter == 0 || it.dayOfWeek == dayFilter }
            if (filtered.isEmpty()) {
                SectionCard { Text("Timetable entries illa.", fontSize = 13.sp, color = Color(0xFF64748B)) }
            } else {
                filtered.forEach { e ->
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${SupabaseConfig.dayName(e.dayOfWeek)} · ${e.periodLabel}", fontWeight = FontWeight.Bold, color = GascNavy)
                            StatusPill("${e.startTime}–${e.endTime}")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(e.subject, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${e.facultyName} · Room ${e.room} · Sem ${e.semester} Sec ${e.section}",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}

private fun canApproveLeave(reviewerRole: String, applicantRole: String): Boolean {
    return (applicantRole == "student" && reviewerRole in listOf("faculty", "hod", "admin")) ||
        (applicantRole == "faculty" && reviewerRole in listOf("hod", "admin")) ||
        (applicantRole == "hod" && reviewerRole == "admin")
}

@Composable
private fun LeaveTab(session: AuthSession, profile: Profile) {
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf<List<LeaveRequest>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    var startDate by remember { mutableStateOf(DateUtil.todayIst()) }
    var endDate by remember { mutableStateOf(DateUtil.todayIst()) }
    var leaveType by remember { mutableStateOf("Medical") }
    var reason by remember { mutableStateOf("") }

    suspend fun load() {
        loading = true
        SupabaseApi.fetchLeaveRequests(session.accessToken, profile)
            .onSuccess { list = it }
            .onFailure { msg = it.message; isErr = true }
        loading = false
    }

    LaunchedEffect(profile.id) { load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (profile.role in listOf("student", "faculty", "hod")) {
            SectionCard(title = "Apply Leave") {
                StatusBanner(msg, isErr)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateField("From Date", startDate, { startDate = it }, Modifier.weight(1f))
                    DateField("To Date", endDate, { endDate = it }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                DropdownField("Leave Type", leaveType, SupabaseConfig.LEAVE_TYPES, { leaveType = it })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reason, onValueChange = { reason = it },
                    label = { Text("Reason (min 5 chars)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (endDate < startDate) {
                            msg = "To Date, From Date-kku appuram irukkanum."
                            isErr = true
                            return@Button
                        }
                        if (reason.trim().length < 5) {
                            msg = "Reason kammiyaaga 5 characters irukkanum."
                            isErr = true
                            return@Button
                        }
                        scope.launch {
                            SupabaseApi.submitLeaveRequest(
                                session.accessToken, profile, startDate, endDate, leaveType, reason
                            ).onSuccess {
                                msg = "Leave request submit aayiduchu!"
                                isErr = false
                                reason = ""
                                load()
                            }.onFailure {
                                msg = it.message
                                isErr = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit Leave Request")
                }
            }
        } else {
            StatusBanner(msg, isErr)
        }

        SectionCard(title = "Leave Requests (${list.size})") {
            if (loading) {
                CircularProgressIndicator()
            } else if (list.isEmpty()) {
                Text("Leave requests illa.", fontSize = 13.sp, color = Color(0xFF64748B))
            } else {
                list.forEach { lr ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${lr.applicantName} (${lr.applicantRole.uppercase(Locale.US)})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            val bg = when (lr.status) {
                                "approved" -> Color(0xFFDCFCE7)
                                "rejected" -> Color(0xFFFEE2E2)
                                else -> Color(0xFFFEF3C7)
                            }
                            val fg = when (lr.status) {
                                "approved" -> GascSuccess
                                "rejected" -> GascError
                                else -> Color(0xFF92400E)
                            }
                            StatusPill(lr.status.uppercase(Locale.US), bg, fg)
                        }
                        Text("${lr.startDate} to ${lr.endDate} · ${lr.leaveType}", fontSize = 12.sp, color = GascTeal)
                        Text(lr.reason, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                        if (lr.status == "pending" && canApproveLeave(profile.role, lr.applicantRole)) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            SupabaseApi.updateLeaveStatus(
                                                session.accessToken, lr.id, "approved", profile.id
                                            ).onSuccess { load() }
                                                .onFailure { msg = it.message; isErr = true }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal)
                                ) { Text("Approve", fontSize = 12.sp) }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            SupabaseApi.updateLeaveStatus(
                                                session.accessToken, lr.id, "rejected", profile.id
                                            ).onSuccess { load() }
                                                .onFailure { msg = it.message; isErr = true }
                                        }
                                    }
                                ) { Text("Reject", color = GascError, fontSize = 12.sp) }
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                }
            }
        }
    }
}

@Composable
private fun NoticesTab(session: AuthSession) {
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        SupabaseApi.fetchNotices(session.accessToken, 50)
            .onSuccess { notices = it }
            .onFailure { error = it.message }
        loading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Notice Board", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GascNavy)
        if (loading) {
            CircularProgressIndicator()
        } else if (error != null) {
            StatusBanner(error, true)
        } else if (notices.isEmpty()) {
            SectionCard { Text("No published notices.", fontSize = 13.sp) }
        } else {
            notices.forEach { n ->
                SectionCard {
                    Text(n.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 15.sp)
                    Text(n.noticeDate, fontSize = 11.sp, color = GascTeal)
                    if (n.body.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(n.body, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(session: AuthSession, profile: Profile) {
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    suspend fun load() {
        loading = true
        SupabaseApi.fetchAllProfilesAdmin(session.accessToken)
            .onSuccess { users = it }
            .onFailure { msg = it.message; isErr = true }
        loading = false
    }

    LaunchedEffect(Unit) { load() }

    val pending = users.filter { it.role in listOf("faculty", "hod") && it.status == "pending" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProfileBannerCard(session, profile)
        StatusBanner(msg, isErr)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Students", "${users.count { it.role == "student" }}", Modifier.weight(1f))
            StatCard("Faculty", "${users.count { it.role == "faculty" }}", Modifier.weight(1f))
            StatCard("HOD", "${users.count { it.role == "hod" }}", Modifier.weight(1f))
            StatCard("Pending", "${pending.size}", Modifier.weight(1f))
        }

        SectionCard(title = "Pending Approvals (${pending.size})") {
            if (loading) {
                CircularProgressIndicator()
            } else if (pending.isEmpty()) {
                Text("Pending requests illa.", fontSize = 13.sp, color = Color(0xFF64748B))
            } else {
                pending.forEach { u ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text("${u.name} (${u.role.uppercase(Locale.US)})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${u.department} · ${u.email}", fontSize = 12.sp, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        SupabaseApi.updateProfileStatus(session.accessToken, u.id, "active")
                                            .onSuccess {
                                                msg = "${u.name} approved!"
                                                isErr = false
                                                load()
                                            }
                                            .onFailure { msg = it.message; isErr = true }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GascTeal)
                            ) { Text("Approve", fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        SupabaseApi.updateProfileStatus(session.accessToken, u.id, "rejected")
                                            .onSuccess {
                                                msg = "${u.name} rejected."
                                                isErr = false
                                                load()
                                            }
                                            .onFailure { msg = it.message; isErr = true }
                                    }
                                }
                            ) { Text("Reject", color = GascError, fontSize = 12.sp) }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                }
            }
        }
    }
}

@Composable
private fun AdminManageTab(session: AuthSession, profile: Profile) {
    val scope = rememberCoroutineScope()
    var sub by remember { mutableStateOf("notices") }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var newTitle by remember { mutableStateOf("") }
    var newBody by remember { mutableStateOf("") }

    var depts by remember { mutableStateOf<List<DepartmentItem>>(emptyList()) }
    var users by remember { mutableStateOf<List<Profile>>(emptyList()) }

    suspend fun loadAll() {
        SupabaseApi.fetchAllNoticesAdmin(session.accessToken).onSuccess { notices = it }
        SupabaseApi.fetchDepartments(session.accessToken).onSuccess { depts = it }
        SupabaseApi.fetchAllProfilesAdmin(session.accessToken).onSuccess { users = it }
    }

    LaunchedEffect(Unit) { loadAll() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = sub == "notices", onClick = { sub = "notices" }, label = { Text("Notices") })
            FilterChip(selected = sub == "depts", onClick = { sub = "depts" }, label = { Text("Departments") })
            FilterChip(selected = sub == "users", onClick = { sub = "users" }, label = { Text("Users") })
        }

        StatusBanner(msg, isErr)

        when (sub) {
            "notices" -> {
                SectionCard(title = "Publish Notice") {
                    OutlinedTextField(
                        value = newTitle, onValueChange = { newTitle = it },
                        label = { Text("Title *") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newBody, onValueChange = { newBody = it },
                        label = { Text("Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (newTitle.isBlank() || newBody.isBlank()) {
                                msg = "Title & Message podunga."
                                isErr = true
                                return@Button
                            }
                            scope.launch {
                                SupabaseApi.publishNotice(session.accessToken, profile.id, newTitle, newBody)
                                    .onSuccess {
                                        msg = "Notice published!"
                                        isErr = false
                                        newTitle = ""
                                        newBody = ""
                                        loadAll()
                                    }
                                    .onFailure { msg = it.message; isErr = true }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Publish Notice") }
                }

                SectionCard(title = "Existing Notices (${notices.size})") {
                    notices.forEach { n ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(n.noticeDate, fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                            IconButton(onClick = {
                                scope.launch {
                                    SupabaseApi.deleteNotice(session.accessToken, n.id)
                                        .onSuccess { loadAll() }
                                        .onFailure { msg = it.message; isErr = true }
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GascError)
                            }
                        }
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                    }
                }
            }

            "depts" -> {
                depts.forEach { d ->
                    var hodName by remember(d.id, d.hodDisplayName) { mutableStateOf(d.hodDisplayName) }
                    var overview by remember(d.id, d.overview) { mutableStateOf(d.overview) }
                    SectionCard(title = d.departmentName) {
                        OutlinedTextField(
                            value = hodName, onValueChange = { hodName = it },
                            label = { Text("HOD Display Name") }, modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = overview, onValueChange = { overview = it },
                            label = { Text("Overview") }, minLines = 2, modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    SupabaseApi.updateDepartment(session.accessToken, d.id, hodName, overview)
                                        .onSuccess { msg = "${d.departmentName} saved."; isErr = false; loadAll() }
                                        .onFailure { msg = it.message; isErr = true }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GascTeal)
                        ) { Text("Save") }
                    }
                }
            }

            "users" -> {
                SectionCard(title = "All Users (${users.size})") {
                    users.forEach { u ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name.ifBlank { u.email }, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("${u.department} · ${u.email}", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                            StatusPill("${u.role} · ${u.status}")
                        }
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                    }
                }
            }
        }
    }
}
