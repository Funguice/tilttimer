# TiltTimer

**Put your phone down. Keep it down.**

TiltTimer is a free, fully offline anti-addiction focus timer for Android.
Choose a session from 5 minutes to 5 hours, put your phone down flat, and
leave it there. The tilt sensor stands guard: pick the phone up mid-session
and a warning sound plays until you put it back down.

🌐 Website & download: https://tilttimer.pages.dev
📸 Instagram: [@glacey.tilttimer](https://www.instagram.com/glacey.tilttimer)

## Features

- Sessions from 5 minutes to 5 hours in 5-minute steps, with a short buffer
  before the timer starts
- Screen pinning and a foreground guard that pulls you back if you switch apps
- Finish a session to earn coins, then dress up your pixel fox in the in-app
  shop (fur colors, outfits, headwear, poses and flying pets)
- Home-screen widget with your fox
- Warning sounds, custom audio and volume control, muted by default
- Themes and English / Traditional Chinese interface

TiltTimer needs no account and has no `INTERNET` permission: nothing you do
in the app leaves your phone. Honest limit: Android always lets you unpin
with your PIN, force-stop or uninstall, so TiltTimer adds friction and
ritual rather than a prison.

## Build

Requirements: Android Studio (or JDK 21 + Android SDK 36).

```sh
./gradlew assembleDebug
```

Release builds are unsigned by default. To sign one, set `KEYSTORE_PATH`,
`STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` in your environment and run
`./gradlew assembleRelease`.

## License

[MIT](LICENSE) © 2026 Funguice. Bundled fonts are under the SIL Open Font
License 1.1 (see [NOTICE](NOTICE)).
