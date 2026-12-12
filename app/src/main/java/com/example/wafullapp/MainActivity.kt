package com.example.wafullapp

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.util.zip.InflaterInputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private val OfficialTeal = Color(0xFF075E54)
private val OfficialEmerald = Color(0xFF128C7E)
private val OfficialCanvas = Color(0xFFF4F7F6)
private val OfficialCard = Color(0xFFFFFFFF)
private val OfficialBorder = Color(0xFFE1E8E6)
private val OfficialInk = Color(0xFF111B21)
private val OfficialMuted = Color(0xFF54656F)

enum class AppRoute {
    HOME, STATUSES, IMAGES, VIDEOS, AUDIO, MESSAGES
}

data class ScanData(
    val statuses: List<File> = emptyList(),
    val images: List<File> = emptyList(),
    val videos: List<File> = emptyList(),
    val audio: List<File> = emptyList(),
    val databases: List<File> = emptyList()
)

data class MessageEntry(
    val sender: String,
    val body: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = lightColorScheme(
                primary = OfficialTeal,
                onPrimary = Color.White,
                secondary = OfficialEmerald,
                onSecondary = Color.White,
                background = OfficialCanvas,
                onBackground = OfficialInk,
                surface = OfficialCard,
                onSurface = OfficialInk
            )
            MaterialTheme(colorScheme = colors) {
                FullOfficialVaultScreen()
            }
        }
    }
}

