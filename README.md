# NotfallGuide

## Projektbeschreibung

NotfallGuide ist eine Anwendung zur Unterstützung bei Alltag-Notfällen. Die App stellt einfache Fragen und zeigt danach passende Handlungsschritte und, falls nötig, die richtige Schweizer Notrufnummer an.

Die App ersetzt keine medizinische Diagnose. Sie soll Laien im ersten Moment unterstützen, bis professionelle Hilfe übernimmt.

Im MVP wichtig:

- einfache Schritt-für-Schritt-Navigation
- lokal gespeicherte Notfall-Leitfäden
- grosse UI-Buttons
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

## 1. Ziel

Das Testkonzept beschreibt, wie NotfallGuide getestet wird. Ziel ist, dass die relevanten Teile der Anwendung systematisch geprüft werden. Im Fokus stehen vor allem Klassen mit Domänen- oder Verarbeitungslogik, weil dort die wichtigsten Fehler entstehen können.

Besonders wichtig sind:

- Leitfäden müssen korrekt geladen werden.
- Navigation zwischen Notfall-Schritten muss funktionieren.
- Fehlerhafte Eingaben oder Daten dürfen die App nicht abstürzen lassen.
- Äquivalenzklassen müssen klar definiert und mit konkreten Tests abgedeckt werden.
- Testobjekte sollen möglichst isoliert getestet werden, z. B. mit Mocks oder kleinen Testdateien.

## 2. Was wird getestet?

Getestet werden vor allem die Klassen aus dem Klassendiagramm, die eigene Logik enthalten:

- `Node`: speichert einen Leitfaden-Schritt mit Titel, Inhalt und auswählbaren Optionen.
- `GuideOption`: speichert eine auswählbare Option und die Ziel-Node.
- `NodeCreator` / `FileNodeCreator`: sucht, liest und erstellt Nodes aus der Datei.
- `GuidePageController`: baut die aktuelle Seite auf und navigiert zum nächsten Schritt.
- `LanguageSelector`: verwaltet die aktuelle Sprache und den Sprachwechsel.

Weniger wichtig für Unit-Tests sind Klassen, die fast nur JavaFX starten oder anzeigen. Diese werden eher über manuelle Akzeptanztests geprüft.

Nicht getestet wird die medizinische Richtigkeit der Texte. Diese muss separat fachlich überprüft werden. Auch echte Telefonanrufe, Standortfunktionen und KI-Funktionen sind nicht Teil des MVP.

## 3. Wie wird getestet?

Wir testen hauptsächlich mit automatisierten JUnit-Tests. Die Tests sollen möglichst isoliert sein:

- `FileNodeCreator` wird mit kleinen Testdateien getestet.
- `GuidePageController` soll mit einem Mock-`NodeCreator` getestet werden, damit die UI-Navigation unabhängig von echten Dateien geprüft werden kann.
- `LanguageSelector` wird ohne JavaFX getestet.
- `Node` und `GuideOption` werden als Datenobjekte direkt getestet.

Manuelle Tests verwenden wir nur für komplette Abläufe, bei denen die Bedienung und Darstellung wichtig ist.

## 4. Wann und von wem wird getestet?

Tests werden während der Entwicklung geschrieben. Wer eine Klasse erweitert oder ändert, ergänzt auch die passenden Tests.

Vor einer Abgabe:

1. `./gradlew test` ausführen
2. wichtigste Notfallpfade manuell durchklicken
3. prüfen, ob neue Äquivalenzklassen auch konkrete Tests haben

## 5. Äquivalenzklassen und Test-Cases

### NodeCreator / FileNodeCreator

Diese Klassen sind wichtig, weil sie die Leitfäden aus der Datei laden. Fehler hier würden dazu führen, dass falsche oder keine Notfall-Schritte angezeigt werden.

Äquivalenzklassen:

- gültige Node-ID: Node existiert und ist vollständig.
- unbekannte Node-ID: Node existiert nicht.
- ungültige Node-ID: ID ist leer oder `null`.
- fehlerhafte Datei: Datei fehlt, Delimiter ist falsch oder Pflichtfelder fehlen.

Test-Cases:

1. Positiv: `getNode("unconscious.start")` mit gültiger Testdatei.
   Erwartung: Node wird gefunden und enthält ID, Titel, Inhalt und GuideOptions.
2. Negativ: `getNode("missing.node")`.
   Erwartung: Keine Node wird zurückgegeben, die App stürzt nicht ab.
3. Negativ: `getNode("")` oder `getNode(null)`.
   Erwartung: Die Eingabe wird kontrolliert behandelt.
4. Negativ: Datei mit falschem Delimiter oder fehlendem Titel.
   Erwartung: Fehlerhafte Daten werden nicht als gültige Node verwendet.

Isolation / Mocking:

- Für `FileNodeCreator` werden kleine, vorbereitete Testdateien verwendet.
- Andere Klassen sollen `NodeCreator` mocken, statt echte Dateien zu lesen.

### GuidePageController

