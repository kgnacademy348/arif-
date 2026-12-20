package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.data.AttendanceRecord
import com.example.data.ResultRecord
import com.example.data.ScheduleEvent
import com.example.data.SchoolProfile
import com.example.data.Student
import com.example.data.TimetableEntry
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademyViewModel(
    private val repository: AcademyRepository,
    val currentUserId: String
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<SchoolProfile?>> =
        repository.observeProfile(currentUserId).asUiState("schoolProfile")

    val studentsState: StateFlow<UiState<List<Student>>> =
        repository.observeStudents(currentUserId)
            .map { list -> list.sortedWith(compareBy({ it.className }, { it.rollNo }, { it.name })) }
            .asUiState("students")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeAttendance(currentUserId).asUiState("attendance")

    val resultsState: StateFlow<UiState<List<ResultRecord>>> =
        repository.observeResults(currentUserId)
            .map { list -> list.sortedWith(compareBy({ it.examName }, { it.className }, { it.rollNo }, { it.subject })) }
            .asUiState("results")

    val timetableState: StateFlow<UiState<List<TimetableEntry>>> =
        repository.observeTimetable(currentUserId)
            .map { list -> list.sortedWith(compareBy({ it.className }, { it.dayOfWeek }, { it.periodNo })) }
            .asUiState("timetable")

    val schedulesState: StateFlow<UiState<List<ScheduleEvent>>> =
        repository.observeSchedules(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .asUiState("schedules")

    private fun runMutation(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val res = block()
            if (res.isSuccess) {
                if (successMsg.isNotBlank()) _toastMessage.tryEmit(successMsg)
            } else {
                val err = res.exceptionOrNull()?.localizedMessage ?: "Operation failed. Please retry."
                _toastMessage.tryEmit(err)
            }
        }
    }

    fun toggleLanguage(currentLang: String, hasExistingProfile: Boolean) {
        val next = if (currentLang == "HI") "EN" else "HI"
        runMutation("") { repository.setLanguage(next, hasExistingProfile) }
    }

    fun saveSchoolProfile(profile: SchoolProfile, isExisting: Boolean, msg: String = "School profile saved") {
        runMutation(msg) { repository.saveSchoolProfile(profile, isExisting) }
    }

    fun saveStudent(student: Student, isEdit: Boolean) {
        runMutation(if (isEdit) "Student updated" else "Student admitted") {
            repository.saveStudent(student)
        }
    }

    fun deleteStudent(studentId: String) {
        runMutation("Student removed") { repository.deleteStudent(studentId) }
    }

    fun markAttendance(dateKey: String, student: Student, status: String, alreadyExists: Boolean) {
        runMutation("") { repository.setAttendance(dateKey, student, status, alreadyExists) }
    }

    fun markAllPresent(dateKey: String, students: List<Student>, existingMap: Map<String, AttendanceRecord>) {
        viewModelScope.launch {
            var failCount = 0
            for (student in students) {
                val exists = existingMap.containsKey(student.id)
                val res = repository.setAttendance(dateKey, student, "PRESENT", exists)
                if (res.isFailure) failCount++
            }
            if (failCount == 0) {
                _toastMessage.tryEmit("All marked Present")
            } else {
                _toastMessage.tryEmit("Saved with $failCount errors")
            }
        }
    }

    fun saveResult(result: ResultRecord, isEdit: Boolean) {
        runMutation(if (isEdit) "Result updated" else "Marks saved") {
            repository.saveResult(result)
        }
    }

    fun deleteResult(resultId: String) {
        runMutation("Result deleted") { repository.deleteResult(resultId) }
    }

    fun saveTimetableEntry(entry: TimetableEntry, isEdit: Boolean) {
        runMutation(if (isEdit) "Period updated" else "Period added") {
            repository.saveTimetableEntry(entry)
        }
    }

    fun deleteTimetableEntry(entryId: String) {
        runMutation("Period deleted") { repository.deleteTimetableEntry(entryId) }
    }

    fun saveScheduleEvent(event: ScheduleEvent, isEdit: Boolean) {
        runMutation(if (isEdit) "Schedule updated" else "Event added") {
            repository.saveScheduleEvent(event)
        }
    }

    fun deleteScheduleEvent(scheduleId: String) {
        runMutation("Event removed") { repository.deleteScheduleEvent(scheduleId) }
    }

    private companion object {
        const val TAG = "AcademyVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
