@file:OptIn(ExperimentalMaterial3Api::class)

package com.gasc.college

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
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
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

private val GascNavy = Color(0xFF0B2545)
private val GascNavyLight = Color(0xFF134074)
private val GascTeal = Color(0xFF0D9488)
private val GascTealMint = Color(0xFF5EEAD4)
private val GascTealSoft = Color(0xFFE6F7F5)
private val GascGold = Color(0xFFD97706)
private val GascBg = Color(0xFFF4F7FB)
private val GascBorder = Color(0xFFE2E8F0)
private val GascInk = Color(0xFF0F172A)
private val GascMuted = Color(0xFF64748B)
private val GascError = Color(0xFFB91C1C)
private val GascSuccess = Color(0xFF15803D)

private val FieldShape = RoundedCornerShape(12.dp)
private val CardShape = RoundedCornerShape(16.dp)

private val GascColors = lightColorScheme(
    primary = GascNavy,
    onPrimary = Color.White,
    secondary = GascTeal,
    onSecondary = Color.White,
    background = GascBg,
    surface = Color.White,
    onBackground = GascInk,
    onSurface = GascInk
)

@Composable
private fun gascFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GascTeal,
    unfocusedBorderColor = Color(0xFFCBD5E1),
    focusedLabelColor = GascTeal,
    focusedLeadingIconColor = GascTeal,
    cursorColor = GascTeal,
    disabledTextColor = GascInk,
    disabledBorderColor = Color(0xFFCBD5E1),
    disabledLabelColor = Color(0xFF475569),
    disabledTrailingIconColor = Color(0xFF475569)
)

@Composable
private fun gascChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = GascTealSoft,
    selectedLabelColor = GascNavy
)

private enum class AppScreen { SPLASH, HOME, LOGIN, REGISTER, DASHBOARD }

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

/**
 * Logo ready ஆனதும் res/drawable/college_logo.png சேர்த்து,
 * இந்த Text("GASC") இடத்தில் Image(painterResource(R.drawable.college_logo), ...) என மாற்றலாம்.
 */
