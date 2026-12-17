# Gutenberg Reader (M322)

Java-Swing-App zum Suchen, Herunterladen und Offline-Lesen von gemeinfreien Büchern von
[Project Gutenberg](https://www.gutenberg.org). Lesestatus und Bewertung werden in einer
SQLite-Datenbank gespeichert.

## Voraussetzungen

| Was | Version | Hinweis |
| --- | --- | --- |
| JDK | 21 | z. B. Oracle JDK 21 oder Eclipse Temurin 21 |
| Maven | 3.x | In IntelliJ schon eingebaut. Nur für die Kommandozeile separat installieren |
| Internet | – | Nur für Suchen und Herunterladen. Lesen, Speichern und Löschen gehen offline |

## Bibliotheken

Maven lädt beide Bibliotheken beim ersten Build automatisch herunter (siehe `pom.xml`).
Es muss nichts von Hand installiert werden.

| Bibliothek | Version | Wofür |
| --- | --- | --- |
| `org.xerial:sqlite-jdbc` | 3.49.1.0 | JDBC-Treiber für die SQLite-Datei |
| `com.google.code.gson:gson` | 2.14.0 | Liest die JSON-Antworten der Gutendex-API |

## Starten in IntelliJ IDEA

1. Projektordner öffnen (*File → Open*, den Ordner mit der `pom.xml` wählen).
   IntelliJ erkennt das Maven-Projekt automatisch.
2. Unter *File → Project Structure → Project* als SDK **Java 21** einstellen.
3. Im Maven-Fenster (rechts) auf **Sync** klicken, damit die Bibliotheken geladen werden.
4. `src/main/java/reader/Main.java` öffnen und starten (grüner Pfeil neben `main`).

## Starten über die Kommandozeile

Im Projektordner (dort, wo die `pom.xml` liegt):

```bash
mvn compile
```

```bash
mvn exec:java -Dexec.mainClass=reader.Main
```

`JAVA_HOME` muss auf das JDK 21 zeigen. Prüfen mit `java -version` und `mvn -v`.

## Datenbank

- **Datei:** `library.db` im Projektordner. Die App öffnet sie über einen relativen Pfad,
  darum muss das **Arbeitsverzeichnis der Projektordner** sein (in IntelliJ ist das die Standardeinstellung).
- **Beispieldaten:** Die mitgelieferte `library.db` enthält fünf Bücher mit Volltext
  (u. a. "Die Verwandlung", "Faust", "Frankenstein") in verschiedenen Status und Bewertungen.
  Die Demo funktioniert damit ganz ohne Internet.
- **Ohne Datei:** Fehlt `library.db`, legt die App sie beim Start leer an.
- **Beispieldaten neu erzeugen:** `library.db` löschen und `reader.SampleData` einmal starten
  (braucht Internet, lädt die Texte direkt von gutenberg.org).

## Programmeinstieg

`reader.Main`

## Bekannte Einschränkung: Gutendex

Suche und "Per ID hinzufügen" nutzen den öffentlichen Server [gutendex.com](https://gutendex.com).
Er ist zeitweise sehr langsam oder antwortet gar nicht. Die App zeigt dann eine Meldung und bleibt bedienbar.
In dem Fall später noch einmal versuchen; ein zweiter Versuch ist oft deutlich schneller.

## Bedienung per Tastatur

In jedem Feld und auf jedem Button ist ein Buchstabe unterstrichen. **Alt + Buchstabe** springt
in das Feld oder löst den Button aus (z. B. Alt+S Tab Suchen, Alt+B Tab Bibliothek,
Alt+R Speichern). In der Suche startet Enter die Suche.

## Projektstruktur

```
src/main/java/reader/
├── Main.java              Startpunkt, verbindet alle Teile
├── SampleData.java        füllt library.db mit Beispieldaten
├── FeatureTest.java       Test für Speichern/Löschen (eigene test.db)
├── model/                 Book, ReadStatus
├── view/                  MainView, BookTableModel (nur Anzeige)
├── controller/            MainController (Logik, Listener, Fehlerbehandlung)
└── data/                  BookDao (SQL), GutenbergClient (HTTP), DaoTest, ClientTest
```

Die Testklassen haben je eine eigene `main`-Methode und werden einzeln gestartet.
`DaoTest` fügt ein Testbuch (ID 1) in `library.db` ein. Es lässt sich danach in der App
im Tab Bibliothek wieder löschen.
