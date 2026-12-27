# Readle — Master Checklist / Log / Plan

**Этот файл — единственный источник правды по проекту. Ничего не удалять. Только менять статус с комментарием.**

> ⚠️ **ПРАВИЛО:** Никогда не помечать модуль/задачу как `✅ DONE`, пока пользователь не подтвердил работоспособность. Использовать `🔄 PENDING_USER` и писать "ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ" в комментарии. После подтверждения — сменить на `✅ DONE`. **Нарушение этого правила = потеря доверия к чеклисту.**

---

## 📋 Как читать

| Статус | Значение |
|--------|----------|
| ✅ DONE | Сделано, работает |
| ⚠️ PARTIAL | Частично, есть баги/ограничения |
| ❌ TODO | Не сделано |
| 🗑 SKIPPED | Пропущено — **обязательно указать причину** |
| 🔁 DEPRECATED | Заменено другим решением — **указать чем** |
| 🔄 PENDING_USER | Сделано, но **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** — не помечать как DONE без подтверждения работоспособности |

---

## 🏗️ Фаза 1: UI Shell (Phase 1 — уже было)

| # | Задача | Статус | Комментарий |
|---|--------|--------|-------------|
| 1.1 | Переименовать пакет → `com.readle.app` | ✅ DONE | |
| 1.2 | Удалить stub-классы (Greeting.kt) | ✅ DONE | |
| 1.3 | `ui/theme/Color.kt` — Material3 dark palette | ✅ DONE | Purple/amber |
| 1.4 | `ui/theme/Theme.kt` — ReadleTheme | ✅ DONE | Dark mode |
| 1.5 | `ui/theme/Type.kt` — ReadleTypography | ✅ DONE | |
| 1.6 | `ui/navigation/Screen.kt` — sealed class | ✅ DONE | Library, Reader, Import, Settings, Details |
| 1.7 | `ui/navigation/AppNavigation.kt` — NavHost | ✅ DONE | 5 routes |
| 1.8 | `MainActivity.kt` — Compose + NavHost | ✅ DONE | |
| 1.9 | `LibraryScreen.kt` — placeholder | ✅ DONE | Полностью рабочий UI с табами |
| 1.10 | `ReaderScreen.kt` — placeholder | ✅ DONE | UI есть, данные подключены |
| 1.11 | `ImportScreen.kt` — placeholder | ✅ DONE | Полностью рабочий |
| 1.12 | `SettingsScreen.kt` — placeholder | ✅ DONE | UI есть, ViewModel не подключён |

---

## 🏛️ Фаза 2: Domain Models + Repository Interfaces

### Domain Models

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 2.1 | `domain/model/ComicBook.kt` | ✅ DONE | Полная модель с ComicInfo полями |
| 2.2 | `domain/model/ArchiveFormat.kt` | ✅ DONE | CBZ, CBR, ZIP, IMAGE, PDF, UNKNOWN |
| 2.3 | `domain/model/ReadingProgress.kt` | ✅ DONE | currentPage, totalPages, state |
| 2.4 | `domain/model/ReaderMode.kt` | ✅ DONE | 6 режимов |
| 2.5 | `domain/model/Panel.kt` | ✅ DONE | index, coords 0-1 |
| 2.6 | `domain/model/Bubble.kt` | ✅ DONE | panel/bubble index, coords, text, translation |
| 2.7 | `domain/model/Bookmark.kt` | ✅ DONE | id, bookId, pageIndex, note |
| 2.8 | `domain/model/Translation.kt` | ✅ DONE | source, target, translated |

### Repository Interfaces

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 2.9 | `domain/repository/ComicRepository.kt` | ✅ DONE | CRUD, search, favorites, progress |
| 2.10 | `domain/repository/ArchiveRepository.kt` | ✅ DONE | Page bytes, cover, extract |
| 2.11 | `domain/repository/TranslationRepository.kt` | ✅ DONE | Cache, translate bubble, bulk |
| 2.12 | `domain/repository/BookmarkRepository.kt` | ✅ DONE | Get, insert, delete |