private fun getSafeUri(context: Context, file: File): Uri =
    FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullOfficialVaultScreen() {
    val context = LocalContext.current
    var route by remember { mutableStateOf(AppRoute.HOME) }
    var previewFile by remember { mutableStateOf<File?>(null) }
    var previewIsVideo by remember { mutableStateOf(false) }

    var hasStoragePermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Environment.isExternalStorageManager()
            } else {
                true
            }
        )
    }
    var scanData by remember { mutableStateOf(ScanData()) }

    fun refreshData() {
        scanData = scanWhatsAppFiles()
    }

    LaunchedEffect(hasStoragePermission) {
        if (hasStoragePermission) {
            refreshData()
        }
    }

    previewFile?.let { activeFile ->
        Dialog(onDismissRequest = { previewFile = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeFile.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { previewFile = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق",
                                tint = Color.White
                            )
                        }
                    }
                    if (previewIsVideo) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(getSafeUri(ctx, activeFile))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = false
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {
                        AsyncImage(
                            model = activeFile,
                            contentDescription = activeFile.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(360.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = OfficialCanvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OfficialTeal,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Text(
                        text = when (route) {
                            AppRoute.HOME -> "خزينة واتساب الكاملة"
                            AppRoute.STATUSES -> "الحالات (${scanData.statuses.size})"
                            AppRoute.IMAGES -> "الصور (${scanData.images.size})"
                            AppRoute.VIDEOS -> "الفيديوهات (${scanData.videos.size})"
                            AppRoute.AUDIO -> "الصوتيات (${scanData.audio.size})"
                            AppRoute.MESSAGES -> "قاعدة الرسائل المشفرة (${scanData.databases.size})"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    if (route != AppRoute.HOME) {
                        IconButton(onClick = { route = AppRoute.HOME }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        hasStoragePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            Environment.isExternalStorageManager()
                        } else {
                            true
                        }
                        refreshData()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث المسح")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (!hasStoragePermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF4E5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "يلزم تفعيل إذن الوصول الكامل للملفات لسحب الحالات والصور والفيديوهات والصوتيات وقاعدة الرسائل المشفرة تلقائياً.",
                            color = OfficialInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = OfficialTeal)
                            ) {
                                Text("منح الإذن", color = Color.White)
                            }
                            OutlinedButton(onClick = {
                                hasStoragePermission = Environment.isExternalStorageManager()
                                refreshData()
                            }) {
                                Text("تحديث", color = OfficialInk)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            when (route) {
                AppRoute.HOME -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = OfficialCard,
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            OfficialSectionRow(
                                title = "الحالات",
                                subtitle = "صور وفيديوهات حالات واتساب (.Statuses)",
                                count = scanData.statuses.size,
                                icon = Icons.Default.AutoAwesomeMotion,
                                onClick = { route = AppRoute.STATUSES }
                            )
                            HorizontalDivider(color = OfficialBorder, thickness = 0.8.dp)
                            OfficialSectionRow(
                                title = "الصور",
                                subtitle = "عرض جميع صور واتساب داخل التطبيق مباشرة",
                                count = scanData.images.size,
                                icon = Icons.Default.Image,
                                onClick = { route = AppRoute.IMAGES }
                            )
                            HorizontalDivider(color = OfficialBorder, thickness = 0.8.dp)
                            OfficialSectionRow(
                                title = "الفيديوهات",
                                subtitle = "تشغيل فيديوهات واتساب داخل التطبيق مباشرة",
                                count = scanData.videos.size,
                                icon = Icons.Default.VideoLibrary,
                                onClick = { route = AppRoute.VIDEOS }
                            )
                            HorizontalDivider(color = OfficialBorder, thickness = 0.8.dp)
                            OfficialSectionRow(
                                title = "الصوتيات",
                                subtitle = "تشغيل الرسائل والمقاطع الصوتية داخل التطبيق",
                                count = scanData.audio.size,
                                icon = Icons.Default.AudioFile,
                                onClick = { route = AppRoute.AUDIO }
                            )
                            HorizontalDivider(color = OfficialBorder, thickness = 0.8.dp)
                            OfficialSectionRow(
                                title = "قاعدة الرسائل المشفرة",
                                subtitle = "فك التشفير بمفتاح 64 وعرض الرسائل",
                                count = scanData.databases.size,
                                icon = Icons.Default.Lock,
                                onClick = { route = AppRoute.MESSAGES }
                            )
                        }
                    }
                }

                AppRoute.STATUSES -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(scanData.statuses, key = { it.absolutePath }) { file ->
                            val isVideo = file.extension.lowercase() in setOf("mp4", "mkv", "3gp", "mov")
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        previewIsVideo = isVideo
                                        previewFile = file
                                    }
                            ) {
                                AsyncImage(
                                    model = file,
                                    contentDescription = file.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isVideo) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xCC075E54))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "فيديو حالة",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AppRoute.IMAGES -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(scanData.images, key = { it.absolutePath }) { file ->
                            AsyncImage(
                                model = file,
                                contentDescription = file.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        previewIsVideo = false
                                        previewFile = file
                                    }
                            )
                        }
                    }
                }

                AppRoute.VIDEOS -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(scanData.videos, key = { it.absolutePath }) { file ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = OfficialCard,
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        previewIsVideo = true
                                        previewFile = file
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VideoLibrary,
                                        contentDescription = null,
                                        tint = OfficialEmerald
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = file.name,
                                        color = OfficialInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "تشغيل الفيديو",
                                        tint = OfficialTeal
                                    )
                                }
                            }
                        }
                    }
                }

                AppRoute.AUDIO -> {
                    var playingPath by remember { mutableStateOf<String?>(null) }
                    val player = remember { MediaPlayer() }

                    DisposableEffect(Unit) {
                        onDispose {
                            player.release()
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(scanData.audio, key = { it.absolutePath }) { file ->
                            val isPlaying = playingPath == file.absolutePath
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = OfficialCard,
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = file.name,
                                        color = OfficialInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = {
                                        if (isPlaying) {
                                            player.stop()
                                            player.reset()
                                            playingPath = null
                                        } else {
                                            player.reset()
                                            player.setDataSource(file.absolutePath)
                                            player.setOnCompletionListener {
                                                playingPath = null
                                            }
                                            player.prepare()
                                            player.start()
                                            playingPath = file.absolutePath
                                        }
                                    }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                            contentDescription = "تشغيل أو إيقاف",
                                            tint = OfficialTeal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AppRoute.MESSAGES -> {
                    EncryptedMessagesScreen(dbFiles = scanData.databases)
                }
            }
        }
    }
}

