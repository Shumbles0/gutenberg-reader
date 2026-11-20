package reader.controller;

import reader.data.BookDao;
import reader.data.GutenbergClient;
import reader.model.Book;
import reader.view.MainView;

/**
 * Verbindet View und Daten.
 * - haengt Listener an die Buttons der View
 * - prueft Eingaben, bevor etwas gespeichert wird
 * - ruft BookDao (SQLite) und GutenbergClient (Internet) auf
 * - faengt Fehler ab und zeigt sie verstaendlich an; die App laeuft weiter
 */
public class MainController {

    private final MainView view;
    private final BookDao dao;
    private final GutenbergClient client;

    public MainController(MainView view, BookDao dao, GutenbergClient client) {
        this.view = view;
        this.dao = dao;
        this.client = client;
    }

    /** Wird einmal von Main aufgerufen. */
    public void start() {
        // TODO Schritt 4: dao.createTableIfMissing() aufrufen (try/catch SQLException -> view.showError)
        // TODO Schritt 4: Listener registrieren, z. B.
        //   view.getSearchButton().addActionListener(e -> onSearch());
        //   Enter im Suchfeld: view.getSearchField().addActionListener(e -> onSearch());
        // TODO Schritt 4: loadLibrary() aufrufen
        view.setVisible(true);
    }

    // ---------- Bibliothek ----------

    /** Alle gespeicherten Buecher laden und im Tab Bibliothek anzeigen. */
    private void loadLibrary() {
        // TODO Schritt 4: dao.findAll() -> view.getLibraryTableModel().setBooks(...)
        // TODO Schritt 4: bei SQLException: view.showError("Die Bibliothek konnte nicht geladen werden.")
    }

    /** Ein Buch in der Bibliothek wurde angeklickt: Text und Status anzeigen. */
    private void onOpenBook() {
        // TODO Schritt 4: ausgewaehlte Zeile holen; wenn keine (-1): nichts tun
        // TODO Schritt 4: dao.findContent(id) -> in readerArea anzeigen, Cursor an den Anfang
        // TODO Schritt 5: statusBox und ratingBox auf die Werte des Buches setzen
    }

    /** Status und Bewertung speichern. */
    private void onSave() {
        // TODO Schritt 5: ausgewaehltes Buch holen, Werte aus statusBox/ratingBox setzen
        // TODO Schritt 5: dao.updateStatusAndRating(book), danach loadLibrary()
    }

    /** Ausgewaehltes Buch loeschen. */
    private void onDelete() {
        // TODO Schritt 5: ausgewaehltes Buch holen; wenn keins: Hinweis anzeigen
        // TODO Schritt 5 (erst NACH dem ersten Test): vorher view.confirm("... wirklich loeschen?")
        //   Siehe Bericht Abschnitt 3 "Im Test erkannt"
        // TODO Schritt 5: dao.delete(id), danach loadLibrary() und readerArea leeren
    }

    // ---------- Suchen ----------

    /** Suche nach Titel oder Autor. */
    private void onSearch() {
        // TODO Schritt 6: Suchbegriff trimmen; leer -> view.showInputError("Bitte einen Suchbegriff eingeben.")
        // TODO Schritt 7: client.search(term) in einem SwingWorker ausfuehren,
        //   Ergebnis in done() in die Suchtabelle schreiben
    }

    /** Buch direkt ueber die Gutenberg-ID hinzufuegen. */
    private void onAddById() {
        // TODO Schritt 6: Integer id = parseId(view.getIdField().getText()); bei null abbrechen
        // TODO Schritt 8: client.findById(id), dann wie onDownload() weiter
    }

    /** Ausgewaehltes Suchergebnis herunterladen und speichern. */
    private void onDownload() {
        // TODO Schritt 8: ausgewaehltes Buch holen; schon vorhanden (dao.exists) -> Hinweis, abbrechen
        // TODO Schritt 8: im SwingWorker: client.downloadText(id), book.setContent(...), dao.insert(book)
        // TODO Schritt 8: in done(): loadLibrary(), Statuszeile "Gespeichert", Fehler anzeigen falls einer kam
    }

    // ---------- Hilfsmethoden ----------

    /**
     * Prueft die Eingabe im ID-Feld.
     * Gibt die Zahl zurueck oder null (und zeigt dann eine Fehlermeldung).
     */
    private Integer parseId(String input) {
        // TODO Schritt 6: leer -> "Bitte eine Gutenberg-ID eingeben."
        // TODO Schritt 6: Integer.parseInt in try/catch NumberFormatException -> "Bitte eine Zahl eingeben, z. B. 22367"
        // TODO Schritt 6: Zahl <= 0 -> gleiche Meldung
        // TODO Schritt 6: gueltig -> view.showInputError("") (Meldung entfernen) und Zahl zurueckgeben
        return null;
    }

    /** Das in einer Tabelle ausgewaehlte Buch, oder null wenn nichts ausgewaehlt ist. */
    private Book selectedLibraryBook() {
        // TODO Schritt 4: libraryTable.getSelectedRow(); -1 -> null; sonst getBookAt(row)
        return null;
    }
}
