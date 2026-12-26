package com.readle.app.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.readle.app.ui.theme.ReadleBackground
import com.readle.app.ui.theme.ReadlePrimary
import com.readle.app.ui.theme.ReadlePrimaryLight
import com.readle.app.ui.theme.ReadleSurface
import com.readle.app.ui.theme.ReadleSurfaceVariant
import com.readle.app.ui.theme.ReadleTextPrimary
import com.readle.app.ui.theme.ReadleTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
) {
    var yandexApiKey by remember { mutableStateOf("") }
    var useYandex by remember { mutableStateOf(false) }
    var useGemini by remember { mutableStateOf(false) }
    var offlineMode by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Box(modifier = Modifier.background(ReadleSurface)) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Настройки",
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
                .verticalScroll(rememberScrollState())
        ) {
            // AI Settings Section
            SectionHeader(
                icon = "🌐",
                title = "AI и перевод"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ReadleSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Yandex Translate
                    SettingItem(
                        icon = "🌍",
                        title = "Yandex Translate API",
                        description = "Бесплатный перевод текста (10M символов/мес)",
                        trailing = {
                            Switch(
                                checked = useYandex,
                                onCheckedChange = { useYandex = it }
                            )
                        }
                    )

                    AnimatedVisibility(
                        visible = useYandex,
                        enter = fadeIn(animationSpec = tween(200)),
                        exit = fadeOut(animationSpec = tween(200))
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        androidx.compose.material3.OutlinedTextField(
                            value = yandexApiKey,
                            onValueChange = { yandexApiKey = it },
                            label = { Text("API ключ") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = ReadleSurfaceVariant.copy(alpha = 0.5f)
                    )

                    // Gemini
                    SettingItem(
                        icon = "☁",
                        title = "Google Gemini Flash",
                        description = "Vision AI для перевода баблов (free tier)",
                        trailing = {
                            Switch(
                                checked = useGemini,
                                onCheckedChange = { useGemini = it }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Reading Settings
            SectionHeader(
                icon = "📖",
                title = "Чтение"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ReadleSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingItem(
                        icon = "📱",
                        title = "Автоматическое определение формата",
                        description = "Определять манга/комикс по названию",
                        trailing = {
                            Switch(
                                checked = true,
                                onCheckedChange = {}
                            )
                        }
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = ReadleSurfaceVariant.copy(alpha = 0.5f)
                    )

                    SettingItem(
                        icon = "📜",
                        title = "Сохранять прогресс",
                        description = "Автоматически сохранять последнюю страницу",
                        trailing = {
                            Switch(
                                checked = true,
                                onCheckedChange = {}
                            )
                        }
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = ReadleSurfaceVariant.copy(alpha = 0.5f)
                    )

                    SettingItem(
                        icon = "🔧",
                        title = "Режим экономии",
                        description = "Не загружать превью страниц заранее",
                        trailing = {
                            Switch(
                                checked = offlineMode,
                                onCheckedChange = { offlineMode = it }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Storage Settings
            SectionHeader(
                icon = "💾",
                title = "Хранилище"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ReadleSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingItem(
                        icon = "💾",
                        title = "Кэш переводов",
                        description = "Сохранять переводы для офлайн доступа",
                        trailing = {
                            Switch(
                                checked = true,
                                onCheckedChange = {}
                            )
                        }
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = ReadleSurfaceVariant.copy(alpha = 0.5f)
                    )

                    SettingItem(
                        icon = "⬇",
                        title = "Автоматическое скачивание",
                        description = "Кэшировать следующую страницу",
                        trailing = {
                            Switch(
                                checked = false,
                                onCheckedChange = {}
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // About Section
            SectionHeader(
                icon = "ℹ",
                title = "О приложении"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ReadleSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingItem(
                        icon = "ℹ",
                        title = "Версия",
                        description = "1.0.0 (сборка 1)"
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = ReadleSurfaceVariant.copy(alpha = 0.5f)
                    )

                    SettingItem(
                        icon = "💬",
                        title = "Отправить отзыв",
                        description = "Помочь улучшить приложение"
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = ReadleSurfaceVariant.copy(alpha = 0.5f)
                    )

                    SettingItem(
                        icon = "📤",
                        title = "Поделиться",
                        description = "Рассказать друзьям"
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionHeader(
    icon: String,
    title: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            modifier = Modifier.size(20.dp),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ReadleTextPrimary
        )
    }
}

@Composable
fun SettingItem(
    icon: String,
    title: String,
    description: String? = null,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ReadlePrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                modifier = Modifier.size(20.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = ReadleTextPrimary
            )
            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = ReadleTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        trailing()
    }
}