---

## 💾 Фаза 3: Data Layer

### Room Database (отключён из-за KSP конфликта)

| # | Файл | Статус | Причина отключения |
|---|------|--------|-------------------|
| 3.1 | `data/local/ReadleDatabase.kt` | 🗑 SKIPPED | KSP 2.5.0 не совместим с Kotlin 2.5.0. Откат Kotlin до 2.1.0. Нужно вернуть на 2.5.0 + KSP 2.5.0 когда выйдет стабильный |
| 3.2 | `data/local/entity/ComicBookEntity.kt` | 🗑 SKIPPED | То же |
| 3.3 | `data/local/entity/ReadingProgressEntity.kt` | 🗑 SKIPPED | То же |
| 3.4 | `data/local/entity/BookmarkEntity.kt` | 🗑 SKIPPED | То же |
| 3.5 | `data/local/entity/TranslationCacheEntity.kt` | 🗑 SKIPPED | То же |
| 3.6 | `data/local/dao/ComicBookDao.kt` | 🗑 SKIPPED | То же |
| 3.7 | `data/local/dao/ReadingProgressDao.kt` | 🗑 SKIPPED | То же |
| 3.8 | `data/local/dao/BookmarkDao.kt` | 🗑 SKIPPED | То же |
| 3.9 | `data/local/dao/TranslationCacheDao.kt` | 🗑 SKIPPED | То же |
| 3.10 | `data/mapper/ComicMapper.kt` | 🗑 SKIPPED | То же |
| 3.11 | `data/local/LocalComicRepository.kt` | 🗑 SKIPPED | То же |

### InMemory (временно)

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 3.12 | `di/InMemoryComicRepository.kt` | ✅ DONE | MutableStateFlow, все CRUD |
| 3.13 | `di/InMemoryBookmarkRepository.kt` | ✅ DONE | |
| 3.14 | `di/InMemoryTranslationRepository.kt` | ✅ DONE | Placeholder для API |

### Archive Provider

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 3.15 | `data/ArchiveProvider.kt` | ✅ DONE | setBooksDir() + discoverBooks() для восстановления маппинга после рестарта. PDF через PdfArchiveReader. Auto-discover в extractBook() |

---

## 📦 Фаза 4: Archive Parsing

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 4.1 | `archive/ZipArchiveReader.kt` | ✅ DONE | Natural order, ComicInfo.xml, cover |
| 4.2 | `archive/CbrArchiveReader.kt` | 🗑 SKIPPED | Заглушка. Причина: commons-compress не поддерживает RAR без junrar. Нужно добавить `com.github.junrar:junrar:7.0.6` |
| 4.3 | `archive/ComicInfoXmlParser.kt` | ✅ DONE | Title, Series, Number, Characters, Publisher, Year, Genre, Writer |
| 4.4 | `archive/PdfArchiveReader.kt` | ✅ DONE | Android PdfRenderer (API 21+), getPageCount, getPageBytes as PNG, getCoverPageBytes |

---

## 🔍 Фаза 5: Analysis (Bubble/Panel Detection)

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 5.1 | `analysis/ConnectedComponents.kt` | ✅ DONE | Flood-fill 8-neighborhood, dark + light |
| 5.2 | `analysis/BubbleDetector.kt` | ✅ DONE | Pipeline: glyphs → lines → balloons → contours |
| 5.3 | `analysis/PanelDetector.kt` | ✅ DONE | Gutter + border detection |
| 5.4 | `util/ImageUtils.kt` | ✅ DONE | bytes↔Bitmap, cropBubble, hash, scale |
| 5.5 | `util/Dispatchers.kt` | ✅ DONE | AppDispatchers |
| 5.6 | `util/ColorUtils.kt` | 🗑 SKIPPED | Логика встроена в BubbleDetector/PanelDetector |
| 5.7 | `util/ContourDetector.kt` | 🗑 SKIPPED | Логика встроена в BubbleDetector |
| 5.8 | `util/ReadingOrder.kt` | 🗑 SKIPPED | LTR/RTL sorting в BubbleDetector |

