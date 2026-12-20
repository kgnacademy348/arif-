package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.L10n
import com.example.data.SchoolProfile
import com.example.ui.theme.AcademyGold
import com.example.ui.theme.CrimsonRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolProfileScreen(
    profile: SchoolProfile,
    hasExistingProfile: Boolean,
    isHindi: Boolean,
    onBack: () -> Unit,
    onSave: (SchoolProfile, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var schoolName by remember(profile) { mutableStateOf(profile.schoolName) }
    var schoolNameHi by remember(profile) { mutableStateOf(profile.schoolNameHi) }
    var addressEn by remember(profile) { mutableStateOf(profile.addressEn) }
    var addressHi by remember(profile) { mutableStateOf(profile.addressHi) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var principalName by remember(profile) { mutableStateOf(profile.principalName) }
    var session by remember(profile) { mutableStateOf(profile.session) }
    var preferredLang by remember(profile) { mutableStateOf(profile.preferredLang) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(L10n.pick(isHindi, "School Profile", "स्कूल प्रोफ़ाइल"), fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(2.dp, AcademyGold)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_academy_crest),
                        contentDescription = "KGN ACADEMY Crest",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .clip(CircleShape)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(profile.schoolName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Session ${profile.session}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("School Name (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = schoolNameHi, onValueChange = { schoolNameHi = it }, label = { Text("स्कूल का नाम (हिंदी)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addressEn, onValueChange = { addressEn = it }, label = { Text("Address (English)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addressHi, onValueChange = { addressHi = it }, label = { Text("पता (हिंदी)") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = session, onValueChange = { session = it }, label = { Text("Session") }, singleLine = true, modifier = Modifier.weight(0.8f))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("School Phone") }, singleLine = true, modifier = Modifier.weight(1.2f))
            }
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("School Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = principalName, onValueChange = { principalName = it }, label = { Text("Principal Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            SimpleDropdownField(
                label = L10n.pick(isHindi, "Preferred Language", "भाषा चुनें"),
                value = preferredLang,
                options = listOf("EN", "HI"),
                onSelect = { preferredLang = it },
                labelMapper = { if (it == "HI") "हिंदी (Hindi)" else "English" },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            schoolName = schoolName,
                            schoolNameHi = schoolNameHi,
                            addressEn = addressEn,
                            addressHi = addressHi,
                            phone = phone,
                            email = email,
                            principalName = principalName,
                            session = session,
                            preferredLang = preferredLang
                        ),
                        hasExistingProfile
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button")
            ) {
                Text(L10n.pick(isHindi, "Save School Profile", "प्रोफ़ाइल सहेजें"), fontWeight = FontWeight.Bold)
            }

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
                Text(L10n.pick(isHindi, "Sign Out", "लॉग आउट"), color = CrimsonRed, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
