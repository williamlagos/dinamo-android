# Dinamo Android

Independent Android testbed repo (extracted from [`dinamo`](https://github.com/williamlagos/dinamo) and based on [`dinamo-android`](https://github.com/williamlagos/dinamo-android)), pivoting toward a **touch-native portrait arcade game experience** built with **Kotlin** and native Android rendering/audio.

![Android](https://img.shields.io/badge/Platform-Android%208.0%2B%20%28API%2026%2B%29-green)
![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.x-purple)
![Gradle](https://img.shields.io/badge/Build-Gradle-blue)

---

## Direction & Roadmap

Originally scaffolded as a 160×144 Game Boy companion inside `dinamo`, this repository now evolves independently as a **touch-native Android testbed**:
- **Full-Screen Portrait Aspect (`9:16` / `9:20`):** Break free from 10:9 retro hardware bounds to utilize modern edge-to-edge smartphone displays.
- **Touch-First Ergonomics:** Direct 1:1 relative finger tracking, swipe-dash evasions, auto-fire options, and zero virtual D-pad clutter or thumb occlusion.
- **Native Android Experiments:** Custom `SurfaceView` / OpenGL ES / Vulkan rendering, procedural `AudioTrack` sound synthesis, haptics (`VibrationEffect`), and optional handheld controller support.

---

## Current Baseline Implementation

The baseline imported from `dinamo` includes:
- Native Kotlin [`GameEngine`](app/src/main/java/com/dinamo/game/GameEngine.kt), [`DinamoView`](app/src/main/java/com/dinamo/game/DinamoView.kt) (`SurfaceView`), [`SoundEngine`](app/src/main/java/com/dinamo/game/SoundEngine.kt) (`AudioTrack`), and [`Palettes`](app/src/main/java/com/dinamo/game/Palettes.kt).
- Procedural waveform audio synthesis and multi-palette rendering.
- Touch, keyboard, and gamepad input wiring via [`MainActivity`](app/src/main/java/com/dinamo/game/MainActivity.kt).

---

## Building and Running

### Prerequisites
- Android SDK (API 35 installed)
- JDK 17+ (JDK 23 supported)

### Build APK
```bash
./gradlew assembleDebug
```

Generated APK:
`app/build/outputs/apk/debug/app-debug.apk`

### Install on Device / Emulator
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
