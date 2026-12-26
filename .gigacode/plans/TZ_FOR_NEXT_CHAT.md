# Readle — Android читалка комиксов/манги. Полное ТЗ для следующего чата

## Проект

**Readle** — нативная Android-читалка комиксов, манги, manhwa с AI-фичами. Clean Architecture, Jetpack Compose, Kotlin.

**Метод чистой комнаты:** ComicFlip (декомпилированный WebView-приложение) — только reference для UX/логики. Весь код пишется С НУЗА, без копирования.

**Технологии:**
- Kotlin 2.5.0, AGP 9.3.1, Compose Multiplatform 1.13.0
- Material3, Navigation Compose 2.8.0-alpha10
- Koin 4.0.0 (DI), Coil 3.0.4 (images), Ktor 3.0.3 (HTTP)
- KSP — **ВРЕМЕННО ОТКЛЮЧЁН** (конфликт версий с Kotlin 2.5.0)
- Min SDK 29, Target SDK 37

---

## ЧТО СДЕЛАНО (Phase 1-2.5)

### 1. UI Shell (Phase 1 — существующее)

**Пакет:** `com.readle.app`

**Theme:** Material3 dark (purple/amber palette)
- `ui/theme/Color.kt` — цвета: ReadlePrimary (#6750A4), ReadleSurface (#1C1B1F), ReadleBackground (#141214) и т.д.
- `ui/theme/Theme.kt` — ReadleTheme composable
- `ui/theme/Type.kt` — ReadleTypography

**Navigation:**
- `ui/navigation/Screen.kt` — sealed class: Library, Reader, Import, Settings, Details
- `ui/navigation/AppNavigation.kt` — NavHost с 5 экранами

**Экраны (UI есть, данные подключены частично):**

| Экран | Статус | Файлы |
|-------|--------|-------|
| **Library** | ✅ ПОДКЛЮЧЁН к ViewModel | `LibraryScreen.kt` + `LibraryViewModel.kt` |
| **Reader** | ❌ Placeholder (без данных) | `ReaderScreen.kt` + `ReaderViewModel.kt` |
| **Import** | ✅ ПОЛНОСТЬЮ РАБОЧИЙ | `ImportScreen.kt` + `ImportViewModel.kt` |
| **Settings** | ✅ ПОДКЛЮЧЁН к ViewModel | `SettingsScreen.kt` + `SettingsViewModel.kt` |
| **Details** | ❌ ПУСТОЙ (TODO) | Route есть, composable пуст |

**MainActivity.kt** — точка входа, инициализация Koin.
**App.kt** — делегирует навигацию.

### 2. Domain Models

**Пакет:** `domain/model/`

**Существующие (Phase 1):**
```kotlin
// ComicBook.kt — полная модель с ComicInfo.xml полями
data class ComicBook(
    val id: String, val title: String, val filePath: String,
    val format: ArchiveFormat, val coverPath: String?, val pageCount: Int,
    val series: String?, val volume: Int?, val issue: String?,
    val characters: List<String>, val synopsis: String?, val tags: List<String>,
    val publisher: String?, val year: Int?, val writer: String?,
    val genre: String?, val originalTitle: String?,
    val lastReadAt: Long?, val progress: ReadingProgress?,
    val createdAt: Long, val updatedAt: Long, val isFavorite: Boolean,
    val fileSize: Long, val checksum: String,
    val cfKind: String?, val cfWebtoon: Boolean, val cfDirection: Boolean?,
    val cfProvenance: Map<String, String>,
) {
    val isManga: Boolean get() = cfKind == "manga" || cfDirection == true
    val isWebtoon: Boolean get() = cfWebtoon
    val readPercentage: Float get() = progress?.readPercentage ?: 0f
}

enum class ArchiveFormat { CBZ, CBR, ZIP, IMAGE, PDF, UNKNOWN }

// ReadingProgress.kt
data class ReadingProgress(
    val bookId: String, val currentPage: Int, val totalPages: Int,
    val readPercentage: Float, val lastReadAt: Long, val totalReadTimeMs: Long,
) { val state: ReadingState get() = /* UNREAD/READING/DONE */ }

enum class ReaderMode { SINGLE, SPREAD, SCROLL, PANEL, BUBBLE, ZOOM }
```

**Новые (Phase 2):**
```kotlin
// Panel.kt
data class Panel(val index: Int, val x: Float, val y: Float, val width: Float, val height: Float)

// Bubble.kt
data class Bubble(
    val panelIndex: Int, val bubbleIndex: Int,
    val x: Float, val y: Float, val width: Float, val height: Float,
    val order: Int, val text: String?, val translation: String?,
    val manual: Boolean, val source: String,
)

// Bookmark.kt
data class Bookmark(val id: String, val bookId: String, val pageIndex: Int, val note: String?, val createdAt: Long)

// Translation.kt
data class Translation(val sourceText: String, val targetLanguage: String, val translatedText: String, val createdAt: Long)
```

### 3. Repository Interfaces

**Пакет:** `domain/repository/`

```kotlin
// ComicRepository.kt — CRUD для книг, прогресс, избранное
interface ComicRepository {
    suspend fun getBook(id: String): ComicBook?
    fun getAllBooks(): Flow<List<ComicBook>>
    fun searchBooks(query: String): Flow<List<ComicBook>>
    fun getFavorites(): Flow<List<ComicBook>>
    suspend fun saveBook(book: ComicBook)
    suspend fun deleteBook(id: String)
    suspend fun toggleFavorite(id: String)
    suspend fun updateProgress(progress: ReadingProgress)
    fun getProgress(bookId: String): Flow<ReadingProgress?>
}

// ArchiveRepository.kt — работа с архивами
interface ArchiveRepository {
    suspend fun getPageBytes(bookId: String, pageIndex: Int): ByteArray?
    suspend fun getCoverBytes(bookId: String): ByteArray?
    suspend fun getPageCount(bookId: String): Int
    suspend fun extractBook(filePath: String, cacheDir: File): String
    suspend fun deleteExtractedBook(bookId: String)
}

// TranslationRepository.kt — переводы с кэшированием
interface TranslationRepository {
    suspend fun getCachedBubbleTranslation(bubbleKey: String): Translation?
    suspend fun cacheBubbleTranslation(bubbleKey: String, translation: Translation)
    suspend fun translateBubble(imageBytes: ByteArray, context: Map<String, String>, bubbleKey: String): Translation
    suspend fun bulkTranslate(bubbles: List<Bubble>, bookId: String, pageIndex: Int): List<Bubble>
}

// BookmarkRepository.kt — закладки
interface BookmarkRepository {
    fun getBookmarks(bookId: String): Flow<List<Bookmark>>
    suspend fun insertBookmark(bookmark: Bookmark)
    suspend fun deleteBookmark(bookmark: Bookmark)
}
```

### 4. Data Layer (InMemory для MVP)

**Пакет:** `di/`

**InMemoryComicRepository** — в-memory хранилище на MutableStateFlow.
- Все CRUD операции работают
- Flow из Room заменены на StateFlow
- Есть helper методы `addBook()`, `clear()`

**InMemoryBookmarkRepository** — аналогично.

**InMemoryTranslationRepository** — кэш в memory map.
- `translateBubble()` возвращает placeholder "[Перевод (TODO: API)]"

### 5. Archive Parsing

**Пакет:** `archive/`

**ZipArchiveReader.kt** — полный CBZ/ZIP reader:
- `listPages()` — natural order sorting (1.png, 2.png, 10.png)
- `getPageBytes()` — извлечение по индексу
- `getComicInfoXml()` — парсинг ComicInfo.xml
- `getCoverPage()` — первая страница как обложка
- Natural order comparator (числа vs строки)

**CbrArchiveReader.kt** — ЗАГЛУШКА (RAR не работает):
- Все методы возвращают empty/null
- Причина: commons-compress не поддерживает RAR без junrar
- TODO: добавить `com.github.junrar:junrar:7.0.6`

**ComicInfoXmlParser.kt** — парсит ComicRack XML:
- Извлекает: Title, Series, Number, StoryArc, Characters, Publisher, Year, Volume, Genre, Summary, Writer
- Определяет cf_kind (manga/comic/manhwa/webtoon)
- Определяет cf_direction (RTL для манги)

### 6. Analysis (Bubble/Panel Detection)

**Пакет:** `analysis/`

**ConnectedComponents.kt** — flood-fill алгоритм:
- 8-neighborhood для тёмных пикселей
- 8-neighborhood для светлых пикселей
- `isDark()` — luminance: `(r*77 + g*150 + b*29) >> 8`
- `isLight()` — аналогично для светлых

**BubbleDetector.kt** — детекция баблов:
- Pipeline: dark glyphs → union-find baseline grouping → text lines → balloon groups → enclosing contours
- Normalized coordinates (0-1)
- Sorting: LTR или RTL (manga mode)
- `detectBubbles(image: Bitmap, mangaMode: Boolean): List<Bubble>`

**PanelDetector.kt** — детекция панелей:
- Gutter detection (light horizontal/vertical strips)
- Dark border detection
- Fallback: single full-page panel
- `detectPanels(image: Bitmap): List<Panel>`

### 7. Image Utilities

**Пакет:** `util/`

**ImageUtils.kt:**
- `bytesToBitmap()` — decode ByteArray
- `bitmapToBytes()` — compress to JPEG
- `cropBubble()` — crop по normalized coordinates
- `computeHash()` — SHA-256
- `scaleToFit()` — resize maintaining aspect ratio
- `bytesToScaledBitmap()` — decode with inSampleSize

**Dispatchers.kt:** AppDispatchers (io, main, default)

### 8. Koin DI

**Пакет:** `di/`

**AppModule.kt:**
```kotlin
val appModule = module {
    single<ComicRepository> { InMemoryComicRepository() }
    single<BookmarkRepository> { InMemoryBookmarkRepository() }
    single<ArchiveRepository> { ArchiveProvider() }
    single<TranslationRepository> { InMemoryTranslationRepository() }
    single { BubbleDetector() }
    single { PanelDetector() }
    viewModel { LibraryViewModel(get(), get()) }
    viewModel { SettingsViewModel() }
    viewModel { ImportViewModel(get(), get()) }
}
```

### 9. ViewModels

**LibraryViewModel** (`ui/library/`):
- `allBooks`, `favorites`, `searchResults` — StateFlow
- `search(query)` — фильтрация
- `toggleFavorite(id)` — избранное
- `importFile(uriPath)` — импорт CBZ/CBR файлов
- `isLoading` — прогресс импорта

**ReaderViewModel** (`ui/reader/`):
- `state: ReaderState` — pages map, mode, isLoading
- `progress: ReadingProgress?` — прогресс чтения
- `bookmarks: List<Bookmark>` — закладки
- `loadPage(index)` — загрузка страницы + bubble detection
- `loadPages(startIndex, count)` — preloading
- `nextPage()`, `previousPage()` — навигация
- `translateBubble(bubble)` — перевод баблов
- `toggleBookmark(pageIndex, note)` — закладки

**SettingsViewModel** (`ui/settings/`):
- `yandexApiKey`, `useYandex`, `useGemini`, `offlineMode` — StateFlow
- Методы save/toggle

**ImportViewModel** (`ui/import/`):
- `importState: ImportState` — IDLE, IN_PROGRESS(Float), COMPLETE, ERROR(String)
- `importFile(filePath)` — импорт с прогрессом

### 10. Import Screen

**Полностью рабочий экран:**
- File picker через `ActivityResultContracts.GetContent()`
- Filter: `*/*` → проверка расширения
- Progress indicator во время импорта
- Поддерживаемые форматы: CBZ, CBR, ZIP, PNG, JPG, WEBP, BMP
- Toast уведомления
- Экран успеха/ошибки

### 11. Dependencies (libs.versions.toml)

```toml
kotlin = "2.5.0"
agp = "9.3.1"
composeMultiplatform = "1.13.0"
koin = "4.0.0"
coil = "3.0.4"
ktor = "3.0.3"
navigation = "2.8.0-alpha10"
room = "2.7.0"  # ВРЕМЕННО ОТКЛЮЧЁН
jackson = "2.18.2"
commons-compress = "1.27.1"
datastore = "1.1.4"
ksp = "2.0.21-1.0.27"  # ВРЕМЕННО ОТКЛЮЧЁН
```

**Ключевые зависимости:**
- `koin-android`, `koin-androidx-compose` — DI
- `coil-compose`, `coil-network-okhttp` — images
- `ktor-client-core`, `ktor-client-okhttp`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json` — HTTP
- `jackson.databind`, `jackson.dataformat.xml` — XML parsing
- `commons-compress` — RAR (не работает без junrar)
- `datastore-preferences` — settings (не подключён)
- `androidx.room.*` — **ВРЕМЕННО ОТКЛЮЧЁН**

---

## ЧТО РАБОТАЕТ ПРЯМО СЕЙЧАС

### ✅ Библиотека
- Пустое состояние с иконкой 📚
- Табы: Библиотека | Избранное | Статистика
- Поиск (фильтрация по названию)
- Кнопки: 🔍, ⚙, ＋
- Карточки книг (placeholder обложки)

### ✅ Импорт
- File picker — выбор любого файла
- CBZ файлы извлекаются, страницы копируются в кэш
- Cover извлекается из первой страницы
- Metadata сохраняется в metadata.json
- Progress indicator во время импорта
- Экран успеха/ошибки

### ✅ Настройки
- Все UI элементы есть
- Переключатели работают (но не сохраняются)
- DataStore не подключён

### ❌ НЕ работает (требует доработки)
- Книги в библиотеке — InMemory repo пустой (нужен файл picker для импорта)
- Reader — placeholder, нет реальных страниц
- Обложки — placeholder gradient (Coil не подключён)
- Bubble/Panel detection — не подключён к UI
- Перевод баблов — placeholder текст
- Избранное — работает в InMemory, но книг нет
- Прогресс чтения — работает в InMemory, но книг нет
- CBR/RAR — заглушка
- Room DB — отключён

---

## ЧТО НЕ РАБОТАЕТ И ПОЧЕМУ

### 1. Room DB — ОТКЛЮЧЁН
**Причина:** KSP 2.5.0 не совместим с Kotlin 2.5.0.
**Файлы:**
- `data/local/ReadleDatabase.kt` — есть, но не компилируется
- `data/local/entity/ComicBookEntity.kt` — есть
- `data/local/dao/ComicBookDao.kt` — есть
- `data/mapper/ComicMapper.kt` — есть
- `data/LocalComicRepository.kt` — есть
**Решение:** Откатить Kotlin до 2.0.21 + KSP 2.0.21-1.0.27 ИЛИ дождаться стабильного KSP.

### 2. CBR/RAR — ЗАГЛУШКА
**Причина:** commons-compress не поддерживает RAR без junrar.
**Решение:** Добавить `implementation("com.github.junrar:junrar:7.0.6")`

### 3. DataStore — НЕ ПОДКЛЁН
**Причина:** Зависимость добавлена, но не используется.
**Решение:** Создать SettingsDataStore и подключить к SettingsViewModel.

### 4. Coil Images — НЕ ПОДКЛЁН
**Причина:** Зависимость есть, но UI использует placeholder boxes.
**Решение:** Заменить Box на `AsyncImage(model = ImageModel(File(coverPath)))`.

### 5. Bubble/Panel UI — НЕ ПОДКЛЁН
**Причина:** Detectors есть, но не вызываются в ReaderScreen.
**Решение:** Подключить BubbleDetector в ReaderViewModel.

---

## ЧТО НУЖНО СДЕЛАТЬ (Следующий чат)

### Приоритет 1: Reader Screen с реальными данными
1. Подключить Coil для отображения обложек в Library
2. Подключить Coil для отображения страниц в Reader
3. Подключить BubbleDetector к ReaderViewModel
4. Реализовать PageViewer composable:
   - SINGLE mode — одна страница
   - SCROLL mode — вертикальная лента
   - PANEL mode — overlay панелей
   - BUBBLE mode — overlay баблов с текстом
5. Swipe navigation (detectSwipeGestures)
6. Pinch-zoom (transformable modifier)

### Приоритет 2: Room DB (fix KSP)
1. Откатить Kotlin до 2.0.21 + KSP 2.0.21-1.0.27
2. Включить KSP плагин в build.gradle.kts
3. Раскомментировать Room зависимости
4. Подключить LocalComicRepository вместо InMemory
5. Подключить LocalBookmarkRepository
6. Подключить CachedTranslationRepository

### Приоритет 3: CBR/RAR Support
1. Добавить `com.github.junrar:junrar:7.0.6`
2. Реализовать CbrArchiveReader с junrar
3. Протестировать с CBR файлами

### Приоритет 4: AI Translation
1. Yandex Translator — HTTP client + API key
2. Gemini Translator — vision API
3. CachedTranslationRepository — проверка кэша → API → сохранение
4. Bubble translation UI — tap bubble → show translation

### Приоритет 5: Details Screen
1. Book metadata display
2. Cover image (Coil)
3. Progress indicator
4. Start reading button
5. Bookmarks list
6. Delete book button

### Приоритет 6: DataStore Settings
1. SettingsDataStore — API keys, toggles
2. SettingsViewModel — чтение/запись
3. SettingsScreen — binding

### Приоритет 7: Bubble Detection UI
1. Bubble overlay — полупрозрачные rect
2. Tap bubble → show text/translation popup
3. Bubble mode navigation
4. Manual bubble selection (touch)

### Приоритет 8: Optimization
1. Image caching (Coil memory + disk cache)
2. Page preloading (load next 3 pages)
3. Bubble detection lazy (on demand)
4. Memory management (recycle bitmaps)

---

## ФАЙЛОВАЯ СТРУКТУРА (актуальная)

```
androidApp/src/main/kotlin/com/readle/app/
├── ReadleApp.kt                    # Application (Koin init moved to MainActivity)
├── MainActivity.kt                 # Точка входа + Koin init
├── App.kt                          # Root composable
├── di/
│   ├── AppModule.kt                # Koin module (repositories + ViewModels)
│   ├── DataModule.kt               # Пустой (deprecated)
│   ├── DomainModule.kt             # Пустой (deprecated)
│   ├── InMemoryComicRepository.kt  # ✅ MVP implementation
│   ├── InMemoryBookmarkRepository.kt
│   └── InMemoryTranslationRepository.kt
├── domain/
│   ├── model/
│   │   ├── ComicBook.kt            # ✅
│   │   ├── ArchiveFormat.kt        # ✅
│   │   ├── ReadingProgress.kt      # ✅
│   │   ├── ReaderMode.kt           # ✅
│   │   ├── Panel.kt                # ✅ NEW
│   │   ├── Bubble.kt               # ✅ NEW
│   │   ├── Bookmark.kt             # ✅ NEW
│   │   └── Translation.kt          # ✅ NEW
│   └── repository/                 # ✅ ALL INTERFACES
│       ├── ComicRepository.kt
│       ├── ArchiveRepository.kt
│       ├── TranslationRepository.kt
│       └── BookmarkRepository.kt
├── data/
│   ├── ArchiveProvider.kt          # ✅ Archive extraction
│   └── local/                      # ❌ DELETED (Room disabled)
│       ├── ReadleDatabase.kt       # ❌ Not compiled
│       ├── entity/                 # ❌ Not compiled
│       └── dao/                    # ❌ Not compiled
├── archive/                        # ✅ ALL IMPLEMENTED
│   ├── ZipArchiveReader.kt
│   ├── CbrArchiveReader.kt         # ⚠️ Stub (needs junrar)
│   └── ComicInfoXmlParser.kt
├── analysis/                       # ✅ ALL IMPLEMENTED
│   ├── ConnectedComponents.kt
│   ├── BubbleDetector.kt
│   └── PanelDetector.kt
├── util/                           # ✅ ALL IMPLEMENTED
│   ├── ImageUtils.kt
│   └── Dispatchers.kt
├── ui/
│   ├── library/
│   │   ├── LibraryScreen.kt        # ✅ WIRED to ViewModel
│   │   └── LibraryViewModel.kt     # ✅
│   ├── reader/
│   │   ├── ReaderScreen.kt         # ❌ Placeholder (needs PageViewer)
│   │   └── ReaderViewModel.kt      # ✅
│   ├── settings/
│   │   ├── SettingsScreen.kt       # ✅ WIRED to ViewModel
│   │   └── SettingsViewModel.kt    # ✅
│   ├── import/
│   │   ├── ImportScreen.kt         # ✅ FULLY WORKING
│   │   └── ImportViewModel.kt      # ✅
│   └── navigation/
│       ├── Screen.kt               # ✅
│       └── AppNavigation.kt        # ✅
└── theme/
    ├── Color.kt                    # ✅
    ├── Theme.kt                    # ✅
    └── Type.kt                     # ✅
```

---

## КРИТИЧЕСКИЕ ЗАВИСИМОСТИ

1. **Room + KSP** —必须先修好,否则 все data layer не скомпилируется
2. **ViewModels** зависят от Repositories ✅
3. **Repositories** зависят от Archive parsing ✅
4. **Screens** зависят от ViewModels ✅
5. **Translation** зависит от HTTP client (не реализован)

---

## РИСКИ И MITIGATIONS

1. **KSP plugin compatibility** — KSP 2.0.21 не совместим с Kotlin 2.5.0. Нужно откатить Kotlin или дождаться KSP 2.5.0.
2. **Commons-Compress RAR** — не поддерживает RAR. Fallback: junrar библиотека.
3. **Yandex API key** — без ключа AI перевод не работает. Fallback: показывать оригинальный текст.
4. **Bubble detection performance** — на больших изображениях может быть медленно. Fallback: отключить по умолчанию.
5. **Memory** — Bitmaps могут занимать много памяти. Нужно использовать Coil cache и recycle bitmaps.

---

## ПРОВЕРКА СБОРКИ

```powershell
cd D:/AndroidStudioProjects/Readle
.\gradlew.bat :androidApp:assembleDebug --no-daemon
```

**Результат:** BUILD SUCCESSFUL ✅

**APK:** `androidApp/build/outputs/apk/debug/androidApp-debug.apk`

---

## ЧТО ПОЛЬЗОВАТЕЛЬ ВИДИТ ПРИ ЗАПУСКЕ

1. **Библиотека** — пустое состояние, 3 вкладки, кнопки поиска/настроек/импорта
2. **Настройки** — AI переключатели (не сохраняются), reading settings, storage
3. **Импорт** — file picker → выбор CBZ → извлечение → success screen
4. **Читалка** — placeholder с иконкой 🖼, кнопки режимов, progress bar

**После импорта CBZ файла:**
- Книга появляется в библиотеке (InMemory)
- Карточка с placeholder обложкой
- Название = имя файла без расширения
- Формат = CBZ
- При нажатии — открывается Reader (placeholder)

---

## ВАЖНЫЕ ЗАМЕЧАНИЯ

1. **Никогда не копируй код ComicFlip.** Используй его ТОЛЬКО как reference.
2. **Все алгоритмы переписаны independently.**
3. **Room отключён** — все данные в InMemory. Это временное решение для MVP.
4. **CBR не работает** — нужен junrar.
5. **AI перевод не работает** — placeholder текст.
6. **DataStore не подключён** — настройки не сохраняются.
7. **Coil не подключён** — placeholder обложки.