`GuidePageController` ist wichtig, weil dort die Navigation durch den Entscheidungsbaum passiert.

Äquivalenzklassen:

- gültiger Start-Node
- GuideOption mit gültiger Ziel-Node
- GuideOption mit fehlender Ziel-Node
- Zurück-Navigation ohne Verlauf
- zirkulärer oder sehr langer Pfad

Test-Cases:

1. Positiv: gültige Start-Node anzeigen.
   Erwartung: Titel, Text und UI-Buttons werden angezeigt.
2. Negativ: GuideOption zeigt auf unbekannte Node.
   Erwartung: App bleibt bedienbar und zeigt keinen falschen Leitfaden.
3. Negativ: Zurück-Aktion ohne History.
   Erwartung: Kein Absturz, definierter Zustand bleibt erhalten.
4. Negativ: zirkulärer oder sehr langer Pfad.
   Erwartung: Navigation bleibt kontrolliert.

Isolation / Mocking:

- `GuidePageController` soll mit einem Mock-`NodeCreator` getestet werden.
- Der Mock liefert gezielt gültige Nodes, fehlende Nodes oder fehlerhafte Pfade.

### GuideOption

`GuideOption` ist wichtig, weil jede Option bestimmt, zu welchem nächsten Schritt navigiert wird.

Äquivalenzklassen:

- GuideOption mit Text und Ziel-ID
- GuideOption ohne Text
- GuideOption ohne Ziel-ID
- GuideOption mit Ziel-ID, aber fehlender Ziel-Node

Test-Cases:

1. Positiv: GuideOption `Ja` mit Ziel `call.144`.
   Erwartung: GuideOption ist gültig.
2. Negativ: GuideOption ohne Text.
   Erwartung: GuideOption wird nicht akzeptiert.
3. Negativ: GuideOption ohne Ziel-ID.
   Erwartung: Es wird nicht ins Leere navigiert.
4. Negativ: GuideOption zeigt auf fehlende Node.
   Erwartung: Fehler wird spätestens bei der Navigation behandelt.

Isolation / Mocking:

- `GuideOption` kann direkt als einzelnes Objekt getestet werden.
- Für Ziel-Node-Prüfungen kann ein Mock-`NodeCreator` verwendet werden.

### LanguageSelector

`LanguageSelector` ist wichtig, weil die App mindestens Deutsch und Englisch unterstützen soll.

Äquivalenzklassen:

- unterstützte Sprache: Deutsch oder Englisch
- nicht unterstützte Sprache
- `null` als Sprache
- fehlende Übersetzung

Test-Cases:

1. Positiv: Wechsel von Deutsch zu Englisch.
   Erwartung: Aktuelle Sprache wird geändert.
2. Negativ: Wechsel auf nicht unterstützte Sprache.
   Erwartung: Fallback wird verwendet oder Eingabe wird abgelehnt.
3. Negativ: `null` als Sprache.
   Erwartung: Kein Absturz.
4. Negativ: Übersetzung fehlt.
   Erwartung: Es wird kein leerer Notfalltext angezeigt.

Isolation / Mocking:

- Der Sprachwechsel wird ohne JavaFX getestet.
- Testdaten enthalten bewusst vollständige und unvollständige Übersetzungen.

## 6. Manuelle Akzeptanztests

Manuelle Tests prüfen nur die wichtigsten kompletten Abläufe:

1. Bewusstlose Person:
   App starten, "Anderen helfen" wählen, Fragen beantworten.
   Erwartung: Sofortmassnahmen und falls nötig 144 werden angezeigt.
2. Vergiftung:
   Vergiftungsleitfaden öffnen.
   Erwartung: passende Schritte und 145 werden angezeigt.
3. Atemnot auf Englisch:
   Sprache wechseln und Atemnot-Leitfaden öffnen.
   Erwartung: englische Texte werden angezeigt.

## 7. Begründung der Auswahl

Der Fokus liegt auf `FileNodeCreator`, `GuidePageController`, `GuideOption` und `LanguageSelector`, weil diese Klassen die eigentliche Verarbeitungslogik enthalten. Wenn dort Fehler passieren, kann die App falsche Schritte anzeigen, ins Leere navigieren oder bei fehlerhaften Daten abstürzen.

Die Äquivalenzklassen decken deshalb jeweils gültige Eingaben, ungültige Eingaben, fehlende Daten und Randfälle ab. Zusätzlich werden viele negative Tests geplant, weil gerade fehlerhafte Dateien, fehlende Ziel-Nodes oder falsche Spracheinstellungen realistische Fehlerquellen sind.

## 8. Zusammenfassung

NotfallGuide wird vor allem mit automatisierten JUnit-Tests getestet. Die wichtigsten Testobjekte werden isoliert geprüft, indem Testdateien oder Mock-Objekte verwendet werden. Manuelle Tests ergänzen das Konzept nur für wenige komplette App-Abläufe. So bleibt das Testkonzept übersichtlich, deckt aber die wichtigsten Domänen- und Verarbeitungsfälle nachvollziehbar ab.
