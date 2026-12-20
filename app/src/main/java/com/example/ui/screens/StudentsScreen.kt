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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BLOOD_GROUPS
import com.example.data.DEFAULT_EXAM_CENTER
import com.example.data.L10n
import com.example.data.SCHOOL_CLASSES
import com.example.data.SCHOOL_SECTIONS
import com.example.data.Student
import com.example.ui.components.AcademyCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyAcademyState
import com.example.ui.components.FilterChipStrip
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldJade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    students: List<Student>,
    isHindi: Boolean,
    onSaveStudent: (Student, Boolean) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onOpenIdCard: (Student) -> Unit,
    onOpenAdmitCard: (Student) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("All") }
    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<Student?>(null) }

    val classFilters = remember(students) {
        listOf("All") + (students.map { it.className }.distinct().sorted())
    }

    val filtered = remember(students, search, selectedClass) {
        students.filter { st ->
            val matchClass = selectedClass == "All" || st.className == selectedClass
            val q = search.trim().lowercase()
            val matchSearch = q.isEmpty() ||
                st.name.lowercase().contains(q) ||
                st.admissionNo.lowercase().contains(q) ||
                st.fatherName.lowercase().contains(q) ||
                st.phone.contains(q)
            matchClass && matchSearch
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingStudent = null
                    showForm = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Student")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    text = L10n.pick(isHindi, "Student Management", "छात्र प्रबंधन"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = L10n.pick(
                        isHindi,
                        "${students.size} students registered at KGN ACADEMY",
                        "KGN ACADEMY में ${students.size} छात्र नामांकित"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(L10n.pick(isHindi, "Search name, adm no, father…", "नाम, एडमिशन नं., पिता खोजें…")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_search_input")
                )
            }

            if (classFilters.size > 1) {
                FilterChipStrip(
                    items = classFilters,
                    selected = selectedClass,
                    onSelect = { selectedClass = it },
                    labelProvider = { if (it == "All") L10n.pick(isHindi, "All", "सभी") else it }
                )
                Spacer(Modifier.height(8.dp))
            }

            if (filtered.isEmpty()) {
                EmptyAcademyState(
                    icon = Icons.Rounded.Groups,
                    title = L10n.pick(isHindi, "No students yet", "अभी कोई छात्र नहीं है"),
                    subtitle = L10n.pick(
                        isHindi,
                        "Add students to generate ID Cards, Admit Cards, take Attendance, and record Results.",
                        "आईडी कार्ड, एडमिट कार्ड, अटेंडेंस और रिजल्ट के लिए पहले छात्र जोड़ें।"
                    ),
                    actionLabel = L10n.pick(isHindi, "Admit First Student", "पहला छात्र जोड़ें"),
                    onAction = {
                        editingStudent = null
                        showForm = true
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { student ->
                        StudentCard(
                            student = student,
                            isHindi = isHindi,
                            onEdit = {
                                editingStudent = student
                                showForm = true
                            },
                            onDelete = { deleteCandidate = student },
                            onIdCard = { onOpenIdCard(student) },
                            onAdmitCard = { onOpenAdmitCard(student) }
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        StudentFormSheet(
            existing = editingStudent,
            isHindi = isHindi,
            onSave = { st, isEdit ->
                onSaveStudent(st, isEdit)
                showForm = false
            },
            onDismiss = { showForm = false }
        )
    }

    deleteCandidate?.let { st ->
        ConfirmDeleteDialog(
            title = L10n.pick(isHindi, "Remove Student?", "छात्र हटाएँ?"),
            message = L10n.pick(
                isHindi,
                "Delete ${st.name} (${st.admissionNo}) from KGN ACADEMY directory?",
                "क्या आप ${st.name} (${st.admissionNo}) को हटाना चाहते हैं?"
            ),
            confirmLabel = L10n.pick(isHindi, "Delete", "हटाएँ"),
            cancelLabel = L10n.pick(isHindi, "Cancel", "रद्द करें"),
            onConfirm = {
                onDeleteStudent(st.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun StudentCard(
    student: Student,
    isHindi: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onIdCard: () -> Unit,
    onAdmitCard: () -> Unit
) {
    val isActive = student.status == "ACTIVE"
    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InitialsAvatar(student.name)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        StatusPill(
                            text = if (isActive) L10n.pick(isHindi, "Active", "सक्रिय") else L10n.pick(isHindi, "Inactive", "निष्क्रिय"),
                            bgColor = if (isActive) EmeraldContainer else CrimsonContainer,
                            fgColor = if (isActive) EmeraldJade else CrimsonRed
                        )
                    }
                    Text(
                        text = "${student.className}-${student.section} • Roll ${student.rollNo} • Adm: ${student.admissionNo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${L10n.pick(isHindi, "Father", "पिता")}: ${student.fatherName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (student.phone.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Phone,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = student.phone,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit student", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete student", tint = CrimsonRed, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onIdCard,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.pick(isHindi, "ID Card", "आईडी कार्ड"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                Button(
                    onClick = onAdmitCard,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AssignmentInd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.pick(isHindi, "Admit Card", "एडमिट कार्ड"), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentFormSheet(
    existing: Student?,
    isHindi: Boolean,
    onSave: (Student, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = existing != null
    var admissionNo by remember { mutableStateOf(existing?.admissionNo ?: "") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var fatherName by remember { mutableStateOf(existing?.fatherName ?: "") }
    var className by remember { mutableStateOf(existing?.className ?: "Class 1") }
    var section by remember { mutableStateOf(existing?.section ?: "A") }
    var rollNo by remember { mutableStateOf(existing?.rollNo?.toString() ?: "1") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var dob by remember { mutableStateOf(existing?.dob ?: "") }
    var bloodGroup by remember { mutableStateOf(existing?.bloodGroup ?: "") }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var examRollNo by remember { mutableStateOf(existing?.examRollNo ?: "") }
    var examCenter by remember { mutableStateOf(existing?.examCenter ?: DEFAULT_EXAM_CENTER) }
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
                text = if (isEdit) L10n.pick(isHindi, "Edit Student", "छात्र विवरण बदलें")
                else L10n.pick(isHindi, "New Student Admission", "नया छात्र नामांकन"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            errorMsg?.let {
                Text(it, color = CrimsonRed, style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = admissionNo,
                    onValueChange = { admissionNo = it },
                    label = { Text(L10n.pick(isHindi, "Admission No*", "एडमिशन नं.*")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = rollNo,
                    onValueChange = { rollNo = it.filter(Char::isDigit) },
                    label = { Text(L10n.pick(isHindi, "Roll No*", "रोल नं.*")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(L10n.pick(isHindi, "Student Full Name*", "छात्र का पूरा नाम*")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it },
                label = { Text(L10n.pick(isHindi, "Father's Name*", "पिता का नाम*")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SimpleDropdownField(
                    label = L10n.pick(isHindi, "Class", "कक्षा"),
                    value = className,
                    options = SCHOOL_CLASSES,
                    onSelect = { className = it },
                    modifier = Modifier.weight(1f)
                )
                SimpleDropdownField(
                    label = L10n.pick(isHindi, "Section", "सेक्शन"),
                    value = section,
                    options = SCHOOL_SECTIONS,
                    onSelect = { section = it },
                    modifier = Modifier.weight(0.6f)
                )
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.take(15) },
                label = { Text(L10n.pick(isHindi, "Guardian Phone", "मोबाइल नंबर")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text(L10n.pick(isHindi, "DOB (DD/MM/YYYY)", "जन्म तिथि")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                SimpleDropdownField(
                    label = L10n.pick(isHindi, "Blood Group", "ब्लड ग्रुप"),
                    value = bloodGroup,
                    options = listOf("") + BLOOD_GROUPS,
                    onSelect = { bloodGroup = it },
                    modifier = Modifier.weight(0.8f)
                )
            }

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(L10n.pick(isHindi, "Address", "पता")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = examRollNo,
                    onValueChange = { examRollNo = it },
                    label = { Text(L10n.pick(isHindi, "Exam Roll No", "परीक्षा रोल नं.")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = examCenter,
                    onValueChange = { examCenter = it },
                    label = { Text(L10n.pick(isHindi, "Exam Center", "परीक्षा केंद्र")) },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (admissionNo.isBlank() || name.isBlank() || fatherName.isBlank()) {
                        errorMsg = L10n.pick(
                            isHindi,
                            "Admission No, Name, and Father's Name are required.",
                            "एडमिशन नंबर, छात्र का नाम और पिता का नाम अनिवार्य हैं।"
                        )
                        return@Button
                    }
                    onSave(
                        Student(
                            id = existing?.id ?: "",
                            admissionNo = admissionNo.trim(),
                            name = name.trim(),
                            fatherName = fatherName.trim(),
                            className = className,
                            section = section,
                            rollNo = rollNo.toLongOrNull()?.coerceIn(1L, 999L) ?: 1L,
                            phone = phone.trim(),
                            address = address.trim(),
                            dob = dob.trim(),
                            bloodGroup = bloodGroup,
                            monthlyFee = existing?.monthlyFee ?: 0L,
                            examRollNo = examRollNo.trim(),
                            examCenter = examCenter.trim().ifEmpty { DEFAULT_EXAM_CENTER },
                            status = existing?.status ?: "ACTIVE"
                        ),
                        isEdit
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_student_button")
            ) {
                Text(
                    text = if (isEdit) L10n.pick(isHindi, "Update Student", "अपडेट करें")
                    else L10n.pick(isHindi, "Save Student", "छात्र सहेजें"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    labelMapper: (String) -> String = { it.ifEmpty { "—" } },
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = labelMapper(value),
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(labelMapper(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
