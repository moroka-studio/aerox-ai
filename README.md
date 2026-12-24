# AEROX AI

**Geometry Dash Analysis System** by Moroka Studio.

AEROX AI is an Android application focused on real-time analysis of Geometry Dash gameplay.

## Current stage

- [x] Clean Android/Kotlin project structure
- [x] Basic application screen
- [x] GitHub Actions debug build workflow
- [ ] Screen capture with Android MediaProjection
- [ ] Frame processing pipeline
- [ ] Object detection
- [ ] Gameplay analysis

## Stack

- Kotlin
- Android Gradle Plugin 8.7.3
- JDK 17
- Android SDK 35
- Minimum Android SDK 26

## Build

```bash
gradle assembleDebug
```

## Application ID

`com.moroka.aeroxai`

## Development principles

1. Verify screen capture before adding machine learning.
2. Keep capture, image processing, detection, and UI separated.
3. Optimize for Android phones.
4. Avoid unnecessary dependencies.