@Composable
private fun OfficialSectionRow(
    title: String,
    subtitle: String,
    count: Int,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE7F3F1))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = OfficialTeal,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    color = OfficialInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(
                    text = subtitle,
                    color = OfficialMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = count.toString(),
            color = OfficialTeal,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun EncryptedMessagesScreen(dbFiles: List<File>) {
    var keyHex by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var entries by remember { mutableStateOf<List<MessageEntry>>(emptyList()) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = OfficialCard,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (dbFiles.isEmpty()) {
                            "لم يتم العثور على قاعدة بيانات مشفرة حالياً."
                        } else {
                            "القاعدة المكتشفة: ${dbFiles.first().name}"
                        },
                        color = OfficialInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = keyHex,
                        onValueChange = { input ->
                            keyHex = input.filter { it.isLetterOrDigit() }.take(64).lowercase()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Key, contentDescription = null, tint = OfficialTeal)
                        },
                        label = { Text("مفتاح فك التشفير (64 رمز Hex)") },
                        supportingText = { Text("${keyHex.length} / 64") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val target = dbFiles.firstOrNull()
                            if (target == null) {
                                statusMessage = "لا يوجد ملف قاعدة بيانات مشفرة لفك تشفيره."
                                return@Button
                            }
                            if (!keyHex.matches(Regex("^[0-9a-f]{64}$"))) {
                                statusMessage = "أدخل مفتاحاً صحيحاً مكوناً من 64 رمزاً سداسي عشر."
                                return@Button
                            }
                            val result = decryptAndReadMessages(target, keyHex)
                            statusMessage = result.first
                            entries = result.second
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OfficialTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("فك التشفير وعرض الرسائل", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    statusMessage?.let { note ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = note, color = OfficialMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        items(entries) { item ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = OfficialCard,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = item.sender,
                        color = OfficialTeal,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.body,
                        color = OfficialInk,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

private fun scanWhatsAppFiles(): ScanData {
    val root = Environment.getExternalStorageDirectory()
    val mediaRoots = listOf(
        File(root, "Android/media/com.whatsapp/WhatsApp/Media"),
        File(root, "WhatsApp/Media"),
        File(root, "Android/media/com.whatsapp.w4b/WhatsApp Business/Media"),
        File(root, "WhatsApp Business/Media")
    )
    val dbRoots = listOf(
        File(root, "Android/media/com.whatsapp/WhatsApp/Databases"),
        File(root, "WhatsApp/Databases"),
        File(root, "Android/media/com.whatsapp.w4b/WhatsApp Business/Databases"),
        File(root, "WhatsApp Business/Databases")
    )

    val statuses = mutableListOf<File>()
    val images = mutableListOf<File>()
    val videos = mutableListOf<File>()
    val audio = mutableListOf<File>()
    val databases = mutableListOf<File>()

    val imageExts = setOf("jpg", "jpeg", "png", "webp")
    val videoExts = setOf("mp4", "mkv", "3gp", "mov")
    val audioExts = setOf("opus", "ogg", "m4a", "mp3", "aac", "amr")

    fun scanMediaDir(dir: File, isStatusFolder: Boolean = false) {
        if (!dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            val childIsStatus = isStatusFolder || child.name.equals(".Statuses", ignoreCase = true)
            if (child.isDirectory) {
                scanMediaDir(child, childIsStatus)
            } else if (child.isFile) {
                val ext = child.extension.lowercase()
                if (childIsStatus && (ext in imageExts || ext in videoExts)) {
                    statuses.add(child)
                } else {
                    when (ext) {
                        in imageExts -> images.add(child)
                        in videoExts -> videos.add(child)
                        in audioExts -> audio.add(child)
                    }
                }
            }
        }
    }

    fun scanDbDir(dir: File) {
        if (!dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                scanDbDir(child)
            } else if (child.isFile) {
                val lowerName = child.name.lowercase()
                if (lowerName.startsWith("msgstore") &&
                    (lowerName.endsWith(".crypt14") || lowerName.endsWith(".crypt15"))
                ) {
                    databases.add(child)
                }
            }
        }
    }

    mediaRoots.forEach { scanMediaDir(it, false) }
    dbRoots.forEach { scanDbDir(it) }

    return ScanData(
        statuses = statuses.distinctBy { it.absolutePath },
        images = images.distinctBy { it.absolutePath },
        videos = videos.distinctBy { it.absolutePath },
        audio = audio.distinctBy { it.absolutePath },
        databases = databases.distinctBy { it.absolutePath }
    )
}

private fun hexToBytes(hex: String): ByteArray =
    ByteArray(hex.length / 2) { index ->
        hex.substring(index * 2, index * 2 + 2).toInt(16).toByte()
    }

private fun decryptAndReadMessages(dbFile: File, keyHex: String): Pair<String, List<MessageEntry>> {
    val raw = dbFile.readBytes()
    if (raw.size < 128) return "الملف صغير جداً ولا يمثل قاعدة بيانات مشفرة صالحة." to emptyList()

    val ivOffset = if (dbFile.name.lowercase().endsWith(".crypt15")) 16 else 67
    if (raw.size <= ivOffset + 16) return "تعذر قراءة IV من ترويسة الملف." to emptyList()

    val key = hexToBytes(keyHex)
    val iv = raw.copyOfRange(ivOffset, ivOffset + 16)
    val cipherText = raw.copyOfRange(ivOffset + 16, raw.size)

    return try {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        val decrypted = cipher.doFinal(cipherText)
        val sqliteBytes = try {
            InflaterInputStream(decrypted.inputStream()).readBytes()
        } catch (_: Exception) {
            decrypted
        }

        val outDb = File(dbFile.parentFile, "full_decrypted_msgstore.db")
        outDb.writeBytes(sqliteBytes)

        val list = extractMessages(outDb)
        "تم فك التشفير واستخراج ${list.size} رسالة." to list
    } catch (e: Exception) {
        "فشل فك التشفير: ${e.message ?: "مفتاح أو ملف غير صحيح"}" to emptyList()
    }
}

private fun extractMessages(dbFile: File): List<MessageEntry> {
    val result = mutableListOf<MessageEntry>()
    var db: SQLiteDatabase? = null
    try {
        db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        val queries = listOf(
            "SELECT key_remote_jid AS sender, data AS body FROM messages WHERE data IS NOT NULL AND length(trim(data)) > 0 ORDER BY timestamp DESC LIMIT 250",
            "SELECT COALESCE(j.raw_string, 'محادثة') AS sender, m.text_data AS body FROM message m LEFT JOIN chat c ON m.chat_row_id = c._id LEFT JOIN jid j ON c.jid_row_id = j._id WHERE m.text_data IS NOT NULL AND length(trim(m.text_data)) > 0 ORDER BY m.timestamp DESC LIMIT 250",
            "SELECT 'رسالة' AS sender, text_data AS body FROM message WHERE text_data IS NOT NULL AND length(trim(text_data)) > 0 LIMIT 250"
        )
        for (sql in queries) {
            try {
                db.rawQuery(sql, null).use { cursor ->
                    val senderCol = cursor.getColumnIndex("sender")
                    val bodyCol = cursor.getColumnIndex("body")
                    while (cursor.moveToNext()) {
                        val sender = if (senderCol >= 0) cursor.getString(senderCol) ?: "غير معروف" else "غير معروف"
                        val body = if (bodyCol >= 0) cursor.getString(bodyCol) ?: "" else ""
                        if (body.isNotBlank()) {
                            result.add(MessageEntry(sender = sender, body = body))
                        }
                    }
                }
                if (result.isNotEmpty()) break
            } catch (_: Exception) {
                // Try next schema query
            }
        }
    } catch (_: Exception) {
        // Database open failed
    } finally {
        db?.close()
    }
    return result
}
