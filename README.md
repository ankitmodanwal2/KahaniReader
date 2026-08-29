# Kahani Reader — Android TXT-to-Audiobook Reader

This Android project reads a Hindi/Unicode `.txt` file with Android's installed TextToSpeech engine and applies story-oriented pacing rather than reading raw text continuously.

## Features
- Android document picker for `.txt`
- Hindi language selection when a Hindi TTS voice is installed
- Story-mode preprocessing: paragraph pauses, dialogue breaks, punctuation pacing
- Play / pause and speed controls
- Resume position saved locally
- Works offline with the installed TTS engine

## Build
Open the folder in Android Studio (Ladybug or newer), let Gradle sync, then Build > Build APK(s).

For best Hindi quality, install a high-quality Hindi neural TTS voice on the phone and select it under Android Settings > Accessibility / Text-to-speech output (wording varies by device).

## Important
The app does not contain a proprietary neural voice. Audio quality depends on the TTS engine/voice selected on the Android device. The app's story-mode pacing is designed to make the same voice feel more like an audiobook.
