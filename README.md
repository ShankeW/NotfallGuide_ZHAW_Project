# Team & Contributions
This was a team project developed for the Software-Project Module at **ZHAW (Zurich University of Applied Sciences)**.
## **My primary contributions:** 
 - Configuring Gradle for the project (Mockito, JavaFX).
 - Creating tests with mockito framework.

# NotfallGuide

NotfallGuide ist eine JavaFX-Anwendung zur Unterstützung bei Alltag-Notfällen. Die App stellt einfache Fragen und zeigt passende Handlungsschritte sowie die relevanten Schweizer Notrufnummern an.

Die Anwendung ersetzt keine medizinische Diagnose. Sie unterstützt Laien im ersten Moment, bis professionelle Hilfe übernimmt.

## Voraussetzungen

- Java 21
- Gradle Wrapper aus dem Repository
- macOS, Linux oder Windows mit grafischer JavaFX-Umgebung
- Keine externe Datenbank und kein Internetzugang notwendig

## Starten und Testen

Anwendung starten:

```bash
./gradlew run
```

Automatische Tests ausführen:

```bash
./gradlew clean test
```

Testabdeckung erstellen:

```bash
./gradlew jacocoTestReport
```

Der HTML-Coverage-Report liegt danach unter `build/reports/jacoco/test/html/index.html`.

## MVP-Funktionalität

- Schritt-für-Schritt-Navigation durch einen datengetriebenen Notfall-Leitfaden
- lokal gespeicherte Leitfäden in `src/main/resources/nodes.csv`
- grosse UI-Elemente für die wichtigsten Entscheidungen
- Deutsch und Englisch via ResourceBundles
- Szenarien: Bewusstlosigkeit, Atemnot, Brustschmerz, starke Blutung, Verschlucken, Verbrennung, Vergiftung und Sturzverletzung
- Notrufhinweise für 144 (CH), 112 (EU) und 145
- Zurück-Navigation im Guide

Die Nummern `144 (CH)` und `112 (EU)` auf der Startseite sind bewusst als auffällige Anzeige umgesetzt, nicht als Telefon-Buttons. Die App löst keine echten Anrufe aus.

## Branching-Modell

