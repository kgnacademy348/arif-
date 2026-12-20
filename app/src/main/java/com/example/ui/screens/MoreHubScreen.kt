package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.L10n
import com.example.data.SchoolProfile
import com.example.data.SubModule
import com.example.ui.components.AcademyCard
import com.example.ui.theme.AcademyGold
import com.example.ui.theme.AcademyGoldContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.NavyMist
import com.example.ui.theme.RoyalNavy

@Composable
fun MoreHubScreen(
    profile: SchoolProfile,
    isHindi: Boolean,
    userEmail: String?,
    onOpenSubModule: (SubModule) -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = L10n.pick(isHindi, "Academy Suite", "अकादमी टूल्स"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            AcademyCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = RoyalNavy,
                borderColor = AcademyGold.copy(alpha = 0.6f),
                onClick = { onOpenSubModule(SubModule.PROFILE) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(54.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, AcademyGold)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_academy_crest),
                            contentDescription = "KGN ACADEMY Crest",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.schoolName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = profile.addressEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE3B75E)
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        item {
            MoreMenuRow(
                icon = Icons.Rounded.Assessment,
                iconBg = AcademyGoldContainer,
                iconTint = AcademyGold,
                title = L10n.pick(isHindi, "Result Management", "रिजल्ट प्रबंधन"),
                subtitle = L10n.pick(isHindi, "Subject marks, auto grades & marksheet PNG", "अंक, ऑटो ग्रेड और मार्कशीट शेयर करें"),
                onClick = { onOpenSubModule(SubModule.RESULTS) }
            )
        }
        item {
            MoreMenuRow(
                icon = Icons.Rounded.Badge,
                iconBg = Color(0xFFEDE9FE),
                iconTint = Color(0xFF6D28D9),
                title = L10n.pick(isHindi, "Student ID Cards", "छात्र आईडी कार्ड"),
                subtitle = L10n.pick(isHindi, "Generate & share official KGN ID cards", "आधिकारिक KGN आईडी कार्ड बनाएँ व भेजें"),
                onClick = { onOpenSubModule(SubModule.ID_CARD) }
            )
        }
        item {
            MoreMenuRow(
                icon = Icons.Rounded.AssignmentInd,
                iconBg = Color(0xFFFFEDD5),
                iconTint = Color(0xFFC2410C),
                title = L10n.pick(isHindi, "Exam Admit Cards", "परीक्षा एडमिट कार्ड"),
                subtitle = L10n.pick(isHindi, "Roll no, exam center & exam schedule table", "रोल नं., केंद्र व परीक्षा समय-सारिणी सहित"),
                onClick = { onOpenSubModule(SubModule.ADMIT_CARD) }
            )
        }
        item {
            MoreMenuRow(
                icon = Icons.Rounded.Schedule,
                iconBg = Color(0xFFE0F2FE),
                iconTint = Color(0xFF0369A1),
                title = L10n.pick(isHindi, "Class Timetable", "टाइम टेबल"),
                subtitle = L10n.pick(isHindi, "Monday–Saturday period & teacher schedule", "सोमवार–शनिवार पीरियड व शिक्षक समय-सारिणी"),
                onClick = { onOpenSubModule(SubModule.TIMETABLE) }
            )
        }
        item {
            MoreMenuRow(
                icon = Icons.Rounded.CalendarMonth,
                iconBg = CrimsonContainer,
                iconTint = CrimsonRed,
                title = L10n.pick(isHindi, "School Schedule & Exams", "स्कूल शेड्यूल व परीक्षाएँ"),
                subtitle = L10n.pick(isHindi, "Exams, holidays, PTM meetings & notices", "परीक्षा तिथियाँ, अवकाश, मीटिंग व सूचनाएँ"),
                onClick = { onOpenSubModule(SubModule.SCHEDULE) }
            )
        }
        item {
            MoreMenuRow(
                icon = Icons.Rounded.Settings,
                iconBg = NavyMist,
                iconTint = RoyalNavy,
                title = L10n.pick(isHindi, "School Profile & Settings", "स्कूल प्रोफ़ाइल व सेटिंग्स"),
                subtitle = L10n.pick(isHindi, "Edit address, session, phone & language", "पता, सत्र, मोबाइल नंबर व भाषा बदलें"),
                onClick = { onOpenSubModule(SubModule.PROFILE) }
            )
        }

        item {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    L10n.pick(isHindi, "Sign Out", "लॉग आउट"),
                    color = CrimsonRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    AcademyCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
