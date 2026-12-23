# ASM Live Wallpaper 0.4.2

Android live wallpaper source project for ASM (Android System Monitor).

## UI changes in 0.4.2
- Uses content-led, asymmetric card proportions rather than equal-sized dashboard tiles.
- Battery remains a wide information card; processor and memory receive more room for their denser data.
- Network, thermal, storage, GPU and uptime cards use distinct widths and heights.
- Left and right content tracks advance independently to avoid aligned row bottoms.
- Reserves the upper lock-screen region for the native clock, notifications and biometric UI.

## Build APK
The project is configured for GitHub Actions. Push the project contents to a GitHub repository, then run **Actions → Build ASM APK**. Download the `ASM-LiveWallpaper-debug` artifact. The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

Build requirements: JDK 17, Gradle 8.11.1, Android SDK platform 35 and build-tools 35.0.0.

## Platform limits
Android live wallpapers cannot universally draw independently over Samsung's native lock-screen clock, notifications or fingerprint UI. This project draws within the wallpaper surface and leaves the upper lock-screen region clear. Hardware fields depend on Android permissions and device exposure; GPU utilization may be unavailable.