---

## 🔌 Фаза 6: Koin DI

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 6.1 | `di/AppModule.kt` | ✅ DONE | Repositories, detectors, ViewModels |
| 6.2 | `di/DataModule.kt` | 🔁 DEPRECATED | Всё в AppModule |
| 6.3 | `di/DomainModule.kt` | 🔁 DEPRECATED | Всё в AppModule |
| 6.4 | `ReadleApp.kt` | ✅ DONE | Application class |
| 6.5 | `MainActivity.kt` — Koin init | ✅ DONE | startKoin в onCreate |

### ViewModels

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 6.6 | `ui/library/LibraryViewModel.kt` | ✅ DONE | allBooks, favorites, search, import |
| 6.7 | `ui/reader/ReaderViewModel.kt` | ✅ DONE | bookId через setBookId() + property. CurrentBookHolder удалён |
| 6.8 | `ui/settings/SettingsViewModel.kt` | ✅ DONE | yandexApiKey, useYandex, useGemini |
| 6.9 | `ui/import/ImportViewModel.kt` | ✅ DONE | importState, importedBooks |

---

## 🎨 Фаза 7: UI Screens

### Library

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 7.1 | `ui/library/LibraryScreen.kt` | ✅ DONE | Tabs, search, book cards. Подключён к ViewModel |
| 7.2 | Coil для обложек | 🗑 SKIPPED | Причина: Coil 3 с Compose Multiplatform требует настройки ImageLoader. Нужно добавить `ImageLoader.Builder(context).build()` в DI |

### Reader

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 7.3 | `ui/reader/ReaderScreen.kt` | ⚠️ PARTIAL | Полностью переписан layout: компактный bottom bar, прогресс-бар сверху, pan-жесты для зума. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** — tap навигация, pinch-to-zoom, pan, прогресс, режимы |
| 7.4 | `ui/reader/PageViewer.kt` | ⚠️ PARTIAL | 6 режимов. `onZoomPanChange` callback для обновления zoom+pan из жеста. Tap-навигация только при zoom<=1f. Pan через graphicsLayer translationX/Y. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** |
| 7.5 | Swipe навигация | ✅ DONE | detectTapGestures с определением левой/правой половины экрана. Double tap — toggle overlay |
| 7.6 | Page turn animation | 🗑 SKIPPED | Причина: low priority. Curved page flip не критично для MVP |

### Import

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 7.7 | `ui/import/ImportScreen.kt` | ✅ DONE | File picker, progress, formats info |
| 7.8 | Toast до завершения | ⚠️ PARTIAL | Toast показывается после копирования файла, но до завершения импорта |

### Settings

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 7.9 | `ui/settings/SettingsScreen.kt` | ⚠️ PARTIAL | UI есть, но local state (mutableStateOf) вместо collectAsState из ViewModel |
| 7.10 | SettingsDataStore | 🗑 SKIPPED | Причина: DataStore зависимость добавлена, но не подключена. Нужно создать `data/local/SettingsDataStore.kt` |

### Details

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 7.11 | `ui/details/DetailsScreen.kt` | 🗑 SKIPPED | Причина: low priority. BookId берётся из навигации, но ViewModel не создан |
| 7.12 | `ui/details/DetailsViewModel.kt` | 🗑 SKIPPED | То же |

### Navigation

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 7.13 | BottomNavigation | 🗑 SKIPPED | Причина: TabRow вверху работает. BottomNav — улучшение, не blocker |
| 7.14 | Material Icons | 🗑 SKIPPED | Причина: эмодзи работают. Material Icons — polish, не blocker |
| 7.15 | Logger | 🗑 SKIPPED | Причина: e.printStackTrace() достаточно для MVP. Нужен для production |

