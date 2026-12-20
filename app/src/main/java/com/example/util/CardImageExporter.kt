package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.ResultRecord
import com.example.data.ScheduleEvent
import com.example.data.SchoolProfile
import com.example.data.Student
import java.io.File
import java.io.FileOutputStream

private const val NAVY = 0xFF102A43.toInt()
private const val GOLD = 0xFFC9922C.toInt()
private const val GOLD_SOFT = 0xFFFBF1DA.toInt()
private const val IVORY = 0xFFF9F7F2.toInt()
private const val SLATE = 0xFF486581.toInt()
private const val BORDER = 0xFFE2DDD1.toInt()
private const val EMERALD = 0xFF0F766E.toInt()
private const val CRIMSON = 0xFFB42318.toInt()

object CardImageExporter {

    private fun shareBitmap(context: Context, bitmap: Bitmap, filename: String, subject: String) {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val file = File(dir, "$filename.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    private fun drawCrest(context: Context, canvas: Canvas, dest: RectF) {
        val crest = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_academy_crest)
        } catch (_: Exception) {
            null
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawOval(dest, bgPaint)
        if (crest != null) {
            val inset = RectF(dest.left + 6f, dest.top + 6f, dest.right - 6f, dest.bottom - 6f)
            canvas.drawBitmap(crest, null, inset, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }
    }

    private fun drawDecorativeQr(canvas: Canvas, left: Float, top: Float, size: Float, seed: Int) {
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val rect = RectF(left, top, left + size, top + size)
        canvas.drawRoundRect(rect, 8f, 8f, framePaint)
        canvas.drawRoundRect(rect, 8f, 8f, borderPaint)

        val cells = 11
        val pad = 10f
        val cellSize = (size - pad * 2f) / cells
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY }
        var state = seed * 1103515245 + 12345
        for (r in 0 until cells) {
            for (c in 0 until cells) {
                val corner = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                val borderCorner = corner && (r == 0 || r == 2 || r == cells - 1 || r == cells - 3 || c == 0 || c == 2 || c == cells - 1 || c == cells - 3 || (r == 1 && c == 1) || (r == 1 && c == cells - 2) || (r == cells - 2 && c == 1))
                state = state * 1664525 + 1013904223
                val filled = if (corner) borderCorner else ((state ushr 16) and 1) == 0
                if (filled) {
                    val x = left + pad + c * cellSize
                    val y = top + pad + r * cellSize
                    canvas.drawRect(x + 1f, y + 1f, x + cellSize - 1f, y + cellSize - 1f, cellPaint)
                }
            }
        }
    }

    fun shareIdCard(context: Context, profile: SchoolProfile, student: Student) {
        val width = 1050
        val height = 660
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 32f, 32f, p)

        // Header Banner
        p.color = NAVY
        canvas.drawRect(0f, 0f, width.toFloat(), 175f, p)
        p.color = GOLD
        canvas.drawRect(0f, 175f, width.toFloat(), 187f, p)

        drawCrest(context, canvas, RectF(40f, 30f, 155f, 145f))

        // School Name & Address
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textSize = 44f
        canvas.drawText(profile.schoolName.uppercase(), 180f, 78f, p)

        p.color = 0xFFE3B75E.toInt()
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        p.textSize = 20f
        canvas.drawText("SESSION ${profile.session}  •  STUDENT IDENTITY CARD", 180f, 112f, p)

        p.color = 0xFFD9E2EC.toInt()
        p.textSize = 18f
        canvas.drawText(profile.addressEn.take(72), 180f, 144f, p)

        // Avatar Initials Box
        val avRect = RectF(48f, 225f, 250f, 455f)
        p.color = IVORY
        canvas.drawRoundRect(avRect, 20f, 20f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = GOLD
        canvas.drawRoundRect(avRect, 20f, 20f, p)
        p.style = Paint.Style.FILL

        val initials = student.name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "ST" }
        p.color = NAVY
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textSize = 72f
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(initials, avRect.centerX(), avRect.centerY() + 26f, p)
        p.textAlign = Paint.Align.LEFT

        // Student Details
        p.color = NAVY
        p.textSize = 38f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(student.name, 290f, 265f, p)

        val rows = listOf(
            "Admission No" to student.admissionNo,
            "Father's Name" to student.fatherName,
            "Class & Section" to "${student.className} - ${student.section}   |   Roll: ${student.rollNo}",
            "Date of Birth" to student.dob.ifBlank { "—" },
            "Blood Group" to student.bloodGroup.ifBlank { "—" },
            "Contact" to student.phone.ifBlank { profile.phone.ifBlank { "—" } },
            "Address" to student.address.ifBlank { "Ramgarh, Jharkhand" }.take(40)
        )
        var y = 315f
        for ((label, value) in rows) {
            p.color = SLATE
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            p.textSize = 21f
            canvas.drawText("$label:", 290f, y, p)
            p.color = NAVY
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(value, 470f, y, p)
            y += 40f
        }

        // Decorative QR & Principal signature
        drawDecorativeQr(canvas, 845f, 225f, 155f, student.admissionNo.hashCode())

