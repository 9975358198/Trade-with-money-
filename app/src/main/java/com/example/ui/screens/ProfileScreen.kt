package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.BrandConstants
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.ProfileSaveState
import com.example.ui.components.BadgeTone
import com.example.ui.components.GoldCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTopBar
import com.example.ui.components.KeyValueRow
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusToneForWorkflow
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.BearCrimsonContainer
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SilverMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private fun localAvatarFile(context: Context, userId: String): File {
    val safeId = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
    return File(context.filesDir, "profile_avatar_$safeId.jpg")
}

private suspend fun savePickedAvatarLocally(
    context: Context,
    userId: String,
    sourceUri: Uri
): Result<File> = withContext(Dispatchers.IO) {
    runCatching {
        val target = localAvatarFile(context, userId)
        val input = context.contentResolver.openInputStream(sourceUri)
            ?: error("Unable to read selected image.")
        input.use { src ->
            target.outputStream().use { dst ->
                val copied = src.copyTo(dst)
                check(copied > 0L) { "Selected image was empty." }
            }
        }
        target
    }
}

@Composable
fun ProfileAvatar(
    userId: String,
    displayName: String,
    remotePhotoUrl: String,
    size: Dp = 64.dp,
    reloadToken: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localFile = remember(userId, reloadToken) {
        val f = localAvatarFile(context, userId)
        if (f.exists() && f.length() > 0L) f else null
    }
    val model: Any? = remember(localFile, remotePhotoUrl, reloadToken) {
        when {
            localFile != null -> ImageRequest.Builder(context)
                .data(localFile)
                .setParameter("v", localFile.lastModified(), memoryCacheKey = "${localFile.path}_${localFile.lastModified()}_$reloadToken")
                .crossfade(true)
                .build()
            remotePhotoUrl.startsWith("https://") -> ImageRequest.Builder(context)
                .data(remotePhotoUrl)
                .crossfade(true)
                .build()
            else -> null
        }
    }
    val initials = remember(displayName) {
        displayName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "TS" }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GoldContainer)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(GoldBright, GoldDeep, GoldPrimary)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleLarge.copy(
                color = GoldBright,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp
            )
        )
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "Profile photo for $displayName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
    }
}