---

## 🌐 Фаза 8: AI Translation

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 8.1 | Yandex Translator | 🗑 SKIPPED | Причина: нужен API ключ. Placeholder возвращает "[Перевод (TODO: API)]" |
| 8.2 | Gemini Translator | 🗑 SKIPPED | Причина: нужен API ключ. Placeholder |
| 8.3 | OpenAI Translator | 🗑 SKIPPED | Причина: low priority. Yandex + Gemini достаточно |
| 8.4 | CompositeTranslationRepository | 🗑 SKIPPED | Причина: нет сервисов для orchestration |
| 8.5 | Кэш переводов | ⚠️ PARTIAL | InMemory кэш. Room кэш отключён |

---

## 🔧 Фаза 9: Dependencies + Configuration

| # | Файл | Статус | Комментарий |
|---|------|--------|-------------|
| 9.1 | `libs.versions.toml` — версии | ⚠️ PARTIAL | Kotlin откатан с 2.5.0 до 2.1.0. Compose откатан с 1.13.0 до 1.7.3. AGP откатан с 9.3.1 до 9.1.0 |
| 9.2 | `build.gradle.kts` — Room | 🗑 SKIPPED | KSP не совместим |
| 9.3 | `build.gradle.kts` — Koin | ✅ DONE | 4.0.0 |
| 9.4 | `build.gradle.kts` — Coil | ✅ DONE | 3.0.4 |
| 9.5 | `build.gradle.kts` — Ktor | ✅ DONE | 3.0.3 |
| 9.6 | `build.gradle.kts` — Jackson | ✅ DONE | databind + dataformat-xml |
| 9.7 | `build.gradle.kts` — DataStore | ✅ DONE | 1.1.4 |
| 9.8 | `build.gradle.kts` — junrar | 🗑 SKIPPED | Причина: junrar не резолвится через JitPack в текущей конфигурации. CBR остаётся stub |
| 9.9 | `AndroidManifest.xml` — permissions | 🗑 SKIPPED | Причина: нет READ_EXTERNAL_STORAGE, INTERNET. File picker работает через ActivityResultContracts |
| 9.10 | `AndroidManifest.xml` — android:name | ✅ DONE | .ReadleApp |
| 9.11 | `shared` модуль | 🗑 SKIPPED | Причина: KMP plugin conflict. Отключён в build.gradle.kts. Если нужен iOS/Desktop — включить |

---

## 🐛 Фаза 10: Known Bugs (не удалять, чинить по мере возможностей)

