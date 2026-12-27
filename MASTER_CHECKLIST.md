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
- **2026-12-27**: Фикс scroll mode (все страницы), фикс жестов (объединённый слой)
  - PageViewer: добавлен параметр `allPages`, ScrollPages рендерит все страницы
  - ReaderScreen: убраны PinchToZoomLayer + GestureOverlay, заменены на вложенные детекторы
  - Build: SUCCESS
