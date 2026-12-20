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
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.COMMON_SUBJECTS
import com.example.data.L10n
import com.example.data.ResultRecord
import com.example.data.SchoolProfile
import com.example.data.Student
import com.example.data.computeGrade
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
import com.example.util.CardImageExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    profile: SchoolProfile,
    students: List<Student>,
    results: List<ResultRecord>,
    isHindi: Boolean,
    onBack: () -> Unit,
    onSaveResult: (ResultRecord) -> Unit,
    onDeleteResult: (String) -> Unit,
    showBackButton: Boolean = true
) {
    val context = LocalContext.current
    var selectedExam by remember { mutableStateOf("All") }
    var showForm by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<ResultRecord?>(null) }

    val examNames = remember(results) {
        listOf("All") + results.map { it.examName }.distinct().sorted()
    }
    val filtered = remember(results, selectedExam) {
        if (selectedExam == "All") results else results.filter { it.examName == selectedExam }
    }
    val grouped = remember(filtered) {
        filtered.groupBy { Triple(it.studentId, it.examName, it.studentName) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(L10n.pick(isHindi, "Result Management", "रिजल्ट प्रबंधन"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_result_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Marks")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (examNames.size > 1) {
                FilterChipStrip(
                    items = examNames,
                    selected = selectedExam,
                    onSelect = { selectedExam = it },
                    labelProvider = { if (it == "All") L10n.pick(isHindi, "All Exams", "सभी परीक्षा") else it }
                )
                Spacer(Modifier.height(8.dp))
            }

            if (grouped.isEmpty()) {
                EmptyAcademyState(
                    icon = Icons.Rounded.Assessment,
                    title = L10n.pick(isHindi, "No results entered", "अभी कोई रिजल्ट दर्ज नहीं"),
                    subtitle = L10n.pick(
                        isHindi,
                        "Enter subject-wise marks to auto-compute grades, percentages, and share official KGN ACADEMY marksheets.",
                        "अंक जोड़कर ऑटो ग्रेड, प्रतिशत और मार्कशीट तैयार व साझा करें।"
                    ),
                    actionLabel = if (students.isNotEmpty()) L10n.pick(isHindi, "Add Subject Marks", "अंक दर्ज करें") else null,
                    onAction = if (students.isNotEmpty()) { { showForm = true } } else null
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(grouped.entries.toList(), key = { "${it.key.first}_${it.key.second}" }) { (key, records) ->
                        val totalObt = records.sumOf { it.marksObtained }
                        val totalMax = records.sumOf { it.maxMarks }
                        val pct = if (totalMax > 0L) (totalObt * 100.0) / totalMax else 0.0
                        val overallGrade = computeGrade(totalObt, totalMax)
                        val passed = pct >= 33.0 && records.none { it.grade == "F" }
                        val first = records.first()

                        AcademyCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = key.third,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${first.className} • Roll ${first.rollNo} • ${key.second}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusPill(
                                        text = "${String.format("%.1f", pct)}% • $overallGrade",
                                        bgColor = if (passed) EmeraldContainer else CrimsonContainer,
                                        fgColor = if (passed) EmeraldJade else CrimsonRed
                                    )
                                }

                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(Modifier.height(8.dp))

                                records.forEach { r ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(r.subject, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            "${r.marksObtained}/${r.maxMarks}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        StatusPill(
                                            text = r.grade,
                                            bgColor = if (r.grade == "F") CrimsonContainer else AcademyGoldContainer,
                                            fgColor = if (r.grade == "F") CrimsonRed else AcademyGold
                                        )
                                        IconButton(onClick = { deleteCandidate = r }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete mark", tint = CrimsonRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Total: $totalObt / $totalMax",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Button(
                                        onClick = {
                                            CardImageExporter.shareMarksheet(
                                                context = context,
                                                profile = profile,
                                                studentName = first.studentName,
                                                className = first.className,
                                                rollNo = first.rollNo,
                                                examName = first.examName,
                                                records = records
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(L10n.pick(isHindi, "Share Marksheet", "मार्कशीट भेजें"), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        ResultFormSheet(
            students = students,
            isHindi = isHindi,
            onSave = {
                onSaveResult(it)
                showForm = false
            },
            onDismiss = { showForm = false }
        )
    }

    deleteCandidate?.let { rec ->
        ConfirmDeleteDialog(
            title = L10n.pick(isHindi, "Delete Subject Marks?", "अंक हटाएँ?"),
            message = "Delete ${rec.subject} marks for ${rec.studentName}?",
            onConfirm = {
                onDeleteResult(rec.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResultFormSheet(
    students: List<Student>,
    isHindi: Boolean,
    onSave: (ResultRecord) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStudentId by remember { mutableStateOf(students.firstOrNull()?.id ?: "") }
    var examName by remember { mutableStateOf("Annual Exam 2026") }
    var subject by remember { mutableStateOf(COMMON_SUBJECTS.first()) }
    var marksText by remember { mutableStateOf("") }
    var maxMarksText by remember { mutableStateOf("100") }
    var remarks by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = L10n.pick(isHindi, "Add Examination Marks", "परीक्षा अंक जोड़ें"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (students.isEmpty()) {
                Text(L10n.pick(isHindi, "Add a student first in Students tab.", "पहले छात्र जोड़ें।"), color = CrimsonRed)
                return@Column
            }

            errorMsg?.let { Text(it, color = CrimsonRed, style = MaterialTheme.typography.bodySmall) }

            SimpleDropdownField(
                label = L10n.pick(isHindi, "Student", "छात्र"),
                value = selectedStudentId,
                options = students.map { it.id },
                onSelect = { selectedStudentId = it },
                labelMapper = { id -> students.firstOrNull { it.id == id }?.let { "${it.name} (${it.className})" } ?: "—" },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = examName,
                onValueChange = { examName = it },
                label = { Text(L10n.pick(isHindi, "Exam Name*", "परीक्षा का नाम*")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            SimpleDropdownField(
                label = L10n.pick(isHindi, "Subject", "विषय"),
                value = subject,
                options = COMMON_SUBJECTS,
                onSelect = { subject = it },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = marksText,
                    onValueChange = { marksText = it.filter(Char::isDigit) },
                    label = { Text(L10n.pick(isHindi, "Marks Obtained*", "प्राप्तांक*")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = maxMarksText,
                    onValueChange = { maxMarksText = it.filter(Char::isDigit) },
                    label = { Text(L10n.pick(isHindi, "Max Marks*", "पूर्णांक*")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            val previewMarks = marksText.toLongOrNull() ?: 0L
            val previewMax = maxMarksText.toLongOrNull()?.coerceAtLeast(1L) ?: 100L
            if (marksText.isNotBlank() && previewMarks <= previewMax) {
                Text(
                    text = "Auto Grade: ${computeGrade(previewMarks, previewMax)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldJade,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text(L10n.pick(isHindi, "Remarks (optional)", "टिप्पणी")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    val st = students.firstOrNull { it.id == selectedStudentId }
                    val m = marksText.toLongOrNull() ?: -1L
                    val mx = maxMarksText.toLongOrNull() ?: 0L
                    if (st == null || examName.isBlank() || m < 0L || mx <= 0L || m > mx) {
                        errorMsg = L10n.pick(isHindi, "Enter valid marks (0 ≤ marks ≤ max marks).", "सही अंक दर्ज करें।")
                        return@Button
                    }
                    onSave(
                        ResultRecord(
                            studentId = st.id,
                            studentName = st.name,
                            className = st.className,
                            rollNo = st.rollNo,
                            examName = examName.trim(),
                            subject = subject,
                            marksObtained = m,
                            maxMarks = mx,
                            grade = computeGrade(m, mx),
                            remarks = remarks.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_result_button")
            ) {
                Text(L10n.pick(isHindi, "Save Marks", "अंक सहेजें"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
