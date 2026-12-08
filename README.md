# Credits

A small Android app I built for my own personal use to track my co-working space credits.
It reads the check-in / check-out notifications from my co-working app and logs each visit
automatically, so I can see how many credits I've used.

This is a personal project. It is not affiliated with, endorsed by, or connected to any company.

## Building the APK

**With GitHub Actions:** every push runs the "Build APK" workflow (about 1-3 minutes).
The APK is published under **Releases → latest** as `Credits.apk`.

**With Android Studio:** open the folder → Build → Build APK(s).
Output: `app/build/outputs/apk/debug/app-debug.apk`

## First-time setup on the phone

1. Install the APK (allow "Install unknown apps" if asked).
2. Open the app and tap "Get started".
3. Tap "Allow notification access" and turn on **Credits** in the list.

After that, check-ins and check-outs are saved automatically.

## Files

- `app/src/main/assets/index.html` — app UI and logic
- `app/src/main/java/` — notification listener, WebView host and on-device data storage
