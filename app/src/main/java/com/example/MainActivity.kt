package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AcademyRepository
import com.example.data.AppTab
import com.example.data.L10n
import com.example.data.SchoolProfile
import com.example.data.Student
import com.example.data.SubModule
import com.example.data.UiState
import com.example.data.signOutFromAcademy
import com.example.ui.AcademyViewModel
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SchoolProfileScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.TimetableScheduleScreen
import com.example.ui.theme.KgmAcademyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KgmAcademyTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AcademyShell(
                currentUserId = user.uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AcademyShell(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AcademyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AcademyViewModel(AcademyRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()
    val resultsState by viewModel.resultsState.collectAsStateWithLifecycle()
    val timetableState by viewModel.timetableState.collectAsStateWithLifecycle()
    val schedulesState by viewModel.schedulesState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val rawProfile = (profileState as? UiState.Success)?.data
    val hasExistingProfile = rawProfile != null
    val profile = rawProfile ?: SchoolProfile()
    val isHindi = profile.preferredLang == "HI"

    val students = (studentsState as? UiState.Success)?.data ?: emptyList()
    val attendance = (attendanceState as? UiState.Success)?.data ?: emptyList()
    val results = (resultsState as? UiState.Success)?.data ?: emptyList()
    val timetable = (timetableState as? UiState.Success)?.data ?: emptyList()
    val schedules = (schedulesState as? UiState.Success)?.data ?: emptyList()

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    var activeTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var activeSubModule by remember { mutableStateOf(SubModule.NONE) }
    var selectedCardStudent by remember { mutableStateOf<Student?>(null) }

    val handleSignOut: () -> Unit = {
        signOutFromAcademy(credentialManager = credentialManager, scope = scope)
    }

    if (activeSubModule != SubModule.NONE) {
        BackHandler {
            activeSubModule = SubModule.NONE
        }
        when (activeSubModule) {
            SubModule.RESULTS -> ResultsScreen(
                profile = profile,
                students = students,
                results = results,
                isHindi = isHindi,
                onBack = { activeSubModule = SubModule.NONE },
                onSaveResult = { viewModel.saveResult(it, it.id.isNotBlank()) },
                onDeleteResult = { viewModel.deleteResult(it) }
            )
            SubModule.ID_CARD -> CardsScreen(
                profile = profile,
                students = students,
                schedules = schedules,
                initialTab = 0,
                initialStudent = selectedCardStudent,
                isHindi = isHindi,
                onBack = { activeSubModule = SubModule.NONE }
            )
            SubModule.ADMIT_CARD -> CardsScreen(
                profile = profile,
                students = students,
                schedules = schedules,
                initialTab = 1,
                initialStudent = selectedCardStudent,
                isHindi = isHindi,
                onBack = { activeSubModule = SubModule.NONE }
            )
            SubModule.TIMETABLE -> TimetableScheduleScreen(
                timetable = timetable,
                schedules = schedules,
                initialTab = 0,
                isHindi = isHindi,
                onBack = { activeSubModule = SubModule.NONE },
                onSaveTimetable = { viewModel.saveTimetableEntry(it, it.id.isNotBlank()) },
                onDeleteTimetable = { viewModel.deleteTimetableEntry(it) },
                onSaveSchedule = { viewModel.saveScheduleEvent(it, it.id.isNotBlank()) },
                onDeleteSchedule = { viewModel.deleteScheduleEvent(it) }
            )
            SubModule.SCHEDULE -> TimetableScheduleScreen(
                timetable = timetable,
                schedules = schedules,
                initialTab = 1,
                isHindi = isHindi,
                onBack = { activeSubModule = SubModule.NONE },
                onSaveTimetable = { viewModel.saveTimetableEntry(it, it.id.isNotBlank()) },
                onDeleteTimetable = { viewModel.deleteTimetableEntry(it) },
                onSaveSchedule = { viewModel.saveScheduleEvent(it, it.id.isNotBlank()) },
                onDeleteSchedule = { viewModel.deleteScheduleEvent(it) }
            )
            SubModule.PROFILE -> SchoolProfileScreen(
                profile = profile,
                hasExistingProfile = hasExistingProfile,
                isHindi = isHindi,
                onBack = { activeSubModule = SubModule.NONE },
                onSave = { updated, exists ->
                    viewModel.saveSchoolProfile(updated, exists)
                    activeSubModule = SubModule.NONE
                },
                onSignOut = handleSignOut
            )
            SubModule.NONE -> Unit
        }
        return
    }

    val navItems = listOf(
        NavSpec(AppTab.DASHBOARD, L10n.pick(isHindi, "Home", "होम"), Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        NavSpec(AppTab.STUDENTS, L10n.pick(isHindi, "Students", "छात्र"), Icons.Rounded.Groups, Icons.Outlined.Groups),
        NavSpec(AppTab.ATTENDANCE, L10n.pick(isHindi, "Attend", "हाजिरी"), Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
        NavSpec(AppTab.RESULTS, L10n.pick(isHindi, "Results", "रिजल्ट"), Icons.Rounded.Assessment, Icons.Outlined.Assessment),
        NavSpec(AppTab.MORE, L10n.pick(isHindi, "More", "अधिक"), Icons.Rounded.GridView, Icons.Outlined.GridView)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = item.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = item.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val isInitialLoading = studentsState is UiState.Loading && attendanceState is UiState.Loading
                    if (isInitialLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        when (activeTab) {
                            AppTab.DASHBOARD -> DashboardScreen(
                                profile = profile,
                                students = students,
                                attendance = attendance,
                                results = results,
                                timetable = timetable,
                                schedules = schedules,
                                todayKey = todayKey,
                                isHindi = isHindi,
                                onToggleLanguage = { viewModel.toggleLanguage(profile.preferredLang, hasExistingProfile) },
                                onOpenTab = { activeTab = it },
                                onOpenSubModule = {
                                    selectedCardStudent = null
                                    activeSubModule = it
                                }
                            )
                            AppTab.STUDENTS -> StudentsScreen(
                                students = students,
                                isHindi = isHindi,
                                onSaveStudent = { st, isEdit -> viewModel.saveStudent(st, isEdit) },
                                onDeleteStudent = { viewModel.deleteStudent(it) },
                                onOpenIdCard = { st ->
                                    selectedCardStudent = st
                                    activeSubModule = SubModule.ID_CARD
                                },
                                onOpenAdmitCard = { st ->
                                    selectedCardStudent = st
                                    activeSubModule = SubModule.ADMIT_CARD
                                }
                            )
                            AppTab.ATTENDANCE -> AttendanceScreen(
                                students = students,
                                attendance = attendance,
                                isHindi = isHindi,
                                onMarkAttendance = { dateKey, st, status, exists ->
                                    viewModel.markAttendance(dateKey, st, status, exists)
                                },
                                onMarkAllPresent = { dateKey, list, map ->
                                    viewModel.markAllPresent(dateKey, list, map)
                                }
                            )
                            AppTab.RESULTS -> ResultsScreen(
                                profile = profile,
                                students = students,
                                results = results,
                                isHindi = isHindi,
                                onBack = { activeTab = AppTab.DASHBOARD },
                                onSaveResult = { viewModel.saveResult(it, it.id.isNotBlank()) },
                                onDeleteResult = { viewModel.deleteResult(it) },
                                showBackButton = false
                            )
                            AppTab.MORE -> MoreHubScreen(
                                profile = profile,
                                isHindi = isHindi,
                                userEmail = userEmail,
                                onOpenSubModule = {
                                    selectedCardStudent = null
                                    activeSubModule = it
                                },
                                onSignOut = handleSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavSpec(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
