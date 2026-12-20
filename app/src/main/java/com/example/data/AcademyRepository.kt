package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "User must be signed in with Google before accessing KGN ACADEMY data."
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private inline fun <reified T> observeCollection(
        collectionName: String,
        userId: String
    ): Flow<List<T>> = flow {
        val path = "users/$userId/$collectionName"
        emitAll(
            userDoc(userId).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        T::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProfile(userId: String): Flow<SchoolProfile?> = flow {
        val path = "users/$userId/schoolProfile/main"
        emitAll(
            userDoc(userId).collection("schoolProfile").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            SchoolProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeStudents(userId: String): Flow<List<Student>> =
        observeCollection("students", userId)

    fun observeAttendance(userId: String): Flow<List<AttendanceRecord>> =
        observeCollection("attendance", userId)

    fun observeResults(userId: String): Flow<List<ResultRecord>> =
        observeCollection("results", userId)

    fun observeTimetable(userId: String): Flow<List<TimetableEntry>> =
        observeCollection("timetable", userId)

    fun observeSchedules(userId: String): Flow<List<ScheduleEvent>> =
        observeCollection("schedules", userId)

    suspend fun saveSchoolProfile(profile: SchoolProfile, isExisting: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/schoolProfile/main"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("schoolProfile").document("main")
            docPath = ref.path
            val baseMap = mutableMapOf<String, Any>(
                "schoolName" to profile.schoolName.trim().ifEmpty { DEFAULT_SCHOOL_NAME }.take(100),
                "schoolNameHi" to profile.schoolNameHi.trim().take(120),
                "addressEn" to profile.addressEn.trim().ifEmpty { DEFAULT_ADDRESS_EN }.take(250),
                "addressHi" to profile.addressHi.trim().take(300),
                "phone" to profile.phone.trim().take(30),
                "email" to profile.email.trim().take(100),
                "principalName" to profile.principalName.trim().take(100),
                "session" to profile.session.trim().ifEmpty { DEFAULT_SESSION }.take(30),
                "affiliationNote" to profile.affiliationNote.trim().take(120),
                "preferredLang" to if (profile.preferredLang == "HI") "HI" else "EN",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isExisting) {
                ref.update(baseMap).await()
            } else {
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                ref.set(baseMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setLanguage(lang: String, hasExistingProfile: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/schoolProfile/main"
        return try {
            val uid = requireUserId()
            val safeLang = if (lang == "HI") "HI" else "EN"
            val ref = userDoc(uid).collection("schoolProfile").document("main")
            docPath = ref.path
            if (hasExistingProfile) {
                ref.update(
                    mapOf(
                        "preferredLang" to safeLang,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "schoolName" to DEFAULT_SCHOOL_NAME,
                        "schoolNameHi" to DEFAULT_SCHOOL_NAME_HI,
                        "addressEn" to DEFAULT_ADDRESS_EN,
                        "addressHi" to DEFAULT_ADDRESS_HI,
                        "principalName" to "Principal, KGN ACADEMY",
                        "session" to DEFAULT_SESSION,
                        "affiliationNote" to "Ramgarh, Jharkhand",
                        "preferredLang" to safeLang,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveStudent(student: Student): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
        return try {
            val uid = requireUserId()
            val name = student.name.trim().take(100)
            val admissionNo = student.admissionNo.trim().take(30)
            val fatherName = student.fatherName.trim().take(100)
            require(name.isNotEmpty() && admissionNo.isNotEmpty() && fatherName.isNotEmpty()) {
                "Name, admission number, and father's name are required."
            }
            val safeRoll = student.rollNo.coerceIn(1L, 999L)
            val safeFee = student.monthlyFee.coerceIn(0L, 100000L)
            val safeStatus = if (student.status == "INACTIVE") "INACTIVE" else "ACTIVE"
            val isUpdate = student.id.isNotBlank()
            val ref = if (isUpdate) {
                userDoc(uid).collection("students").document(student.id)
            } else {
                userDoc(uid).collection("students").document()
            }
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "admissionNo" to admissionNo,
                "name" to name,
                "fatherName" to fatherName,
                "className" to student.className.trim().ifEmpty { "Class 1" }.take(20),
                "section" to student.section.trim().ifEmpty { "A" }.take(10),
                "rollNo" to safeRoll,
                "phone" to student.phone.trim().take(20),
                "address" to student.address.trim().take(200),
                "dob" to student.dob.trim().take(20),
                "bloodGroup" to student.bloodGroup.trim().take(10),
                "monthlyFee" to safeFee,
                "examRollNo" to student.examRollNo.trim().take(30),
                "examCenter" to student.examCenter.trim().ifEmpty { DEFAULT_EXAM_CENTER }.take(120),
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (student.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(studentId: String): Result<Unit> =
        deleteDocument("students", studentId)

    suspend fun setAttendance(
        dateKey: String,
        student: Student,
        status: String,
        alreadyExists: Boolean,
        note: String = ""
    ): Result<Unit> {
        val safeDate = dateKey.replace(Regex("[^a-zA-Z0-9\\-]"), "").take(20)
        val safeStatus = if (status in ATTENDANCE_STATUSES) status else "PRESENT"
        val docId = "${safeDate}_${student.id}".replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(120)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("attendance").document(docId)
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "studentName" to student.name.trim().take(100),
                "className" to student.className.trim().take(20),
                "rollNo" to student.rollNo.coerceIn(1L, 999L),
                "status" to safeStatus,
                "note" to note.trim().take(150),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (alreadyExists) {
                ref.update(payload).await()
            } else {
                payload["dateKey"] = safeDate
                payload["studentId"] = student.id
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (alreadyExists) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveResult(result: ResultRecord): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/results"
        return try {
            val uid = requireUserId()
            require(result.studentId.isNotBlank() && result.subject.isNotBlank() && result.examName.isNotBlank()) {
                "Student, exam name, and subject are required."
            }
            val safeMax = result.maxMarks.coerceIn(1L, 1000L)
            val safeMarks = result.marksObtained.coerceIn(0L, safeMax)
            val grade = computeGrade(safeMarks, safeMax)
            val isUpdate = result.id.isNotBlank()
            val ref = if (isUpdate) {
                userDoc(uid).collection("results").document(result.id)
            } else {
                userDoc(uid).collection("results").document()
            }
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "studentName" to result.studentName.trim().take(100),
                "className" to result.className.trim().take(20),
                "rollNo" to result.rollNo.coerceIn(1L, 999L),
                "examName" to result.examName.trim().take(60),
                "subject" to result.subject.trim().take(50),
                "marksObtained" to safeMarks,
                "maxMarks" to safeMax,
                "grade" to grade,
                "remarks" to result.remarks.trim().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(payload).await()
            } else {
                payload["studentId"] = result.studentId.trim().take(128)
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (result.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteResult(resultId: String): Result<Unit> =
        deleteDocument("results", resultId)

    suspend fun saveTimetableEntry(entry: TimetableEntry): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/timetable"
        return try {
            val uid = requireUserId()
            require(entry.subject.isNotBlank() && entry.teacherName.isNotBlank()) {
                "Subject and teacher name are required."
            }
            val isUpdate = entry.id.isNotBlank()
            val ref = if (isUpdate) {
                userDoc(uid).collection("timetable").document(entry.id)
            } else {
                userDoc(uid).collection("timetable").document()
            }
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "className" to entry.className.trim().ifEmpty { "Class 1" }.take(20),
                "dayOfWeek" to if (entry.dayOfWeek in DAYS_OF_WEEK) entry.dayOfWeek else "MON",
                "periodNo" to entry.periodNo.coerceIn(1L, 12L),
                "startTime" to entry.startTime.trim().ifEmpty { "08:30 AM" }.take(20),
                "endTime" to entry.endTime.trim().ifEmpty { "09:15 AM" }.take(20),
                "subject" to entry.subject.trim().take(60),
                "teacherName" to entry.teacherName.trim().take(80),
                "room" to entry.room.trim().take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (entry.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTimetableEntry(entryId: String): Result<Unit> =
        deleteDocument("timetable", entryId)

    suspend fun saveScheduleEvent(event: ScheduleEvent): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/schedules"
        return try {
            val uid = requireUserId()
            require(event.title.isNotBlank() && event.dateLabel.isNotBlank()) {
                "Title and date are required."
            }
            val isUpdate = event.id.isNotBlank()
            val ref = if (isUpdate) {
                userDoc(uid).collection("schedules").document(event.id)
            } else {
                userDoc(uid).collection("schedules").document()
            }
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "title" to event.title.trim().take(120),
                "category" to if (event.category in SCHEDULE_CATEGORIES) event.category else "NOTICE",
                "dateLabel" to event.dateLabel.trim().take(40),
                "timeLabel" to event.timeLabel.trim().take(40),
                "targetClass" to event.targetClass.trim().ifEmpty { "All Classes" }.take(40),
                "description" to event.description.trim().take(400),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (event.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteScheduleEvent(scheduleId: String): Result<Unit> =
        deleteDocument("schedules", scheduleId)

    private suspend fun deleteDocument(collection: String, docId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank()) { "Document ID cannot be blank" }
            val ref = userDoc(uid).collection(collection).document(docId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