        p.color = NAVY
        p.strokeWidth = 2f
        canvas.drawLine(810f, 520f, 1000f, 520f, p)
        p.textAlign = Paint.Align.CENTER
        p.textSize = 19f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Principal", 905f, 548f, p)
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        p.textSize = 16f
        p.color = SLATE
        canvas.drawText(profile.schoolName, 905f, 570f, p)
        p.textAlign = Paint.Align.LEFT

        // Footer bar
        p.color = GOLD_SOFT
        canvas.drawRect(0f, 600f, width.toFloat(), height.toFloat(), p)
        p.color = NAVY
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ID: ${student.admissionNo}", 48f, 636f, p)
        p.textAlign = Paint.Align.RIGHT
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Valid for Session ${profile.session}  •  If found, please return to ${profile.schoolName}", width - 48f, 636f, p)

        shareBitmap(
            context,
            bitmap,
            "kgn_id_${student.admissionNo.replace(Regex("[^a-zA-Z0-9]"), "_")}",
            "${profile.schoolName} ID Card - ${student.name}"
        )
    }

    fun shareAdmitCard(
        context: Context,
        profile: SchoolProfile,
        student: Student,
        examTitle: String,
        examSchedules: List<ScheduleEvent>
    ) {
        val width = 1080
        val rowCount = examSchedules.size.coerceAtLeast(1)
        val height = 820 + rowCount * 58
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), p)

        // Outer Frame
        p.style = Paint.Style.STROKE
        p.strokeWidth = 6f
        p.color = NAVY
        canvas.drawRect(22f, 22f, width - 22f, height - 22f, p)
        p.strokeWidth = 2f
        p.color = GOLD
        canvas.drawRect(32f, 32f, width - 32f, height - 32f, p)
        p.style = Paint.Style.FILL

        // Header
        p.color = NAVY
        canvas.drawRect(34f, 34f, width - 34f, 210f, p)
        drawCrest(context, canvas, RectF(64f, 58f, 184f, 178f))

        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textSize = 48f
        canvas.drawText(profile.schoolName.uppercase(), width / 2f + 40f, 102f, p)

        p.textSize = 21f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        p.color = 0xFFD9E2EC.toInt()
        canvas.drawText(profile.addressEn.take(70), width / 2f + 40f, 138f, p)

        p.color = 0xFFE3B75E.toInt()
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textSize = 24f
        canvas.drawText("EXAMINATION ADMIT CARD  •  $examTitle", width / 2f + 40f, 180f, p)
        p.textAlign = Paint.Align.LEFT

        // Info Grid
        val infoRows = listOf(
            "Student Name" to student.name,
            "Father's Name" to student.fatherName,
            "Class & Section" to "${student.className} - ${student.section}",
            "Class Roll No" to student.rollNo.toString(),
            "Admission No" to student.admissionNo,
            "Exam Roll No" to student.examRollNo.ifBlank { "KGN-${student.admissionNo}" },
            "Session" to profile.session,
            "Exam Center" to student.examCenter.ifBlank { profile.schoolName + ", Ramgarh" }
        )
        var y = 270f
        for (i in infoRows.indices step 2) {
            val left = infoRows[i]
            p.color = SLATE
            p.textSize = 20f
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(left.first, 64f, y, p)
            p.color = NAVY
            p.textSize = 24f
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(left.second, 64f, y + 30f, p)

            if (i + 1 < infoRows.size) {
                val right = infoRows[i + 1]
                p.color = SLATE
                p.textSize = 20f
                p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(right.first, 560f, y, p)
                p.color = NAVY
                p.textSize = 24f
                p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(right.second.take(32), 560f, y + 30f, p)
            }
            y += 72f
        }

        // Exam Schedule Table
        y += 20f
        p.color = NAVY
        canvas.drawRect(60f, y, width - 60f, y + 52f, p)
        p.color = Color.WHITE
        p.textSize = 21f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Exam / Subject", 80f, y + 34f, p)
        canvas.drawText("Date", 500f, y + 34f, p)
        canvas.drawText("Timing", 730f, y + 34f, p)
        y += 52f

        if (examSchedules.isEmpty()) {
            p.color = IVORY
            canvas.drawRect(60f, y, width - 60f, y + 58f, p)
            p.color = SLATE
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("No exam dates scheduled yet. Add EXAM items in Schedule.", 80f, y + 37f, p)
            y += 58f
        } else {
            examSchedules.forEachIndexed { idx, ev ->
                p.color = if (idx % 2 == 0) IVORY else Color.WHITE
                canvas.drawRect(60f, y, width - 60f, y + 58f, p)
                p.color = BORDER
                p.strokeWidth = 1.5f
                canvas.drawLine(60f, y + 58f, width - 60f, y + 58f, p)
                p.color = NAVY
                p.textSize = 21f
                p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(ev.title.take(28), 80f, y + 37f, p)
                p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(ev.dateLabel.take(18), 500f, y + 37f, p)
                canvas.drawText(ev.timeLabel.ifBlank { "As notified" }.take(22), 730f, y + 37f, p)
                y += 58f
            }
        }

        // Instructions
        y += 40f
        p.color = NAVY
        p.textSize = 20f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Important Instructions:", 64f, y, p)
        p.color = SLATE
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("1. Carry this Admit Card daily inside the examination hall.", 64f, y + 30f, p)
        canvas.drawText("2. Report at the exam center 20 minutes prior to the scheduled start time.", 64f, y + 56f, p)
        canvas.drawText("3. Electronic gadgets and unfair means are strictly prohibited.", 64f, y + 82f, p)

        // Signatures
        val sigY = height - 85f
        p.color = NAVY
        p.strokeWidth = 2f
        canvas.drawLine(80f, sigY - 25f, 340f, sigY - 25f, p)
        canvas.drawLine(width - 340f, sigY - 25f, width - 80f, sigY - 25f, p)
        p.textSize = 20f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        canvas.drawText("Controller of Exams", 210f, sigY + 6f, p)
        canvas.drawText("Principal", width - 210f, sigY + 6f, p)

        shareBitmap(
            context,
            bitmap,
            "kgn_admit_${student.admissionNo.replace(Regex("[^a-zA-Z0-9]"), "_")}",
            "${profile.schoolName} Admit Card - ${student.name}"
        )
    }

    fun shareMarksheet(
        context: Context,
        profile: SchoolProfile,
        studentName: String,
        className: String,
        rollNo: Long,
        examName: String,
        records: List<ResultRecord>
    ) {
        val width = 1040
        val height = 620 + records.size * 56
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), p)

        p.color = NAVY
        canvas.drawRect(0f, 0f, width.toFloat(), 178f, p)
        p.color = GOLD
        canvas.drawRect(0f, 178f, width.toFloat(), 188f, p)
        drawCrest(context, canvas, RectF(44f, 34f, 152f, 142f))

        p.color = Color.WHITE
        p.textSize = 42f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(profile.schoolName.uppercase(), 178f, 82f, p)
        p.color = 0xFFD9E2EC.toInt()
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(profile.addressEn.take(70), 178f, 114f, p)
        p.color = 0xFFE3B75E.toInt()
        p.textSize = 22f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PROGRESS REPORT CARD  •  $examName", 178f, 148f, p)

        p.color = NAVY
        p.textSize = 26f
        canvas.drawText("Name: $studentName", 56f, 240f, p)
        p.textSize = 22f
        p.color = SLATE
        canvas.drawText("Class: $className   |   Roll No: $rollNo   |   Session: ${profile.session}", 56f, 276f, p)

        var y = 315f
        p.color = NAVY
        canvas.drawRect(50f, y, width - 50f, y + 50f, p)
        p.color = Color.WHITE
        p.textSize = 21f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Subject", 72f, y + 33f, p)
        canvas.drawText("Obtained", 540f, y + 33f, p)
        canvas.drawText("Max", 720f, y + 33f, p)
        canvas.drawText("Grade", 860f, y + 33f, p)
        y += 50f

        var totalObt = 0L
        var totalMax = 0L
        records.forEachIndexed { idx, r ->
            totalObt += r.marksObtained
            totalMax += r.maxMarks
            p.color = if (idx % 2 == 0) IVORY else Color.WHITE
            canvas.drawRect(50f, y, width - 50f, y + 54f, p)
            p.color = NAVY
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(r.subject, 72f, y + 34f, p)
            canvas.drawText(r.marksObtained.toString(), 560f, y + 34f, p)
            canvas.drawText(r.maxMarks.toString(), 728f, y + 34f, p)
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            p.color = if (r.grade == "F") CRIMSON else EMERALD
            canvas.drawText(r.grade, 872f, y + 34f, p)
            y += 54f
        }

        val pct = if (totalMax > 0L) (totalObt * 100.0 / totalMax) else 0.0
        val passed = pct >= 33.0 && records.none { it.grade == "F" }

        y += 30f
        p.color = GOLD_SOFT
        canvas.drawRoundRect(RectF(50f, y, width - 50f, y + 86f), 16f, 16f, p)
        p.color = NAVY
        p.textSize = 24f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Total: $totalObt / $totalMax   (${String.format("%.1f", pct)}%)", 76f, y + 52f, p)
        p.textAlign = Paint.Align.RIGHT
        p.color = if (passed) EMERALD else CRIMSON
        canvas.drawText(if (passed) "RESULT: PASSED" else "RESULT: NEEDS IMPROVEMENT", width - 76f, y + 52f, p)
        p.textAlign = Paint.Align.LEFT

        p.color = SLATE
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Class Teacher", 80f, height - 42f, p)
        p.textAlign = Paint.Align.RIGHT
        canvas.drawText("Principal  •  ${profile.schoolName}", width - 80f, height - 42f, p)

        shareBitmap(
            context,
            bitmap,
            "kgn_result_${studentName.replace(Regex("[^a-zA-Z0-9]"), "_")}",
            "${profile.schoolName} Result - $studentName"
        )
    }
}
