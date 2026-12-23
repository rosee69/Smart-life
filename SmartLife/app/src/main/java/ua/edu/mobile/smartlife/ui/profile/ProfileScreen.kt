package ua.edu.mobile.smartlife.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import java.io.File
import ua.edu.mobile.smartlife.data.preferences.UserSettings

private val AccentColor = androidx.compose.ui.graphics.Color(0xFFF600BE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userSettings: UserSettings,
    profileState: ProfileUiState,
    onUserNameChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onWaterGoalChange: (Int) -> Unit,
    onPhotoSelected: (Uri) -> Unit,
    onPhotoDeleted: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    var userName by remember { mutableStateOf(userSettings.userName) }
    var savedUserName by remember {
        mutableStateOf(userSettings.userName)
    }
    var isEditingName by remember {
        mutableStateOf(false)
    }
    var waterGoal by remember {
        mutableFloatStateOf(userSettings.dailyWaterGoal.toFloat())
    }
    var selectedTheme by remember { mutableStateOf(userSettings.theme) }
    var showPhotoSheet by remember { mutableStateOf(false) }
    var pendingCameraLaunch by remember { mutableStateOf(false) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(userSettings) {
        userName = userSettings.userName
        waterGoal = userSettings.dailyWaterGoal.toFloat()
        selectedTheme = userSettings.theme
        savedUserName = userSettings.userName
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let(onPhotoSelected)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(onPhotoSelected)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingCameraLaunch = true
        }
    }

    LaunchedEffect(pendingCameraLaunch) {
        if (pendingCameraLaunch) {
            try {
                val cameraDirectory = File(context.cacheDir, "camera")
                if (!cameraDirectory.exists()) {
                    cameraDirectory.mkdirs()
                }

                val photoFile = File(
                    cameraDirectory,
                    "profile_${System.currentTimeMillis()}.jpg"
                )

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )

                cameraUri = uri
                showPhotoSheet = false
                takePictureLauncher.launch(uri)
            } catch (exception: Exception) {
                exception.printStackTrace()
            } finally {
                pendingCameraLaunch = false
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Налаштування") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Особистий профіль та фотографія
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Особистий профіль",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Аватар користувача
                    Box(
                        modifier = Modifier.size(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Кругле фото або стандартна іконка
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .clickable { showPhotoSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (userSettings.photoPath != null) {
                                AsyncImage(
                                    model = File(userSettings.photoPath),
                                    contentDescription = "Фото профілю",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Surface(
                                    modifier = Modifier.fillMaxSize(),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Фото відсутнє",
                                            modifier = Modifier.size(64.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Кнопка зміни фото
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 4.dp, y = 4.dp)
                                .size(36.dp),
                            shape = CircleShape,
                            color = AccentColor
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = "Змінити фото",
                                    tint = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Натисніть, щоб змінити фотографію",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    when {
                        profileState.isLoading -> {
                            CircularProgressIndicator()
                        }

                        profileState.user != null -> {
                            val user = profileState.user

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${user.firstName} ${user.lastName}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                HorizontalDivider()

                                Text(
                                    text = "Дані акаунта",
                                    fontWeight = FontWeight.Bold
                                )

                                Text("ID: ${user.id}")
                                Text("Username: @${user.username}")

                                user.gender?.let {
                                    Text("Стать: $it")
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = profileState.errorMessage ?: "Дані користувача недоступні.",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    if (isEditingName) {
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { userName = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Ваше ім'я") },
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    userName = savedUserName
                                    isEditingName = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Скасувати")
                            }

                            Button(
                                onClick = {
                                    val newName = userName.trim()
                                    if (newName.isNotBlank()) {
                                        onUserNameChange(newName)
                                        savedUserName = newName
                                        userName = newName
                                        isEditingName = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentColor
                                )
                            ) {
                                Text("Зберегти")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                isEditingName = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Змінити ім'я")
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Тема оформлення",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    listOf(
                        "SYSTEM" to "Як у системі",
                        "LIGHT" to "Світла",
                        "DARK" to "Темна"
                    ).forEach { (theme, title) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTheme == theme,
                                onClick = {
                                    selectedTheme = theme
                                    onThemeChange(theme)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = AccentColor
                                )
                            )
                            Text(title)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Денна норма води",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Денна ціль води: ${
                            "%.2f".format(waterGoal / 1000f)
                        } л",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AccentColor,
                        fontWeight = FontWeight.Bold
                    )

                    Slider(
                        value = waterGoal,
                        onValueChange = { waterGoal = it },
                        valueRange = 1000f..5000f,
                        steps = 15,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentColor,
                            activeTrackColor = AccentColor,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "1.00 л",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "5.00 л",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = {
                            onWaterGoalChange(waterGoal.toInt())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentColor
                        )
                    ) {
                        Text("Зберегти норму води")
                    }
                }
            }

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentColor
                )
            ) {
                Text("Вийти з акаунта")
            }
        }
    }

    if (showPhotoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Фотографія профілю",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                ListItem(
                    headlineContent = { Text("Зробити фото") },
                    leadingContent = {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        showPhotoSheet = false

                        val permissionGranted =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED

                        if (permissionGranted) {
                            pendingCameraLaunch = true
                        } else {
                            cameraPermissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    }
                )

                ListItem(
                    headlineContent = { Text("Вибрати з галереї") },
                    leadingContent = {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        showPhotoSheet = false
                        galleryLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                )

                if (userSettings.photoPath != null) {
                    ListItem(
                        headlineContent = {
                            Text(
                                "Видалити фото",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingContent = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        modifier = Modifier.clickable {
                            showPhotoSheet = false
                            onPhotoDeleted()
                        }
                    )
                }
            }
        }
    }
}