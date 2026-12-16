# PhyKey

**PhyKey** is a lightweight Android utility that brings essential software-keyboard typing conveniences to hardware and physical keyboards.

Android's native physical keyboard support often lacks basic quality-of-life text formatting features that mobile users rely on. PhyKey bridges that gap seamlessly in the background.

## Features

- **Double-Space to Period:** Quickly tap the `Spacebar` twice to automatically insert a period followed by a space (`. `).
- **Auto-Capitalization:** Automatically capitalizes the next letter typed after sentence-ending punctuation (`.`, `!`, `?`).
- **Quick Settings Tile:** Includes a native Android `TileService` so you can toggle PhyKey on or off directly from your Quick Settings shade with a single tap.

## Requirements

- Android device (Android 7.0 / API 24 or higher recommended for Quick Settings Tile support)
- External Bluetooth or USB physical keyboard (or built-in hardware keyboard)

## Installation

### From Releases
1. Download the latest `.apk` from the [Releases](https://github.com/parth-menon/phykey/releases) page.
2. Install the APK on your Android device (allow installation from unknown sources if prompted).

# Setup & Usage
1. **Enable Permissions**: Open PhyKey and grant the required Accessibility / Input service permissions so it can intercept and format physical keystrokes.

2. **Add the Quick Settings Tile (Optional)**:
   - Swipe down twice from the top of your screen to open the Quick Settings panel.
   - Tap the Edit (pencil) icon.
   - Drag the PhyKey tile into your active tiles area.
3. **Start Typing**: Connect your physical keyboard and type normally—double-tap `Space` for a period, and start new sentences after `.`, `!`, or `?` with automatic capitalization.

# Contributing
Contributions, bug reports, and feature requests are welcome! Feel free to open an issue or submit a pull request.

# License
This project is open source. See the LICENSE file for details.
