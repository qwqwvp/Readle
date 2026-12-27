# Readle — Master Checklist

## Phase 1-12: Initial architecture, layers, spread mode, rename dialog
- [x] Архитектура (shared module, ViewModel, repositories) — Сделано
- [x] Layer Architecture (Box слои для жестов) — Сделано
- [x] Spread mode (двустороннее отображение) — Сделано
- [x] Rename dialog — Сделано
- [x] Mode selector = DropdownMenu в TopAppBar — Сделано
- [x] Zoom controls в TopAppBar (−, %, +) — Сделано
- [x] BottomBar simplified (‹ / page / ›, 56dp) — Сделано

## Phase 13: Fix Pinch-to-zoom + Scroll mode + Tap navigation
- [x] Scroll mode: PageViewer получает ВСЕ страницы (не только 2) — Сделано
  - Добавлен параметр `allPages: Map<Int, ByteArray>` в PageViewer
  - ScrollPages итерирует все страницы через `allPages.toSortedMap().values`
- [x] Pinch-to-zoom + Tap navigation: объединённый слой жестов — Сделано
  - Убраны два конфликтующих слоя (PinchToZoomLayer + GestureOverlay)
  - Один слой с вложенными детекторами: detectTransformGestures + detectTapGestures
  - detectTapGestures внутри detectTransformGestures — тапы обрабатываются вторыми
  - Edge tap navigation: левая 25% = назад, правая 25% = вперёд
  - Double tap = toggle UI controls
- [ ] Тестирование на устройстве — Частично сделано (build OK, ждём подтверждение пользователя)

## Phase 14: Coil Cover Images
- [ ] Загрузка обложек через Coil — Не сделано

## Phase 15: CBR/RAR Support
- [ ] Поддержка RAR архивов — Не сделано

## Phase 16: AI Translation
- [ ] Перевод баблов через AI — Не сделано

## Phase 17: Settings DataStore
- [ ] Настройки пользователя (DataStore) — Не сделано

## Phase 18: User Testing Confirmation
- [ ] Подтверждение работоспособности всеми режимами — Не сделано

---

## Известные ограничения
- `detectTransformGestures` и `detectTapGestures` вложены в ОДИН `pointerInput` блок
- Низкоуровневый pointer API (`awaitPointerEvent`, `PointerEventPhase`) недоступен в Compose Multiplatform 1.7.3
- Scroll mode теперь показывает все загруженные страницы (lazy loading — страницы подгручаются по мере чтения)

## История изменений
- **2026-12-27 v1**: Фикс scroll mode (все страницы), фикс жестов (объединённый слой)
  - PageViewer: добавлен параметр `allPages`, ScrollPages рендерит все страницы
  - ReaderScreen: убраны PinchToZoomLayer + GestureOverlay, заменены на вложенные детекторы
  - Build: SUCCESS
- **2026-12-27 v2**: Фикс scroll mode (загрузка всех страниц), фикс pan (накопление), фикс spread mode (единый graphicsLayer)
  - ReaderViewModel: `setMode(SCROLL)` теперь вызывает `loadAllPages()` — загружает все страницы параллельно
  - ReaderScreen: pan накапливается (`currentPan += pan`), а не заменяется
  - ReaderScreen: два отдельных `pointerInput` блока — `detectTapGestures` (сверху) + `detectTransformGestures` (снизу)
  - PageViewer: SpreadPages — `graphicsLayer` на Row контейнере, а не на каждом Image отдельно
  - Build: SUCCESS
- **2026-12-27 v3**: UI polish — скрыть зум в scroll mode, safe zones, прогресс на таблетке
  - TopAppBar: зум-кнопки скрыты когда `mode == SCROLL`
  - Pinch-to-zoom: safe zones по краям (15% слева/справа) — зум игнорируется, тапы работают
  - Edge tap: safe zones 20% слева/справа для навигации
  - BottomBar: прогресс-бар перенесён внутрь таблетки (был отдельным над таблеткой)
  - BottomBar: высота увеличена до 72dp (было 56dp) для прогресс-бара
  - BottomBar: подложка стала светлее (0.9f вместо 0.95f)
  - Build: SUCCESS
- **2026-12-27 v4**: TopAppBar → TopControls pill, 3-зонные тапы, edge-to-edge BottomBar
  - Убран TopAppBar (фиксированный, перекрывал контент при pan)
  - Создан TopControls pill — плавающая таблетка сверху с фоном ReadleSurface (0.95f alpha)
  - Тап-навигация: 3 зоны через Row (лево 20% / центр 60% / право 20%)
  - Центр 60% — без detectTapGestures, только зум
  - BottomBar: padding horizontal = 0 (фон до краёв экрана)
  - alpha подложки BottomBar: 0.95f (было 0.9f)
  - Build: SUCCESS
  - Уведомление отправлено: nPrfgNohHyKo
