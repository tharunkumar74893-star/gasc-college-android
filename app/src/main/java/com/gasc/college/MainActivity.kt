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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// College Green + Gold + Magenta + White + Light Green + Dark Navy Theme (60 / 25 / 10 / 5)
private val GascGreen = Color(0xFF006B3F)
private val GascGreenDark = Color(0xFF004D2D)
private val GascLightGreen = Color(0xFFEAF5EE)
private val GascGold = Color(0xFFD4AF37)
private val GascGoldSoft = Color(0xFFFBF5DE)
private val GascMagenta = Color(0xFFC21870)
private val GascMagentaSoft = Color(0xFFFCE7F3)
private val GascWhite = Color(0xFFFFFFFF)
private val GascNavy = Color(0xFF172B3A)
private val GascBorder = Color(0xFFCDE2D4)
private val GascMuted = Color(0xFF526675)
private val GascError = Color(0xFFB91C1C)
private val GascSuccess = Color(0xFF006B3F)

private val FieldShape = RoundedCornerShape(12.dp)
private val CardShape = RoundedCornerShape(16.dp)

private val GascColors = lightColorScheme(
    primary = GascGreen,
    onPrimary = GascWhite,
    secondary = GascGold,
    onSecondary = GascNavy,
    tertiary = GascMagenta,
    onTertiary = GascWhite,
    background = GascWhite,
    surface = GascLightGreen,
    onBackground = GascNavy,
    onSurface = GascNavy
)

@Composable
private fun gascFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GascGreen,
    unfocusedBorderColor = Color(0xFFABC4B4),
    focusedLabelColor = GascGreen,
    focusedLeadingIconColor = GascGreen,
    cursorColor = GascGreen,
    focusedContainerColor = GascWhite,
    unfocusedContainerColor = GascWhite,
    disabledTextColor = GascNavy,
    disabledBorderColor = Color(0xFFABC4B4),
    disabledLabelColor = GascMuted,
    disabledTrailingIconColor = GascMuted,
    disabledContainerColor = Color(0xFFF5FAF6)
)

@Composable
private fun gascChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = GascWhite,
    labelColor = GascNavy,
    selectedContainerColor = GascGreen,
    selectedLabelColor = GascWhite,
    selectedLeadingIconColor = GascGold
)

private enum class AppScreen { SPLASH, HOME, LOGIN, REGISTER, DASHBOARD }

private fun todayDayOfWeekIst(): Int {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
    val todayLabel = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "Monday"
        Calendar.TUESDAY -> "Tuesday"
        Calendar.WEDNESDAY -> "Wednesday"
        Calendar.THURSDAY -> "Thursday"
        Calendar.FRIDAY -> "Friday"
        Calendar.SATURDAY -> "Saturday"
        else -> "Sunday"
    }
    return SupabaseConfig.DAYS.firstOrNull { it.second.equals(todayLabel, ignoreCase = true) }?.first
        ?: when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = GascColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = GascWhite) {
                    GascApp()
                }
            }
        }
    }
}

