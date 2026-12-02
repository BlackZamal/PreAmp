# PreAmp

Premium native Android music player by BlackZamal.

## Version 0.2.0 — development foundation

Kotlin, Jetpack Compose, Material 3 and AndroidX Media3. AMOLED dark UI with orange accents.

Included: local MediaStore audio scan, runtime audio permission flow, song list, ExoPlayer-backed MediaSession service, MediaController connection, basic play/pause/next/previous controls, and GitHub Actions debug-build workflow.

Not yet complete or verified: album/artist grouping, functional seek bar, DSP equalizer, bit-perfect output, Hi-Res capability verification, lyrics, ReplayGain, crossfade, gapless validation, release signing and Play Store publication.

**Audio accuracy note:** FLAC/WAV support alone does not guarantee bit-perfect or true Hi-Res output. Android routing, decoder, device and DAC capabilities must be measured before making those claims.

## Build
Open in Android Studio with JDK 17 and Android SDK 35. Run `gradle :app:assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub
Push to `main`, `master` or `develop`; `.github/workflows/android-build.yml` builds a debug APK and uploads it as an artifact. This repository does not contain signing keys or secrets.

## License
MIT — see [LICENSE](LICENSE).
