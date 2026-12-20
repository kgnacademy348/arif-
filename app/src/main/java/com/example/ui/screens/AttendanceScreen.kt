package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceRecord
import com.example.data.L10n
import com.example.data.Student
import com.example.ui.components.AcademyCard
import com.example.ui.components.EmptyAcademyState
import com.example.ui.components.FilterChipStrip
import com.example.ui.components.InitialsAvatar
import com.example.ui.theme.AcademyGold
import com.example.ui.theme.AcademyGoldContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldJade
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireContainer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AttendanceScreen(
    students: List<Student>,
    attendance: List<AttendanceRecord>,
    isHindi: Boolean,
    onMarkAttendance: (String, Student, String, Boolean) -> Unit,
    onMarkAllPresent: (String, List<Student>, Map<String, AttendanceRecord>) -> Unit
) {
    var dayOffset by remember { mutableIntStateOf(0) }
    var selectedClass by remember { mutableStateOf("All") }

    val cal = remember(dayOffset) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
    }
    val dateKey = remember(cal) { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time) }
    val displayDate = remember(cal) { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(cal.time) }

    val activeStudents = remember(students) { students.filter { it.status == "ACTIVE" } }
    val classFilters = remember(activeStudents) {
        listOf("All") + activeStudents.map { it.className }.distinct().sorted()
    }
    val filteredStudents = remember(activeStudents, selectedClass) {
        if (selectedClass == "All") activeStudents else activeStudents.filter { it.className == selectedClass }
    }

    val dayMap = remember(attendance, dateKey) {
        attendance.filter { it.dateKey == dateKey }.associateBy { it.studentId }
    }

    val presentCount = filteredStudents.count { dayMap[it.id]?.status == "PRESENT" }
    val absentCount = filteredStudents.count { dayMap[it.id]?.status == "ABSENT" }
    val lateCount = filteredStudents.count { dayMap[it.id]?.status == "LATE" }
    val leaveCount = filteredStudents.count { dayMap[it.id]?.status == "LEAVE" }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = L10n.pick(isHindi, "Daily Attendance", "दैनिक अटेंडेंस"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            // Date Navigator
            AcademyCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { dayOffset -= 1 }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { dayOffset = 0 }
                    ) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (dayOffset == 0) "$displayDate (${L10n.pick(isHindi, "Today", "आज")})" else displayDate,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { dayOffset += 1 }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Summary Counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttStatChip(L10n.pick(isHindi, "Present", "उपस्थित"), presentCount, EmeraldContainer, EmeraldJade, Modifier.weight(1f))
                AttStatChip(L10n.pick(isHindi, "Absent", "अनुपस्थित"), absentCount, CrimsonContainer, CrimsonRed, Modifier.weight(1f))
                AttStatChip(L10n.pick(isHindi, "Late", "विलंब"), lateCount, AcademyGoldContainer, AcademyGold, Modifier.weight(1f))
                AttStatChip(L10n.pick(isHindi, "Leave", "अवकाश"), leaveCount, SapphireContainer, SapphireBlue, Modifier.weight(1f))
            }
        }

        if (classFilters.size > 1) {
            FilterChipStrip(
                items = classFilters,
                selected = selectedClass,
                onSelect = { selectedClass = it },
                labelProvider = { if (it == "All") L10n.pick(isHindi, "All", "सभी") else it }
            )
            Spacer(Modifier.height(6.dp))
        }

        if (filteredStudents.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { onMarkAllPresent(dateKey, filteredStudents, dayMap) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldJade),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("mark_all_present_button")
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.pick(isHindi, "Mark All Present", "सभी उपस्थित करें"), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (filteredStudents.isEmpty()) {
            EmptyAcademyState(
                icon = Icons.Rounded.CheckCircle,
                title = L10n.pick(isHindi, "No active students", "कोई सक्रिय छात्र नहीं"),
                subtitle = L10n.pick(
                    isHindi,
                    "Add students first to start marking daily attendance.",
                    "अटेंडेंस दर्ज करने के लिए पहले छात्र जोड़ें।"
                )
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredStudents, key = { it.id }) { student ->
                    val record = dayMap[student.id]
                    val currentStatus = record?.status ?: ""
                    val exists = record != null

                    AcademyCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InitialsAvatar(student.name, sizeDp = 40)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${student.className}-${student.section} • Roll ${student.rollNo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AttToggleButton("P", "PRESENT", currentStatus, EmeraldContainer, EmeraldJade, Modifier.weight(1f)) {
                                    onMarkAttendance(dateKey, student, "PRESENT", exists)
                                }
                                AttToggleButton("A", "ABSENT", currentStatus, CrimsonContainer, CrimsonRed, Modifier.weight(1f)) {
                                    onMarkAttendance(dateKey, student, "ABSENT", exists)
                                }
                                AttToggleButton("L", "LATE", currentStatus, AcademyGoldContainer, AcademyGold, Modifier.weight(1f)) {
                                    onMarkAttendance(dateKey, student, "LATE", exists)
                                }
                                AttToggleButton("LV", "LEAVE", currentStatus, SapphireContainer, SapphireBlue, Modifier.weight(1f)) {
                                    onMarkAttendance(dateKey, student, "LEAVE", exists)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttStatChip(label: String, count: Int, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AttToggleButton(
    shortLabel: String,
    targetStatus: String,
    currentStatus: String,
    activeBg: Color,
    activeFg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val selected = currentStatus == targetStatus
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeFg else activeBg.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, if (selected) activeFg else activeFg.copy(alpha = 0.25f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = shortLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else activeFg
            )
        }
    }
}