@Composable
private fun GascLogoBadge(size: Dp = 44.dp, borderWidth: Dp = 2.dp) {
    Surface(
        modifier = Modifier
            .size(size)
            .border(borderWidth, GascGold, CircleShape),
        shape = CircleShape,
        color = GascWhite,
        shadowElevation = 3.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.college_logo),
            contentDescription = "GASC Melvenkatapuram Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun RemoteBitmapImage(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackResId: Int? = null
) {
    var bitmap by remember(url) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(url) {
        if (url.isNotBlank()) {
            bitmap = SupabaseApi.downloadBitmap(url)
        } else {
            bitmap = null
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else if (fallbackResId != null) {
        Image(
            painter = painterResource(id = fallbackResId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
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
                    .background(Brush.verticalGradient(listOf(GascGreen, GascGreenDark))),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    GascLogoBadge(size = 104.dp, borderWidth = 3.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "GASC MELVENKATAPURAM",
                        color = GascWhite,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = GascGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GascGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            "RANIPET DIST - 631102",
                            color = GascGoldSoft,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    CircularProgressIndicator(color = GascGold, strokeWidth = 3.dp)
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

private data class DisplayPhoto(
    val title: String,
    val localResId: Int? = null,
    val remoteUrl: String = ""
)

@Composable
private fun PublicHomeScreen(
    onGoLogin: () -> Unit,
    onGoRegister: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var homepage by remember { mutableStateOf(HomepageContent()) }
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var departments by remember { mutableStateOf<List<DepartmentItem>>(emptyList()) }
    var events by remember { mutableStateOf<List<EventItem>>(emptyList()) }
    var galleryItems by remember { mutableStateOf<List<GalleryEntry>>(emptyList()) }
    var loadingNotices by remember { mutableStateOf(true) }
    var loadingDepts by remember { mutableStateOf(true) }
    var noticesErr by remember { mutableStateOf<String?>(null) }

    var showNoticesDialog by remember { mutableStateOf(false) }
    var showAllDeptsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showEventsDialog by remember { mutableStateOf(false) }
    var showGalleryDialog by remember { mutableStateOf(false) }
    var selectedDept by remember { mutableStateOf<DepartmentItem?>(null) }
    var previewPhoto by remember { mutableStateOf<DisplayPhoto?>(null) }

    val allPhotos = remember(galleryItems) {
        val local = listOf(
            DisplayPhoto(title = "Campus Front View 1", localResId = R.drawable.campus_front_1),
            DisplayPhoto(title = "Campus Front View 2", localResId = R.drawable.campus_front_2),
            DisplayPhoto(title = "Campus Banner", localResId = R.drawable.campus_banner)
        )
        val remote = galleryItems.map { DisplayPhoto(title = it.title, remoteUrl = it.url) }
        local + remote
    }

    suspend fun loadHomeData() {
        GascCmsApi.fetchHomepageContent(null).onSuccess { homepage = it }
        GascCmsApi.fetchGalleryItems(null).onSuccess { galleryItems = it }
        GascCmsApi.fetchEvents(null, 10).onSuccess { events = it }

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
                modifier = Modifier.width(292.dp),
                drawerContainerColor = GascWhite
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(GascGreen, GascGreenDark)))
                        .padding(horizontal = 20.dp, vertical = 26.dp)
                ) {
                    Column {
                        GascLogoBadge(size = 62.dp, borderWidth = 2.dp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            "GASC Melvenkatapuram",
                            color = GascWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            homepage.address.ifBlank { "Ranipet Dist - 631102" },
                            color = GascGoldSoft,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                val drawerItemColors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = GascLightGreen,
                    selectedIconColor = GascGreen,
                    selectedTextColor = GascGreen,
                    unselectedIconColor = GascMuted,
                    unselectedTextColor = GascNavy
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
                    label = { Text("Events", fontWeight = FontWeight.Medium) },
                    selected = false,
                    icon = { Icon(Icons.Default.Event, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showEventsDialog = true
                    },
                    colors = drawerItemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Campus Gallery", fontWeight = FontWeight.Medium) },
                    selected = false,
                    icon = { Icon(Icons.Default.Collections, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showGalleryDialog = true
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
                    label = { Text("About & Contact", fontWeight = FontWeight.Medium) },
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
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = GascGreen),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = GascWhite)
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GascLogoBadge(size = 36.dp, borderWidth = 1.5.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "GASC Melvenkatapuram",
                                    color = GascWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Ranipet Dist - 631102",
                                    color = GascGoldSoft,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    },
                    actions = {
                        Surface(
                            color = GascGold,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { onGoLogin() }
                        ) {
                            Text(
                                "Login",
                                color = GascNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                )
            },
            containerColor = GascWhite
        ) { innerPad ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPad)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Banner with real campus_banner.jpg (or Admin-uploaded heroImageUrl)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, GascGold.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                ) {
                    RemoteBitmapImage(
                        url = homepage.heroImageUrl,
                        contentDescription = "Campus Banner",
                        fallbackResId = R.drawable.campus_banner,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        GascGreenDark.copy(alpha = 0.72f),
                                        GascGreen.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(20.dp)) {
                        Surface(
                            color = GascMagenta,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                homepage.heroSubtitle.ifBlank { "MELVENKATAPURAM · RANIPET DIST - 631102" },
                                color = GascWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            homepage.heroTitle.ifBlank { homepage.collegeName },
                            color = GascWhite,
                            fontSize = 23.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            homepage.heroText,
                            color = Color(0xFFEAF5EE),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onGoLogin,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GascGold,
                                    contentColor = GascNavy
                                ),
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
                                border = BorderStroke(1.2.dp, GascWhite),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GascWhite),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Default.Campaign,
                        title = "Notices",
                        subtitle = if (notices.isNotEmpty()) "${notices.size} latest" else "Board",
                        tint = GascMagenta,
                        onClick = { showNoticesDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Default.Event,
                        title = "Events",
                        subtitle = if (events.isNotEmpty()) "${events.size} items" else "Campus",
                        tint = GascGreen,
                        onClick = { showEventsDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Default.Collections,
                        title = "Gallery",
                        subtitle = "${allPhotos.size} photos",
                        tint = GascGold,
                        onClick = { showGalleryDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Default.School,
                        title = "Depts",
                        subtitle = "${if (departments.isNotEmpty()) departments.size else SupabaseConfig.DEPARTMENTS.size} units",
                        tint = GascGreenDark,
                        onClick = { showAllDeptsDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Campus Gallery Strip
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Campus Gallery",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GascNavy
                        )
                        TextButton(onClick = { showGalleryDialog = true }) {
                            Text("View All", color = GascMagenta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        allPhotos.take(6).forEach { photo ->
                            Card(
                                modifier = Modifier
                                    .width(196.dp)
                                    .clickable { previewPhoto = photo },
                                shape = CardShape,
                                colors = CardDefaults.cardColors(containerColor = GascLightGreen),
                                border = BorderStroke(1.dp, GascGold.copy(alpha = 0.65f))
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(118.dp)
                                    ) {
                                        if (photo.localResId != null) {
                                            Image(
                                                painter = painterResource(id = photo.localResId),
                                                contentDescription = photo.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            RemoteBitmapImage(
                                                url = photo.remoteUrl,
                                                contentDescription = photo.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Text(
                                        photo.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GascNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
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
                                    tint = GascGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            TextButton(onClick = { showNoticesDialog = true }) {
                                Text("View All", color = GascMagenta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }

                    if (loadingNotices) {
                        SectionCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = GascGreen)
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
                                colors = CardDefaults.cardColors(containerColor = GascLightGreen),
                                border = BorderStroke(1.dp, GascBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(n.noticeDate.ifBlank { "Notice" }, GascMagentaSoft, GascMagenta)
                                        Icon(
                                            Icons.Default.ArrowForward,
                                            contentDescription = null,
                                            tint = GascGreen,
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
                                            color = GascMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Upcoming / Recent Events Preview
                if (events.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Campus Events",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = GascNavy
                            )
                            TextButton(onClick = { showEventsDialog = true }) {
                                Text("See All", color = GascMagenta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                        events.take(2).forEach { ev ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showEventsDialog = true },
                                shape = CardShape,
                                colors = CardDefaults.cardColors(containerColor = GascWhite),
                                border = BorderStroke(1.dp, GascGold.copy(alpha = 0.65f))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (ev.imageUrl.isNotBlank()) {
                                        RemoteBitmapImage(
                                            url = ev.imageUrl,
                                            contentDescription = ev.title,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        StatusPill(ev.eventDate.ifBlank { "Event" }, GascGoldSoft, GascNavy)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(ev.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 14.sp)
                                        if (ev.location.isNotBlank()) {
                                            Text(ev.location, fontSize = 12.sp, color = GascGreen)
                                        }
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
                            Text("See All", color = GascMagenta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }

                    if (loadingDepts) {
                        Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = GascGreen)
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

                // College Contact Details Card (Admin-Editable via site_content.homepage)
                SectionCard(title = "Contact & College Info") {
                    if (homepage.email.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = GascGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(homepage.email, fontSize = 13.sp, color = GascNavy)
                        }
                    }
                    if (homepage.phone.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = GascMagenta, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(homepage.phone, fontSize = 13.sp, color = GascNavy, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (homepage.address.isNotBlank()) {
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 3.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = GascGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(homepage.address, fontSize = 13.sp, color = GascMuted)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = { showAboutDialog = true }, contentPadding = PaddingValues(0.dp)) {
                        Text("About, Mission & Vision →", color = GascGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Text(
                    "GASC Melvenkatapuram · Ranipet Dist - 631102",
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

    if (showEventsDialog) {
        AlertDialog(
            onDismissRequest = { showEventsDialog = false },
            containerColor = GascWhite,
            title = { Text("Campus Events", color = GascGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (events.isEmpty()) {
                        Text("No events published yet.", color = GascMuted, fontSize = 13.sp)
                    } else {
                        events.forEach { ev ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                if (ev.imageUrl.isNotBlank()) {
                                    RemoteBitmapImage(
                                        url = ev.imageUrl,
                                        contentDescription = ev.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                StatusPill(ev.eventDate.ifBlank { "Event" }, GascGoldSoft, GascNavy)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(ev.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 14.sp)
                                if (ev.location.isNotBlank()) {
                                    Text("Venue: ${ev.location}", fontSize = 12.sp, color = GascMagenta)
                                }
                                if (ev.description.isNotBlank()) {
                                    Text(ev.description, fontSize = 12.sp, color = GascMuted, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                            HorizontalDivider(color = GascBorder)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEventsDialog = false }) { Text("Close", color = GascGreen) }
            }
        )
    }

    if (showGalleryDialog) {
        AlertDialog(
            onDismissRequest = { showGalleryDialog = false },
            containerColor = GascWhite,
            title = { Text("Campus Gallery", color = GascGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allPhotos.forEach { p ->
                        Column {
                            if (p.localResId != null) {
                                Image(
                                    painter = painterResource(id = p.localResId),
                                    contentDescription = p.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { previewPhoto = p }
                                )
                            } else {
                                RemoteBitmapImage(
                                    url = p.remoteUrl,
                                    contentDescription = p.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { previewPhoto = p }
                                )
                            }
                            Text(p.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GascNavy, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGalleryDialog = false }) { Text("Close", color = GascGreen) }
            }
        )
    }

    previewPhoto?.let { p ->
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
            containerColor = GascWhite,
            title = { Text(p.title, color = GascGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                if (p.localResId != null) {
                    Image(
                        painter = painterResource(id = p.localResId),
                        contentDescription = p.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    RemoteBitmapImage(
                        url = p.remoteUrl,
                        contentDescription = p.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { previewPhoto = null }) { Text("Close", color = GascGreen) }
            }
        )
    }

    if (showAllDeptsDialog) {
        AlertDialog(
            onDismissRequest = { showAllDeptsDialog = false },
            containerColor = GascWhite,
            title = { Text("Departments", color = GascGreen, fontWeight = FontWeight.Bold) },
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
                                    Text("HOD: ${d.hodDisplayName}", fontSize = 12.sp, color = GascGreen)
                                }
                                if (d.overview.isNotBlank()) {
                                    Text(d.overview, fontSize = 12.sp, color = GascMuted, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                            HorizontalDivider(color = GascBorder)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllDeptsDialog = false }) { Text("Close", color = GascGreen) }
            }
        )
    }

    selectedDept?.let { d ->
        AlertDialog(
            onDismissRequest = { selectedDept = null },
            containerColor = GascWhite,
            title = { Text(d.departmentName, color = GascGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (d.departmentCode.isNotBlank()) {
                        StatusPill("Code: ${d.departmentCode}", GascGoldSoft, GascNavy)
                    }
                    Text(
                        "HOD: ${d.hodDisplayName.ifBlank { "Not assigned" }}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GascNavy
                    )
                    Text(
                        d.overview.ifBlank { "Department overview will be updated by Admin." },
                        fontSize = 13.sp,
                        color = GascMuted
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDept = null }) { Text("Close", color = GascGreen) }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = GascWhite,
            title = { Text("About GASC Melvenkatapuram", color = GascGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        homepage.collegeName.ifBlank { "Government Arts & Science College, Melvenkatapuram" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = GascNavy
                    )
                    if (homepage.aboutText.isNotBlank()) {
                        Text(homepage.aboutText, fontSize = 13.sp, color = GascMuted, lineHeight = 18.sp)
                    }
                    if (homepage.mission.isNotBlank()) {
                        Text("Mission", fontWeight = FontWeight.Bold, color = GascGreen, fontSize = 13.sp)
                        Text(homepage.mission, fontSize = 12.sp, color = GascNavy)
                    }
                    if (homepage.vision.isNotBlank()) {
                        Text("Vision", fontWeight = FontWeight.Bold, color = GascGreen, fontSize = 13.sp)
                        Text(homepage.vision, fontSize = 12.sp, color = GascNavy)
                    }
                    if (homepage.facilitiesText.isNotBlank()) {
                        Text("Facilities", fontWeight = FontWeight.Bold, color = GascGreen, fontSize = 13.sp)
                        Text(homepage.facilitiesText, fontSize = 12.sp, color = GascNavy)
                    }
                    if (homepage.activitiesText.isNotBlank()) {
                        Text("Activities", fontWeight = FontWeight.Bold, color = GascGreen, fontSize = 13.sp)
                        Text(homepage.activitiesText, fontSize = 12.sp, color = GascNavy)
                    }
                    HorizontalDivider(color = GascBorder)
                    if (homepage.email.isNotBlank()) Text("Email: ${homepage.email}", fontSize = 12.sp, color = GascNavy)
                    if (homepage.phone.isNotBlank()) Text("Phone: ${homepage.phone}", fontSize = 12.sp, color = GascNavy)
                    if (homepage.address.isNotBlank()) Text("Address: ${homepage.address}", fontSize = 12.sp, color = GascMuted)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = GascGreen) }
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = GascLightGreen),
        border = BorderStroke(1.dp, GascBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GascNavy, maxLines = 1)
            Text(subtitle, fontSize = 10.sp, color = GascMuted, maxLines = 1)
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
            .width(205.dp)
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = GascLightGreen),
        border = BorderStroke(1.dp, GascGold.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(color = GascGreen, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = code.take(6).uppercase(Locale.US),
                    color = GascGoldSoft,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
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
                Icon(Icons.Default.Groups, contentDescription = null, tint = GascMagenta, modifier = Modifier.size(14.dp))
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
        color = if (isError) Color(0xFFFEE2E2) else GascLightGreen,
        border = BorderStroke(1.dp, if (isError) Color(0xFFFCA5A5) else GascGreen.copy(alpha = 0.5f)),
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
    containerColor: Color = GascLightGreen,
    borderColor: Color = GascBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (!title.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GascGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GascGreen
                    )
                }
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
            color = GascNavy,
            modifier = Modifier.weight(0.55f)
        )
    }
    HorizontalDivider(color = GascBorder.copy(alpha = 0.7f))
}

@Composable
private fun StatusPill(text: String, bg: Color = GascLightGreen, fg: Color = GascGreen) {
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
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }
    var forgotSending by remember { mutableStateOf(false) }

    LaunchedEffect(initialMessage, initialIsError) {
        msg = initialMessage
        isErr = initialIsError
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascGreen),
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GascWhite)
                    }
                },
                title = { Text("Portal Login", color = GascWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            )
        },
        containerColor = GascWhite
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
                    .border(1.5.dp, GascGold, RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(GascGreen, GascGreenDark)))
                    .padding(vertical = 26.dp, horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GascLogoBadge(size = 72.dp, borderWidth = 2.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("GASC Melvenkatapuram", color = GascWhite, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Student · Faculty · HOD · Admin",
                        color = GascGoldSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SectionCard(title = "Sign In to Your Account", borderColor = GascGold.copy(alpha = 0.55f)) {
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            forgotEmail = email
                            showForgotDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Forgot Password?", color = GascMagenta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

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
                    colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            color = GascWhite,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onGoRegister) {
                        Text("New Registration →", color = GascGreen, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { showPublicNotices = true }) {
                        Text("Notice Board", color = GascMagenta, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!forgotSending) showForgotDialog = false },
            containerColor = GascWhite,
            title = { Text("Reset Password", color = GascGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Register panna Email ID podunga. Password reset link unga inbox-ku anuppuvom.",
                        fontSize = 13.sp,
                        color = GascMuted
                    )
                    OutlinedTextField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = { Text("Email ID") },
                        singleLine = true,
                        shape = FieldShape,
                        colors = gascFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !forgotSending,
                    colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                    onClick = {
                        if (forgotEmail.isBlank()) {
                            msg = "Reset panna Email ID podunga."
                            isErr = true
                            showForgotDialog = false
                            return@Button
                        }
                        forgotSending = true
                        scope.launch {
                            GascCmsApi.sendPasswordReset(forgotEmail)
                                .onSuccess {
                                    msg = "Password reset link $forgotEmail email-ku anuppappattadhu (Spam folder-um check pannunga)."
                                    isErr = false
                                }
                                .onFailure {
                                    msg = it.message ?: "Reset link anuppa mudiyala."
                                    isErr = true
                                }
                            forgotSending = false
                            showForgotDialog = false
                        }
                    }
                ) {
                    Text(if (forgotSending) "Sending..." else "Send Link")
                }
            },
            dismissButton = {
                TextButton(enabled = !forgotSending, onClick = { showForgotDialog = false }) {
                    Text("Cancel", color = GascNavy)
                }
            }
        )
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
        containerColor = GascWhite,
        title = { Text("College Notice Board", color = GascGreen, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (loading) {
                    CircularProgressIndicator(color = GascGreen)
                } else if (error != null) {
                    Text(error ?: "", color = GascError)
                } else if (notices.isEmpty()) {
                    Text("No notices published yet.", color = GascMuted)
                } else {
                    notices.forEach { n ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            StatusPill(n.noticeDate.ifBlank { "Notice" }, GascMagentaSoft, GascMagenta)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(n.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 14.sp)
                            if (n.body.isNotBlank()) {
                                Text(n.body, fontSize = 13.sp, color = GascMuted, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        HorizontalDivider(color = GascBorder, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GascGreen) }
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
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GascWhite)
                    }
                },
                title = { Text("New Registration", color = GascWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascGreen),
                actions = {
                    TextButton(onClick = { onGoLogin(null, false) }) {
                        Text("Login", color = GascGoldSoft, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        containerColor = GascWhite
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
                        "Student: Email confirm pannitu udaney login pannalam. Digital ID card details automatic-a generate aagum."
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
                    border = BorderStroke(1.dp, if (pickedPhoto != null) GascGreen else GascBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = GascGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(photoLabel, color = GascNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    DateField(label = "Date of Birth *", value = dob, onDatePicked = { dob = it })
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
                            "Semester *", semester, SupabaseConfig.SEMESTERS, { semester = it },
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
                            "Physically Challenged", physicallyChallenged, SupabaseConfig.YES_NO,
                            { physicallyChallenged = it }, modifier = Modifier.weight(1f)
                        )
                        DropdownField(
                            "Visually Challenged", visuallyChallenged, SupabaseConfig.YES_NO,
                            { visuallyChallenged = it }, modifier = Modifier.weight(1f)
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
                SectionCard(title = "Face Biometric Registration (Mandatory)", borderColor = GascGold) {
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
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreenDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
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
                    if (role == "faculty") metadata["designation"] = designation.trim()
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
                colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        color = GascWhite,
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
        "student" -> listOf("Home", "ID Card", "Attendance", "Timetable", "Leave")
        "admin" -> listOf("Overview", "Attendance", "Timetable", "Leave", "CMS")
        else -> listOf("Home", "Attendance", "Timetable", "Leave", "Notices")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GascLogoBadge(size = 34.dp, borderWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "GASC Melvenkatapuram",
                                color = GascWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${role.uppercase(Locale.US)} · ${profile.department.ifBlank { "Portal" }}",
                                color = GascGoldSoft,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GascGreen),
                actions = {
                    IconButton(onClick = onRefreshProfile) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = GascWhite)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = GascGoldSoft)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = GascWhite,
                tonalElevation = 4.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    val icon = when (label) {
                        "Home" -> Icons.Default.Home
                        "ID Card" -> Icons.Default.Badge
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
                        label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GascGreen,
                            selectedTextColor = GascGreen,
                            indicatorColor = GascLightGreen,
                            unselectedIconColor = GascMuted,
                            unselectedTextColor = GascMuted
                        )
                    )
                }
            }
        },
        containerColor = GascWhite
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
                        TextButton(onClick = onClearTopNotice) { Text("OK", color = GascGreen) }
                    }
                }
            }

            when (tabs[selectedTab]) {
                "Home" -> HomeTab(session, profile, onRefreshProfile)
                "ID Card" -> StudentIdCardTab(session, profile, onRefreshProfile)
                "Overview" -> AdminOverviewTab(session, profile, onRefreshProfile)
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
                "CMS" -> AdminMasterCmsTab(session, profile)
            }
        }
    }
}

@Composable
private fun ProfileBannerCard(
    session: AuthSession,
    profile: Profile,
    onRefreshProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var uploading by remember { mutableStateOf(false) }
    var photoMsg by remember { mutableStateOf<String?>(null) }
    var photoErr by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            uploading = true
            photoMsg = null
            scope.launch {
                val readRes = GascCmsApi.readImageFromUri(context, uri)
                readRes.onFailure {
                    photoMsg = it.message
                    photoErr = true
                    uploading = false
                }.onSuccess { img ->
                    GascCmsApi.uploadAndSaveMyProfilePhoto(session.accessToken, profile.id, img)
                        .onSuccess { newPath ->
                            photoMsg = "Profile photo updated!"
                            photoErr = false
                            val signed = SupabaseApi.getSignedPhotoUrl(session.accessToken, newPath)
                            if (!signed.isNullOrBlank()) {
                                bitmap = SupabaseApi.downloadBitmap(signed)
                            }
                            onRefreshProfile()
                        }
                        .onFailure {
                            photoMsg = it.message ?: "Photo update failed."
                            photoErr = true
                        }
                    uploading = false
                }
            }
        }
    }

    LaunchedEffect(profile.photoPath) {
        if (profile.photoPath.isNotBlank()) {
            val signed = SupabaseApi.getSignedPhotoUrl(session.accessToken, profile.photoPath)
            if (!signed.isNullOrBlank()) {
                bitmap = SupabaseApi.downloadBitmap(signed)
            }
        }
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, GascGold, RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(GascGreen, GascGreenDark)))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(68.dp)) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(2.dp, GascGold, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(GascWhite.copy(alpha = 0.14f))
                                .border(1.5.dp, GascGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = GascGoldSoft,
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    // Camera icon to update profile photo directly from Dashboard
                    Surface(
                        color = GascMagenta,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, GascWhite),
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .clickable(enabled = !uploading) { picker.launch("image/*") }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (uploading) {
                                CircularProgressIndicator(
                                    color = GascWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(13.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Default.PhotoCamera,
                                    contentDescription = "Update Photo",
                                    tint = GascWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        profile.name.ifBlank { profile.email },
                        color = GascWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${profile.department} · ${profile.email}",
                        color = Color(0xFFDCEEE2),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(profile.role.uppercase(Locale.US), GascGold, GascNavy)
                        if (profile.role == "student") {
                            StatusPill(
                                if (profile.hasFaceDescriptor) "Face Verified" else "Face Pending",
                                if (profile.hasFaceDescriptor) GascLightGreen else GascMagentaSoft,
                                if (profile.hasFaceDescriptor) GascGreen else GascMagenta
                            )
                        }
                    }
                }
            }
        }
        StatusBanner(photoMsg, photoErr)
    }
}

@Composable
private fun HomeTab(
    session: AuthSession,
    profile: Profile,
    onRefreshProfile: () -> Unit
) {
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
        ProfileBannerCard(session, profile, onRefreshProfile)

        if (profile.role == "student") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Roll No", profile.rollNumber.ifBlank { "-" }, Modifier.weight(1f))
                StatCard("Semester", profile.semester.ifBlank { "-" }, Modifier.weight(1f))
                StatCard("Year", profile.academicYear.ifBlank { "-" }, Modifier.weight(1f))
            }

            deptInfo?.let { d ->
                SectionCard(title = "My Department: ${d.departmentName}") {
                    if (d.departmentCode.isNotBlank()) {
                        StatusPill("Code: ${d.departmentCode}", GascGoldSoft, GascNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        "HOD: ${d.hodDisplayName.ifBlank { "Not assigned" }}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GascNavy
                    )
                    if (d.overview.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(d.overview, fontSize = 13.sp, color = GascMuted)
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
                        Text(n.noticeDate, fontSize = 11.sp, color = GascMagenta)
                        if (n.body.isNotBlank()) Text(n.body, fontSize = 13.sp, color = GascMuted)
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
                                    Text(st.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = GascNavy)
                                    Text(st.email, fontSize = 11.sp, color = GascMuted)
                                }
                                StatusPill(st.rollNumber.ifBlank { "-" }, GascGoldSoft, GascNavy)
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
private fun StudentIdCardTab(
    session: AuthSession,
    profile: Profile,
    onRefreshProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rendered by remember { mutableStateOf<RenderedIdCards?>(null) }
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var showBack by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(IdCardSettings()) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = GascCmsApi.readImageFromUri(context, uri)
                res.onFailure {
                    msg = it.message
                    isErr = true
                }.onSuccess { img ->
                    GascCmsApi.uploadAndSaveMyProfilePhoto(session.accessToken, profile.id, img)
                        .onSuccess {
                            msg = "Photo updated! ID card refreshing..."
                            isErr = false
                            onRefreshProfile()
                        }
                        .onFailure {
                            msg = it.message ?: "Photo upload failed."
                            isErr = true
                        }
                }
            }
        }
    }

    LaunchedEffect(profile.id, profile.photoPath, profile.name, profile.universityRegNo, profile.degree, profile.bloodGroup, profile.address, profile.mobile, profile.dob) {
        loading = true
        GascCmsApi.fetchIdCardSettings(session.accessToken).onSuccess { settings = it }
        val studentPhoto = if (profile.photoPath.isNotBlank()) {
            val signed = SupabaseApi.getSignedPhotoUrl(session.accessToken, profile.photoPath)
            if (!signed.isNullOrBlank()) SupabaseApi.downloadBitmap(signed) else null
        } else null
        val customFront = if (settings.frontTemplateUrl.isNotBlank()) {
            SupabaseApi.downloadBitmap(settings.frontTemplateUrl)
        } else null
        val customBack = if (settings.backTemplateUrl.isNotBlank()) {
            SupabaseApi.downloadBitmap(settings.backTemplateUrl)
        } else null

        val result = withContext(Dispatchers.Default) {
            runCatching {
                IdCardGenerator.render(
                    context = context,
                    profile = profile,
                    studentPhoto = studentPhoto,
                    customFrontTemplate = customFront,
                    customBackTemplate = customBack,
                    batchLabelOverride = settings.batchLabel
                )
            }
        }
        result.onSuccess { rendered = it }
            .onFailure {
                msg = it.message ?: "ID card generate aagala."
                isErr = true
            }
        loading = false
    }

    val idToken = profile.universityRegNo.ifBlank { profile.rollNumber.ifBlank { profile.name } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "Digital Student ID Card", borderColor = GascGold) {
            StatusBanner(msg, isErr)
            Text(
                "Unga registration details automatic-a ID card-la fill aagiyirukku. Photo update panna keela irukka button use pannunga.",
                fontSize = 12.sp,
                color = GascMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showBack,
                    onClick = { showBack = false },
                    colors = gascChipColors(),
                    label = { Text("Front Side") }
                )
                FilterChip(
                    selected = showBack,
                    onClick = { showBack = true },
                    colors = gascChipColors(),
                    label = { Text("Back Side") }
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = { photoPicker.launch("image/*") }) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp), tint = GascMagenta)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Photo", color = GascMagenta, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = GascGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ID Card ready aagudhu...", fontSize = 13.sp, color = GascMuted)
                }
            }
        } else {
            val cards = rendered
            if (cards != null) {
                val activeBitmap = if (showBack) cards.back else cards.front
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, GascGold),
                    colors = CardDefaults.cardColors(containerColor = GascWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        bitmap = activeBitmap.asImageBitmap(),
                        contentDescription = if (showBack) "ID Card Back" else "ID Card Front",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(activeBitmap.width.toFloat() / activeBitmap.height.toFloat())
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        enabled = !saving,
                        onClick = {
                            saving = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    IdCardGenerator.savePngPairToDownloads(context, cards, idToken)
                                }
                                res.onSuccess { msg = it; isErr = false }
                                    .onFailure { msg = it.message ?: "PNG save failed."; isErr = true }
                                saving = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save PNG", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        enabled = !saving,
                        onClick = {
                            saving = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    IdCardGenerator.savePdfToDownloads(context, cards, idToken)
                                }
                                res.onSuccess { msg = it; isErr = false }
                                    .onFailure { msg = it.message ?: "PDF save failed."; isErr = true }
                                saving = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascMagenta),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
        colors = CardDefaults.cardColors(containerColor = GascLightGreen),
        border = BorderStroke(1.dp, GascGold.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = GascGreen, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = GascMuted, maxLines = 1)
        }
    }
}

private fun parseAttendanceMinutes(hhmm: String): Int? {
    val match = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$").matchEntire(hhmm.trim())
        ?: return null
    return match.groupValues[1].toInt() * 60 + match.groupValues[2].toInt()
}

private fun isValidAttendanceWindowFormat(startTime: String, endTime: String): Boolean {
    return parseAttendanceMinutes(startTime) != null && parseAttendanceMinutes(endTime) != null
}

private fun currentIstMinutes(): Int {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Kolkata"))
    return cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
}

private fun formatIstTime(minutesOfDay: Int): String {
    val h = (minutesOfDay / 60) % 24
    val m = minutesOfDay % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
}

private fun isInsideAttendanceWindow(
    startTime: String,
    endTime: String,
    nowMin: Int = currentIstMinutes()
): Boolean {
    val startMin = parseAttendanceMinutes(startTime) ?: return false
    val endMin = parseAttendanceMinutes(endTime) ?: return false
    return if (startMin <= endMin) {
        nowMin in startMin..endMin
    } else {
        nowMin >= startMin || nowMin <= endMin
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

    var attSettings by remember { mutableStateOf(AttendanceSettings()) }
    var settingsLoaded by remember { mutableStateOf(false) }
    var settingsErr by remember { mutableStateOf<String?>(null) }
    var checkingWindow by remember { mutableStateOf(false) }
    var nowIstMin by remember { mutableStateOf(currentIstMinutes()) }

    var faceRows by remember { mutableStateOf<List<FaceAttendanceRow>>(emptyList()) }
    var faceErr by remember { mutableStateOf<String?>(null) }
    var sessionRows by remember { mutableStateOf<List<AttendanceRecordRow>>(emptyList()) }
    var sessionErr by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    suspend fun reload() {
        loading = true
        nowIstMin = currentIstMinutes()
        GascCmsApi.fetchAttendanceSettings(session.accessToken)
            .onSuccess {
                attSettings = it
                settingsLoaded = true
                settingsErr = null
            }
            .onFailure {
                settingsErr = it.message ?: "Attendance time load aagala."
            }
        SupabaseApi.fetchStudentFaceAttendance(session.accessToken, profile.id)
            .onSuccess { faceRows = it; faceErr = null }
            .onFailure { faceErr = it.message }
        SupabaseApi.fetchStudentSessionAttendance(session.accessToken, profile.id)
            .onSuccess { sessionRows = it; sessionErr = null }
            .onFailure { sessionErr = it.message }
        loading = false
    }

    LaunchedEffect(profile.id) { reload() }

    // ஒவ்வொரு 15 விநாடிக்கும் IST நேரத்தைப் புதுப்பிக்கும்
    LaunchedEffect(Unit) {
        while (true) {
            nowIstMin = currentIstMinutes()
            kotlinx.coroutines.delay(15_000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "Face Verification Attendance", borderColor = GascGold) {
            StatusBanner(statusMsg, statusIsErr)
            Text(
                "Daily window: ${attSettings.startTime} – ${attSettings.endTime} IST (${attSettings.note}). Distance < ${SupabaseConfig.FACE_MATCH_THRESHOLD} irundhaal PRESENT mark aagum.",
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

                if (!settingsLoaded) {
                    if (settingsErr != null) {
                        Text(
                            "Attendance நேரம் load ஆகவில்லை: $settingsErr",
                            fontSize = 12.sp,
                            color = GascError
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { scope.launch { reload() } },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GascGreenDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Retry Time Check", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GascGreen,
                                disabledContainerColor = Color(0xFFE2E8F0),
                                disabledContentColor = GascMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Checking Window Time...", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    val validWindow = isValidAttendanceWindowFormat(attSettings.startTime, attSettings.endTime)
                    val isInWindow = validWindow && isInsideAttendanceWindow(
                        attSettings.startTime,
                        attSettings.endTime,
                        nowIstMin
                    )

                    if (!validWindow) {
                        Text(
                            "Admin attendance time format தவறாக உள்ளது (${attSettings.startTime} – ${attSettings.endTime}). Admin-ஐத் தொடர்பு கொள்ளவும்.",
                            fontSize = 12.sp,
                            color = GascError
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    } else if (!isInWindow) {
                        Text(
                            "Attendance நேரம் மூடப்பட்டுள்ளது. திறக்கும் நேரம்: ${attSettings.startTime} – ${attSettings.endTime} IST (இப்போது: ${formatIstTime(nowIstMin)} IST).",
                            fontSize = 12.sp,
                            color = GascError,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Button(
                        onClick = {
                            if (checkingWindow) return@Button
                            scope.launch {
                                checkingWindow = true
                                statusMsg = null
                                val latestRes = GascCmsApi.fetchAttendanceSettings(session.accessToken)
                                val latest = latestRes.getOrNull()
                                if (latest == null) {
                                    statusMsg = latestRes.exceptionOrNull()?.message ?: "Attendance time சரிபார்க்க முடியவில்லை."
                                    statusIsErr = true
                                } else {
                                    attSettings = latest
                                    settingsLoaded = true
                                    settingsErr = null
                                    val liveNow = currentIstMinutes()
                                    nowIstMin = liveNow
                                    if (!isValidAttendanceWindowFormat(latest.startTime, latest.endTime)) {
                                        statusMsg = "Admin attendance time format தவறாக உள்ளது (${latest.startTime} – ${latest.endTime})."
                                        statusIsErr = true
                                    } else if (isInsideAttendanceWindow(latest.startTime, latest.endTime, liveNow)) {
                                        showVerifyDialog = true
                                    } else {
                                        statusMsg = "Attendance நேரம் மூடப்பட்டுள்ளது. அனுமதிக்கப்பட்ட நேரம்: ${latest.startTime} – ${latest.endTime} IST (இப்போது: ${formatIstTime(liveNow)} IST)."
                                        statusIsErr = true
                                    }
                                }
                                checkingWindow = false
                            }
                        },
                        enabled = isInWindow && !checkingWindow,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GascGreen,
                            disabledContainerColor = Color(0xFFE2E8F0),
                            disabledContentColor = GascMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                checkingWindow -> "Checking Window..."
                                !validWindow -> "Invalid Window Time"
                                !isInWindow -> "Opens ${attSettings.startTime} – ${attSettings.endTime} IST"
                                else -> "Verify Face & Mark PRESENT"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                    colors = ButtonDefaults.buttonColors(containerColor = GascGreenDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Face, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enroll Face Now (128D)", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GascGreen)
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
                            Text(r.attendanceDate, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GascNavy)
                            Text(
                                "${r.verificationStatus} · dist: ${r.matchDistance ?: "-"}",
                                fontSize = 11.sp,
                                color = GascMuted
                            )
                        }
                        StatusPill(
                            r.status,
                            if (r.status.equals("PRESENT", true)) GascWhite else Color(0xFFFEE2E2),
                            if (r.status.equals("PRESENT", true)) GascGreen else GascError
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
                val progress = (pct / 100f).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$pct% Present",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (pct >= 75) GascGreen else GascMagenta,
                        fontSize = 17.sp
                    )
                    Text("$present / ${sessionRows.size} classes", fontSize = 12.sp, color = GascMuted)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (pct >= 75) GascGreen else GascMagenta,
                    trackColor = GascWhite,
                    strokeCap = StrokeCap.Butt,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.height(10.dp))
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
                            Text(r.sessionDate, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GascNavy)
                            val isPres = r.status.equals("present", true)
                            StatusPill(
                                r.status.uppercase(Locale.US),
                                if (isPres) GascWhite else Color(0xFFFEE2E2),
                                if (isPres) GascGreen else GascError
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
                    val latestRes = GascCmsApi.fetchAttendanceSettings(session.accessToken)
                    val latest = latestRes.getOrNull()
                    if (latest == null) {
                        statusMsg = latestRes.exceptionOrNull()?.message ?: "Attendance time சரிபார்க்க முடியவில்லை."
                        statusIsErr = true
                    } else {
                        attSettings = latest
                        settingsLoaded = true
                        settingsErr = null
                        val liveNow = currentIstMinutes()
                        nowIstMin = liveNow
                        if (!isValidAttendanceWindowFormat(latest.startTime, latest.endTime) ||
                            !isInsideAttendanceWindow(latest.startTime, latest.endTime, liveNow)
                        ) {
                            statusMsg = "Attendance நேரம் மூடப்பட்டுள்ளது (${latest.startTime} – ${latest.endTime} IST). இந்தப் பதிவு சேமிக்கப்படவில்லை."
                            statusIsErr = true
                        } else {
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

    var attSettings by remember { mutableStateOf(AttendanceSettings()) }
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
        GascCmsApi.fetchAttendanceSettings(session.accessToken).onSuccess { attSettings = it }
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
                "Window: ${attSettings.startTime} – ${attSettings.endTime} IST (${attSettings.note}).",
                fontSize = 12.sp,
                color = GascMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { scope.launch { loadSessions() } },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GascGreen)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = GascGreen)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Refresh Today's Sessions", color = GascGreen)
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GascGreen)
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
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreenDark)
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
                                    Text("${st.name} (${st.rollNumber.ifBlank { "-" }})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GascNavy)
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
                                            colors = ButtonDefaults.buttonColors(containerColor = GascGreen)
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
            containerColor = GascWhite,
            title = { Text("Delete Record Reason", color = GascGreen, fontWeight = FontWeight.Bold) },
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
    val isAdmin = profile.role == "admin"
    val deptFilter = if (isAdmin) "" else profile.department
    val todayDay = remember { todayDayOfWeekIst() }

    var entries by remember { mutableStateOf<List<TimetableEntry>>(emptyList()) }
    var adminRows by remember { mutableStateOf<List<AdminTimetableRow>>(emptyList()) }
    var dayFilter by remember { mutableIntStateOf(0) } // 0=All, -1=Today, 1..7=specific day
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
        if (isAdmin) {
            GascCmsApi.fetchAdminTimetableRows(session.accessToken)
                .onSuccess { adminRows = it }
                .onFailure { msg = it.message; isErr = true }
        } else {
            SupabaseApi.fetchTimetable(session.accessToken, deptFilter)
                .onSuccess { entries = it }
                .onFailure { msg = it.message; isErr = true }
        }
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
                    "Department", fDept, SupabaseConfig.DEPARTMENTS, { fDept = it },
                    enabled = isAdmin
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
                        "Day", fDayLabel, SupabaseConfig.DAYS.map { it.second }, { fDayLabel = it },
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
                    colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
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
            FilterChip(
                selected = dayFilter == -1,
                onClick = { dayFilter = -1 },
                colors = gascChipColors(),
                label = { Text("Today") }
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
                CircularProgressIndicator(color = GascGreen)
            }
        } else if (isAdmin) {
            val filtered = adminRows.filter {
                dayFilter == 0 || (dayFilter == -1 && it.dayOfWeek == todayDay) || it.dayOfWeek == dayFilter
            }
            if (filtered.isEmpty()) {
                SectionCard { Text("Timetable entries illa.", fontSize = 13.sp, color = GascMuted) }
            } else {
                filtered.forEach { e ->
                    val isToday = e.dayOfWeek == todayDay
                    SectionCard(borderColor = if (isToday) GascGold else GascBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(
                                    "${SupabaseConfig.dayName(e.dayOfWeek)} · ${e.periodLabel}",
                                    fontWeight = FontWeight.Bold,
                                    color = GascGreen,
                                    fontSize = 13.sp
                                )
                                if (isToday) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    StatusPill("TODAY", GascMagentaSoft, GascMagenta)
                                }
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        GascCmsApi.deleteTimetableEntry(session.accessToken, e.id)
                                            .onSuccess { msg = "Entry deleted."; isErr = false; load() }
                                            .onFailure { msg = it.message; isErr = true }
                                    }
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GascError, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(e.subject, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GascNavy)
                        Text(
                            "${e.department} · ${e.startTime}–${e.endTime} · ${e.facultyName} · Room ${e.room} (Sem ${e.semester} Sec ${e.section})",
                            fontSize = 12.sp,
                            color = GascMuted
                        )
                    }
                }
            }
        } else {
            val filtered = entries.filter {
                dayFilter == 0 || (dayFilter == -1 && it.dayOfWeek == todayDay) || it.dayOfWeek == dayFilter
            }
            if (filtered.isEmpty()) {
                SectionCard { Text("Timetable entries illa.", fontSize = 13.sp, color = GascMuted) }
            } else {
                filtered.forEach { e ->
                    val isToday = e.dayOfWeek == todayDay
                    SectionCard(borderColor = if (isToday) GascGold else GascBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${SupabaseConfig.dayName(e.dayOfWeek)} · ${e.periodLabel}",
                                    fontWeight = FontWeight.Bold,
                                    color = GascGreen
                                )
                                if (isToday) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    StatusPill("TODAY", GascMagentaSoft, GascMagenta)
                                }
                            }
                            StatusPill("${e.startTime}–${e.endTime}", GascGoldSoft, GascNavy)
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(e.subject, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = GascNavy)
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
                    colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Submit Leave Request", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            StatusBanner(msg, isErr)
        }

        SectionCard(title = "Leave Requests (${list.size})") {
            if (loading) {
                CircularProgressIndicator(color = GascGreen)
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
                                color = GascNavy,
                                modifier = Modifier.weight(1f)
                            )
                            val bg = when (lr.status) {
                                "approved" -> GascWhite
                                "rejected" -> Color(0xFFFEE2E2)
                                else -> GascGoldSoft
                            }
                            val fg = when (lr.status) {
                                "approved" -> GascGreen
                                "rejected" -> GascError
                                else -> GascNavy
                            }
                            StatusPill(lr.status.uppercase(Locale.US), bg, fg)
                        }
                        Text("${lr.startDate} to ${lr.endDate} · ${lr.leaveType}", fontSize = 12.sp, color = GascMagenta)
                        Text(lr.reason, fontSize = 13.sp, color = GascMuted, modifier = Modifier.padding(top = 2.dp))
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
                                    colors = ButtonDefaults.buttonColors(containerColor = GascGreen)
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
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GascError)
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
        Text("Notice Board", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GascGreen)
        if (loading) {
            CircularProgressIndicator(color = GascGreen)
        } else if (error != null) {
            StatusBanner(error, true)
        } else if (notices.isEmpty()) {
            SectionCard { Text("No published notices.", fontSize = 13.sp, color = GascMuted) }
        } else {
            notices.forEach { n ->
                SectionCard {
                    StatusPill(n.noticeDate.ifBlank { "Notice" }, GascMagentaSoft, GascMagenta)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(n.title, fontWeight = FontWeight.Bold, color = GascNavy, fontSize = 15.sp)
                    if (n.body.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(n.body, fontSize = 13.sp, color = GascMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    session: AuthSession,
    profile: Profile,
    onRefreshProfile: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var homepage by remember { mutableStateOf(HomepageContent()) }
    var attSettings by remember { mutableStateOf(AttendanceSettings()) }
    var loading by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    suspend fun load() {
        loading = true
        GascCmsApi.fetchHomepageContent(session.accessToken).onSuccess { homepage = it }
        GascCmsApi.fetchAttendanceSettings(session.accessToken).onSuccess { attSettings = it }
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
        ProfileBannerCard(session, profile, onRefreshProfile)
        StatusBanner(msg, isErr)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Students", "${users.count { it.role == "student" }}", Modifier.weight(1f))
            StatCard("Faculty", "${users.count { it.role == "faculty" }}", Modifier.weight(1f))
            StatCard("HOD", "${users.count { it.role == "hod" }}", Modifier.weight(1f))
            StatCard("Pending", "${pending.size}", Modifier.weight(1f))
        }

        SectionCard(title = "Live Site Snapshot (CMS)") {
            KeyValueRow("College Email", homepage.email)
            KeyValueRow("College Phone", homepage.phone)
            KeyValueRow("Attendance Window", "${attSettings.startTime} – ${attSettings.endTime} IST")
        }

        SectionCard(title = "Pending Approvals (${pending.size})") {
            if (loading) {
                CircularProgressIndicator(color = GascGreen)
            } else if (pending.isEmpty()) {
                Text("Pending requests illa.", fontSize = 13.sp, color = GascMuted)
            } else {
                pending.forEach { u ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text("${u.name} (${u.role.uppercase(Locale.US)})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GascNavy)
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
                                colors = ButtonDefaults.buttonColors(containerColor = GascGreen)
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
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GascError)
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
private fun AdminMasterCmsTab(session: AuthSession, profile: Profile) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sub by remember { mutableStateOf("site") }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    // Site & Contact (site_content.homepage)
    var site by remember { mutableStateOf(HomepageContent()) }

    // Gallery (site_content.app_gallery)
    var gallery by remember { mutableStateOf<List<GalleryEntry>>(emptyList()) }
    var newGalleryTitle by remember { mutableStateOf("") }

    // Events
    var events by remember { mutableStateOf<List<EventItem>>(emptyList()) }
    var evTitle by remember { mutableStateOf("") }
    var evDesc by remember { mutableStateOf("") }
    var evDate by remember { mutableStateOf(DateUtil.todayIst()) }
    var evLoc by remember { mutableStateOf("") }
    var evImageUrl by remember { mutableStateOf("") }

    // Notices
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var nTitle by remember { mutableStateOf("") }
    var nBody by remember { mutableStateOf("") }

    // Departments
    var depts by remember { mutableStateOf<List<DepartmentItem>>(emptyList()) }
    var newDeptCode by remember { mutableStateOf("") }
    var newDeptName by remember { mutableStateOf("") }
    var newDeptHod by remember { mutableStateOf("") }
    var newDeptOverview by remember { mutableStateOf("") }

    // Users
    var users by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var userSearch by remember { mutableStateOf("") }
    var editUserTarget by remember { mutableStateOf<Profile?>(null) }

    // ID Card & Attendance Settings
    var idSettings by remember { mutableStateOf(IdCardSettings()) }
    var attSettings by remember { mutableStateOf(AttendanceSettings()) }

    suspend fun loadAll() {
        GascCmsApi.fetchHomepageContent(session.accessToken).onSuccess { site = it }
        GascCmsApi.fetchGalleryItems(session.accessToken).onSuccess { gallery = it }
        GascCmsApi.fetchEvents(session.accessToken, 50).onSuccess { events = it }
        SupabaseApi.fetchAllNoticesAdmin(session.accessToken).onSuccess { notices = it }
        SupabaseApi.fetchDepartments(session.accessToken).onSuccess { depts = it }
        SupabaseApi.fetchAllProfilesAdmin(session.accessToken).onSuccess { users = it }
        GascCmsApi.fetchIdCardSettings(session.accessToken).onSuccess { idSettings = it }
        GascCmsApi.fetchAttendanceSettings(session.accessToken).onSuccess { attSettings = it }
    }

    LaunchedEffect(Unit) { loadAll() }

    val heroPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val r = GascCmsApi.readImageFromUri(context, uri)
                r.onFailure { msg = it.message; isErr = true; busy = false }
                    .onSuccess { data ->
                        GascCmsApi.uploadWebsiteAsset(
                            session.accessToken, "homepage", "hero_${System.currentTimeMillis()}.${data.ext}", data
                        ).onSuccess { url ->
                            site = site.copy(heroImageUrl = url)
                            GascCmsApi.saveHomepageContent(session.accessToken, profile.id, site)
                                .onSuccess { msg = "Hero Banner uploaded & saved!"; isErr = false }
                                .onFailure { msg = it.message; isErr = true }
                        }.onFailure { msg = it.message; isErr = true }
                        busy = false
                    }
            }
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val r = GascCmsApi.readImageFromUri(context, uri)
                r.onFailure { msg = it.message; isErr = true; busy = false }
                    .onSuccess { data ->
                        val title = newGalleryTitle.trim().ifBlank { "Campus Photo" }
                        GascCmsApi.uploadWebsiteAsset(
                            session.accessToken, "gallery", "gal_${System.currentTimeMillis()}.${data.ext}", data
                        ).onSuccess { url ->
                            val updated = gallery + GalleryEntry(
                                id = "g_${System.currentTimeMillis()}",
                                title = title,
                                url = url
                            )
                            GascCmsApi.saveGalleryItems(session.accessToken, profile.id, updated)
                                .onSuccess {
                                    gallery = updated
                                    newGalleryTitle = ""
                                    msg = "Gallery photo added!"
                                    isErr = false
                                }
                                .onFailure { msg = it.message; isErr = true }
                        }.onFailure { msg = it.message; isErr = true }
                        busy = false
                    }
            }
        }
    }

    val eventImgPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val r = GascCmsApi.readImageFromUri(context, uri)
                r.onFailure { msg = it.message; isErr = true; busy = false }
                    .onSuccess { data ->
                        GascCmsApi.uploadWebsiteAsset(
                            session.accessToken, "events", "ev_${System.currentTimeMillis()}.${data.ext}", data
                        ).onSuccess { url ->
                            evImageUrl = url
                            msg = "Event image ready! Add Event click pannunga."
                            isErr = false
                        }.onFailure { msg = it.message; isErr = true }
                        busy = false
                    }
            }
        }
    }

    val frontTplPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val r = GascCmsApi.readImageFromUri(context, uri)
                r.onFailure { msg = it.message; isErr = true; busy = false }
                    .onSuccess { data ->
                        GascCmsApi.uploadWebsiteAsset(
                            session.accessToken, "id_templates", "front_${System.currentTimeMillis()}.${data.ext}", data
                        ).onSuccess { url ->
                            idSettings = idSettings.copy(frontTemplateUrl = url)
                            GascCmsApi.saveIdCardSettings(session.accessToken, profile.id, idSettings)
                                .onSuccess { msg = "Front ID template updated!"; isErr = false }
                                .onFailure { msg = it.message; isErr = true }
                        }.onFailure { msg = it.message; isErr = true }
                        busy = false
                    }
            }
        }
    }

    val backTplPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val r = GascCmsApi.readImageFromUri(context, uri)
                r.onFailure { msg = it.message; isErr = true; busy = false }
                    .onSuccess { data ->
                        GascCmsApi.uploadWebsiteAsset(
                            session.accessToken, "id_templates", "back_${System.currentTimeMillis()}.${data.ext}", data
                        ).onSuccess { url ->
                            idSettings = idSettings.copy(backTemplateUrl = url)
                            GascCmsApi.saveIdCardSettings(session.accessToken, profile.id, idSettings)
                                .onSuccess { msg = "Back ID template updated!"; isErr = false }
                                .onFailure { msg = it.message; isErr = true }
                        }.onFailure { msg = it.message; isErr = true }
                        busy = false
                    }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "site" to "Site & Contact",
                "gallery" to "Gallery",
                "events" to "Events",
                "notices" to "Notices",
                "depts" to "Departments",
                "users" to "Users",
                "settings" to "ID & Rules"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = sub == key,
                    onClick = { sub = key; msg = null },
                    colors = gascChipColors(),
                    label = { Text(label, fontSize = 12.sp) }
                )
            }
        }

        if (busy) {
            LinearProgressIndicator(
                color = GascGreen,
                trackColor = GascLightGreen,
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatusBanner(msg, isErr)

        when (sub) {
            "site" -> {
                SectionCard(title = "College Contact & Website Content (App + Web)") {
                    Text(
                        "Inga change pannuradhu Supabase site_content.homepage row-la save aagum (departments & slides safe-a irukkum).",
                        fontSize = 11.sp,
                        color = GascMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.collegeName, onValueChange = { site = site.copy(collegeName = it) },
                        label = { Text("College Name") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.email, onValueChange = { site = site.copy(email = it) },
                        label = { Text("College Official Email") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        shape = FieldShape, colors = gascFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.phone, onValueChange = { site = site.copy(phone = it) },
                        label = { Text("College Official Mobile / Phone") },
                        leadingIcon = { Icon(Icons.Default.Call, contentDescription = null) },
                        shape = FieldShape, colors = gascFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.address, onValueChange = { site = site.copy(address = it) },
                        label = { Text("Address") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.heroTitle, onValueChange = { site = site.copy(heroTitle = it) },
                        label = { Text("Hero Title") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.heroSubtitle, onValueChange = { site = site.copy(heroSubtitle = it) },
                        label = { Text("Hero Subtitle / Badge") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.heroText, onValueChange = { site = site.copy(heroText = it) },
                        label = { Text("Hero Description") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.aboutText, onValueChange = { site = site.copy(aboutText = it) },
                        label = { Text("About College Text") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.mission, onValueChange = { site = site.copy(mission = it) },
                        label = { Text("Mission") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.vision, onValueChange = { site = site.copy(vision = it) },
                        label = { Text("Vision") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.facilitiesText, onValueChange = { site = site.copy(facilitiesText = it) },
                        label = { Text("Facilities") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = site.activitiesText, onValueChange = { site = site.copy(activitiesText = it) },
                        label = { Text("Activities") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { heroPicker.launch("image/*") },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GascGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp), tint = GascGreen)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Banner Image", color = GascGreen, fontSize = 12.sp)
                        }
                        if (site.heroImageUrl.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        site = site.copy(heroImageUrl = "")
                                        GascCmsApi.saveHomepageContent(session.accessToken, profile.id, site)
                                            .onSuccess { msg = "Default banner restored."; isErr = false }
                                            .onFailure { msg = it.message; isErr = true }
                                    }
                                }
                            ) {
                                Text("Reset Banner", color = GascMagenta, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        enabled = !busy,
                        onClick = {
                            busy = true
                            scope.launch {
                                GascCmsApi.saveHomepageContent(session.accessToken, profile.id, site)
                                    .onSuccess { msg = "Site, Email & Phone updated successfully!"; isErr = false }
                                    .onFailure { msg = it.message ?: "Save failed."; isErr = true }
                                busy = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Save Site & Contact", fontWeight = FontWeight.Bold)
                    }
                }
            }

            "gallery" -> {
                SectionCard(title = "Upload Campus Gallery Photo") {
                    Text(
                        "Built-in campus_front_1, campus_front_2, campus_banner eppodhum theriyum. Kooduthal photos inga upload pannalam.",
                        fontSize = 12.sp,
                        color = GascMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newGalleryTitle, onValueChange = { newGalleryTitle = it },
                        label = { Text("Photo Caption / Title") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        enabled = !busy,
                        onClick = { galleryPicker.launch("image/*") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick & Upload Photo", fontWeight = FontWeight.Bold)
                    }
                }

                SectionCard(title = "Uploaded Gallery (${gallery.size})") {
                    if (gallery.isEmpty()) {
                        Text("No extra gallery photos uploaded yet.", fontSize = 13.sp, color = GascMuted)
                    } else {
                        gallery.forEach { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RemoteBitmapImage(
                                    url = g.url,
                                    contentDescription = g.title,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(g.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GascNavy, modifier = Modifier.weight(1f))
                                IconButton(onClick = {
                                    scope.launch {
                                        val next = gallery.filterNot { it.id == g.id }
                                        GascCmsApi.saveGalleryItems(session.accessToken, profile.id, next)
                                            .onSuccess { gallery = next; msg = "Photo removed."; isErr = false }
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
            }

            "events" -> {
                SectionCard(title = "Add New Event") {
                    OutlinedTextField(
                        value = evTitle, onValueChange = { evTitle = it },
                        label = { Text("Event Title *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    DateField("Event Date", evDate, { evDate = it })
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = evLoc, onValueChange = { evLoc = it },
                        label = { Text("Location / Venue") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = evDesc, onValueChange = { evDesc = it },
                        label = { Text("Description") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { eventImgPicker.launch("image/*") },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (evImageUrl.isNotBlank()) GascGreen else GascBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = GascGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (evImageUrl.isNotBlank()) "Event image uploaded ✓" else "Optional Event Image",
                            color = GascNavy
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (evTitle.isBlank()) {
                                msg = "Event Title podunga."
                                isErr = true
                                return@Button
                            }
                            busy = true
                            scope.launch {
                                GascCmsApi.createEvent(
                                    session.accessToken, profile.id, evTitle, evDesc, evDate, evLoc, evImageUrl
                                ).onSuccess {
                                    msg = "Event published!"
                                    isErr = false
                                    evTitle = ""
                                    evDesc = ""
                                    evLoc = ""
                                    evImageUrl = ""
                                    loadAll()
                                }.onFailure { msg = it.message; isErr = true }
                                busy = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) { Text("Add Event", fontWeight = FontWeight.Bold) }
                }

                SectionCard(title = "Existing Events (${events.size})") {
                    if (events.isEmpty()) {
                        Text("No events yet.", fontSize = 13.sp, color = GascMuted)
                    } else {
                        events.forEach { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GascNavy)
                                    Text("${ev.eventDate} · ${ev.location}", fontSize = 11.sp, color = GascMuted)
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        GascCmsApi.deleteEvent(session.accessToken, ev.id)
                                            .onSuccess { msg = "Event deleted."; isErr = false; loadAll() }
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
            }

            "notices" -> {
                SectionCard(title = "Publish Notice") {
                    OutlinedTextField(
                        value = nTitle, onValueChange = { nTitle = it },
                        label = { Text("Title *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nBody, onValueChange = { nBody = it },
                        label = { Text("Message *") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (nTitle.isBlank() || nBody.isBlank()) {
                                msg = "Title & Message podunga."
                                isErr = true
                                return@Button
                            }
                            scope.launch {
                                SupabaseApi.publishNotice(session.accessToken, profile.id, nTitle, nBody)
                                    .onSuccess {
                                        msg = "Notice published!"
                                        isErr = false
                                        nTitle = ""
                                        nBody = ""
                                        loadAll()
                                    }
                                    .onFailure { msg = it.message; isErr = true }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) { Text("Publish Notice", fontWeight = FontWeight.Bold) }
                }

                SectionCard(title = "Existing Notices (${notices.size})") {
                    notices.forEach { n ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GascNavy)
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
                SectionCard(title = "Add New Department") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newDeptCode, onValueChange = { newDeptCode = it },
                            label = { Text("Code * (e.g. CS)") },
                            shape = FieldShape, colors = gascFieldColors(),
                            modifier = Modifier.weight(0.75f)
                        )
                        OutlinedTextField(
                            value = newDeptName, onValueChange = { newDeptName = it },
                            label = { Text("Department Name *") },
                            shape = FieldShape, colors = gascFieldColors(),
                            modifier = Modifier.weight(1.25f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newDeptHod, onValueChange = { newDeptHod = it },
                        label = { Text("HOD Name") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newDeptOverview, onValueChange = { newDeptOverview = it },
                        label = { Text("Overview") },
                        shape = FieldShape, colors = gascFieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (newDeptCode.isBlank() || newDeptName.isBlank()) {
                                msg = "Code & Department Name podunga."
                                isErr = true
                                return@Button
                            }
                            scope.launch {
                                GascCmsApi.createDepartment(
                                    session.accessToken, newDeptCode, newDeptName, newDeptHod, newDeptOverview
                                ).onSuccess {
                                    msg = "Department added!"
                                    isErr = false
                                    newDeptCode = ""
                                    newDeptName = ""
                                    newDeptHod = ""
                                    newDeptOverview = ""
                                    loadAll()
                                }.onFailure { msg = it.message; isErr = true }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) { Text("Add Department", fontWeight = FontWeight.Bold) }
                }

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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        SupabaseApi.updateDepartment(session.accessToken, d.id, hodName, overview)
                                            .onSuccess { msg = "${d.departmentName} saved."; isErr = false; loadAll() }
                                            .onFailure { msg = it.message; isErr = true }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GascGreen)
                            ) { Text("Save") }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        GascCmsApi.deleteDepartment(session.accessToken, d.id.toString())
                                            .onSuccess { msg = "${d.departmentName} deleted."; isErr = false; loadAll() }
                                            .onFailure { msg = it.message; isErr = true }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GascError)
                            ) { Text("Delete", color = GascError) }
                        }
                    }
                }
            }

            "users" -> {
                val filtered = users.filter {
                    userSearch.isBlank() ||
                        it.name.contains(userSearch, ignoreCase = true) ||
                        it.email.contains(userSearch, ignoreCase = true) ||
                        it.rollNumber.contains(userSearch, ignoreCase = true)
                }
                SectionCard(title = "All Users (${filtered.size})") {
                    OutlinedTextField(
                        value = userSearch, onValueChange = { userSearch = it },
                        label = { Text("Search name, email or roll number") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    filtered.forEach { u ->
                        Column(modifier = Modifier.padding(vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.name.ifBlank { u.email }, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GascNavy)
                                    Text("${u.department} · ${u.email}", fontSize = 11.sp, color = GascMuted)
                                    if (u.universityRegNo.isNotBlank()) {
                                        Text("Reg: ${u.universityRegNo}", fontSize = 11.sp, color = GascGreen)
                                    }
                                }
                                StatusPill("${u.role} · ${u.status}", GascGoldSoft, GascNavy)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { editUserTarget = u },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, GascGreen)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = GascGreen)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit", color = GascGreen, fontSize = 11.sp)
                                }
                                if (u.role == "student") {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                GascCmsApi.resetStudentFace(session.accessToken, u.id)
                                                    .onSuccess {
                                                        msg = "${u.name} face reset done! Re-enroll pannalam."
                                                        isErr = false
                                                        loadAll()
                                                    }
                                                    .onFailure { msg = it.message; isErr = true }
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        border = BorderStroke(1.dp, GascMagenta)
                                    ) {
                                        Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(14.dp), tint = GascMagenta)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Face Reset", color = GascMagenta, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = GascBorder)
                    }
                }
            }

            "settings" -> {
                SectionCard(title = "ID Card Settings", borderColor = GascGold) {
                    OutlinedTextField(
                        value = idSettings.batchLabel,
                        onValueChange = { idSettings = idSettings.copy(batchLabel = it) },
                        label = { Text("Batch Year Label (e.g. 2026 - 2029)") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                GascCmsApi.saveIdCardSettings(session.accessToken, profile.id, idSettings)
                                    .onSuccess { msg = "ID card settings saved!"; isErr = false }
                                    .onFailure { msg = it.message; isErr = true }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Batch Year", fontWeight = FontWeight.Bold) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { frontTplPicker.launch("image/*") },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GascGreen),
                            modifier = Modifier.weight(1f)
                        ) { Text("Front Template", color = GascGreen, fontSize = 12.sp) }
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { backTplPicker.launch("image/*") },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GascGreen),
                            modifier = Modifier.weight(1f)
                        ) { Text("Back Template", color = GascGreen, fontSize = 12.sp) }
                    }
                    if (idSettings.frontTemplateUrl.isNotBlank() || idSettings.backTemplateUrl.isNotBlank()) {
                        TextButton(
                            onClick = {
                                scope.launch {
                                    idSettings = idSettings.copy(frontTemplateUrl = "", backTemplateUrl = "")
                                    GascCmsApi.saveIdCardSettings(session.accessToken, profile.id, idSettings)
                                        .onSuccess { msg = "Built-in ID templates restored."; isErr = false }
                                        .onFailure { msg = it.message; isErr = true }
                                }
                            }
                        ) { Text("Reset to Built-in Templates", color = GascMagenta, fontSize = 12.sp) }
                    }
                }

                SectionCard(title = "Attendance Window Settings") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = attSettings.startTime,
                            onValueChange = { attSettings = attSettings.copy(startTime = it) },
                            label = { Text("Start (HH:mm)") },
                            shape = FieldShape, colors = gascFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = attSettings.endTime,
                            onValueChange = { attSettings = attSettings.copy(endTime = it) },
                            label = { Text("End (HH:mm)") },
                            shape = FieldShape, colors = gascFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = attSettings.note,
                        onValueChange = { attSettings = attSettings.copy(note = it) },
                        label = { Text("Note / Instruction") },
                        shape = FieldShape, colors = gascFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                GascCmsApi.saveAttendanceSettings(session.accessToken, profile.id, attSettings)
                                    .onSuccess { msg = "Attendance window settings saved!"; isErr = false }
                                    .onFailure { msg = it.message; isErr = true }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Attendance Window", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    editUserTarget?.let { u ->
        var eName by remember(u.id) { mutableStateOf(u.name) }
        var eDept by remember(u.id) { mutableStateOf(u.department) }
        var eMobile by remember(u.id) { mutableStateOf(u.mobile) }
        var eRoll by remember(u.id) { mutableStateOf(u.rollNumber) }
        var eReg by remember(u.id) { mutableStateOf(u.universityRegNo) }
        var eDeg by remember(u.id) { mutableStateOf(u.degree) }
        var eSem by remember(u.id) { mutableStateOf(u.semester) }
        var eYear by remember(u.id) { mutableStateOf(u.academicYear) }
        var eDob by remember(u.id) { mutableStateOf(u.dob) }
        var eBlood by remember(u.id) { mutableStateOf(u.bloodGroup) }
        var eAddr by remember(u.id) { mutableStateOf(u.address) }
        var eRole by remember(u.id) { mutableStateOf(u.role) }
        var eStatus by remember(u.id) { mutableStateOf(u.status) }
        val deptOptions = (depts.map { it.departmentName } + SupabaseConfig.DEPARTMENTS).distinct()

        AlertDialog(
            onDismissRequest = { editUserTarget = null },
            containerColor = GascWhite,
            title = { Text("Edit User: ${u.name}", color = GascGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(value = eName, onValueChange = { eName = it }, label = { Text("Name") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.fillMaxWidth())
                    DropdownField("Department", eDept, deptOptions, { eDept = it })
                    DropdownField("Role", eRole, listOf("student", "faculty", "hod", "admin"), { eRole = it })
                    DropdownField("Status", eStatus, listOf("active", "pending", "rejected"), { eStatus = it })
                    OutlinedTextField(value = eMobile, onValueChange = { eMobile = it }, label = { Text("Mobile") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eRoll, onValueChange = { eRoll = it }, label = { Text("Roll Number") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eReg, onValueChange = { eReg = it }, label = { Text("University Reg No") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eDeg, onValueChange = { eDeg = it }, label = { Text("Degree") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = eSem, onValueChange = { eSem = it }, label = { Text("Sem") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = eYear, onValueChange = { eYear = it }, label = { Text("Year") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.weight(1f))
                    }
                    DateField("Date of Birth", eDob, { eDob = it })
                    OutlinedTextField(value = eBlood, onValueChange = { eBlood = it }, label = { Text("Blood Group") }, shape = FieldShape, colors = gascFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eAddr, onValueChange = { eAddr = it }, label = { Text("Address") }, shape = FieldShape, colors = gascFieldColors(), minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = GascGreen),
                    onClick = {
                        scope.launch {
                            GascCmsApi.updateProfileByAdmin(
                                token = session.accessToken,
                                userId = u.id,
                                name = eName,
                                department = eDept,
                                mobile = eMobile,
                                rollNumber = eRoll,
                                universityRegNo = eReg,
                                degree = eDeg,
                                semester = eSem,
                                academicYear = eYear,
                                dob = eDob,
                                bloodGroup = eBlood,
                                address = eAddr,
                                role = eRole,
                                status = eStatus
                            ).onSuccess {
                                msg = "${eName} updated!"
                                isErr = false
                                editUserTarget = null
                                loadAll()
                            }.onFailure {
                                msg = it.message ?: "Update failed."
                                isErr = true
                                editUserTarget = null
                            }
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editUserTarget = null }) { Text("Cancel", color = GascNavy) }
            }
        )
    }
}