@Composable
fun ProfileScreen(
    userId: String,
    authEmail: String,
    authDisplayName: String,
    authPhotoUrl: String,
    emailVerified: Boolean,
    profileState: UiState<UserProfile?>,
    saveState: ProfileSaveState,
    onSaveProfile: (String, String, String) -> Unit,
    onResetSaveState: () -> Unit,
    onRetryLoad: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val profile = (profileState as? UiState.Success)?.data
    val effectiveName = profile?.displayName?.ifBlank { authDisplayName } ?: authDisplayName.ifBlank { "Trader" }
    val effectiveEmail = profile?.email?.ifBlank { authEmail } ?: authEmail
    val effectivePhotoUrl = profile?.photoUrl?.ifBlank { authPhotoUrl } ?: authPhotoUrl

    var isEditing by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    var displayName by remember(userId, isEditing) { mutableStateOf(effectiveName) }
    var phone by remember(userId, isEditing) { mutableStateOf(profile?.phone.orEmpty()) }
    var country by remember(userId, isEditing) { mutableStateOf(profile?.country.orEmpty()) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var countryError by remember { mutableStateOf<String?>(null) }
    var photoMessage by remember { mutableStateOf<String?>(null) }
    var avatarReloadToken by remember { mutableIntStateOf(0) }
    var hasLocalAvatar by remember(userId, avatarReloadToken) {
        val f = localAvatarFile(context, userId)
        mutableStateOf(f.exists() && f.length() > 0L)
    }

    DisposableEffect(Unit) {
        onDispose { onResetSaveState() }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                savePickedAvatarLocally(context, userId, uri)
                    .onSuccess {
                        avatarReloadToken++
                        hasLocalAvatar = true
                        photoMessage = "Profile photo updated on this device."
                    }
                    .onFailure {
                        photoMessage = it.localizedMessage ?: "Could not load selected photo."
                    }
            }
        }
    }

    LaunchedEffect(saveState) {
        if (saveState is ProfileSaveState.Success) {
            isEditing = false
        }
    }

    fun validateAndSave() {
        val cleanName = displayName.trim()
        val cleanPhone = phone.trim()
        val cleanCountry = country.trim()

        nameError = when {
            cleanName.length < 2 -> "Enter at least 2 characters."
            cleanName.length > 80 -> "Name must be 80 characters or fewer."
            else -> null
        }

        val digits = cleanPhone.filter { it.isDigit() }
        phoneError = when {
            cleanPhone.isEmpty() -> null
            digits.length !in 7..15 || !cleanPhone.matches(Regex("^[+]?[0-9\\s\\-()]+$")) ->
                "Enter a valid phone number (7–15 digits)."
            else -> null
        }

        countryError = if (cleanCountry.length > 60) "Country must be 60 characters or fewer." else null

        if (nameError == null && phoneError == null && countryError == null) {
            onSaveProfile(cleanName, cleanPhone, cleanCountry)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "User Profile",
            subtitle = "Verified Account & Cloud Sync",
            onBack = onBack,
            trailing = {
                if (!isEditing && profileState is UiState.Success) {
                    IconButton(
                        onClick = {
                            onResetSaveState()
                            isEditing = true
                        },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit Profile", tint = GoldBright)
                    }
                } else if (isEditing) {
                    IconButton(
                        onClick = {
                            isEditing = false
                            nameError = null
                            phoneError = null
                            countryError = null
                            onResetSaveState()
                        },
                        modifier = Modifier.testTag("cancel_edit_profile_button")
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cancel Editing", tint = SilverMuted)
                    }
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Firestore load states
            if (profileState is UiState.Loading) {
                item {
                    GoldCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = GoldPrimary, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                            Text("Loading profile from Cloud Firestore...", style = MaterialTheme.typography.bodyMedium, color = SilverMuted)
                        }
                    }
                }
            } else if (profileState is UiState.Error) {
                item {
                    GoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = BearCrimson)
                                Text("Could not load cloud profile", style = MaterialTheme.typography.titleSmall, color = BearCrimson)
                            }
                            Text(profileState.message, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            GoldOutlinedButton(
                                text = "Retry Sync",
                                onClick = onRetryLoad,
                                icon = Icons.Outlined.Refresh,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "retry_profile_sync_button"
                            )
                        }
                    }
                }
            }

            // Hero Avatar + Name + Badges
            item {
                GoldCard(highlighted = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            ProfileAvatar(
                                userId = userId,
                                displayName = effectiveName,
                                remotePhotoUrl = effectivePhotoUrl,
                                size = 96.dp,
                                reloadToken = avatarReloadToken,
                                modifier = Modifier.padding(4.dp)
                            )
                            IconButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("change_profile_photo_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(GoldPrimary)
                                        .border(2.dp, ObsidianBlack, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.CameraAlt,
                                        contentDescription = "Change Profile Photo",
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(effectiveName, style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(effectiveEmail, style = MaterialTheme.typography.bodySmall, color = SilverMuted)

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                label = if (emailVerified) "GOOGLE VERIFIED" else "GOOGLE AUTH",
                                tone = if (emailVerified) BadgeTone.BULL else BadgeTone.GOLD
                            )
                            StatusBadge(
                                label = "KYC: ${profile?.kycStatus ?: "NOT_SUBMITTED"}",
                                tone = statusToneForWorkflow(profile?.kycStatus ?: "NOT_SUBMITTED")
                            )
                        }

                        if (hasLocalAvatar) {
                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(
                                onClick = {
                                    val f = localAvatarFile(context, userId)
                                    if (f.exists()) f.delete()
                                    hasLocalAvatar = false
                                    avatarReloadToken++
                                    photoMessage = "Reverted to Google account photo."
                                },
                                modifier = Modifier.testTag("reset_profile_photo_button")
                            ) {
                                Icon(Icons.Outlined.Restore, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Use Google Photo", color = GoldBright, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (photoMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(photoMessage!!, style = MaterialTheme.typography.bodySmall, color = GoldBright)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Gallery photos are stored locally on this device; Google profile photo syncs via Cloud Firestore.",
                            style = MaterialTheme.typography.labelSmall.copy(color = SilverMuted),
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Save feedback banner
            if (saveState is ProfileSaveState.Success) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BullEmeraldContainer)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = BullEmerald, modifier = Modifier.size(18.dp))
                        Text(saveState.message, style = MaterialTheme.typography.bodySmall, color = BullEmerald)
                    }
                }
            } else if (saveState is ProfileSaveState.Error) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BearCrimsonContainer)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = BearCrimson, modifier = Modifier.size(18.dp))
                        Text(saveState.message, style = MaterialTheme.typography.bodySmall, color = BearCrimson)
                    }
                }
            }

            // View Mode vs Edit Mode
            if (!isEditing) {
                item {
                    GoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Personal Information", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                TextButton(
                                    onClick = {
                                        onResetSaveState()
                                        isEditing = true
                                    }
                                ) {
                                    Text("Edit", color = GoldBright, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            ProfileDetailItem(Icons.Outlined.Person, "Full Name", effectiveName)
                            ProfileDetailItem(Icons.Outlined.Email, "Email Address (Read-only)", effectiveEmail)
                            ProfileDetailItem(
                                Icons.Outlined.Phone,
                                "Phone Number",
                                profile?.phone?.ifBlank { "Not added yet" } ?: "Not added yet"
                            )
                            ProfileDetailItem(
                                Icons.Outlined.Public,
                                "Country",
                                profile?.country?.ifBlank { "Not added yet" } ?: "Not added yet"
                            )
                            ProfileDetailItem(
                                Icons.Outlined.Badge,
                                "Account UID",
                                "${userId.take(10)}...${userId.takeLast(4)}"
                            )
                        }
                    }
                }
                item {
                    GoldPrimaryButton(
                        text = "Edit Profile",
                        onClick = {
                            onResetSaveState()
                            isEditing = true
                        },
                        icon = Icons.Outlined.Edit,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "edit_profile_primary_button"
                    )
                }
            } else {
                item {
                    GoldCard(highlighted = true) {
                        val isSaving = saveState is ProfileSaveState.Saving
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Edit Profile Details", style = MaterialTheme.typography.titleMedium, color = IvoryText)

                            OutlinedTextField(
                                value = displayName,
                                onValueChange = {
                                    displayName = it.take(80)
                                    nameError = null
                                },
                                label = { Text("Display Name *") },
                                isError = nameError != null,
                                supportingText = { if (nameError != null) Text(nameError!!, color = BearCrimson) },
                                singleLine = true,
                                enabled = !isSaving,
                                modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                                colors = outlinedGoldColors()
                            )

                            OutlinedTextField(
                                value = effectiveEmail,
                                onValueChange = {},
                                label = { Text("Verified Google Email (locked)") },
                                readOnly = true,
                                enabled = false,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = outlinedGoldColors()
                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = {
                                    phone = it.take(25)
                                    phoneError = null
                                },
                                label = { Text("Phone Number (e.g. +91 9876543210)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                isError = phoneError != null,
                                supportingText = { if (phoneError != null) Text(phoneError!!, color = BearCrimson) },
                                singleLine = true,
                                enabled = !isSaving,
                                modifier = Modifier.fillMaxWidth().testTag("profile_phone_input"),
                                colors = outlinedGoldColors()
                            )

                            OutlinedTextField(
                                value = country,
                                onValueChange = {
                                    country = it.take(60)
                                    countryError = null
                                },
                                label = { Text("Country") },
                                isError = countryError != null,
                                supportingText = { if (countryError != null) Text(countryError!!, color = BearCrimson) },
                                singleLine = true,
                                enabled = !isSaving,
                                modifier = Modifier.fillMaxWidth().testTag("profile_country_input"),
                                colors = outlinedGoldColors()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GoldOutlinedButton(
                                    text = "Cancel",
                                    enabled = !isSaving,
                                    onClick = {
                                        isEditing = false
                                        nameError = null
                                        phoneError = null
                                        countryError = null
                                        onResetSaveState()
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "cancel_profile_button"
                                )
                                GoldPrimaryButton(
                                    text = if (isSaving) "Saving..." else "Save Changes",
                                    enabled = !isSaving,
                                    onClick = ::validateAndSave,
                                    modifier = Modifier.weight(1f),
                                    testTag = "save_profile_button"
                                )
                            }
                            if (isSaving) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(color = GoldPrimary, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                    Text("Saving securely to Cloud Firestore...", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Account Balances & Security card
            item {
                GoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Security, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Text("Account Summary & Security", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        KeyValueRow("Auth Provider", "Firebase Auth (Google)")
                        KeyValueRow("Verified Real Balance", "₹${BrandConstants.formatInr(profile?.realBalanceInr ?: 0.0)}")
                        KeyValueRow(
                            "Virtual Paper Cash",
                            BrandConstants.formatUsd(profile?.paperCashUsd ?: BrandConstants.INITIAL_PAPER_CASH_USD),
                            GoldBright
                        )
                    }
                }
            }

            // Sign Out button
            item {
                GoldOutlinedButton(
                    text = "Sign Out",
                    onClick = { showSignOutConfirm = true },
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_signout_button"
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = GraphiteCard,
            title = { Text("Sign Out?", color = IvoryText) },
            text = {
                Text(
                    "You will be signed out of Trade with Sudarshan. Your profile, watchlist, paper trades, and requests remain safely saved in Cloud Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    },
                    modifier = Modifier.testTag("confirm_signout_button")
                ) {
                    Text("Sign Out", color = BearCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Cancel", color = SilverMuted)
                }
            }
        )
    }
}

@Composable
private fun ProfileDetailItem(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SilverMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        }
    }
}
