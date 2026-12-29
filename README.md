# LeapBoost

Fork von [BoostX](https://github.com/AumGupta/BoostX) (MIT-Lizenz), basierend auf dem Stand des
Forks [Basio96547/BoostX](https://github.com/Basio96547/BoostX) (UI, Modus-Sounds, Feature-Schalter,
Geräteprofile, Hardware-Headroom, Systemweit-Aufnahme). Angepasst für Android 11:

- UI inklusive, aber der Boost wird beim Öffnen und beim Booten auf 50 % gesetzt (5 von 10).
- Die System-Lautstärke wird nicht verändert.
- Autostart nach `BOOT_COMPLETED`/`QUICKBOOT_POWERON` ist immer aktiv, unabhängig vom Schalter in der App.
- `targetSdk = 30`, `minSdk = 24`, Paket `com.example.leapboost`.

Build: `./gradlew assembleDebug` (JDK 17, Android SDK 35) oder GitHub Actions.
Debug-APK: `apk/LeapBoost-2.0-debug.apk`.
