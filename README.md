# UniType Pro

A fully offline Android pinyin input-method prototype.

## Current features
- Android IME service with QWERTY input, Chinese/English toggle, candidate strip, backspace, punctuation, space and editor-action/enter handling.
- Offline pinyin phrase segmentation and candidate ranking using a bundled starter vocabulary.
- Local SQLite learning: selected pinyin/phrase pairs are stored on-device and ranked ahead of built-in candidates.
- Minimum Android API 23; compiled against Android SDK 35.

## Privacy / networking
- The app manifest does not declare `android.permission.INTERNET`.
- No cloud inference, telemetry, analytics, remote dictionary, account, or online update code is included.
- User phrase history stays in the app's local SQLite database.

## Build
Open the project in Android Studio with JDK 17 and Android SDK 35, then build the `:app` debug variant. GitHub Actions also runs unit tests, verifies the manifest network-permission restriction, builds the debug APK, and publishes it as the `UniType-Pro-debug` workflow artifact.

## Known limitations
This is an offline pinyin IME alpha, **not yet a production-grade AI keyboard**. The bundled dictionary is small and hand-curated; out-of-vocabulary input may remain as Latin text. It does not yet include a neural language model, fuzzy-pinyin correction, handwriting, voice input, numeric/symbol pages, or a large licensed dictionary corpus.

Next milestones:
1. Integrate a larger dictionary with a clearly compatible license and attribution.
2. Improve syllable segmentation, contextual ranking, fuzzy pinyin and user-phrase management.
3. Add optional on-device language-model inference with model files shipped locally and no network dependency.
4. Test installation and IME behavior on Android 15/16 vendor ROMs and different editor fields.

The runtime app is designed to work without network access; first-time Android Studio builds may still need to download standard build dependencies.