Wir verwenden [GitHub Flow](https://docs.github.com/en/get-started/using-github/github-flow).

Typischer Ablauf:

1. Feature-Branch ab `master` erstellen.
2. Änderung mit passenden Tests umsetzen.
3. Branch pushen.
4. Pull Request nach `master` erstellen.
5. Review durchführen.
6. Nach grünem Testlauf mergen.

Vor der Abgabe muss `master` der bewertete Stand sein. Der finale Commit wird mit folgendem Befehl festgehalten:

```bash
git rev-parse HEAD
```

## Architektur

Das Klassendiagramm ist hier abgelegt: [uml/notfallguide.puml](uml/notfallguide.puml).

Die Architektur trennt Datenmodell, Datenquelle und JavaFX-UI:

- `Node` beschreibt einen Schritt im Leitfaden mit Titel, Inhalt und Optionen.
- `GuideOption` beschreibt eine auswählbare Option und die Ziel-Node.
- `NodeCreator` abstrahiert die Datenquelle.
- `FileNodeCreator` liest Nodes aus der CSV-Datei und validiert die Struktur.
- `HomePageController` steuert Startseite und Sprachauswahl.
- `GuidePageController` rendert den aktuellen Node, verarbeitet Optionen und verwaltet die Zurück-Historie.
- `StepInstructionCard` kapselt die Darstellung der nummerierten Handlungsschritte.
- `SceneManager` wechselt zwischen Home- und Guide-Szene.
- `LanguageSelector` verwaltet die unterstützten Sprachen Deutsch und Englisch.

Neue Notfallszenarien sollen möglichst über `nodes.csv` und die passenden Texte in `guide_de.properties` und `guide_en.properties` ergänzt werden. Java-Code ist nur nötig, wenn sich Verhalten oder Darstellung ändern.

## Datenformat `nodes.csv`

Jede Node beginnt mit `Node;<node-id>` und endet mit `End;`.

| Marker | Format | Bedeutung |
|---|---|---|
| `Node` | `Node;start.self` | Start einer Node mit eindeutiger ID |
| `Title` | `Title;start.self.title` | ResourceBundle-Key für den Titel |
| `Content` | `Content;start.self.c1` | ResourceBundle-Key für einen Handlungsschritt |
| `Option` | `Option;option.breathing;breathing` | Button-Text-Key und Ziel-Node |
| `End` | `End;` | Ende der aktuellen Node |

`Title`, mindestens ein `Content` und `End` sind Pflicht. Fehlerhafte Zeilen, fehlende Pflichtfelder, leere Optionsziele oder unbekannte Marker werden vom Parser kontrolliert behandelt. `FileNodeCreator.getNode(...)` gibt dann `Optional.empty()` zurück.

## Testkonzept

Ziel der Tests ist, die datengetriebene Navigation, die Parser-Robustheit, die Sprachlogik und die wichtigsten Modellklassen reproduzierbar zu prüfen.

Automatische Tests werden mit JUnit 5 ausgeführt. JavaFX-Komponenten werden dort getestet, wo eigene Logik enthalten ist. Rein medizinische Korrektheit der Texte wird nicht per Unit-Test bewertet und muss fachlich separat geprüft werden.

### Äquivalenzklassen

| ID | Bereich | Äquivalenzklasse |
|---|---|---|
| FNC-EQ-01 | `FileNodeCreator` | gültige Node-ID in gültiger Datei |
| FNC-EQ-02 | `FileNodeCreator` | unbekannte, leere oder `null`-Node-ID |
| FNC-EQ-03 | `FileNodeCreator` | fehlende Datei oder nicht auffindbare Ressource |
| FNC-EQ-04 | `FileNodeCreator` | falscher Delimiter |
| FNC-EQ-05 | `FileNodeCreator` | fehlende oder malformed Pflichtfelder bei `Title`, `Content`, `Option`, `Node` oder `End` |
| FNC-EQ-06 | `FileNodeCreator` | Node ohne abschliessendes `End` |
| HP-EQ-01 | `HomePageController` | Initialisierung der Startseite |
| HP-EQ-02 | `HomePageController` | unterstützte Sprachwahl |
| GP-EQ-01 | `GuidePageController` | gültiger Start-Node und gültige Ziel-Node |
| GP-EQ-02 | `GuidePageController` | unbekannte oder leere Node-ID |
| GP-EQ-03 | `GuidePageController` | Option zeigt auf fehlende Ziel-Node |
| GP-EQ-04 | `GuidePageController` | Zurück-Navigation |
| GO-EQ-01 | `GuideOption` | gültiger Text und gültige Ziel-ID |
| GO-EQ-02 | `GuideOption` | leerer Text, leere Ziel-ID oder `null`-Werte |
| N-EQ-01 | `Node` | gültige ID, Titel, Content und Option |
| N-EQ-02 | `Node` | leere oder `null`-Werte |
| N-EQ-03 | `Node` | externe Listenmutation |
| LS-EQ-01 | `LanguageSelector` | unterstützte Sprache |
| LS-EQ-02 | `LanguageSelector` | nicht unterstützte Sprache oder `null` |
| LS-EQ-03 | `LanguageSelector` | Sprachwechsel per Cycle und immutable Sprachliste |
| LS-EQ-04 | `LanguageSelector` | fehlender Übersetzungs-Key |
| SM-EQ-01 | `SceneManager` | Szenenwechsel ohne gesetzte Stage |
| SIC-EQ-01 | `StepInstructionCard` | mehrere Schritte und Hervorhebung von Notrufnummern |

### Testfall-Mapping

| ID | Vorbedingung | Eingabe / Aktion | Erwartetes Ergebnis | Testmethode |
|---|---|---|---|---|
| FNC-01 | Standarddatei vorhanden | `findNodePosition("start.self")`, `getNode("start.self")` | Position und vollständige Node werden gefunden | `fnc01FindNodePositionReturnsIndexForValidNodeId`, `fnc01GetNodeReturnsCompleteNodeForValidId` |
| FNC-02 | Standarddatei vorhanden | unbekannte ID | `Optional.empty()` | `fnc02FindNodePositionReturnsEmptyForUnknownNodeId`, `fnc02GetNodeReturnsEmptyForUnknownId` |
| FNC-03 | Standarddatei vorhanden | leere ID | `Optional.empty()` | `fnc03GetNodeReturnsEmptyForEmptyId` |
| FNC-04 | Standarddatei vorhanden | `null` als ID | `Optional.empty()` | `fnc04GetNodeReturnsEmptyForNullId` |
| FNC-05 | Datei fehlt | gültige ID | `Optional.empty()` | `fnc05GetNodeReturnsEmptyWhenFileIsMissing` |
| FNC-06 | Testdatei mit Komma statt Semikolon | gültig wirkende ID | keine Node wird akzeptiert | `fnc06GetNodeReturnsEmptyForWrongDelimiter` |
| FNC-07 | Testdatei mit unvollständiger Option | Node laden | keine Node wird akzeptiert | `fnc07GetNodeReturnsEmptyForMalformedOptionLine` |
| FNC-08 | Testdatei ohne Titel | Node laden | keine Node wird akzeptiert | `fnc08GetNodeReturnsEmptyForMissingTitle` |
| FNC-09 | Testdatei mit leerer Content-Zeile | Node laden | keine Node wird akzeptiert | `fnc09GetNodeReturnsEmptyForMalformedContentLine` |
| FNC-10 | Testdatei ohne `End` | Node laden | keine Node wird akzeptiert | `fnc10GetNodeReturnsEmptyWhenEndMarkerIsMissing` |
| FNC-11 | Testdatei ohne Content | Node laden | keine Node wird akzeptiert | `fnc11GetNodeReturnsEmptyWhenContentIsMissing` |
| FNC-12 | Testdatei mit malformed `Node`-Zeile | Position und Node laden | keine Position und keine Node werden akzeptiert | `fnc12GetNodeReturnsEmptyForMalformedNodeLine` |
| FNC-13 | Testdatei mit malformed `End`-Zeile | Node laden | keine Node wird akzeptiert | `fnc13GetNodeReturnsEmptyForMalformedEndLine` |
| FNC-14 | Testdatei mit blankem Optionsziel | Node laden | keine Node wird akzeptiert | `fnc14GetNodeReturnsEmptyForBlankOptionTarget` |
| HP-01 | Home-FXML-Felder gesetzt | Controller initialisieren | Buttons und Sprachmenü werden konfiguriert | `hp01InitializeConfiguresHomeButtonsAndLanguageMenu` |
| HP-02 | Home-FXML-Felder gesetzt | Englisch wählen | Home-Texte wechseln auf Englisch | `hp02SwitchLanguageUpdatesHomeTexts` |
| GP-01 | Mock liefert Start-Node | Seite bauen | Titel, Text und Option werden angezeigt | `gp01BuildPageShowsValidStartNode` |
| GP-02 | Mock liefert Start- und Ziel-Node | Option anklicken | Ziel-Node wird angezeigt | `gp02ClickingOptionShowsDestinationNode` |
| GP-03 | Mock liefert keine Node | unbekannte ID öffnen | Fehlermeldung wird angezeigt | `gp03BuildPageShowsErrorForUnknownNodeId` |
| GP-04 | Mock liefert keine Node | leere ID öffnen | Fehlermeldung wird angezeigt | `gp04BuildPageShowsErrorForEmptyNodeId` |
| GP-05 | Option zeigt auf fehlendes Ziel | Option anklicken | Fehlermeldung wird angezeigt | `gp05ClickingOptionWithMissingTargetShowsError` |
| GP-06 | Start- und Ziel-Node geöffnet | Zurück-Button auslösen | vorherige Node wird wieder angezeigt | `gp06BackButtonReturnsToPreviousNode` |
| GO-01 | keine | gültiger Text und Ziel-ID | Werte werden gespeichert | `go01GuideOptionStoresContentAndNodeId` |
| GO-02 | keine | leerer oder blanker Text | `IllegalArgumentException` | `go02GuideOptionRejectsBlankContent` |
| GO-03 | keine | `null` für Text oder Ziel-ID | `NullPointerException` | `go03GuideOptionRejectsNullValues` |
| GO-04 | keine | blanke Ziel-ID | `IllegalArgumentException` | `go04GuideOptionRejectsBlankNodeId` |
| N-01 | neue Node | Titel, Content, Option hinzufügen | Werte werden gespeichert | `nodeStoresTitleContentAndGuideOptions` |
| N-02 | keine | leere oder `null`-ID | `IllegalArgumentException` | `nodeRejectsEmptyNodeId` |
| N-03 | Node vorhanden | leerer oder `null`-Titel | `IllegalArgumentException` | `nodeRejectsEmptyTitle` |
| N-04 | Node vorhanden | leerer oder `null`-Content | `IllegalArgumentException` | `nodeRejectsEmptyContent` |
| N-05 | Node vorhanden | `null`-Option | `NullPointerException` | `nodeRejectsNullGuideOption` |
| N-06 | Node vorhanden | Rückgabelisten extern verändern | `UnsupportedOperationException` | `nodeReturnsReadOnlyLists` |
| LS-01 | Deutsch aktiv | Englisch wählen | aktuelle Locale ist Englisch | `ls01SwitchLocaleChangesSupportedLocale` |
| LS-02 | Deutsch aktiv | Französisch wählen | Locale bleibt Deutsch | `ls02SwitchLocaleIgnoresUnsupportedLocale` |
| LS-03 | Deutsch aktiv | `null` wählen | Locale bleibt Deutsch | `ls03SwitchLocaleIgnoresNull` |
| LS-04 | Deutsch aktiv | zweimal `cycleLocale()` | Englisch, danach Deutsch | `ls04CycleLocaleCyclesThroughSupportedLocales` |
| LS-05 | keine | unterstützte Sprachen abfragen und ändern wollen | Liste enthält Deutsch/Englisch und ist immutable | `ls05GetSupportedLanguagesReturnsImmutableSupportedLocales` |
| LS-06 | gültiges ResourceBundle | fehlenden Key abfragen | `MissingResourceException` | `ls06MissingTranslationThrowsException` |
| SM-01 | keine Stage gesetzt | `switchToHome()` | kein Crash, Warnung im Log | `sm01SwitchToHomeWithoutStageDoesNotThrow` |
| SM-02 | keine Stage gesetzt | `switchToGuide("start.self")` | kein Crash, Warnung im Log | `sm02SwitchToGuideWithoutStageDoesNotThrow` |
| SIC-01 | drei Schritte | Card erzeugen | drei Step-Zeilen und Texte vorhanden | `sic01CreatesOneStepRowForEachInstructionLine` |
| SIC-02 | Schritt enthält `144` | Card erzeugen | Text erhält Emergency-Style | `sic02HighlightsEmergencyNumberInstructions` |

### Manuelle Akzeptanztests

| ID | Ablauf | Erwartetes Ergebnis | Status |
|---|---|---|---|
| M-00 | `./gradlew clean test` ausführen | Build und automatische Tests laufen fehlerfrei durch | final bestanden am 2026-05-07 |
| M-01 | `./gradlew run` starten | JavaFX-Anwendung startet ohne Compile- oder Ressourcenfehler und zeigt die Startseite | final bestanden am 2026-05-07 |
| M-02 | Startseite prüfen | Titel, Hilfetext, Sprachwahl sowie die Hinweise zu `144 (CH)`, `112 (EU)` und `145` sind sichtbar | final bestanden am 2026-05-07 |
| M-03 | `Anderen helfen`, `Reagiert nicht`, `Notruf 144 (CH) vorbereiten` wählen | deutsche Schritt-für-Schritt-Anleitung erscheint, Notrufnummer `144 (CH)` ist klar hervorgehoben | final bestanden am 2026-05-07 |
| M-04 | `Mir selbst helfen`, `Vergiftung`, `Tox Info 145 vorbereiten` wählen | Vergiftungsablauf erscheint, `145` und Tox-Info-Hinweise sind sichtbar | final bestanden am 2026-05-07 |
| M-05 | `Mir selbst helfen` öffnen und nacheinander `Atemnot`, `Brustschmerz`, `Starke Blutung`, `Verschlucken`, `Verbrennung` sowie `Sturz oder Verletzung` prüfen | alle Notfallthemen laden passende Titel und Handlungsschritte ohne fehlende Übersetzungs-Keys | final bestanden am 2026-05-07 |
| M-06 | In einen Unterpunkt navigieren und `Zurück` drücken | vorheriger Schritt wird wieder angezeigt, ohne dass die App neu gestartet werden muss | final bestanden am 2026-05-07 |
| M-07 | Sprache auf Englisch wechseln, `I need help`, `Breathing trouble` wählen | englische Start- und Guide-Texte erscheinen, die Navigation bleibt funktionsfähig | final bestanden am 2026-05-07 |
| M-08 | Startseite neu öffnen und `Mir selbst helfen` sowie `Anderen helfen` vergleichen | beide Einstiege führen in denselben Leitfadenumfang, aber mit passender Selbst- bzw. Fremdhilfe-Einstiegsfrage | final bestanden am 2026-05-07 |

## Entwicklerhinweise

- Gemeinsame Konstanten liegen in `AppConstants`.
- Szenarien werden in `nodes.csv` ergänzt; die Textwerte sind Keys und müssen in `guide_de.properties` und `guide_en.properties` existieren.
- `FileNodeCreator` validiert CSV-Zeilen strikt. Neue Marker brauchen deshalb Code, Tests und Doku.
- `SceneManager` verwendet `java.util.logging.Logger` für technische Ladefehler.
- Sichtbare Benutzerfehler im Guide werden über `guide.error` aus dem ResourceBundle angezeigt.
- Neue Tests müssen in der Mapping-Tabelle unter "Testkonzept" ergänzt werden.

## Bekannte Grenzen und Annahmen

- Die medizinischen Texte sind stark vereinfacht und nicht fachlich zertifiziert.
- Die App löst keine echten Telefonanrufe aus.
- Die Leitfäden werden lokal aus `src/main/resources/nodes.csv` gelesen.
- Fehlende Übersetzungs-Keys werden als Key angezeigt, damit die App nicht abstürzt und fehlende Texte sichtbar bleiben.
- JavaFX-Start kann auf macOS in Tests Warnungen zur App-Aktivierung ausgeben; der Build gilt nur bei grünem Gradle-Testlauf als bestanden.