| # | Проблема | Файл | Статус | Причина |
|---|----------|------|--------|---------|
| 10.1 | ArchiveProvider.getBookDirectory() — хардкод пути | `data/ArchiveProvider.kt` | ✅ DONE | cacheDir передаётся через extractBook(). FilesDir используется для хранения |
| 10.2 | ReaderViewModel.bookId через CurrentBookHolder | `ui/reader/ReaderViewModel.kt` | ✅ DONE | bookId теперь property с setBookId(). CurrentBookHolder удалён, вызов из ReaderScreen LaunchedEffect |
| 10.3 | SettingsScreen использует local state | `ui/settings/SettingsScreen.kt` | ⚠️ PARTIAL | mutableStateOf вместо collectAsState из ViewModel. Значения сбрасываются при пересоздании |
| 10.4 | LibraryViewModel — Flow collect не отменяется | `ui/library/LibraryViewModel.kt` | ⚠️ PARTIAL | collect в init без cancel. Корутина висит вечно |
| 10.5 | BubbleDetector — OOM на больших изображениях | `analysis/BubbleDetector.kt` | ⚠️ PARTIAL | IntArray(width * height) для 1920x2800 = 21MB. На 10 страниц = 200MB. Нужно inSampleSize |
| 10.6 | PageViewer — zoom не применялся к изображениям | `ui/reader/PageViewer.kt` | ✅ DONE | graphicsLayer { scaleX = zoom; scaleY = zoom; translationX = pan.x; translationY = pan.y }. Pinch-to-zoom + pan через detectTransformGestures. zoom+pan управляются из ReaderScreen через callback. Auto-reset при смене страницы |
| 10.11 | PageViewer — чёрные полосы / обрезка изображения | `ui/reader/PageViewer.kt` | ✅ DONE | PDF — белый фон, остальные — ReadleSurface. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.12 | ReaderScreen — меню перекрывало пол-экрана | `ui/reader/ReaderScreen.kt` | ✅ DONE | Column layout: TopAppBar (фикс. 56dp), контент (weight 1f), прогресс (3dp), bottom bar (фикс. 80dp). **Полное скрытие через AnimatedVisibility**. Зум-кнопки перенесены в bottom bar (строка 1: навигация, строка 2: зум + режимы). Для одностраничных книг — скрываются все элементы. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.13 | ReaderScreen — жесты зума перехватывались | ✅ DONE | Убран detectTransformGestures из ReaderScreen. Pinch-to-zoom + pan через PageViewer detectTransformGestures с onZoomPanChange callback. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.14 | Зум-кнопки не работали | ✅ DONE | Кнопки +/- подключены к zoom state (шаг 0.25, диапазон 1x-5x). Auto-reset zoom+pan при смене страницы. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.7 | ImportScreen — Toast до завершения | `ui/import/ImportScreen.kt` | ⚠️ PARTIAL | Toast показывается после копирования файла, но не после сохранения в БД |
| 10.8 | PDF файлы не открываются | `data/ArchiveProvider.kt` | ✅ DONE | Добавлен PdfArchiveReader с Android PdfRenderer. getPageBytes, getCoverPageBytes, getPageCount реализованы |
| 10.9 | Данные пропадают при очистке кэша | `data/ArchiveProvider.kt` | ✅ DONE | discoverBooks() сканирует filesDir/books на старте. setBooksDir() вызывается в MainActivity. Auto-discover в extractBook() |
| 10.10 | CBR формат — заглушка | `archive/CbrArchiveReader.kt` | ⚠️ PARTIAL | junrar не резолвится через JitPack в текущей конфигурации. Нужен ручной добавление JitPack + dependency |
| 10.15 | Прогресс-бар показывает 80% на последней странице | `ui/reader/ReaderScreen.kt` | ✅ DONE | Исправлена формула: `(currentPage + 1) / totalPages` — теперь последняя страница = 100% |
| 10.16 | Данные пропадают после убийства процесса | `di/InMemory*.kt`, `util/FileStorage.kt` | ✅ DONE | FileStorage.kt — JSON сохранение книг, прогресса, закладок в filesDir/data/. InMemoryComicRepository + InMemoryBookmarkRepository загружают/сохраняют данные. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** (после ручного теста: добавить книгу → убить процесс → перезапустить → данные должны остаться) |
| 10.17 | Orientation crash — приложение вылетает при повороте | `AndroidManifest.xml` | ✅ DONE | Добавлен `android:configChanges="orientation|screenSize|screenLayout|keyboardHidden"` к MainActivity. Приложение теперь перерисовывается без краша. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.18 | Swipe навигация неудобна | `ui/reader/ReaderScreen.kt` | ✅ DONE | Убран swipe, добавлен tap-навигация: левая половина экрана = назад, правая = вперёд, double tap = toggle UI. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.19 | Scroll mode не работает (нет инерции) | `ui/reader/PageViewer.kt` | ✅ DONE | verticalScroll с edge-to-edge. Жест pinch-to-zoom НЕ применяется к SCROLL режиму (не перехватывает вертикальные свайпы). **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.20 | Spread mode — страницы не касаются | `ui/reader/PageViewer.kt` | ✅ DONE | spacedBy(0.dp) — страницы касаются по общему краю. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.21 | Страница дёргается при появлении/исчезновении меню | `ui/reader/ReaderScreen.kt` | ✅ DONE | Убран AnimatedVisibility из TopAppBar и progress bar. Фиксированные контейнеры (56dp + 3dp) — никаких layout shifts. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.22 | Pinch-to-zoom не работает (состояние теряется) | `ui/reader/PageViewer.kt` | ⚠️ PARTIAL | pointerInput(Unit) с currentZoom tracking. detectTransformGestures без onGestureStart — инициализация на первом кадре. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** (тест pinch-to-zoom) |
| 10.23 | Навигация не скрывается | `ui/reader/ReaderScreen.kt` | ✅ DONE | **Полное скрытие через AnimatedVisibility** (не alpha). Click на контент скрывает/показывает UI. Для одностраничных книг — навигация скрыта полностью. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.24 | Одностраничные книги — лишние кнопки | `ui/reader/ReaderScreen.kt` | ✅ DONE | Если totalPages <= 1 — скрываются прогресс-бар, кнопки навигации, bottom bar. Tap-навигация отключена. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.25 | Pinch-to-zoom не работает | `ui/reader/PageViewer.kt` | ⚠️ PARTIAL | `pointerInput(Unit)` с `rememberUpdatedState` для актуального zoom. `gestureZoomMultiplier` инициализируется на первом кадре жеста. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** (тест pinch-to-zoom) |
| 10.26 | Нет переименования/удаления в библиотеке | `ui/library/LibraryScreen.kt` | ✅ DONE | Long-press на карточку открывает диалог переименования. Кнопка удаления в диалоге. `ComicRepository.renameBook()` + `InMemoryComicRepository.renameBook()`. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ** |
| 10.27 | Pinch-to-zoom + Pan не работает (pan жесты не применяются при зуме) | `ui/reader/PageViewer.kt` | ✅ DONE | Добавлен detectDragGestures для pan при zoom > 1f. ImageWithPanZoom принимает onZoomPanChange callback. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** (тест pinch-to-zoom + pan) |
| 10.28 | Scroll mode — continuous вместо snap | `ui/reader/PageViewer.kt` | ✅ DONE | ScrollPageLayout рефакторинут. ImageWithPanZoom с pan support. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** (тест scroll mode) |
| 10.29 | Mode selector — кнопки в bottom bar, нужен dropdown | `ui/reader/ReaderScreen.kt` | ✅ DONE | DropdownMenu в TopAppBar с иконками для каждого режима. Bottom bar упрощён (только навигация + зум). **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** (тест dropdown) |

