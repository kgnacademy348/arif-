package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.L10n
import com.example.data.ScheduleEvent
import com.example.data.SchoolProfile
import com.example.data.Student
import com.example.ui.components.EmptyAcademyState
import com.example.ui.theme.AcademyGold
import com.example.ui.theme.AcademyGoldContainer
import com.example.ui.theme.AcademyGoldLight
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.RoyalNavy
import com.example.util.CardImageExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardsScreen(
    profile: SchoolProfile,
    students: List<Student>,
    schedules: List<ScheduleEvent>,
    initialTab: Int,
    initialStudent: Student?,
    isHindi: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var selectedStudentId by remember(students, initialStudent) {
        mutableStateOf(initialStudent?.id ?: students.firstOrNull()?.id ?: "")
    }
    var examTitle by remember { mutableStateOf("Annual Examination 2026-27") }

    val student = students.firstOrNull { it.id == selectedStudentId } ?: students.firstOrNull()
    val examSchedules = remember(schedules, student) {
        schedules.filter {
            it.category == "EXAM" &&
                (it.targetClass.equals("All Classes", ignoreCase = true) ||
                    (student != null && it.targetClass.contains(student.className, ignoreCase = true)))
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (activeTab == 0) L10n.pick(isHindi, "ID Card Studio", "आईडी कार्ड स्टूडियो")
                        else L10n.pick(isHindi, "Admit Card Studio", "एडमिट कार्ड स्टूडियो"),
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text(L10n.pick(isHindi, "ID Card", "आईडी कार्ड"), fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text(L10n.pick(isHindi, "Admit Card", "एडमिट कार्ड"), fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Rounded.AssignmentInd, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            if (student == null) {
                EmptyAcademyState(
                    icon = if (activeTab == 0) Icons.Rounded.Badge else Icons.Rounded.AssignmentInd,
                    title = L10n.pick(isHindi, "Add students first", "पहले छात्र जोड़ें"),
                    subtitle = L10n.pick(
                        isHindi,
                        "Once students are added, crisp KGN ACADEMY ID Cards and Admit Cards are automatically generated ready to print & share.",
                        "छात्र जोड़ने के बाद KGN ACADEMY के आईडी कार्ड व एडमिट कार्ड तुरंत तैयार हो जाएंगे।"
                    )
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SimpleDropdownField(
                        label = L10n.pick(isHindi, "Select Student", "छात्र चुनें"),
                        value = student.id,
                        options = students.map { it.id },
                        onSelect = { selectedStudentId = it },
                        labelMapper = { id ->
                            students.firstOrNull { it.id == id }?.let { "${it.name} • ${it.className}-${it.section} (Adm ${it.admissionNo})" } ?: "—"
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (activeTab == 1) {
                        OutlinedTextField(
                            value = examTitle,
                            onValueChange = { examTitle = it },
                            label = { Text(L10n.pick(isHindi, "Examination Title", "परीक्षा का नाम")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (activeTab == 0) {
                        StudentIdCardPreview(profile = profile, student = student)
                    } else {
                        StudentAdmitCardPreview(
                            profile = profile,
                            student = student,
                            examTitle = examTitle,
                            examSchedules = examSchedules
                        )
                    }

                    Button(
                        onClick = {
                            if (activeTab == 0) {
                                CardImageExporter.shareIdCard(context, profile, student)
                            } else {
                                CardImageExporter.shareAdmitCard(context, profile, student, examTitle, examSchedules)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_card_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = AcademyGoldLight)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (activeTab == 0) L10n.pick(isHindi, "Share / Print ID Card (PNG)", "आईडी कार्ड शेयर / प्रिंट करें")
                            else L10n.pick(isHindi, "Share / Print Admit Card (PNG)", "एडमिट कार्ड शेयर / प्रिंट करें"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StudentIdCardPreview(profile: SchoolProfile, student: Student) {
    val initials = student.name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "ST" }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, AcademyGold),
        shadowElevation = 6.dp
    ) {
        Column {
            // Navy Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavy)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, AcademyGold)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_academy_crest),
                            contentDescription = "KGN Crest",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = profile.schoolName.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "STUDENT IDENTITY CARD • ${profile.session}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AcademyGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile.addressEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(AcademyGold)
            )

            // Body
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    modifier = Modifier.size(width = 76.dp, height = 92.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = IvoryBackground,
                    border = BorderStroke(2.dp, AcademyGold)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalNavy
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalNavy
                    )
                    CardDetailLine("Adm No", student.admissionNo)
                    CardDetailLine("Father", student.fatherName)
                    CardDetailLine("Class", "${student.className}-${student.section}  |  Roll ${student.rollNo}")
                    CardDetailLine("DOB", student.dob.ifBlank { "—" })
                    CardDetailLine("Blood", student.bloodGroup.ifBlank { "—" })
                    CardDetailLine("Phone", student.phone.ifBlank { profile.phone.ifBlank { "—" } })
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DecorativeQrCanvas(
                    seed = student.admissionNo.hashCode(),
                    modifier = Modifier.size(56.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(1.dp)
                            .background(RoyalNavy)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text("Principal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = RoyalNavy)
                    Text(profile.schoolName, style = MaterialTheme.typography.labelSmall, color = Color(0xFF486581))
                }
            }

            // Gold Strip Footer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AcademyGoldContainer)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = profile.addressHi,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DevanagariFontFamily),
                    color = RoyalNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun StudentAdmitCardPreview(
    profile: SchoolProfile,
    student: Student,
    examTitle: String,
    examSchedules: List<ScheduleEvent>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(2.dp, RoyalNavy),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = RoyalNavy
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_academy_crest),
                                contentDescription = "Crest",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = profile.schoolName.uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "ADMIT CARD • $examTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = AcademyGoldLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = profile.addressEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            CardDetailLine("Student Name", student.name)
            CardDetailLine("Father's Name", student.fatherName)
            CardDetailLine("Class / Section", "${student.className} - ${student.section}  (Roll: ${student.rollNo})")
            CardDetailLine("Admission No", student.admissionNo)
            CardDetailLine("Exam Roll No", student.examRollNo.ifBlank { "KGN-${student.admissionNo}" })
            CardDetailLine("Exam Center", student.examCenter.ifBlank { "${profile.schoolName}, Ramgarh" })

            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = RoyalNavy
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("Exam / Subject", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                    Text("Date", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                    Text("Time", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
            }

            if (examSchedules.isEmpty()) {
                Text(
                    text = "Add EXAM events in Schedule to display exam dates here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF486581),
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                )
            } else {
                examSchedules.forEachIndexed { idx, ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 0) IvoryBackground else Color.White)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(ev.title, style = MaterialTheme.typography.bodySmall, color = RoyalNavy, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                        Text(ev.dateLabel, style = MaterialTheme.typography.bodySmall, color = RoyalNavy, modifier = Modifier.weight(0.9f))
                        Text(ev.timeLabel.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall, color = Color(0xFF486581), modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider(color = Color(0xFFE2DDD1))
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Note: Carry this Admit Card daily and arrive 20 minutes before exam start.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF486581)
            )
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Controller of Exams", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = RoyalNavy)
                Text("Principal, ${profile.schoolName}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = RoyalNavy)
            }
        }
    }
}

@Composable
private fun CardDetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF486581),
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = RoyalNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DecorativeQrCanvas(seed: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2DDD1))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val cells = 9
            val step = size.width / cells
            var s = seed * 1103515245 + 12345
            for (r in 0 until cells) {
                for (c in 0 until cells) {
                    val corner = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                    val cornerDraw = corner && (r == 0 || r == 2 || r == cells - 1 || r == cells - 3 || c == 0 || c == 2 || c == cells - 1 || c == cells - 3 || (r == 1 && c == 1) || (r == 1 && c == cells - 2) || (r == cells - 2 && c == 1))
                    s = s * 1664525 + 1013904223
                    val fill = if (corner) cornerDraw else ((s ushr 16) and 1) == 0
                    if (fill) {
                        drawRect(
                            color = RoyalNavy,
                            topLeft = Offset(c * step, r * step),
                            size = Size(step - 1f, step - 1f)
                        )
                    }
                }
            }
        }
    }
}
