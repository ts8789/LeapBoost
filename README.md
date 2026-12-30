# LeapWoofer

Fork von [BoostX](https://github.com/AumGupta/BoostX), der wiederum auf dem Fork
[Basio96547/BoostX](https://github.com/Basio96547/BoostX) basiert. Angepasst für Leapmotor Infotainmentsysteme (basierend auf Android 11):

- UI mit Ready-made Sounds, Feature-Schaltern, Performance Mode
- Louder-Schalter: 0 ↔ 6f (60 % des verbleibenden Headroom)
- System-Lautstärke wird nicht verändert
- Entfernt: Geräteprofile, Akku-Optimierungsdialog, Infosymbol, Hardware-Erkennung,
  System-wide Processing (Capture), manuelle Headroom-Anzeige
- Feste, konservative Headroom-Grenzen pro Ausgabetyp statt Hardware-Erkennung
- Autostart über den „Start on Boot“-Schalter (BOOT_COMPLETED / QUICKBOOT_POWERON)

## Versionierung

`xx.yymmdd.zz` (xx Hauptversion, yymmdd Releasedatum, zz Tagesnummer ab 00),
`versionCode = xx·100000000 + yymmdd·100 + zz`.

## Lizenz

LeapWoofer ist wie BoostX unter der **GNU General Public License v3.0 (GPL-3.0)** lizenziert
(siehe [LICENSE](LICENSE)). Das Projekt ist ein Fork von BoostX von AumGupta
(https://github.com/AumGupta/BoostX), der auf dem Fork von Basio96547
(https://github.com/Basio96547/BoostX) basiert. Änderungen sind nur unter derselben Lizenz
(GPL-3.0) erlaubt und der Quellcode muss bei Weitergabe mitgeliefert werden.

Die Benachrichtigung ist Pflicht von Android für den Foreground-Service (Hintergrund-Verstärkung).
