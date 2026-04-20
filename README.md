# NotfallGuide

## Projektbeschreibung

NotfallGuide ist eine App für Alltag-Notfälle. Die App stellt einfache Fragen und zeigt danach passende Handlungsschritte und, falls noetig, die richtige Schweizer Notrufnummer an.

Die App ersetzt keine medizinische Diagnose. Sie soll Laien im ersten Moment unterstützen, bis professionelle Hilfe uebernimmt.

Im MVP wichtig:

- einfache Schritt-für-Schritt Navigation
- lokal gespeicherte Notfall-Leitfäden
- grosse Buttons
- Deutsch und Englisch
- Szenarien wie Bewusstlosigkeit, Atemnot, starke Blutung, Brustschmerz, Verschlucken, Verbrennung, Vergiftung und Sturzverletzung

## Projekt starten und testen

```bash
./gradlew run
```

```bash
./gradlew test
```

# Testkonzept NotfallGuide

Das Testkonzept beschreibt, wie NotfallGuide getestet wird. Ziel ist, dass Leitfaeden korrekt geladen werden, die Navigation zwischen den Schritten funktioniert und die App bei fehlerhaften Daten nicht abstuerzt.

## 2. Was wird getestet?

Getestet werden vor allem die Klassen aus dem Klassendiagramm:

- `Node`
- `Button`
- `NodeCreator` / `FileNodeCreator`
- `GuidePage`
- `HomePage`
- `LanguageController`

Nicht getestet wird die medizinische Richtigkeit der Texte. Diese muss separat fachlich ueberprueft werden. Auch echte Telefonanrufe, Standortfunktionen und KI-Funktionen sind nicht Teil des MVP.

## 3. Wie wird getestet?

Wir testen hauptsächlich mit automatisierten JUnit-Tests.

Automatisierte Tests:

- Laden von Nodes
- fehlerhafte oder fehlende Node-IDs
- Buttons und Ziel-Nodes
- fehlerhafte Dateien
- Sprachwechsel

Manuelle Tests:

- kompletter Ablauf eines Notfallpfads
- Anzeige der passenden Notrufnummer
- kurze Kontrolle, ob die App für Benutzer:innen verständlich wirkt

## 4. Wann und von wem wird getestet?

Tests werden während der Entwicklung geschrieben. Wer eine Klasse erweitert oder aendert, ergaenzt auch die passenden Tests.

Vor einer Abgabe:

1. `./gradlew test` ausführen
2. wichtigste Notfallpfade manuell durchklicken
3. prüfen, ob neue Äquivalenzklassen auch Tests haben

## 5. Äquivalenzklassen und geplante Tests

### NodeCreator / FileNodeCreator

Äquivalenzklassen:

- gültige Node-ID
- unbekannte Node-ID
- leere oder `null` Node-ID
- fehlerhafte Datei

Geplante Tests:

1. Positiv: `getNode("unconscious.start")` mit gültiger Datei -> Node wird gefunden.
2. Negativ: `getNode("missing.node")` -> keine Node wird zurückgegeben.
3. Negativ: `getNode("")` oder `getNode(null)` -> Eingabe wird kontrolliert behandelt.
4. Negativ: Datei mit falschem Delimiter oder fehlendem Titel -> Daten werden nicht als gueltige Node verwendet.

### GuidePage

Äquivalenzklassen:

- gültiger Start-Node
- Button mit gültiger Ziel-Node
- Button mit fehlender Ziel-Node
- Zurück ohne Verlauf

Geplante Tests:

1. Positiv: gültige Start-Node anzeigen -> Titel, Text und Buttons werden angezeigt.
2. Negativ: Button zeigt auf unbekannte Node -> App bleibt bedienbar.
3. Negativ: Zurück-Aktion ohne History -> kein Absturz.
4. Negativ: zirkulärer oder sehr langer Pfad -> Navigation bleibt kontrolliert.

### Button

Äquivalenzklassen:

- Button mit Text und Ziel-ID
- Button ohne Text
- Button ohne Ziel-ID
- Button mit Ziel-ID, aber fehlender Ziel-Node

Geplante Tests:

1. Positiv: Button `Ja` mit Ziel `call.144` -> Button ist gültig.
2. Negativ: Button ohne Text -> Button wird nicht akzeptiert.
3. Negativ: Button ohne Ziel-ID -> keine Navigation ins Leere.
4. Negativ: Button zeigt auf fehlende Node -> Fehler wird behandelt.

### LanguageController

Äquivalenzklassen:

- Deutsch oder Englisch
- nicht unterstützte Sprache
- `null` als Sprache
- fehlende Übersetzung

Geplante Tests:

1. Positiv: Wechsel von Deutsch zu Englisch -> Texte wechseln.
2. Negativ: Wechsel auf nicht unterstützte Sprache -> Fallback wird verwendet.
3. Negativ: `null` als Sprache -> kein Absturz.
4. Negativ: Übersetzung fehlt -> kein leerer Notfalltext.

## 6. Manuelle Akzeptanztests

1. Bewusstlose Person: App starten, "Anderen helfen" wählen, Fragen beantworten -> Sofortmassnahmen und falls nötig 144 werden angezeigt.
2. Vergiftung: Vergiftungsleitfaden öffnen -> passende Schritte und 145 werden angezeigt.
3. Atemnot auf Englisch: Sprache wechseln und Atemnot-Leitfaden öffnen -> englische Texte werden angezeigt.

## 7. Zusammenfassung

NotfallGuide wird vor allem mit JUnit-Tests getestet. Der Fokus liegt auf dem Laden der Leitfäden, der Navigation, Buttons und Sprache. Manuelle Tests nutzen wir nur für wenige komplette Ablaufe.
