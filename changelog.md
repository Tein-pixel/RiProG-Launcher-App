# Changelog

## [3.0.3] - 2026-12-20

### Performance and Feature Reduction
- Removed Android home-screen widget hosting, discovery, binding/configuration, previews, and the widget picker Activity.
- Removed widget-only model fields, saved identifiers, sizing paths, and widget-specific runtime lifecycle work.
- Kept app icons, folders, multi-page navigation, freeform positioning, Acrylic theming, and the built-in clock item.
- Moved shared visual-bounds calculations into a general view utility so home-screen geometry remains available without widget support.
- Legacy saved widget entries are ignored safely when loading the home screen.
- Updated the home menu to a balanced two-column layout and incremented the app version to 3.0.3.


## [3.0.2] - 2026-12-20

### Lightweight and Performance
- Removed the redundant wallpaper picker shortcut; wallpaper remains controlled by Android.
- Removed emergency restart and erase-data controls from launcher settings.
- Removed unused 3D tilt state while preserving 2D rotation, scaling, and freeform placement.
- Reduced generated app icon bitmap dimensions to reduce per-icon memory use.
- Removed forced garbage collection from memory trimming.
- Avoided duplicate app reloads while Android replaces an installed package.
- Reused cached Acrylic highlight geometry and reduced blur intensity to lower rendering work.
- Limited widget preview work to one background worker and shut it down with the picker.
- Replaced a full installed-package scan with the launchable-app inventory already loaded by the drawer.
- Made pull-request lint and unit-test failures fail the workflow.

### Preserved
- App drawer, search, alphabetical index, folders, widgets, multi-page home, freeform layout, Acrylic theme, and light/dark modes.


## [3.0.1] - 2026-03-10

### New Features
- **Kotlin Migration**: Entire codebase successfully migrated to Kotlin for improved stability and performance.
- **App Folders**: Added support for creating and managing app folders on the home screen.
- **Acrylic UI Aesthetic**: Introduced a new "Acrylic" theme style featuring real-time blur and glass-morphism effects.
- **Dynamic Page Management**: Added the ability to add new pages to the left or right of the home screen and remove unwanted pages.
- **Advanced App Drawer**:
    - Added an alphabetical quick navigation bar (Index Bar) for faster app discovery.
    - Implemented a search feature with real-time filtering.
    - New long-press context menu for apps (Add to Home, App Info).
- **Home Menu Overlay**: Centralized hub for launcher actions (Widgets, Wallpaper, Settings, Page Management) accessible via long-press on empty home space.
- **Modernized Widget Picker**: Redesigned widget selection interface with per-app categorization.
- **Wallpaper Dimming**: New setting to automatically dim the wallpaper in Dark Mode for better readability.
- **Emergency Tools**: Added "Force Restart" and "Erase Data" options in Settings for troubleshooting.

### Improvements
- **Refined Home Screen Interaction**:
    - Improved freeform layout controller with better transformation handling (Rotation, Scale, Tilt).
    - Optimized grid snapping logic and overlap detection.
    - Added visual grid feedback during drag-and-drop operations.
- **Theme Management**:
    - Enhanced theme engine with better support for System, Light, and Dark modes.
    - Improved status bar contrast handling.
- **Performance & Stability**:
    - Implemented `AppRepository` for more efficient app list management.
    - Added automatic cleanup of home items when applications are uninstalled.
    - Optimized memory usage during app drawer transitions.
- **Project Infrastructure**:
    - Updated Build SDK to 36.
    - Migrated to Gradle Kotlin DSL (`build.gradle.kts`).
    - Standardized project structure into features, core, and data modules.

### Bug Fixes
- Fixed various stability issues when binding and resizing widgets.
- Resolved logic errors that allowed items to overlap unintentionally in non-freeform mode.
- Corrected issues where folder previews would not update correctly after adding or removing apps.
- Fixed app drawer scroll position reset when filtering apps.