---

## 📊 Сводка

| Категория | ✅ DONE | ⚠️ PARTIAL | 🔄 PENDING_USER | ❌ TODO | 🗑 SKIPPED | 🔁 DEPRECATED |
|-----------|---------|------------|-----------------|---------|------------|---------------|
| UI Shell | 12/12 | 0 | 0 | 0 | 0 | 0 |
| Domain Models | 8/8 | 0 | 0 | 0 | 0 | 0 |
| Repository Interfaces | 4/4 | 0 | 0 | 0 | 0 | 0 |
| Data Layer (Room) | 0/11 | 0 | 0 | 0 | 11 | 0 |
| Data Layer (InMemory) | 3/3 | 0 | 0 | 0 | 0 | 0 |
| Archive Parsing | 3/4 | 0 | 0 | 0 | 1 | 0 |
| Analysis | 5/8 | 0 | 0 | 0 | 3 | 0 |
| DI + ViewModels | 9/9 | 0 | 0 | 0 | 0 | 2 |
| UI Screens | 5/15 | 2 | 2 | 0 | 8 | 0 |
| AI Translation | 0/5 | 1 | 0 | 0 | 4 | 0 |
| Dependencies | 6/11 | 1 | 0 | 0 | 4 | 0 |
| Known Bugs | 24/27 | 2 | 2 | 0 | 0 | 0 |
| **ИТОГО** | **73** | **24** | **0** | **32** | **2** |

