package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppTab
import com.example.data.AttendanceRecord
import com.example.data.L10n
import com.example.data.ResultRecord
import com.example.data.ScheduleEvent
import com.example.data.SchoolProfile
import com.example.data.Student
import com.example.data.SubModule
import com.example.data.TimetableEntry
import com.example.ui.components.AcademyCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AcademyGold
import com.example.ui.theme.AcademyGoldContainer
import com.example.ui.theme.AcademyGoldLight
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldJade
import com.example.ui.theme.NavyMist
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireContainer

@Composable
fun DashboardScreen(
    profile: SchoolProfile,
    students: List<Student>,
    attendance: List<AttendanceRecord>,
    results: List<ResultRecord>,
    timetable: List<TimetableEntry>,
    schedules: List<ScheduleEvent>,
    todayKey: String,
    isHindi: Boolean,
    onToggleLanguage: () -> Unit,
    onOpenTab: (AppTab) -> Unit,
    onOpenSubModule: (SubModule) -> Unit
) {
    val activeStudents = students.count { it.status == "ACTIVE" }
    val todayAttendance = attendance.filter { it.dateKey == todayKey }
    val presentToday = todayAttendance.count { it.status == "PRESENT" || it.status == "LATE" }
    val attendancePct = if (todayAttendance.isNotEmpty()) {
        (presentToday * 100) / todayAttendance.size
    } else 0
    val upcomingExams = schedules.count { it.category == "EXAM" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Campus Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_campus_hero),
                    contentDescription = "KGN ACADEMY Campus",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    RoyalNavy.copy(alpha = 0.55f),
                                    RoyalNavy.copy(alpha = 0.72f),
                                    RoyalNavy.copy(alpha = 0.94f)
                                )
                            )
                        )
                )

                // Top Row: Crest, Language, Settings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(2.dp, AcademyGold)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_academy_crest),
                                contentDescription = "Academy Crest",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AcademyGold.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = "SESSION ${profile.session}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LanguageTogglePill(isHindi = isHindi, onToggle = onToggleLanguage)
                        IconButton(
                            onClick = { onOpenSubModule(SubModule.PROFILE) },
                            modifier = Modifier.testTag("dashboard_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "School Profile",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Bottom School Name & Exact Ramgarh Address
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = if (isHindi && profile.schoolNameHi.isNotBlank()) profile.schoolNameHi else profile.schoolName,
                        style = if (isHindi) MaterialTheme.typography.headlineLarge.copy(fontFamily = DevanagariFontFamily)
                        else MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Address",
                            tint = AcademyGoldLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isHindi && profile.addressHi.isNotBlank()) profile.addressHi else profile.addressEn,
                            style = if (isHindi) MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily)
                            else MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // KPI Summary Grid (2 x 2)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = L10n.pick(isHindi, "Students", "कुल छात्र"),
                        value = activeStudents.toString(),
                        subtitle = L10n.pick(isHindi, "${students.size} total enrolled", "${students.size} नामांकित"),
                        icon = Icons.Rounded.Groups,
                        accent = RoyalNavy,
                        tintBg = NavyMist,
                        onClick = { onOpenTab(AppTab.STUDENTS) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = L10n.pick(isHindi, "Timetable", "टाइम टेबल"),
                        value = timetable.size.toString(),
                        subtitle = L10n.pick(isHindi, "scheduled periods", "निर्धारित पीरियड"),
                        icon = Icons.Rounded.Schedule,
                        accent = EmeraldJade,
                        tintBg = EmeraldContainer,
                        onClick = { onOpenSubModule(SubModule.TIMETABLE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = L10n.pick(isHindi, "Today Attendance", "आज की उपस्थिति"),
                        value = if (todayAttendance.isEmpty()) "—" else "$attendancePct%",
                        subtitle = L10n.pick(isHindi, "$presentToday/${todayAttendance.size} marked", "$presentToday/${todayAttendance.size} दर्ज"),
                        icon = Icons.Rounded.CheckCircle,
                        accent = SapphireBlue,
                        tintBg = SapphireContainer,
                        onClick = { onOpenTab(AppTab.ATTENDANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = L10n.pick(isHindi, "Exams & Results", "परीक्षा व रिजल्ट"),
                        value = "${results.size}",
                        subtitle = L10n.pick(isHindi, "$upcomingExams exams scheduled", "$upcomingExams परीक्षा तय"),
                        icon = Icons.Rounded.Assessment,
                        accent = AcademyGold,
                        tintBg = AcademyGoldContainer,
                        onClick = { onOpenSubModule(SubModule.RESULTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // All 8 Modules Quick Access Hub
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = L10n.pick(isHindi, "School Modules", "स्कूल मॉड्यूल")
                )

                val modules = listOf(
                    ModuleItem(L10n.pick(isHindi, "Students", "छात्र"), Icons.Rounded.Groups, RoyalNavy, NavyMist, "module_students") { onOpenTab(AppTab.STUDENTS) },
                    ModuleItem(L10n.pick(isHindi, "Attendance", "अटेंडेंस"), Icons.Rounded.CheckCircle, SapphireBlue, SapphireContainer, "module_attendance") { onOpenTab(AppTab.ATTENDANCE) },
                    ModuleItem(L10n.pick(isHindi, "Results", "रिजल्ट"), Icons.Rounded.Assessment, AcademyGold, AcademyGoldContainer, "module_results") { onOpenTab(AppTab.RESULTS) },
                    ModuleItem(L10n.pick(isHindi, "ID Card", "आईडी कार्ड"), Icons.Rounded.Badge, Color(0xFF6D28D9), Color(0xFFEDE9FE), "module_id_card") { onOpenSubModule(SubModule.ID_CARD) },
                    ModuleItem(L10n.pick(isHindi, "Admit Card", "एडमिट कार्ड"), Icons.Rounded.AssignmentInd, Color(0xFFC2410C), Color(0xFFFFEDD5), "module_admit_card") { onOpenSubModule(SubModule.ADMIT_CARD) },
                    ModuleItem(L10n.pick(isHindi, "Timetable", "टाइम टेबल"), Icons.Rounded.Schedule, Color(0xFF0369A1), Color(0xFFE0F2FE), "module_timetable") { onOpenSubModule(SubModule.TIMETABLE) },
                    ModuleItem(L10n.pick(isHindi, "Schedule", "शेड्यूल"), Icons.Rounded.CalendarMonth, CrimsonRed, CrimsonContainer, "module_schedule") { onOpenSubModule(SubModule.SCHEDULE) },
                    ModuleItem(L10n.pick(isHindi, "Profile", "प्रोफ़ाइल"), Icons.Rounded.Settings, EmeraldJade, EmeraldContainer, "module_profile") { onOpenSubModule(SubModule.PROFILE) }
                )

                modules.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            ModuleTile(item, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Recent Results Activity
        item {
            SectionHeader(
                title = L10n.pick(isHindi, "Recent Results", "हालिया रिजल्ट"),
                actionLabel = L10n.pick(isHindi, "View all", "सभी देखें"),
                onAction = { onOpenTab(AppTab.RESULTS) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (results.isEmpty()) {
            item {
                AcademyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = { onOpenTab(AppTab.RESULTS) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = L10n.pick(
                                isHindi,
                                "No results recorded yet. Tap to enter subject marks and generate marksheets.",
                                "अभी कोई रिजल्ट दर्ज नहीं है। अंक और मार्कशीट जोड़ने के लिए टैप करें।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(results.take(3), key = { "dash_res_${it.id}" }) { rec ->
                val isFail = rec.grade == "F"
                AcademyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = { onOpenTab(AppTab.RESULTS) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.studentName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${rec.className} • ${rec.subject} • ${rec.examName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${rec.marksObtained}/${rec.maxMarks}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            StatusPill(
                                rec.grade,
                                if (isFail) CrimsonContainer else EmeraldContainer,
                                if (isFail) CrimsonRed else EmeraldJade
                            )
                        }
                    }
                }
            }
        }

        // Upcoming School Schedule
        item {
            SectionHeader(
                title = L10n.pick(isHindi, "Upcoming Schedule", "आगामी शेड्यूल"),
                actionLabel = L10n.pick(isHindi, "Manage", "देखें"),
                onAction = { onOpenSubModule(SubModule.SCHEDULE) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (schedules.isEmpty()) {
            item {
                AcademyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = { onOpenSubModule(SubModule.SCHEDULE) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = L10n.pick(
                                isHindi,
                                "Add exams, holidays, PTM & notices to populate Admit Cards and Dashboard.",
                                "परीक्षा, अवकाश व सूचनाएँ जोड़ने के लिए यहाँ टैप करें।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(schedules.take(3), key = { "dash_sch_${it.id}" }) { ev ->
                val (bg, fg) = when (ev.category) {
                    "EXAM" -> CrimsonContainer to CrimsonRed
                    "HOLIDAY" -> EmeraldContainer to EmeraldJade
                    "EVENT" -> AcademyGoldContainer to AcademyGold
                    else -> SapphireContainer to SapphireBlue
                }
                AcademyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = { onOpenSubModule(SubModule.SCHEDULE) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ev.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${ev.dateLabel} • ${ev.targetClass}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(L10n.categoryLabel(ev.category, isHindi), bg, fg)
                    }
                }
            }
        }
    }
}

private data class ModuleItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val bg: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun ModuleTile(item: ModuleItem, modifier: Modifier = Modifier) {
    AcademyCard(
        modifier = modifier.testTag(item.tag),
        onClick = item.onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tintBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AcademyCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tintBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
