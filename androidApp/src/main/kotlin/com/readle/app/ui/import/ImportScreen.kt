package com.readle.app.ui.import

import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.readle.app.ui.theme.ReadleBackground
import com.readle.app.ui.theme.ReadlePrimary
import com.readle.app.ui.theme.ReadleSurface
import com.readle.app.ui.theme.ReadleTextPrimary
import com.readle.app.ui.theme.ReadleTextSecondary
import org.koin.androidx.compose.koinViewModel

/**
 * Get display name from Uri (works with Android ContentResolver).
 */
private fun Uri.getDisplayName(contentResolver: android.content.ContentResolver): String {
    var name = this.lastPathSegment ?: "import"
    
    // Try to get name from ContentResolver (more reliable)
    contentResolver.query(this, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            name = cursor.getString(nameIndex)
        }
    }
    
    // Ensure file has proper extension
    val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(
        contentResolver.getType(this) ?: ""
    )
    if (ext != null && !name.contains('.')) {
        name = "$name.$ext"
    }
    
    return name
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    onBack: () -> Unit,
    viewModel: ImportViewModel = koinViewModel(),
) {
    val importState by viewModel.importState.collectAsState()
    val context = LocalContext.current

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { uriData ->
            val contentResolver = context.contentResolver
            val displayName = uriData.getDisplayName(contentResolver)
            
            // Save to filesDir (persistent, not cleared with cache)
            val filesDir = context.filesDir
            val cacheFile = java.io.File(filesDir, displayName)
            
            try {
                contentResolver.openInputStream(uriData)?.use { input ->
                    cacheFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                
                if (cacheFile.exists() && cacheFile.length() > 0) {
                    viewModel.importFile(cacheFile.absolutePath)
                    Toast.makeText(context, "Импорт: ${cacheFile.name}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Ошибка: файл пустой", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            Box(modifier = Modifier.background(ReadleSurface)) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Импорт",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Text("‹", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                )
            }
        },
        containerColor = ReadleBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "📚",
                modifier = Modifier.size(80.dp),
                style = MaterialTheme.typography.displayLarge,
                color = ReadlePrimary.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Импорт комиксов",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ReadleTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Выберите CBR, CBZ или изображения для импорта в библиотеку",
                style = MaterialTheme.typography.bodyMedium,
                color = ReadleTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Import button
            Button(
                onClick = {
                    filePickerLauncher.launch("*/*")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("＋ Выбрать файл", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Supported formats
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ReadleSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Поддерживаемые форматы:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ReadleTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• CBZ / ZIP (сжатые изображения)\n• CBR (RAR архив)\n• PNG, JPG, JPEG, WEBP, BMP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReadleTextSecondary
                    )
                }
            }

            // Progress
            when (importState) {
                is ImportViewModel.ImportState.Idle -> {}
                is ImportViewModel.ImportState.InProgress -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = ReadlePrimary,
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Импорт...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ReadleTextSecondary
                    )
                }
                is ImportViewModel.ImportState.Complete -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "✅ Импортировано!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ReadlePrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Книга добавлена в библиотеку",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReadleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = {
                        viewModel.resetState()
                        onBack()
                    }) {
                        Text("Вернуться в библиотеку", color = ReadlePrimary)
                    }
                }
                is ImportViewModel.ImportState.Error -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "❌ Ошибка",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF5252)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = (importState as ImportViewModel.ImportState.Error).message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReadleTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = {
                        viewModel.resetState()
                    }) {
                        Text("Попробовать снова", color = ReadlePrimary)
                    }
                }
            }
        }
    }
}