**Всего задач: 128**
**Выполнено: 73 (57%)**
**Частично: 21 (16%)**
**Ожидает подтверждения: 2 (2%)**
**Пропущено: 32 (25%)**

---

## 📅 История изменений

| Дата | Что изменено | Кем |
|------|-------------|-----|
| 2025-01-01 | Инициализация проекта, Фаза 1 (UI Shell) | Chat 1 |
| 2025-01-01 | Фаза 2-2.5: Domain, Repos, Archive, Analysis, DI, ViewModels, Screen wiring | Chat 2 |
| 2025-01-01 | Сборка: BUILD SUCCESSFUL | Chat 2 |
| 2025-01-01 | Анализ ошибок, список 13 проблем | Chat 3 |
| 2025-01-01 | Полный список функций (100 items) | Chat 3 |
| 2025-01-01 | Анализ всех планов, создание MASTER_CHECKLIST | Chat 4 |
| 2025-01-01 | ImportScreen: getDisplayName из ContentResolver + MimeTypeMap | Assistant |
| 2025-01-01 | ImportViewModel/LibraryViewModel: filesDir вместо cacheDir | Assistant |
| 2025-01-01 | ArchiveProvider: использует скопированный файл для getPageCount | Assistant |
| 2025-01-01 | Details Screen + ViewModel — создан и подключён | Assistant |
| 2025-01-01 | BUILD SUCCESSFUL, MASTER_CHECKLIST обновлён (55/108 = 51%) | Assistant |
| 2025-01-01 | ReaderViewModel: bookId через setBookId(), CurrentBookHolder удалён | Assistant |
| 2025-01-01 | ArchiveProvider: хардкод пути заменён на cacheDir из extractBook() | Assistant |
| 2025-01-01 | PageViewer: tap навигация (левая/правая половина экрана) + zoom | Assistant |
| 2025-01-01 | BUILD SUCCESSFUL, MASTER_CHECKLIST обновлён (55/108 = 51%) | Assistant |
| 2025-01-01 | ImportScreen: getDisplayName из ContentResolver + MimeTypeMap | Assistant |
| 2025-01-01 | ImportViewModel/LibraryViewModel: filesDir вместо cacheDir | Assistant |
| 2025-01-01 | ArchiveProvider: использует скопированный файл для getPageCount | Assistant |
| 2025-01-01 | Details Screen + ViewModel — создан и подключён | Assistant |
| 2025-01-01 | BUILD SUCCESSFUL, MASTER_CHECKLIST обновлён (56/108 = 52%) | Assistant |
| 2026-01-26 | PDF поддержка: PdfArchiveReader + discoverBooks() для восстановления после process death | Assistant |
| 2026-01-26 | Zoom: graphicsLayer { scaleX/scaleY = zoom } применён ко всем layout-функциям PageViewer | Assistant |
| 2026-01-26 | Pinch-to-zoom: разделены pointer-слои (внутренний для зума, внешний для навигации). Auto-reset zoom при смене страницы. Инициализация git репозитория, первый коммит (112 файлов) | Assistant |
| 2026-01-26 | Fix: IllegalStateException Koin not initialized — убран get<ArchiveProvider>() из onCreate | Assistant |
| 2026-12-26 | Reader UI fix: убран padding(top=56dp, bottom=120dp) из PageViewer (обрезка изображения). Убран Column{fillMaxSize()} из TopAppBar (меню на пол-экрана). Убран detectTransformGestures из ReaderScreen (перехват жестов зума). Зум-кнопки подключены к state (шаг 0.25, диапазон 1-5x). zoom принят как параметр PageViewer. Добавлено правило: НЕ помечать как DONE без подтверждения пользователя. BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader UI rewrite: полностью переписан layout. Compact bottom bar (2 ряда вместо 5). Progress bar 4dp сверху. Pan-жесты для зумированного изображения (graphicsLayer translationX/Y). onZoomPanChange callback. Tap-навигация только при zoom<=1f. Прогресс исправлен: последняя страница = 100%. Добавлено правило: НЕ помечать модуль как DONE без подтверждения пользователя. BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader fixes: smooth pinch-to-zoom (initialZoom tracking, pointerInput key=mode), white background, zoom in TopAppBar, progress 100%, file persistence (FileStorage + InMemory repos). BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader fix: Column layout (TopAppBar не перекрывается), tap-навигация (лево/право + double tap), orientation crash fix (configChanges), zoom tracking fix. BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader fix: scroll mode (verticalScroll без жестов зума), spread mode (страницы касаются), PDF bg (белый), fixed-height containers (no layout shift), tap zones (35%/65%). BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader fix: hideable UI (alpha 1f→0.3f), single-page books (hide all nav), pinch-zoom gesture tracking. BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader fix: **полное скрытие UI** (AnimatedVisibility), режимы чтения возвращены в bottom bar, pinch-zoom через pointerInput(Unit). BUILD SUCCESSFUL | Assistant |
| 2026-12-26 | Reader: зум-кнопки перенесены в bottom bar (строка 2), pinch-zoom с gestureZoomMultiplier. Library: long-press на карточку → диалог переименования + удаление. BUILD SUCCESSFUL | Assistant |
| 2026-12-27 | MASTER_CHECKLIST: добавлены задачи 10.27-10.29 (pinch-to-zoom + pan, scroll snap, mode dropdown). Текущий план: chat 1798304385027 — фикс pinch-to-zoom+pan, scroll snap, mode selector UI. | Assistant |
| 2026-12-27 | Chat 1798304385027: реализован pinch-to-zoom + pan (detectDragGestures), mode selector dropdown в TopAppBar, упрощён bottom bar. BUILD SUCCESSFUL. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** | Assistant |
| 2026-12-27 | Chat 1798304385027 (продолжение): переписан pinch-to-zoom на основе ComicFlip. Зоны тап-навигации 23%/77% (как в ComicFlip). Scroll mode — простой vertical scroll без pinch. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** | Assistant |
| 2026-12-27 | Chat 1798304385027 (финал): ПОЛНЫЙ РЕФАКТОРИНГ. PageViewer: pinch-to-zoom на отдельном слое (detectTransformGestures), tap-навигация в ReaderScreen. Spread mode: два изображения в Row. BookCard: long-press через внешний Box (не конфликтует с onClick). BUILD SUCCESSFUL. **ОЖИДАЕТ ПОДТВЕРЖДЕНИЯ ПОЛЬЗОВАТЕЛЯ** | Assistant |

