# Credits (Letswork auto check-in)

Android app: co-working credits tracker. Letswork ki "Checked In" / "Checked Out"
notification aate hi check-in aur check-out khud save ho jata hai.

## APK banana

**GitHub se (computer ki zaroorat nahi):** is folder ko apne GitHub repo me push karein.
Actions tab me "Build APK" khud chalega (3-5 minute). Phir repo ke **Releases → latest**
se `Credits.apk` phone par download karein.

**Android Studio se:** folder open karein → Build → Build APK(s).
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Phone par (sirf pehli dafa)

1. APK install karein ("Install unknown apps" ki ijazat maange to de dein).
2. App kholein → setup me "Get started".
3. "Allow notification access" dabayein → list me **Credits** on karein.

Bas. Iske baad Letswork me check-in / check-out karte hi app me save ho jayega.

## Files

- `app/src/main/assets/index.html` — poori app ka UI aur logic
- `LetsworkListener.java` — Letswork ki notifications parhta hai
- `MainActivity.java` — WebView + data save (phone ke andar)
