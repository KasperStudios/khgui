# KHGui Changelog

## v1.0.13 - Debug step keys follow Minecraft bindings

### Fixed
- **Debug step into/out moved to `F7` / `Shift+F7`** — Minecraft consumes `F11` for its own fullscreen toggle before screens see it, so `F11`/`Shift+F11` could never reach the editor. `F9` (breakpoint) and `F10` (step over) stay unchanged.

## v1.0.12 - As-you-type completion & debugger API

### Added
- **As-you-type completion** — the completion popup opens after 2 identifier characters or immediately after `.`; `Ctrl+Space` still opens it manually.
- **Debugger API on `IEditorContext`** — `toggleBreakpoint(int line)`, `debugStepOver()`, `debugStepInto()`, `debugStepOut()` default methods so host editors can wire breakpoints and stepping.
- **In-editor debug keys** — `F9` toggles a breakpoint on the cursor line; `F10` steps over (step into/out use `F7`/`Shift+F7` since v1.0.13).
- **`Ctrl+\` console alias** — console/terminal toggles with either ``Ctrl + ` `` or `Ctrl + \`.


## v1.0.11 - Editor Tab Bar Rework

### Fixed
- **Close `x` no longer lands on the filename**: tab geometry (width, label ellipsis, close glyph, close hitbox) is now computed once in the new `core/TabBarLayout` and shared by rendering, hit-testing, scrolling and clamping. Both `fabric` and `neoforge` `CodeEditorScreen` drop their local `textWidth + tabPadding + 20` math, which is what made rendering and clicking drift apart from the 5th tab onward.
- **Tab strip overflow**: the strip reserves real toolbar width, shrinks tabs down to `MIN_TAB_WIDTH` (64px) and then scrolls horizontally via `TabBarLayout.maxScroll` (mouse wheel over the tab bar). A slim accent scrollbar appears only while overflowing, and the strip is scissored so tabs never paint over toolbar buttons.
- **Click on `x` now closes the tab**: `TabRect.isCloseHit()` gives a 16px hitbox around the 12px glyph; previously the click fell through to `handleTabSwitch`.
- **Buffer never written into the wrong tab**: `handleTabSwitch`/`closeTabAt` persist `document.getText()` into `lastTabIndex` (the tab the buffer belongs to), and a refused close leaves the buffer untouched.
- **Single sync path**: tab switch, explorer click, tick-detected external change and close all funnel through `syncFromContext()`, so `lastTabIndex` / `lastFile` / `lastContent` / scroll can no longer go stale and bleed one file's text into another.
- **Active tab preserved after close**: closing a tab left of the active one decrements the index instead of jumping to a neighbouring file.

### Added
- `core/TabBarLayout` — `compute()`, `totalWidth()`, `maxScroll()`, `ellipsize()` and the `TabRect` geometry record. Any future tab UI (NeoForge screens, other mods) can reuse it instead of re-deriving widths.

## v1.0.0 - Initial Release (2026-02-24)

### 🎨 Полностью кастомизируемая система тем
- ✅ `ITheme` интерфейс для создания кастомных тем
- ✅ `CyberPurpleTheme` - Catppuccin Mocha тема (по умолчанию, фиолетовая)
- ✅ `DarkTheme` - классическая VS Code тема
- ✅ `ThemeManager` - управление темами с API для регистрации
- ✅ Все цвета берутся из темы (фон, текст, синтаксис, UI элементы)
- ✅ Рендеринг UI с цветами темы вместо текстур

### 🖼️ Система PNG иконок
- ✅ `IconManager` - загрузка и рендеринг PNG иконок
- ✅ Поддержка кастомных иконок для панелей
- ✅ 3 базовых иконки включены (explorer, search, debug)
- ✅ Альфа-канал и прозрачность

### 📐 Улучшенный Layout
- ✅ `GuiLayout` с динамическим размером sidebar (170-400px)
- ✅ Resize handle для изменения размера мышью
- ✅ State management для UI состояний
- ✅ Респонсивная система
- ✅ Относительные размеры (sidebar 15% от ширины экрана)
- ✅ Activity bar 40px фиксированно

### 💡 Автокомплит и подсказки
- ✅ `ICompletionProvider` - API для автокомплита
- ✅ `IHoverProvider` - API для hover-подсказок
- ✅ `CompletionPopup` - всплывающее окно с предложениями
- ✅ `HoverTooltip` - tooltip с документацией
- ✅ Поддержка типов: METHOD, FUNCTION, VARIABLE, KEYWORD, SNIPPET, etc.
- ✅ Иконки и цвета по типу элемента
- ✅ Навигация стрелками, выбор Enter
- ✅ Ctrl+Space для вызова автокомплита

### 🎯 Улучшенный рендеринг
- ✅ `ThemedCodeRenderer` - рендерер с поддержкой тем
- ✅ Синтаксис подсвечивается цветами из темы
- ✅ Курсор использует цвет из темы
- ✅ Номера строк с активной строкой
- ✅ Mouse click cursor positioning - клик мышью ставит курсор

### 🔧 Система панелей
- ✅ `PanelManager` - управление sidebar панелями
- ✅ Регистрация кастомных панелей
- ✅ Переключение между панелями
- ✅ 3 базовых панели (Explorer, Search, Debug)
- ✅ Activity bar toggle только на иконках (не на всей области)

### 🔘 Кастомные кнопки в toolbar
- ✅ `IToolbarButton` - API для кастомных кнопок
- ✅ `ToolbarManager` - управление кнопками
- ✅ Поддержка PNG иконок или текстовых меток
- ✅ Enabled/disabled состояния
- ✅ Tooltips
- ✅ Демо кнопки: Run, Stop, Debug

### ⌨️ Улучшенный ввод
- ✅ `InputHandler` с поддержкой Ctrl+Space
- ✅ Все базовые операции редактирования
- ✅ Навигация курсором
- ✅ Горячие клавиши

### 🎮 Интерактивность
- ✅ `HitMap` система для точных кликов
- ✅ Hover эффекты на UI элементах
- ✅ Активная панель подсвечивается
- ✅ Клик для переключения панелей
- ✅ Скроллинг колесиком мыши
- ✅ Клик мышью для позиционирования курсора

### 🎨 Кастомизация title bar
- ✅ `getTitleIcon()` в IEditorContext
- ✅ Поддержка кастомных иконок/логотипов в title bar
- ✅ Цвет иконки из темы (primary accent)

### 📦 Multiloader
- ✅ Полная поддержка Fabric
- ✅ Полная поддержка NeoForge
- ✅ Паритет функционала между лоадерами

### 📚 Документация
- ✅ README.md с примерами
- ✅ AI_GUIDE.md - техническая документация
- ✅ INTEGRATION_EXAMPLE.md - примеры интеграции
- ✅ TESTING_GUIDE.md - гайд по тестированию
- ✅ Javadoc для всех публичных API

### 🎨 Demo режим
- ✅ Демо-провайдеры для автокомплита и hover
- ✅ Тестовый контент
- ✅ Открывается по нажатию H
- ✅ Демо toolbar кнопки

## API для разработчиков

### Создание кастомной темы
```java
public class MyTheme implements ITheme {
    @Override public int getEditorBackground() { return 0xFF1A1A1A; }
    // ... остальные методы
}

ThemeManager.registerTheme(new MyTheme());
ThemeManager.setTheme("My Theme");
```

### Создание провайдера автокомплита
```java
public class MyCompletionProvider implements ICompletionProvider {
    @Override
    public List<CompletionItem> getCompletions(String line, int column, String prefix) {
        // Ваша логика
    }
}
```

### Создание кастомной панели
```java
public class MyPanel implements IEditorPanel {
    @Override public String getId() { return "mypanel"; }
    @Override public String getIcon() { return "textures/icons/myicon.png"; }
    // ... остальные методы
}
```

## Требования
- Minecraft 1.21.1
- Java 21
- Fabric Loader 0.18.4+ или NeoForge 21.1.215+

## Известные ограничения
- GUI Scale > 1 может вызвать размытие
- Clipboard операции (copy/paste) - заглушки
- Undo/redo - заглушки
- Text selection - не реализовано

## Планы на будущее
- Полная реализация clipboard
- Undo/redo система
- Text selection с мышью
- Контекстные меню
- Tab management (close, reorder)
- Split view
- Minimap
- Search and replace