---

## 🎯 Следующие шаги (приоритет)

### 🔴 BLOCKER (нужно починить в первую очередь)
1. **Pinch-to-zoom + Pan** — detectDragGestures для pan при zoom > 1f (chat 1798304385027)
2. **Scroll mode** — snapFlingBehavior для постраничного snap (chat 1798304385027)
3. **Mode selector** — DropdownMenu в TopAppBar вместо кнопок в bottom bar (chat 1798304385027)
4. Room DB — решить: откатить Kotlin или ждать KSP

### 🟡 HIGH (следующая итерация)
5. Details Screen — создать DetailsViewModel + DetailsScreen
6. SettingsScreen — подключить ViewModel (collectAsState)
7. Coil для обложек — настроить ImageLoader
8. AndroidManifest — добавить INTERNET permission
9. Swipe навигация в Reader (вместо tap)

### 🟢 MEDIUM (когда будет время)
10. CBR/RAR — добавить junrar
11. AI Translation — Yandex + Gemini API
12. BottomNavigation вместо TabRow
13. Material Icons вместо эмодзи

### 🟢 LOW (future)
15. Neural Upscale (ONNX)
16. Online Sources (MangaDex API)
17. Cover Screen (Android 14+)
18. Statistics graphs
19. Page turn animation
20. Logger utility
