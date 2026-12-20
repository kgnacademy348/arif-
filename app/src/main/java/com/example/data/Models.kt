package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val DEFAULT_SCHOOL_NAME = "KGN ACADEMY"
const val DEFAULT_SCHOOL_NAME_HI = "केजीएन एकेडमी"
const val DEFAULT_ADDRESS_EN = "Bidma Bhandandi, P.O. Nawagarh, P.S. Ramgarh, Ramgarh, Jharkhand"
const val DEFAULT_ADDRESS_HI = "बिडमा भंडंडी, पोस्ट ऑफिस नावागढ़, पुलिस स्टेशन रामगढ़, रामगढ़, झारखंड"
const val DEFAULT_SESSION = "2026-27"
const val DEFAULT_EXAM_CENTER = "KGN ACADEMY Main Campus, Ramgarh"

val SCHOOL_CLASSES = listOf(
    "Nursery", "LKG", "UKG",
    "Class 1", "Class 2", "Class 3", "Class 4", "Class 5",
    "Class 6", "Class 7", "Class 8", "Class 9", "Class 10",
    "Class 11", "Class 12"
)

val SCHOOL_SECTIONS = listOf("A", "B", "C")
val BLOOD_GROUPS = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
val DAYS_OF_WEEK = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT")
val ATTENDANCE_STATUSES = listOf("PRESENT", "ABSENT", "LATE", "LEAVE")
val SCHEDULE_CATEGORIES = listOf("EXAM", "EVENT", "HOLIDAY", "MEETING", "NOTICE")
val COMMON_SUBJECTS = listOf(
    "Mathematics", "Science", "English", "Hindi", "Social Science",
    "Sanskrit", "Computer", "General Knowledge", "Drawing", "Physics", "Chemistry", "Biology"
)

enum class AppTab {
    DASHBOARD,
    STUDENTS,
    ATTENDANCE,
    RESULTS,
    MORE
}

enum class SubModule {
    NONE,
    RESULTS,
    ID_CARD,
    ADMIT_CARD,
    TIMETABLE,
    SCHEDULE,
    PROFILE
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class SchoolProfile(
    @DocumentId val id: String = "",
    val schoolName: String = DEFAULT_SCHOOL_NAME,
    val schoolNameHi: String = DEFAULT_SCHOOL_NAME_HI,
    val addressEn: String = DEFAULT_ADDRESS_EN,
    val addressHi: String = DEFAULT_ADDRESS_HI,
    val phone: String = "",
    val email: String = "",
    val principalName: String = "Principal, KGN ACADEMY",
    val session: String = DEFAULT_SESSION,
    val affiliationNote: String = "Ramgarh, Jharkhand",
    val preferredLang: String = "EN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val admissionNo: String = "",
    val name: String = "",
    val fatherName: String = "",
    val className: String = "Class 1",
    val section: String = "A",
    val rollNo: Long = 1L,
    val phone: String = "",
    val address: String = "",
    val dob: String = "",
    val bloodGroup: String = "",
    val monthlyFee: Long = 0L,
    val examRollNo: String = "",
    val examCenter: String = DEFAULT_EXAM_CENTER,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "",
    val rollNo: Long = 1L,
    val status: String = "PRESENT",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResultRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "",
    val rollNo: Long = 1L,
    val examName: String = "",
    val subject: String = "",
    val marksObtained: Long = 0L,
    val maxMarks: Long = 100L,
    val grade: String = "A",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimetableEntry(
    @DocumentId val id: String = "",
    val className: String = "Class 1",
    val dayOfWeek: String = "MON",
    val periodNo: Long = 1L,
    val startTime: String = "08:30 AM",
    val endTime: String = "09:15 AM",
    val subject: String = "",
    val teacherName: String = "",
    val room: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScheduleEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "NOTICE",
    val dateLabel: String = "",
    val timeLabel: String = "",
    val targetClass: String = "All Classes",
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun computeGrade(marks: Long, maxMarks: Long): String {
    if (maxMarks <= 0L) return "N/A"
    val pct = (marks.toDouble() / maxMarks.toDouble()) * 100.0
    return when {
        pct >= 90.0 -> "A+"
        pct >= 80.0 -> "A"
        pct >= 70.0 -> "B+"
        pct >= 60.0 -> "B"
        pct >= 50.0 -> "C"
        pct >= 33.0 -> "D"
        else -> "F"
    }
}

/**
 * Lightweight bilingual helper for crisp English + Hindi labels throughout KGN ACADEMY.
 */
object L10n {
    fun pick(isHindi: Boolean, en: String, hi: String): String = if (isHindi) hi else en
    fun dayLabel(day: String, isHindi: Boolean): String = when (day) {
        "MON" -> if (isHindi) "सोम" else "Mon"
        "TUE" -> if (isHindi) "मंगल" else "Tue"
        "WED" -> if (isHindi) "बुध" else "Wed"
        "THU" -> if (isHindi) "गुरु" else "Thu"
        "FRI" -> if (isHindi) "शुक्र" else "Fri"
        "SAT" -> if (isHindi) "शनि" else "Sat"
        else -> day
    }
    fun categoryLabel(cat: String, isHindi: Boolean): String = when (cat) {
        "EXAM" -> if (isHindi) "परीक्षा" else "Exam"
        "EVENT" -> if (isHindi) "कार्यक्रम" else "Event"
        "HOLIDAY" -> if (isHindi) "अवकाश" else "Holiday"
        "MEETING" -> if (isHindi) "मीटिंग" else "Meeting"
        "NOTICE" -> if (isHindi) "सूचना" else "Notice"
        else -> cat
    }
    fun attendanceLabel(status: String, isHindi: Boolean): String = when (status) {
        "PRESENT" -> if (isHindi) "उपस्थित" else "Present"
        "ABSENT" -> if (isHindi) "अनुपस्थित" else "Absent"
        "LATE" -> if (isHindi) "विलंब" else "Late"
        "LEAVE" -> if (isHindi) "अवकाश" else "Leave"
        else -> status
    }
}
