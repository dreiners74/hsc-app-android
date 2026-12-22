# HSC App für Android und Fire TV

Rahmen-App, die die Vereins-App von https://www.hsc-landwehrhagen.de/app/ im Vollbild zeigt.
Inhalte und Funktionen kommen weiter vom WordPress-Plugin „HSC App“ – die APK muss nur neu
gebaut werden, wenn sich am Rahmen etwas ändert (Symbol, Name, Verhalten der Fernbedienung).

- Fire TV / Android TV: erscheint mit Banner auf der Startseite. Steuerkreuz wählt Knöpfe und
  Links, OK öffnet, Zurück geht eine Seite zurück, Menütaste öffnet das Menü der App.
- Android-Handy/-Tablet: normale App mit Touch-Bedienung.
- Links zu anderen Seiten (nuLiga, Karten, Telefon) öffnen im passenden Programm; gibt es keins
  (oft auf Fire TV), bleiben sie in der App.

## Bauen

Automatisch mit GitHub Actions (`.github/workflows/apk.yml`) bei jedem Push auf `main`:
Actions → letzter Lauf „APK bauen“ → Artefakt **HSC-App-apk** herunterladen (enthält `HSC-App.apk`).

Lokal mit Android Studio: Ordner öffnen, *Build → Generate Signed Bundle / APK* bzw. `gradle assembleRelease`.

## Signatur

`signing/hsc-app.jks` (Alias `hsc-app`). Alle Versionen müssen mit diesem Schlüssel signiert
sein, sonst lässt sich ein Update nicht über die vorhandene App installieren. Datei sicher
aufbewahren. Passwort steht in `app/build.gradle` oder kommt aus der Umgebungsvariable
`HSC_KEYSTORE_PASSWORT`. Repository deshalb privat halten.

## Neue Version

In `app/build.gradle` `versionCode` um 1 erhöhen und `versionName` anpassen, dann pushen.

## Installation auf dem Fire TV Stick

1. Fire TV: Einstellungen → Mein Fire TV → Entwickleroptionen → „Apps unbekannter Herkunft“
   (bzw. „Unbekannte Apps installieren“) für die App **Downloader** erlauben.
   Fehlen die Entwickleroptionen: Einstellungen → Mein Fire TV → Info → 7× auf den Gerätenamen klicken.
2. **Downloader** aus dem Amazon App Store installieren.
3. In Downloader die Adresse der APK eingeben (z. B. Mediathek der Website) → Installieren.

## Installation auf Android-Handys

APK auf das Handy laden und öffnen; beim ersten Mal „Installation aus dieser Quelle zulassen“ bestätigen.
(Alternativ ohne APK: hsc-landwehrhagen.de/app/ in Chrome öffnen → Menü → „App installieren“.)
