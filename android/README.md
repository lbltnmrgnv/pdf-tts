# Android app (MVP)

Package: `com.misha.pdftts`

## Requirements to build
- JDK 17+
- Android Studio (recommended) or Gradle with Android SDK

## What the app will do (MVP)
- Import `.fb2` / `.pdf` via SAF
- Upload to backend `POST /extract`
- Save `bookTitle` + `chunks[]` to Room
- Play via Android TextToSpeech (RU): play/pause, speed, resume
