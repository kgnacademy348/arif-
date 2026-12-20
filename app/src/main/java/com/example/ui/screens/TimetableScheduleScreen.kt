package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.COMMON_SUBJECTS
import com.example.data.DAYS_OF_WEEK
import com.example.data.L10n
import com.example.data.SCHEDULE_CATEGORIES
import com.example.data.SCHOOL_CLASSES
import com.example.data.ScheduleEvent
import com.example.data.TimetableEntry
import com.example.ui.components.AcademyCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyAcademyState
import com.example.ui.components.FilterChipStrip
import com.example.ui.components.StatusPill
import com.example.ui.theme.AcademyGold
import com.example.ui.theme.AcademyGoldContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldJade
import com.example.ui.theme.NavyMist
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScheduleScreen(
    timetable: List<TimetableEntry>,
    schedules: List<ScheduleEvent>,
    initialTab: Int,
    isHindi: Boolean,
    onBack: () -> Unit,
    onSaveTimetable: (TimetableEntry) -> Unit,
    onDeleteTimetable: (String) -> Unit,
    onSaveSchedule: (ScheduleEvent) -> Unit,
    onDeleteSchedule: (String) -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var selectedClass by remember { mutableStateOf("Class 1") }
    var selectedDay by remember { mutableStateOf("MON") }
    var selectedCategory by remember { mutableStateOf("ALL") }

    var showTimetableForm by remember { mutableStateOf(false) }
    var showScheduleForm by remember { mutableStateOf(false) }
    var deleteTt by remember { mutableStateOf<TimetableEntry?>(null) }
    var deleteEv by remember { mutableStateOf<ScheduleEvent?>(null) }

    val availableClasses = remember(timetable) {
        (timetable.map { it.className } + SCHOOL_CLASSES).distinct()
    }
    val dayEntries = remember(timetable, selectedClass, selectedDay) {
        timetable.filter { it.className == selectedClass && it.dayOfWeek == selectedDay }
            .sortedBy { it.periodNo }
    }
    val filteredEvents = remember(schedules, selectedCategory) {
        if (selectedCategory == "ALL") schedules else schedules.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (activeTab == 0) L10n.pick(isHindi, "Class Timetable", "टाइम टेबल")
                        else L10n.pick(isHindi, "School Schedule", "स्कूल शेड्यूल"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (activeTab == 0) showTimetableForm = true else showScheduleForm = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_timetable_schedule_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text(L10n.pick(isHindi, "Timetable", "टाइम टेबल"), fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text(L10n.pick(isHindi, "Schedule", "शेड्यूल"), fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            if (activeTab == 0) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SimpleDropdownField(
                        label = L10n.pick(isHindi, "Select Class", "कक्षा चुनें"),
                        value = selectedClass,
                        options = availableClasses,
                        onSelect = { selectedClass = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                FilterChipStrip(
                    items = DAYS_OF_WEEK,
                    selected = selectedDay,
                    onSelect = { selectedDay = it },
                    labelProvider = { L10n.dayLabel(it, isHindi) }
                )
                Spacer(Modifier.height(8.dp))

                if (dayEntries.isEmpty()) {
                    EmptyAcademyState(
                        icon = Icons.Rounded.Schedule,
                        title = L10n.pick(isHindi, "No periods for ${L10n.dayLabel(selectedDay, false)}", "इस दिन कोई पीरियड नहीं"),
                        subtitle = L10n.pick(isHindi, "Add periods, timings, subjects, and assigned teachers for $selectedClass.", "$selectedClass के लिए पीरियड और शिक्षक जोड़ें।"),
                        actionLabel = L10n.pick(isHindi, "Add Period", "पीरियड जोड़ें"),
                        onAction = { showTimetableForm = true }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(dayEntries, key = { it.id }) { entry ->
                            AcademyCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = NavyMist
                                    ) {
                                        Text(
                                            text = "P${entry.periodNo}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalNavy,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${entry.startTime} – ${entry.endTime}" + if (entry.room.isNotBlank()) " • ${entry.room}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = AcademyGold)
                                            Spacer(Modifier.width(4.dp))
                                            Text(entry.teacherName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { deleteTt = entry }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete period", tint = CrimsonRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(10.dp))
                FilterChipStrip(
                    items = listOf("ALL") + SCHEDULE_CATEGORIES,
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it },
                    labelProvider = { if (it == "ALL") L10n.pick(isHindi, "All", "सभी") else L10n.categoryLabel(it, isHindi) }
                )
                Spacer(Modifier.height(8.dp))

                if (filteredEvents.isEmpty()) {
                    EmptyAcademyState(
                        icon = Icons.Rounded.CalendarMonth,
                        title = L10n.pick(isHindi, "No scheduled events", "कोई शेड्यूल नहीं"),
                        subtitle = L10n.pick(
                            isHindi,
                            "Add Exam dates (auto-shown on Admit Cards!), Holidays, PTM meetings, and Notices.",
                            "परीक्षा तिथियाँ (एडमिट कार्ड में स्वतः जुड़ेंगी), अवकाश, मीटिंग व सूचना जोड़ें।"
                        ),
                        actionLabel = L10n.pick(isHindi, "Add Event / Exam", "इवेंट / परीक्षा जोड़ें"),
                        onAction = { showScheduleForm = true }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredEvents, key = { it.id }) { ev ->
                            val (bg, fg) = when (ev.category) {
                                "EXAM" -> CrimsonContainer to CrimsonRed
                                "HOLIDAY" -> EmeraldContainer to EmeraldJade
                                "EVENT" -> AcademyGoldContainer to AcademyGold
                                else -> SapphireContainer to SapphireBlue
                            }
                            AcademyCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            StatusPill(L10n.categoryLabel(ev.category, isHindi), bg, fg)
                                            Spacer(Modifier.width(8.dp))
                                            Text(ev.targetClass, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(ev.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            ev.dateLabel + if (ev.timeLabel.isNotBlank()) " • ${ev.timeLabel}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (ev.description.isNotBlank()) {
                                            Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { deleteEv = ev }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete event", tint = CrimsonRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimetableForm) {
        TimetableFormSheet(
            defaultClass = selectedClass,
            defaultDay = selectedDay,
            isHindi = isHindi,
            onSave = {
                onSaveTimetable(it)
                showTimetableForm = false
            },
            onDismiss = { showTimetableForm = false }
        )
    }

    if (showScheduleForm) {
        ScheduleFormSheet(
            isHindi = isHindi,
            onSave = {
                onSaveSchedule(it)
                showScheduleForm = false
            },
            onDismiss = { showScheduleForm = false }
        )
    }

    deleteTt?.let { entry ->
        ConfirmDeleteDialog(
            title = "Delete Period?",
            message = "Remove Period ${entry.periodNo} (${entry.subject}) from ${entry.className}?",
            onConfirm = {
                onDeleteTimetable(entry.id)
                deleteTt = null
            },
            onDismiss = { deleteTt = null }
        )
    }

    deleteEv?.let { ev ->
        ConfirmDeleteDialog(
            title = "Delete Event?",
            message = "Remove '${ev.title}' from school schedule?",
            onConfirm = {
                onDeleteSchedule(ev.id)
                deleteEv = null
            },
            onDismiss = { deleteEv = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimetableFormSheet(
    defaultClass: String,
    defaultDay: String,
    isHindi: Boolean,
    onSave: (TimetableEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var className by remember { mutableStateOf(defaultClass) }
    var day by remember { mutableStateOf(defaultDay) }
    var periodNo by remember { mutableStateOf("1") }
    var startTime by remember { mutableStateOf("08:30 AM") }
    var endTime by remember { mutableStateOf("09:15 AM") }
    var subject by remember { mutableStateOf(COMMON_SUBJECTS.first()) }
    var teacherName by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(L10n.pick(isHindi, "Add Timetable Period", "टाइम टेबल पीरियड जोड़ें"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            errorMsg?.let { Text(it, color = CrimsonRed, style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SimpleDropdownField("Class", className, SCHOOL_CLASSES, { className = it }, modifier = Modifier.weight(1f))
                SimpleDropdownField("Day", day, DAYS_OF_WEEK, { day = it }, { L10n.dayLabel(it, isHindi) }, modifier = Modifier.weight(0.75f))
                OutlinedTextField(
                    value = periodNo,
                    onValueChange = { periodNo = it.filter(Char::isDigit) },
                    label = { Text("Period") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Start") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("End") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            SimpleDropdownField("Subject", subject, COMMON_SUBJECTS, { subject = it }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = teacherName, onValueChange = { teacherName = it }, label = { Text("Teacher Name*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room No (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (teacherName.isBlank()) {
                        errorMsg = "Teacher name is required."
                        return@Button
                    }
                    onSave(
                        TimetableEntry(
                            className = className,
                            dayOfWeek = day,
                            periodNo = periodNo.toLongOrNull()?.coerceIn(1L, 12L) ?: 1L,
                            startTime = startTime.trim().ifEmpty { "08:30 AM" },
                            endTime = endTime.trim().ifEmpty { "09:15 AM" },
                            subject = subject,
                            teacherName = teacherName.trim(),
                            room = room.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_timetable_button")
            ) {
                Text(L10n.pick(isHindi, "Save Period", "पीरियड सहेजें"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleFormSheet(
    isHindi: Boolean,
    onSave: (ScheduleEvent) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("EXAM") }
    var dateLabel by remember { mutableStateOf("") }
    var timeLabel by remember { mutableStateOf("") }
    var targetClass by remember { mutableStateOf("All Classes") }
    var description by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(L10n.pick(isHindi, "Add School Schedule / Exam", "नया शेड्यूल / परीक्षा जोड़ें"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            errorMsg?.let { Text(it, color = CrimsonRed, style = MaterialTheme.typography.bodySmall) }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g. Maths Exam, PTM)*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SimpleDropdownField("Category", category, SCHEDULE_CATEGORIES, { category = it }, { L10n.categoryLabel(it, isHindi) }, modifier = Modifier.weight(1f))
                SimpleDropdownField("Target", targetClass, listOf("All Classes") + SCHOOL_CLASSES, { targetClass = it }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = { Text("Date (e.g. 15 Feb)*") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Time (optional)") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Details / Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (title.isBlank() || dateLabel.isBlank()) {
                        errorMsg = "Title and date are required."
                        return@Button
                    }
                    onSave(
                        ScheduleEvent(
                            title = title.trim(),
                            category = category,
                            dateLabel = dateLabel.trim(),
                            timeLabel = timeLabel.trim(),
                            targetClass = targetClass,
                            description = description.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_schedule_button")
            ) {
                Text(L10n.pick(isHindi, "Save Event", "इवेंट सहेजें"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
