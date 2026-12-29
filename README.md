# LeapBoost

Fork von [BoostX](https://github.com/AumGupta/BoostX) (MIT-Lizenz), basierend auf dem Stand des
Forks [Basio96547/BoostX](https://github.com/Basio96547/BoostX) (UI, Modus-Sounds, Feature-Schalter,
Geräteprofile, Hardware-Headroom, Systemweit-Aufnahme). Angepasst für Android 11:

- UI inklusive wie im Basio-Fork; der Louder-Schalter schaltet 0 ↔ 5f (50 % des Headroom).
- Die System-Lautstärke wird nicht verändert.
- „Start on Boot“ (Schalter in der App) startet den Service nach `BOOT_COMPLETED`/`QUICKBOOT_POWERON` und stellt den gespeicherten Schalterstand wieder her.
- `targetSdk = 30`, `minSdk = 24`, Paket `com.example.leapboost`.

Build: `./gradlew assembleDebug` (JDK 17, Android SDK 35) oder GitHub Actions.
Debug-APK: `apk/LeapBoost-2.2-debug.apk`.
