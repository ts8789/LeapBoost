# LeapBoost

Fork von [BoostX](https://github.com/AumGupta/BoostX) (MIT-Lizenz), umgebaut für Android 11:

- Keine Oberfläche: Beim Öffnen startet der Foreground-Service und die App minimiert sich sofort.
- Startet immer mit 50 % Boost (halbe BoostX-Spanne = 5 von 10).
- Die Lautstärke wird nicht verändert.
- Läuft mit `START_STICKY` im Hintergrund weiter, bis die Benachrichtigung gestoppt wird.
- Autostart: startet nach dem Hochfahren des Geräts automatisch (`BOOT_COMPLETED`).

Build: `./gradlew assembleDebug` (JDK 21, Android SDK 36) oder GitHub Actions.
