package reader.data;

import reader.model.Book;

import java.io.IOException;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.List;

/**
 * Holt Daten aus dem Internet ueber die Gutendex-API (https://gutendex.com).
 * Kein Crawler: Gutenberg verbietet automatisches Crawlen der Hauptseite.
 *
 * Wichtig: Diese Methoden dauern lange (Netzwerk).
 * Der Controller ruft sie deshalb in einem SwingWorker auf, nie direkt im Button-Klick.
 */
public class GutenbergClient {

    private static final String API = "https://gutendex.com/books";

    // HttpClient ist seit Java 11 eingebaut, keine Extra-Bibliothek noetig
    private final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)  // Gutendex leitet weiter
            .build();

    /**
     * Sucht Buecher nach Titel oder Autor.
     * Beispiel-URL: https://gutendex.com/books?search=kafka
     */
    public List<Book> search(String term) throws IOException, InterruptedException {
        List<Book> results = new ArrayList<>();
        // TODO Schritt 7: Suchbegriff mit URLEncoder.encode(term, StandardCharsets.UTF_8) kodieren
        // TODO Schritt 7: GET-Anfrage senden, Antwort als String holen
        // TODO Schritt 7: JSON mit Gson lesen: Feld "results" ist eine Liste von Buechern
        //   pro Buch: "id", "title", "authors"[0]."name", "languages"[0]
        return results;
    }

    /**
     * Holt die Metadaten zu genau einer ID.
     * Beispiel-URL: https://gutendex.com/books/22367
     */
    public Book findById(int gutenbergId) throws IOException, InterruptedException {
        // TODO Schritt 7: wie search(), aber die Antwort ist direkt EIN Buch
        // TODO Schritt 7: bei Status 404 null zurueckgeben (ID gibt es nicht)
        return null;
    }

    /**
     * Laedt den Volltext eines Buches.
     */
    public String downloadText(int gutenbergId) throws IOException, InterruptedException {
        // TODO Schritt 8: Im JSON eines Buches steht unter "formats" der Link zum Text,
        //   Schluessel beginnt mit "text/plain". Diesen Link herunterladen.
        // TODO Schritt 8: Wenn kein text/plain vorhanden ist: IOException mit verstaendlicher Meldung werfen
        return null;
    }
}
