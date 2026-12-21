# UniType Pro

A fully offline Android IME project.

## Privacy / networking
- No `INTERNET` permission is declared in the manifest.
- No cloud inference, analytics, telemetry, remote dictionary, or update check is implemented.
- The starter keyboard and its seed lexicon run locally.

## Build
Open this repository in Android Studio (JDK 17, Android SDK 35) and build the `:app` debug variant.

## Current status
This is the first runnable scaffold, not yet a feature-complete replacement for UnimeType. The current seed lexicon is intentionally tiny. Next milestones:
1. Import and validate a properly licensed Chinese pinyin dictionary.
2. Implement segmentation, lattice search, and Viterbi ranking.
3. Add local user phrase/frequency learning with SQLite.
4. Add offline fuzzy-pinyin and full-width punctuation.
5. Add optional on-device language-model support without network dependencies.

Target: ARM64 Android, API 23+.
