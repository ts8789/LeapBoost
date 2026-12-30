# LeapWoofer

Fork von [BoostX](https://github.com/AumGupta/BoostX), der wiederum auf dem Fork
[Basio96547/BoostX](https://github.com/Basio96547/BoostX) basiert. Angepasst für Android 11:

- UI mit Ready-made Sounds, Feature-Schaltern, Gaming Mode, Start on Boot, Call Boost
- Louder-Schalter: 0 ↔ 6f (60 % des verbleibenden Headroom)
- System-Lautstärke wird nicht verändert, kein Volume-Slider
- Entfernt: Geräteprofile, Akku-Optimierungsdialog, Infosymbol, Hardware-Erkennung,
  System-wide Processing (Capture), manuelle Headroom-Anzeige
- Feste, konservative Headroom-Grenzen pro Ausgabetyp statt Hardware-Erkennung
- Autostart über den „Start on Boot“-Schalter (BOOT_COMPLETED / QUICKBOOT_POWERON)
- Paket `de.meepire.leapwoofer`, `targetSdk = 30`, `minSdk = 24`

Build: `./gradlew assembleRelease` (JDK 17, Android SDK 35). Release wird mit dem Projekt-Keystore signiert (CI über GitHub-Secrets).
APK: `apk/LeapWoofer-00.261230.04-release.apk`.

Versionierung: `xx.yymmdd.zz` (xx Hauptversion, yymmdd Releasedatum, zz Tagesnummer ab 00),
`versionCode = xx·100000000 + yymmdd·100 + zz`.

## Lizenz

LeapWoofer ist wie BoostX unter der **GNU General Public License v3.0 (GPL-3.0)** lizenziert
(siehe [LICENSE](LICENSE)). Das Projekt ist ein Fork von BoostX von AumGupta
(https://github.com/AumGupta/BoostX), der auf dem Fork von Basio96547
(https://github.com/Basio96547/BoostX) basiert. Änderungen sind nur unter derselben Lizenz
(GPL-3.0) erlaubt und der Quellcode muss bei Weitergabe mitgeliefert werden.

Die Benachrichtigung ist Pflicht von Android für den Foreground-Service (Hintergrund-Verstärkung).
