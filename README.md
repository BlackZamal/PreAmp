# PreAmp

Premium native Android music player by BlackZamal.

## Version 0.4.0 — audio controls foundation

Kotlin, Jetpack Compose, Material 3 and AndroidX Media3. AMOLED dark UI with orange accents.

Included:
- Local MediaStore audio library and runtime permission flow.
- Search across song titles, artists and albums; manual library rescan.
- ExoPlayer-backed MediaSession service and basic transport controls.
- Five-control tone interface connected to Android's device Equalizer effect, plus Bass Boost where supported by the device audio-effect implementation.
- GitHub Actions debug APK workflow.

Audio effects are device/vendor dependent. Some Android devices may not expose a compatible Equalizer or BassBoost implementation, and effect support/quality can vary by output route. The five UI bands are mapped across the available device EQ bands; they are not a guaranteed studio-grade parametric EQ.

Not yet complete or verified: album/artist grouping, functional seek bar, presets, persistent EQ profiles, bit-perfect output, Hi-Res capability verification, lyrics, ReplayGain, crossfade, gapless validation, release signing and Play Store publication.

**Audio accuracy note:** FLAC/WAV support alone does not guarantee bit-perfect or true Hi-Res output. Android routing, decoder, device and DAC capabilities must be measured before making those claims.

## Build

Open in Android Studio with JDK 17 and Android SDK 35. Run `gradle :app:assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub

Push to `main`, `master` or `develop`; `.github/workflows/android-build.yml` builds a debug APK and uploads it as an artifact. This repository does not contain signing keys or secrets.

## License

MIT — see [LICENSE](LICENSE).
