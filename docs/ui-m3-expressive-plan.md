# UI Rework Plan: Material 3 Expressive & Responsive Android / Desktop

Upgrade the entire `ktcnc` frontend to **Material 3 Expressive** (`MaterialExpressiveTheme`, `MotionScheme.expressive()`, tonal surface hierarchy, expressive shapes & typography) and make every screen responsive across **Compact (Android phone `< 600.dp`)**, **Medium (foldable / portrait tablet `600..839.dp`)**, and **Expanded (landscape tablet / desktop `>= 840.dp`)** window sizes.

---

## Phase 1: Design System Foundation & Adaptive Shell
- **Theme & Typography (`frontend/compose/themes/`):**
  - `MaterialExpressiveTheme` + `MotionScheme.expressive()` + expressive `AppShapes` (`6.dp` → `28.dp`).
  - Emphasized `AppTypography` (`SemiBold` display/headline/title scale, tabular monospace helper style).
- **Shared Expressive Widgets (`frontend/widgets/`):**
  - `ExpressivePanelCard` + `PanelHeader` (circular `primaryContainer` icon badge, `secondaryContainer` pill badge, `FilledTonalIconButton` actions).
  - `AdaptiveTwoPaneLayout`:
    - Expanded (`>= 840.dp`): resizable `HorizontalSplitPane` with Material 3 floating drag-pill splitter.
    - Compact / Medium (`< 840.dp`): `SingleChoiceSegmentedButtonRow` switching cleanly between full-width panes with touch-friendly spacing.
  - `ExpressiveStatusPill` & `ExpressiveMetricRow` (tabular monospace `tnum` metrics).
- **Root Chrome (`frontend/screen/root/ui/RootUi.kt`):**
  - Replace `.shadow(3.dp)` on `CenterAlignedTopAppBar` with tonal `surfaceContainer` elevation and clean connection pill.

## Phase 2: Conversational & Programs Screens (Responsive)
- **Conversational (`ConversationalScreenUi.kt`):**
  - Migrate to shared `ExpressivePanelCard` + `AdaptiveTwoPaneLayout` (**Editor** ↔ **2D Preview** segmented toggle on Android phones; resizable split pane on tablets/desktop).
- **Program Loaded (`ProgramLoadedScreenUi.kt`):**
  - Adaptive layout:
    - Expanded (`>= 840.dp`): resizable `HorizontalSplitPane` (2D Canvas / Editor `VerticalSplitPane` ↔ Machine DRO & Status panel).
    - Compact / Medium (`< 840.dp`): 3-way `SingleChoiceSegmentedButtonRow` (**Preview** | **Code** | **Machine**) so the 2D canvas, syntax-highlighted G-code, and DRO each get full touch screen space.
- **Program Picker (`ProgramsScreenUi.kt` & `FileSystemView.kt`):**
  - Material 3 Expressive tonal cards, rounded file rows, adaptive list/detail navigation with back bar.

## Phase 3: Manual Turning Screen (`screen/manual/`)
- Replace fixed desktop rows in `ManualTurningHeader` / `ManualTurningFooter` with responsive `BoxWithConstraints` / `FlowRow` card grids (`ExpressivePanelCard`).
- Upgrade Spindle, Feed, Taper, Handwheels, Virtual Limits, and WCS cards to Material 3 Expressive (`FilledTonalButton`, `SingleChoiceSegmentedButtonRow`, `ElevatedCard`, tabular monospace DRO readouts).
- Upgrade `ModalBottomSheet` to `extraLarge` (`28.dp`) top corners and touch-friendly drag handle.

## Phase 4: Tools & Status Screens (`screen/tools/` & `screen/status/`)
- Replace fixed lists/tables with responsive `LazyVerticalGrid(GridCells.Adaptive(minSize = 300.dp))` and Material 3 Expressive cards for Tool Holders, Lathe Tools, Cutting Inserts, and Feeds & Speeds.
- Clean up all remaining deprecated `Divider` usages in `screen/tools/`.
- Upgrade `StatusScreen` with responsive Material 3 Expressive status cards and high-contrast E-Stop / Power / Homed / Mode chips.