@Composable
private fun GascLogoBadge(size: Dp = 44.dp) {
    Surface(
        modifier = Modifier
            .size(size)
            .border(1.5.dp, GascGold.copy(alpha = 0.85f), CircleShape),
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "GASC",
                color = GascNavy,
                fontSize = (size.value * 0.23f).sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            )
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
            screen = AppScreen.HOME
        } else {
            completeSignIn(valid)
        }
    }

    when (screen) {
        AppScreen.SPLASH -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(GascNavy, GascNavyLight))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GascLogoBadge(size = 86.dp)
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        "GASC COLLEGE",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "MELVENGATAPURAM · RANIPET",
                        color = GascTealMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.8.sp
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                    CircularProgressIndicator(color = GascTealMint, strokeWidth = 3.dp)
                }
            }
        }

        AppScreen.HOME -> {
            PublicHomeScreen(
                onGoLogin = {
                    bannerMessage = null
                    screen = AppScreen.LOGIN
                },
                onGoRegister = {
                    bannerMessage = null
                    screen = AppScreen.REGISTER
                }
            )
        }

        AppScreen.LOGIN -> {
            BackHandler {
                bannerMessage = null
                screen = AppScreen.HOME
            }
            LoginScreen(
                initialMessage = bannerMessage,
                initialIsError = bannerIsError,
                onBackHome = {
                    bannerMessage = null
                    screen = AppScreen.HOME
                },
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
            BackHandler {
                bannerMessage = null
                screen = AppScreen.HOME
            }
            RegisterScreen(
                store = store,
                onBackHome = {
                    bannerMessage = null
                    screen = AppScreen.HOME
                },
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
                screen = AppScreen.HOME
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
                                screen = AppScreen.HOME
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
                            screen = AppScreen.HOME
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PublicHomeScreen(
    onGoLogin: () -> Unit,
    onGoRegister: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var departments by remember { mutableStateOf<List<DepartmentItem>>(emptyList()) }
    var loadingNotices by remember { mutableStateOf(true) }
    var loadingDepts by remember { mutableStateOf(true) }
    var noticesErr by remember { mutableStateOf<String?>(null) }

    var showNoticesDialog by remember { mutableStateOf(false) }
    var showAllDeptsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var selectedDept by remember { mutableStateOf<DepartmentItem?>(null) }

    suspend fun loadHomeData() {
        loadingNotices = true
        SupabaseApi.fetchNotices(null, 4)
            .onSuccess { notices = it; noticesErr = null }
            .onFailure { noticesErr = it.message }
        loadingNotices = false

        loadingDepts = true
        SupabaseApi.fetchDepartments(null)
            .onSuccess { departments = it }
        loadingDepts = false
    }

    LaunchedEffect(Unit) { loadHomeData() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(290.dp),
                drawerContainerColor = Color.White
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(GascNavy, GascNavyLight)))
                        .padding(horizontal = 20.dp, vertical = 26.dp)
                ) {
                    Column {
                        GascLogoBadge(size = 56.dp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            "GASC College",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Melvengatapuram, Ranipet",
                            color = GascTealMint,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                val drawerItemColors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = GascTealSoft,
                    selectedIconColor = GascNavy,
                    selectedTextColor = GascNavy,
                    unselectedIconColor = Color(0xFF475569),
                    unselectedTextColor = GascInk
                )

                NavigationDrawerItem(
                    label = { Text("Home", fontWeight = FontWeight.Medium) },
                    selected = true,
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    onClick = { scope.launch { drawerState.close() } },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Notice Board", fontWeight = FontWeight.Medium) },
                    selected = false,
                    icon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showNoticesDialog = true
                    },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Departments", fontWeight = FontWeight.Medium) },
                    selected = false,
                    icon = { Icon(Icons.Default.School, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showAllDeptsDialog = true
                    },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = GascBorder)
                NavigationDrawerItem(
                    label = { Text("Portal Login", fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    icon = { Icon(Icons.Default.Login, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        onGoLogin()
                    },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("New Registration", fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        onGoRegister()
                    },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = GascBorder)
                NavigationDrawerItem(
                    label = { Text("About College", fontWeight = FontWeight.Medium) },
                    selected = false,
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showAboutDialog = true
                    },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = GascNavy),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GascLogoBadge(size = 34.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "GASC College",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    "Melvengatapuram",
                                    color = GascTealMint,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }
                    },
                    actions = {
                        TextButton(onClick = onGoLogin) {
                            Text(
                                "Login",
                                color = GascTealMint,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                )
            },
            containerColor = GascBg
        ) { innerPad ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPad)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Banner (Campus image ready ஆனதும் இந்த background-ல் Image overlay சேர்க்கலாம்)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(GascNavy, GascNavyLight, Color(0xFF0F766E))
                            )
                        )
                ) {
                    // Subtle decorative circles
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 34.dp, y = (-34).dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    )
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-26).dp, y = 26.dp)
                            .clip(CircleShape)
                            .background(GascTealMint.copy(alpha = 0.12f))
                    )

                    Column(modifier = Modifier.padding(22.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "RANIPET DISTRICT · TAMIL NADU",
                                color = GascTealMint,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            "Government Arts &\nScience College",
                            color = Color.White,
                            fontSize = 24.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Unified portal for attendance, timetable, leave & campus notices.",
                            color = Color(0xFFE2E8F0),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onGoLogin,
                                colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Portal Login", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = onGoRegister,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Register", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Quick Access Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Default.Campaign,
                        title = "Notices",
                        subtitle = if (notices.isNotEmpty()) "${notices.size} latest" else "Board",
                        tint = GascTeal,
                        onClick = { showNoticesDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Default.School,
                        title = "Depts",
                        subtitle = "${if (departments.isNotEmpty()) departments.size else SupabaseConfig.DEPARTMENTS.size} units",
                        tint = GascNavyLight,
                        onClick = { showAllDeptsDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Default.Info,
                        title = "About",
                        subtitle = "Campus",
                        tint = GascGold,
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Latest Notices Preview
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Latest Notices",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GascNavy
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { scope.launch { loadHomeData() } },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = GascMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            TextButton(onClick = { showNoticesDialog = true }) {
                                Text("View All", color = GascTeal, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }

                    if (loadingNotices) {
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = GascTeal)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Notices load aagudhu...", fontSize = 13.sp, color = GascMuted)
                            }
                        }
                    } else if (noticesErr != null) {
                        StatusBanner("Notices load aagala: $noticesErr", true)
                    } else if (notices.isEmpty()) {
                        SectionCard {
                            Text("No published notices yet.", fontSize = 13.sp, color = GascMuted)
                        }
                    } else {
                        notices.take(3).forEach { n ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showNoticesDialog = true },
                                shape = CardShape,
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, GascBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(n.noticeDate.ifBlank { "Notice" }, GascTealSoft, GascNavy)
                                        Icon(
                                            Icons.Default.ArrowForward,
                                            contentDescription = null,
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        n.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = GascNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (n.body.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            n.body,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Departments Horizontal Scroll
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Departments",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GascNavy
                        )
                        TextButton(onClick = { showAllDeptsDialog = true }) {
                            Text("See All", color = GascTeal, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }

                    if (loadingDepts) {
                        Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = GascNavy)
                        }
                    } else if (departments.isEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SupabaseConfig.DEPARTMENTS.forEach { name ->
                                DepartmentPreviewCard(
                                    code = "UG",
                                    name = name,
                                    hod = "Faculty & HOD",
                                    onClick = { showAllDeptsDialog = true }
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            departments.forEach { d ->
                                DepartmentPreviewCard(
                                    code = d.departmentCode.ifBlank { "DEPT" },
                                    name = d.departmentName,
                                    hod = d.hodDisplayName.ifBlank { "HOD" },
                                    onClick = { selectedDept = d }
                                )
                            }
                        }
                    }
                }

                // Role Portals Card
                SectionCard(title = "Who Can Sign In?") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill("Students", Color(0xFFDBEAFE), Color(0xFF1E3A8A))
                        StatusPill("Faculty", GascTealSoft, GascNavy)
                        StatusPill("HOD", Color(0xFFFEF3C7), Color(0xFF92400E))
                        StatusPill("Admin", Color(0xFFF3E8FF), Color(0xFF581C87))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Face-verified attendance, timetables, leave approvals & department notices in one mobile workspace.",
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        lineHeight = 17.sp
                    )
                }

                Text(
                    "GASC Melvengatapuram · College Management Portal",
                    fontSize = 11.sp,
                    color = GascMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 14.dp)
                )
            }
        }
    }

    if (showNoticesDialog) {
        PublicNoticesDialog(onDismiss = { showNoticesDialog = false })
    }

    if (showAllDeptsDialog) {
        AlertDialog(
            onDismissRequest = { showAllDeptsDialog = false },
            title = { Text("Departments", color = GascNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (departments.isEmpty()) {
                        SupabaseConfig.DEPARTMENTS.forEach { name ->
                            Text(name, fontWeight = FontWeight.SemiBold, color = GascNavy, modifier = Modifier.padding(vertical = 6.dp))
                            HorizontalDivider(color = GascBorder)
                        }
                    } else {
                        departments.forEach { d ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(d.departmentName, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 14.sp)
                                if (d.hodDisplayName.isNotBlank()) {
                                    Text("HOD: ${d.hodDisplayName}", fontSize = 12.sp, color = GascTeal)
                                }
                                if (d.overview.isNotBlank()) {
                                    Text(d.overview, fontSize = 12.sp, color = Color(0xFF475569), modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                            HorizontalDivider(color = GascBorder)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllDeptsDialog = false }) { Text("Close", color = GascNavy) }
            }
        )
    }

    selectedDept?.let { d ->
        AlertDialog(
            onDismissRequest = { selectedDept = null },
            title = { Text(d.departmentName, color = GascNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (d.departmentCode.isNotBlank()) {
                        StatusPill("Code: ${d.departmentCode}", GascTealSoft, GascNavy)
                    }
                    Text(
                        "HOD: ${d.hodDisplayName.ifBlank { "Not assigned" }}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GascInk
                    )
                    Text(
                        d.overview.ifBlank { "Department overview will be updated by Admin." },
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDept = null }) { Text("Close", color = GascNavy) }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About GASC College", color = GascNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Government Arts & Science College, Melvengatapuram, Ranipet District, Tamil Nadu.",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GascInk
                    )
                    Text(
                        "This official mobile portal connects Students, Faculty, HODs, and Admins for biometric face attendance, daily timetables, leave management, and college circulars.",
                        fontSize = 13.sp,
                        color = Color(0xFF475569),
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = GascNavy) }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GascBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GascNavy, maxLines = 1)
            Text(subtitle, fontSize = 11.sp, color = GascMuted, maxLines = 1)
        }
    }
}

