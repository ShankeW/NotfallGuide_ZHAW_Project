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

## Branching-Modell

Wir verwenden als Branching Modell: [Github Flow](https://docs.github.com/en/get-started/using-github/github-flow)

Wir arbeiten mit kurzen Feature-Branches. Änderungen werden nicht direkt auf `master` gemacht, sondern über einen Pull Request gemergt.

Typischer Ablauf:

1. Branch erstellen
2. Änderung umsetzen und committen
3. Branch pushen
4. Pull Request nach `master` erstellen
5. Nach Review mergen

## Klassendiagramm

Das Klassendiagramm ist hier abgelegt: [uml/notfallguide.puml](uml/notfallguide.puml)

## Architekturbegründung

Die Architektur von NotfallGuide ist so aufgebaut, dass die eigentliche Notfall-Logik möglichst einfach erweitert und getestet werden kann. Im Zentrum steht die Klasse `Node`. Ein `Node` beschreibt jeweils einen einzelnen Schritt im Leitfaden, zum Beispiel eine Frage, eine Anweisung oder einen Hinweis. Dadurch entsteht kein fest im Code eingebauter Ablauf, sondern ein datengetriebener Entscheidungsbaum. Jeder `Node` enthält seinen Inhalt und mehrere `GuideOption`-Objekte. Eine `GuideOption` steht für eine auswählbare Möglichkeit und verweist über eine Ziel-ID auf den nächsten `Node`. Dadurch kann ein Schritt eine, zwei oder mehrere Optionen haben. Die Struktur ist deshalb flexibler als ein klassischer Binary Tree mit nur zwei möglichen Nachfolgern.

Die Klasse `GuideOption` ist bewusst von JavaFX-Buttons getrennt. Ein JavaFX-Button ist ein Element der Benutzeroberfläche, während `GuideOption` ein Teil des Datenmodells ist. Diese Trennung verhindert, dass die Fachlogik direkt von der UI abhängt. Der `GuidePageController` kann aus den `GuideOption`-Daten später echte UI-Buttons erzeugen, aber das Modell selbst bleibt unabhängig von JavaFX. Das macht die Klassen verständlicher und einfacher testbar.

Für das Laden der Leitfäden verwenden wir das Interface `NodeCreator`. Die konkrete Implementierung `FileNodeCreator` liest Nodes aus einer Datei. Das Interface ist wichtig, weil der Rest der App nicht wissen muss, woher die Nodes kommen. Aktuell kommen sie aus einer Datei, später könnten sie aber auch aus einer Datenbank, einer API oder einer anderen Datenquelle geladen werden. Zusätzlich erleichtert diese Trennung das Testen: Für Tests des `GuidePageController` kann ein Mock-`NodeCreator` verwendet werden, statt echte Dateien lesen zu müssen.

Die Controller-Klassen sind für die Bedienung und Anzeige zuständig. `HomePageController` verwaltet den Einstieg in die App und die Sprachauswahl. `GuidePageController` zeigt den aktuellen `Node` an, verarbeitet die Auswahl einer `GuideOption` und speichert bei Bedarf den Verlauf für die Zurück-Navigation. Die Fachobjekte wie `Node` und `GuideOption` speichern dagegen nur Daten und enthalten keine UI-Logik. Dadurch bleiben die Verantwortlichkeiten klar getrennt.

Zum umtauschen zwischen den `HomePageController` und den `GuidePageController` bietet die Klasse `SceneManager` zwei statische Methoden an: `SwitchToHome()` und `SwitchToGuide()`.

Diese Architektur wurde gewählt, weil NotfallGuide vor allem aus vielen kurzen Leitfaden-Schritten besteht, die sich im Laufe des Projekts ändern oder erweitern können. Wenn neue Notfallszenarien ergänzt werden, soll möglichst wenig Java-Code angepasst werden müssen. Stattdessen können neue Nodes und Optionen in den Daten ergänzt werden. Gleichzeitig können die wichtigsten Teile der Anwendung isoliert getestet werden: `FileNodeCreator` für das Einlesen der Daten, `Node` und `GuideOption` als Modellklassen, `LanguageSelector` für den Sprachwechsel und `GuidePageController` für die Navigation.

Insgesamt unterstützt die Architektur damit die wichtigsten Ziele des Projekts: klare Verantwortlichkeiten, einfache Erweiterbarkeit, gute Testbarkeit und eine verständliche Struktur für einen regelbasierten Notfall-Leitfaden.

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

- GP-01 gültiger Start-Node
- GP-02 GuideOption mit gültiger Ziel-Node
- GP-03 unbekannte Node-ID
- GP-04 leere Node-ID
- GP-05 GuideOption mit fehlender Ziel-Node

Test-Cases:

1. Positiv GP-01: gültige Start-Node anzeigen.
   Erwartung: Titel, Text und UI-Buttons werden angezeigt.
2. Positiv GP-02: GuideOption zeigt auf gültige Ziel-Node.
   Erwartung: Die Ziel-Node wird angezeigt.
3. Negativ GP-03: unbekannte Node-ID öffnen.
   Erwartung: Eine Fehlermeldung wird angezeigt.
4. Negativ GP-04: leere Node-ID öffnen.
   Erwartung: Eine Fehlermeldung wird angezeigt.
5. Negativ GP-05: GuideOption zeigt auf unbekannte Node.
   Erwartung: App bleibt bedienbar und zeigt keinen falschen Leitfaden.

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
