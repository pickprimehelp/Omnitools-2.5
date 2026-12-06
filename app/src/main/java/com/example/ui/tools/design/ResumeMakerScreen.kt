package com.example.ui.tools.design

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WatermarkExportBar
import com.example.util.ImageExportUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResumeMakerScreen(
    isBiodataMode: Boolean = false,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fullName by remember(isBiodataMode) {
        mutableStateOf(if (isBiodataMode) "Aarav Sharma" else "Aarav Verma")
    }
    var jobTitle by remember(isBiodataMode) {
        mutableStateOf(if (isBiodataMode) "Software Engineer • Age 26 • 5'10\"" else "Senior Android & UI Developer")
    }
    var email by remember { mutableStateOf("aarav.verma@email.com") }
    var phone by remember { mutableStateOf("+91 98765 43210") }
    var location by remember { mutableStateOf("Bengaluru, India") }
    var website by remember(isBiodataMode) {
        mutableStateOf(if (isBiodataMode) "DOB: 14 Aug 1999" else "linkedin.com/in/aarav")
    }
    var summary by remember(isBiodataMode) {
        mutableStateOf(
            if (isBiodataMode) {
                "Well-educated, family-oriented professional working in an MNC in Bengaluru. Looking for an understanding and supportive partner."
            } else {
                "Results-driven professional with 4+ years of experience building scalable mobile apps, clean UI architectures, and high-converting user journeys."
            }
        )
    }

    var selectedTemplate by remember { mutableStateOf(ResumeTemplate.EXECUTIVE_NAVY) }
    var showPhoto by remember { mutableStateOf(true) }
    var photoStyle by remember { mutableStateOf(ResumePhotoStyle.CIRCLE) }
    var profilePhoto by remember { mutableStateOf<Bitmap?>(null) }
    var hasWatermark by remember { mutableStateOf(true) }

    val experiences = remember(isBiodataMode) {
        mutableStateListOf(
            if (isBiodataMode) {
                ResumeExperience(
                    1L,
                    "Father: Rajesh Sharma (Govt. Officer)",
                    "Mother: Sunita Sharma (Homemaker)",
                    "1 Brother, 1 Sister",
                    "Hometown: Jaipur, Rajasthan • Caste / Gotra: Optional"
                )
            } else {
                ResumeExperience(
                    1L,
                    "Lead Android Developer",
                    "TechNova Solutions Pvt. Ltd.",
                    "2023 – Present",
                    "• Built Jetpack Compose apps serving 500K+ monthly active users.\n• Improved app launch speed by 38% and integrated AdMob & billing."
                )
            }
        )
    }

    val educations = remember {
        mutableStateListOf(
            ResumeEducation(
                1L,
                "B.Tech in Computer Science",
                "National Institute of Technology",
                "2018 – 2022",
                "CGPA: 8.7 / 10"
            )
        )
    }

    val skills = remember(isBiodataMode) {
        mutableStateListOf<String>().apply {
            if (isBiodataMode) {
                addAll(listOf("Travel", "Reading", "Fitness", "Music", "Photography"))
            } else {
                addAll(listOf("Kotlin", "Jetpack Compose", "Android SDK", "Firebase", "REST APIs", "Git"))
            }
        }
    }
    var newSkillInput by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf("English, Hindi") }
    var certifications by remember(isBiodataMode) {
        mutableStateOf(
            if (isBiodataMode) {
                "Residential Address: Sector 14, Malviya Nagar, Jaipur\nContact Person: Rajesh Sharma (+91 98765 00000)"
            } else {
                "• Google Associate Android Developer Certified\n• Built OmniTools Productivity Suite (100+ Offline Utilities)"
            }
        )
    }

    var newRole by remember { mutableStateOf("") }
    var newCompany by remember { mutableStateOf("") }
    var newPeriod by remember { mutableStateOf("") }
    var newExpDetails by remember { mutableStateOf("") }

    var newDegree by remember { mutableStateOf("") }
    var newInstitute by remember { mutableStateOf("") }
    var newGradYear by remember { mutableStateOf("") }
    var newScore by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.onSuccess { decoded ->
                    if (decoded != null) {
                        withContext(Dispatchers.Main) {
                            profilePhoto = decoded
                            showPhoto = true
                        }
                    }
                }
            }
        }
    }

    val resumeData = remember(
        fullName, jobTitle, email, phone, location, website, summary,
        skills.toList(), languages, certifications,
        experiences.toList(), educations.toList(),
        showPhoto, photoStyle, profilePhoto, selectedTemplate, isBiodataMode
    ) {
        ResumeData(
            fullName = fullName,
            jobTitle = jobTitle,
            email = email,
            phone = phone,
            location = location,
            website = website,
            summary = summary,
            skills = skills.toList(),
            languages = languages,
            certifications = certifications,
            experiences = experiences.toList(),
            educations = educations.toList(),
            showPhoto = showPhoto,
            photoStyle = photoStyle,
            profilePhoto = profilePhoto,
            template = selectedTemplate,
            isBiodataMode = isBiodataMode
        )
    }

    val previewBitmap = remember(resumeData, hasWatermark) {
        ResumeRenderer.renderResumeBitmap(resumeData, includeWatermark = hasWatermark)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBiodataMode) "Bio-Data Maker Pro" else "Pro Resume Builder",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Photo Upload, Templates & Print-Ready A4 PDF",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("resume_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live A4 Preview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Live A4 Preview", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                selectedTemplate.title,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "Live Resume A4 Preview",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1240f / 1754f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                        )
                    }
                }
            }

            // Template Picker
            item {
                Text("Select Layout Template", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ResumeTemplate.entries) { tpl ->
                        FilterChip(
                            selected = selectedTemplate == tpl,
                            onClick = { selectedTemplate = tpl },
                            label = { Text(tpl.title, fontSize = 12.sp) },
                            modifier = Modifier.testTag("resume_tpl_${tpl.name.lowercase()}")
                        )
                    }
                }
            }

            // Dedicated Profile Photo Field Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Profile Photo (Optional)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Show on PDF", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(checked = showPhoto, onCheckedChange = { showPhoto = it })
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(if (photoStyle == ResumePhotoStyle.CIRCLE) CircleShape else RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("resume_photo_picker_box"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profilePhoto != null) {
                                    Image(
                                        bitmap = profilePhoto!!.asImageBitmap(),
                                        contentDescription = "Selected Profile Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "Add Photo",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_add_photo_button")
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (profilePhoto == null) "Upload Photo" else "Change Photo", fontSize = 12.5.sp)
                                }
                                if (profilePhoto != null) {
                                    TextButton(
                                        onClick = { profilePhoto = null },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Remove Photo", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResumePhotoStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = photoStyle == style,
                                    onClick = { photoStyle = style },
                                    label = { Text(style.label, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // Personal Details
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Personal & Contact Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("resume_name_input")
                        )
                        OutlinedTextField(
                            value = jobTitle,
                            onValueChange = { jobTitle = it },
                            label = { Text(if (isBiodataMode) "Occupation, Age & Height" else "Job Title / Headline") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = location,
                                onValueChange = { location = it },
                                label = { Text("City, Country") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = website,
                                onValueChange = { website = it },
                                label = { Text(if (isBiodataMode) "DOB / Birth Time" else "LinkedIn / Portfolio") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = summary,
                            onValueChange = { summary = it },
                            label = { Text(if (isBiodataMode) "About Yourself" else "Career Summary / Objective") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Experience / Family Details
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            if (isBiodataMode) "Family & Career Entries" else "Work Experience",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        experiences.forEach { exp ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(exp.role, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${exp.company} • ${exp.period}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { experiences.remove(exp) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = newRole,
                            onValueChange = { newRole = it },
                            label = { Text(if (isBiodataMode) "Heading (e.g. Father / Sibling)" else "Job Role") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newCompany,
                                onValueChange = { newCompany = it },
                                label = { Text(if (isBiodataMode) "Name & Occupation" else "Company") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newPeriod,
                                onValueChange = { newPeriod = it },
                                label = { Text(if (isBiodataMode) "Relation / Status" else "Years (e.g. 2022-25)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = newExpDetails,
                            onValueChange = { newExpDetails = it },
                            label = { Text("Key Achievements / Notes") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = {
                                if (newRole.isNotBlank()) {
                                    experiences.add(
                                        ResumeExperience(
                                            id = System.currentTimeMillis(),
                                            role = newRole.trim(),
                                            company = newCompany.trim(),
                                            period = newPeriod.trim(),
                                            details = newExpDetails.trim()
                                        )
                                    )
                                    newRole = ""
                                    newCompany = ""
                                    newPeriod = ""
                                    newExpDetails = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Entry")
                        }
                    }
                }
            }

            // Education Section
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Education", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        educations.forEach { edu ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(edu.degree, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${edu.institute} • ${edu.year}", fontSize = 11.5.sp)
                                    }
                                    IconButton(onClick = { educations.remove(edu) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = newDegree,
                            onValueChange = { newDegree = it },
                            label = { Text("Degree / Qualification") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newInstitute,
                            onValueChange = { newInstitute = it },
                            label = { Text("College / University") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newGradYear,
                                onValueChange = { newGradYear = it },
                                label = { Text("Year") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newScore,
                                onValueChange = { newScore = it },
                                label = { Text("CGPA / %") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (newDegree.isNotBlank()) {
                                    educations.add(
                                        ResumeEducation(
                                            id = System.currentTimeMillis(),
                                            degree = newDegree.trim(),
                                            institute = newInstitute.trim(),
                                            year = newGradYear.trim(),
                                            score = newScore.trim()
                                        )
                                    )
                                    newDegree = ""
                                    newInstitute = ""
                                    newGradYear = ""
                                    newScore = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Education")
                        }
                    }
                }
            }

            // Skills, Languages, Projects
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isBiodataMode) "Hobbies & Interests" else "Skills, Languages & Projects", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            skills.forEach { skill ->
                                InputChip(
                                    selected = true,
                                    onClick = { skills.remove(skill) },
                                    label = { Text(skill, fontSize = 11.5.sp) },
                                    trailingIcon = {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newSkillInput,
                                onValueChange = { newSkillInput = it },
                                label = { Text("Add Skill / Hobby") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val s = newSkillInput.trim()
                                    if (s.isNotEmpty() && !skills.contains(s)) {
                                        skills.add(s)
                                        newSkillInput = ""
                                    }
                                },
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Add")
                            }
                        }
                        OutlinedTextField(
                            value = languages,
                            onValueChange = { languages = it },
                            label = { Text("Languages Known") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = certifications,
                            onValueChange = { certifications = it },
                            label = { Text(if (isBiodataMode) "Address & Contact Details" else "Projects & Certifications") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Export HD Image + A4 PDF with Watermark & Rewarded Unlock
            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    onExportSave = { includeWm ->
                        scope.launch {
                            val bmp = withContext(Dispatchers.Default) {
                                ResumeRenderer.renderResumeBitmap(resumeData, includeWatermark = includeWm)
                            }
                            ImageExportUtils.saveBitmapToGallery(context, bmp, "OmniTools_Resume")
                        }
                    },
                    onExportShare = { includeWm ->
                        scope.launch {
                            val pdfFile = withContext(Dispatchers.IO) {
                                val bmp = ResumeRenderer.renderResumeBitmap(resumeData, includeWatermark = includeWm)
                                ResumeRenderer.exportResumePdf(context, bmp)
                            }
                            if (pdfFile != null) {
                                ImageExportUtils.sharePdfFile(context, pdfFile, "Share A4 Resume PDF")
                            } else {
                                Toast.makeText(context, "PDF creation failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    saveLabel = "Save HD PNG",
                    shareLabel = "Share A4 PDF",
                    saveTestTag = "resume_save_png_button",
                    shareTestTag = "resume_share_pdf_button"
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val pdfFile = withContext(Dispatchers.IO) {
                                val bmp = ResumeRenderer.renderResumeBitmap(resumeData, includeWatermark = hasWatermark)
                                ResumeRenderer.exportResumePdf(context, bmp)
                            }
                            if (pdfFile != null) {
                                ImageExportUtils.openPdfFile(context, pdfFile)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_open_pdf_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open / Print A4 PDF Viewer", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