@Composable
private fun DepartmentPreviewCard(
    code: String,
    name: String,
    hod: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(210.dp)
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GascBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = GascNavy, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = code.take(6).uppercase(Locale.US),
                        color = GascTealMint,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = GascNavy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = GascTeal, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = hod,
                    fontSize = 11.sp,
                    color = GascMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
        border = BorderStroke(1.dp, if (isError) Color(0xFFFCA5A5) else Color(0xFF86EFAC)),
        shape = RoundedCornerShape(10.dp),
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
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GascBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    fontSize = 15.sp,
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
            shape = FieldShape,
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            colors = gascFieldColors()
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
            shape = FieldShape,
            colors = gascFieldColors(),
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
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(key, fontSize = 13.sp, color = GascMuted, modifier = Modifier.weight(0.45f))
        Text(
            value.ifBlank { "-" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = GascInk,
            modifier = Modifier.weight(0.55f)
        )
    }
    HorizontalDivider(color = Color(0xFFF1F5F9))
}

@Composable
private fun StatusPill(text: String, bg: Color = GascTealSoft, fg: Color = GascNavy) {
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun LoginScreen(
    initialMessage: String?,
    initialIsError: Boolean,
    onBackHome: () -> Unit,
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

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascNavy),
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                title = { Text("Portal Login", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            )
        },
        containerColor = GascBg
    ) { innerPad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPad)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(GascNavy, GascNavyLight)))
                    .padding(vertical = 26.dp, horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GascLogoBadge(size = 64.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Welcome Back", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Student · Faculty · HOD · Admin",
                        color = GascTealMint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SectionCard(title = "Sign In to Your Account") {
                StatusBanner(msg, isErr)

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email ID") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    shape = FieldShape,
                    colors = gascFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    singleLine = true,
                    shape = FieldShape,
                    colors = gascFieldColors(),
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
                Spacer(modifier = Modifier.height(18.dp))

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
                    shape = RoundedCornerShape(12.dp),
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
                        Text("Notice Board", color = GascTeal, fontWeight = FontWeight.Medium)
                    }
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
        SupabaseApi.fetchNotices(null, 25)
            .onSuccess { notices = it }
            .onFailure { error = it.message }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("College Notice Board", color = GascNavy, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (loading) {
                    CircularProgressIndicator(color = GascTeal)
                } else if (error != null) {
                    Text(error ?: "", color = GascError)
                } else if (notices.isEmpty()) {
                    Text("No notices published yet.", color = GascMuted)
                } else {
                    notices.forEach { n ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            StatusPill(n.noticeDate.ifBlank { "Notice" }, GascTealSoft, GascNavy)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(n.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 14.sp)
                            if (n.body.isNotBlank()) {
                                Text(n.body, fontSize = 13.sp, color = Color(0xFF475569), modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        HorizontalDivider(color = GascBorder, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GascNavy) }
        }
    )
}

@Composable
private fun RegisterScreen(
    store: SessionStore,
    onBackHome: () -> Unit,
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

    var designation by remember { mutableStateOf("") }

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
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                title = { Text("New Registration", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascNavy),
                actions = {
                    TextButton(onClick = { onGoLogin(null, false) }) {
                        Text("Login", color = GascTealMint, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        },
        containerColor = GascBg
    ) { innerPad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard(title = "Select Account Role") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("student" to "Student", "faculty" to "Faculty", "hod" to "HOD").forEach { (rKey, rLabel) ->
                        FilterChip(
                            selected = role == rKey,
                            onClick = {
                                role = rKey
                                msg = null
                            },
                            colors = gascChipColors(),
                            label = { Text(rLabel, fontWeight = FontWeight.Medium) }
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
                    color = GascMuted
                )
            }

            SectionCard(title = "Profile Details") {
                StatusBanner(msg, isErr)

                OutlinedButton(
                    onClick = { photoPicker.launch("image/*") },
                    shape = FieldShape,
                    border = BorderStroke(1.dp, if (pickedPhoto != null) GascTeal else GascBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = GascTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(photoLabel, color = GascInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Full Name *") },
                    shape = FieldShape, colors = gascFieldColors(),
                    modifier = Modifier.fillMaxWidth()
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
                        label = { Text("Roll Number *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = universityRegNo, onValueChange = { universityRegNo = it },
                        label = { Text("University Registration Number *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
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
                        shape = FieldShape, colors = gascFieldColors(),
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
                            shape = FieldShape, colors = gascFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = academicYear, onValueChange = { academicYear = it },
                        label = { Text("Academic Year * (e.g. 2026-2027)") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = mobile, onValueChange = { mobile = it },
                    label = { Text("Mobile Number *") },
                    shape = FieldShape, colors = gascFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email ID *") },
                    shape = FieldShape, colors = gascFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                if (role == "student") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fatherName, onValueChange = { fatherName = it },
                        label = { Text("Father Name *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motherName, onValueChange = { motherName = it },
                        label = { Text("Mother Name *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = address, onValueChange = { address = it },
                        label = { Text("Residential Address *") },
                        shape = FieldShape, colors = gascFieldColors(),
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
                        label = { Text("Blood Group (e.g. O+)") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password * (min 6 chars)") },
                    shape = FieldShape, colors = gascFieldColors(),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password *") },
                    shape = FieldShape, colors = gascFieldColors(),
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
                            color = GascMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showFaceDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (capturedDescriptor != null) "Recapture Face (128D)" else "Start Camera & Capture Face",
                            fontWeight = FontWeight.SemiBold
                        )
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
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GascLogoBadge(size = 32.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("GASC College", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${role.uppercase(Locale.US)} · ${profile.department.ifBlank { "Portal" }}",
                                color = GascTealMint,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 4.dp
            ) {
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
                        label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GascNavy,
                            selectedTextColor = GascNavy,
                            indicatorColor = GascTealSoft,
                            unselectedIconColor = GascMuted,
                            unselectedTextColor = GascMuted
                        )
                    )
                }
            }
        },
        containerColor = GascBg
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
                        TextButton(onClick = onClearTopNotice) { Text("OK", color = GascNavy) }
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(GascNavy, GascNavyLight)))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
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
                        .border(2.dp, GascTealMint, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.5.dp, GascTealMint.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = GascTealMint,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    profile.name.ifBlank { profile.email },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${profile.department} · ${profile.email}",
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(profile.role.uppercase(Locale.US), GascTeal, Color.White)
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

            deptInfo?.let { d ->
                SectionCard(title = "My Department: ${d.departmentName}") {
                    if (d.departmentCode.isNotBlank()) {
                        StatusPill("Code: ${d.departmentCode}", GascTealSoft, GascNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        "HOD: ${d.hodDisplayName.ifBlank { "Not assigned" }}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GascInk
                    )
                    if (d.overview.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(d.overview, fontSize = 13.sp, color = Color(0xFF475569))
                    }
                }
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

            SectionCard(title = "Latest Notices") {
                if (notices.isEmpty()) {
                    Text("No published notices.", fontSize = 13.sp, color = GascMuted)
                } else {
                    notices.forEach { n ->
                        Text(n.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GascNavy)
                        Text(n.noticeDate, fontSize = 11.sp, color = GascTeal)
                        if (n.body.isNotBlank()) Text(n.body, fontSize = 13.sp, color = Color(0xFF475569))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = GascBorder)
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
                    shape = FieldShape,
                    colors = gascFieldColors(),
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
                        Text("Students kidaikkala.", fontSize = 13.sp, color = GascMuted)
                    } else {
                        filtered.forEach { st ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = GascInk)
                                    Text(st.email, fontSize = 11.sp, color = GascMuted)
                                }
                                StatusPill(st.rollNumber.ifBlank { "-" })
                            }
                            HorizontalDivider(color = GascBorder)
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GascBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = GascNavy, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = GascMuted)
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
                color = GascMuted
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (profile.hasFaceDescriptor) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GascSuccess, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Face enrolled (128D verified)", color = GascSuccess, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { showVerifyDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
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
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GascNavy),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Face, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enroll Face Now (128D)", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GascTeal)
            }
        }

        SectionCard(title = "Face-Verified Records (attendance)") {
            if (faceErr != null) {
                Text(faceErr ?: "", color = GascError, fontSize = 12.sp)
            } else if (faceRows.isEmpty()) {
                Text("Face attendance records innum illa.", fontSize = 13.sp, color = GascMuted)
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
                            Text(r.attendanceDate, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GascInk)
                            Text(
                                "${r.verificationStatus} · dist: ${r.matchDistance ?: "-"}",
                                fontSize = 11.sp,
                                color = GascMuted
                            )
                        }
                        StatusPill(
                            r.status,
                            if (r.status.equals("PRESENT", true)) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                            if (r.status.equals("PRESENT", true)) GascSuccess else GascError
                        )
                    }
                    HorizontalDivider(color = GascBorder)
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
                    Text("Session attendance records innum illa.", fontSize = 13.sp, color = GascMuted)
                } else {
                    sessionRows.forEach { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.sessionDate, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GascInk)
                            val isPres = r.status.equals("present", true)
                            StatusPill(
                                r.status.uppercase(Locale.US),
                                if (isPres) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                if (isPres) GascSuccess else GascError
                            )
                        }
                        HorizontalDivider(color = GascBorder)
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
                color = GascMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { scope.launch { loadSessions() } },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Refresh Today's Sessions")
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GascTeal)
            }
        } else if (sessions.isEmpty()) {
            SectionCard {
                Text("Indha date-kku ($today) automatic sessions illa.", fontSize = 13.sp, color = GascMuted)
            }
        } else {
            sessions.forEach { s ->
                SectionCard(title = "${s.department} · Year ${s.academicYear} · Sem ${s.semester}") {
                    Button(
                        onClick = { scope.launch { openRoster(s) } },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascNavy)
                    ) {
                        Text("View / Correct Records")
                    }
                    if (selectedSession?.id == s.id) {
                        Spacer(modifier = Modifier.height(10.dp))
                        if (roster.isEmpty()) {
                            Text("Matching students illa.", fontSize = 13.sp, color = GascMuted)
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
                                            colors = gascChipColors(),
                                            label = { Text("Present", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = curr == "absent",
                                            onClick = { pendingStatus[st.id] = "absent" },
                                            colors = gascChipColors(),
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
                                            shape = RoundedCornerShape(10.dp),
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
                                HorizontalDivider(color = GascBorder)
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
            title = { Text("Delete Record Reason", color = GascNavy, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = deleteReason,
                    onValueChange = { deleteReason = it },
                    label = { Text("Reason (min 5 characters)") },
                    shape = FieldShape, colors = gascFieldColors(),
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
    var dayFilter by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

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
                        label = { Text("Academic Year") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    DropdownField("Semester", fSem, SupabaseConfig.SEMESTERS, { fSem = it }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fSection, onValueChange = { fSection = it },
                        label = { Text("Section") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(0.8f)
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
                        shape = FieldShape, colors = gascFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = fPeriodLabel, onValueChange = { fPeriodLabel = it },
                        label = { Text("Period Label") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fStart, onValueChange = { fStart = it },
                        label = { Text("Start (HH:mm)") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fEnd, onValueChange = { fEnd = it },
                        label = { Text("End (HH:mm)") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = fSubject, onValueChange = { fSubject = it },
                    label = { Text("Subject *") },
                    shape = FieldShape, colors = gascFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fFaculty, onValueChange = { fFaculty = it },
                        label = { Text("Faculty Name *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = fRoom, onValueChange = { fRoom = it },
                        label = { Text("Room") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.weight(0.8f)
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
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Timetable Entry", fontWeight = FontWeight.Bold)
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
                colors = gascChipColors(),
                label = { Text("All") }
            )
            SupabaseConfig.DAYS.forEach { (num, label) ->
                FilterChip(
                    selected = dayFilter == num,
                    onClick = { dayFilter = num },
                    colors = gascChipColors(),
                    label = { Text(label.take(3)) }
                )
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GascTeal)
            }
        } else {
            val filtered = entries.filter { dayFilter == 0 || it.dayOfWeek == dayFilter }
            if (filtered.isEmpty()) {
                SectionCard { Text("Timetable entries illa.", fontSize = 13.sp, color = GascMuted) }
            } else {
                filtered.forEach { e ->
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${SupabaseConfig.dayName(e.dayOfWeek)} · ${e.periodLabel}", fontWeight = FontWeight.Bold, color = GascNavy)
                            StatusPill("${e.startTime}–${e.endTime}")
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(e.subject, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = GascInk)
                        Text(
                            "${e.facultyName} · Room ${e.room} · Sem ${e.semester} Sec ${e.section}",
                            fontSize = 12.sp,
                            color = GascMuted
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
                    shape = FieldShape, colors = gascFieldColors(),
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
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Submit Leave Request", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            StatusBanner(msg, isErr)
        }

        SectionCard(title = "Leave Requests (${list.size})") {
            if (loading) {
                CircularProgressIndicator(color = GascTeal)
            } else if (list.isEmpty()) {
                Text("Leave requests illa.", fontSize = 13.sp, color = GascMuted)
            } else {
                list.forEach { lr ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${lr.applicantName} (${lr.applicantRole.uppercase(Locale.US)})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GascInk,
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
                        Text(lr.reason, fontSize = 13.sp, color = Color(0xFF475569), modifier = Modifier.padding(top = 2.dp))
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
                                    shape = RoundedCornerShape(10.dp),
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
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Reject", color = GascError, fontSize = 12.sp) }
                            }
                        }
                    }
                    HorizontalDivider(color = GascBorder)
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
            CircularProgressIndicator(color = GascTeal)
        } else if (error != null) {
            StatusBanner(error, true)
        } else if (notices.isEmpty()) {
            SectionCard { Text("No published notices.", fontSize = 13.sp, color = GascMuted) }
        } else {
            notices.forEach { n ->
                SectionCard {
                    StatusPill(n.noticeDate.ifBlank { "Notice" })
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(n.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 15.sp)
                    if (n.body.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(n.body, fontSize = 13.sp, color = Color(0xFF475569))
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
                CircularProgressIndicator(color = GascTeal)
            } else if (pending.isEmpty()) {
                Text("Pending requests illa.", fontSize = 13.sp, color = GascMuted)
            } else {
                pending.forEach { u ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text("${u.name} (${u.role.uppercase(Locale.US)})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GascInk)
                        Text("${u.department} · ${u.email}", fontSize = 12.sp, color = GascMuted)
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
                                shape = RoundedCornerShape(10.dp),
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
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Reject", color = GascError, fontSize = 12.sp) }
                        }
                    }
                    HorizontalDivider(color = GascBorder)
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
            FilterChip(selected = sub == "notices", onClick = { sub = "notices" }, colors = gascChipColors(), label = { Text("Notices") })
            FilterChip(selected = sub == "depts", onClick = { sub = "depts" }, colors = gascChipColors(), label = { Text("Departments") })
            FilterChip(selected = sub == "users", onClick = { sub = "users" }, colors = gascChipColors(), label = { Text("Users") })
        }

        StatusBanner(msg, isErr)

        when (sub) {
            "notices" -> {
                SectionCard(title = "Publish Notice") {
                    OutlinedTextField(
                        value = newTitle, onValueChange = { newTitle = it },
                        label = { Text("Title *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newBody, onValueChange = { newBody = it },
                        label = { Text("Message *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Publish Notice", fontWeight = FontWeight.Bold) }
                }

                SectionCard(title = "Existing Notices (${notices.size})") {
                    notices.forEach { n ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GascInk)
                                Text(n.noticeDate, fontSize = 11.sp, color = GascMuted)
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
                        HorizontalDivider(color = GascBorder)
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
                            label = { Text("HOD Display Name") },
                            shape = FieldShape, colors = gascFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = overview, onValueChange = { overview = it },
                            label = { Text("Overview") },
                            shape = FieldShape, colors = gascFieldColors(),
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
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
                            shape = RoundedCornerShape(10.dp),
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name.ifBlank { u.email }, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GascInk)
                                Text("${u.department} · ${u.email}", fontSize = 11.sp, color = GascMuted)
                            }
                            StatusPill("${u.role} · ${u.status}")
                        }
                        HorizontalDivider(color = GascBorder)
                    }
                }
            }
        }
    }
}
