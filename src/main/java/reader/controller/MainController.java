package reader.controller;

import reader.data.BookDao;
import reader.data.GutenbergClient;
import reader.model.Book;
import reader.view.MainView;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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


        try {
            dao.createTableIfMissing();
        }catch (SQLException ex) {
            ex.printStackTrace();
            //exakte deutsch korrekte error msg von ki
            view.showError("Die Datenbank konnte nicht erstellt werden." +
                    "\nBitte prüfen, ob der Projektordner beschreibbar ist.");
        }


        view.getSearchButton().addActionListener(e -> onSearch());
        view.getSearchField().addActionListener(e -> onSearch());
        view.getDeleteButton().addActionListener(e-> onDelete());
        view.getAddByIdButton().addActionListener(e -> onAddById());
        view.getDownloadButton().addActionListener(e -> onDownload());
        view.getSaveButton().addActionListener(e -> onSave());
        view.getLibraryTable().getSelectionModel().addListSelectionListener
                (e -> {if (!e.getValueIsAdjusting()) {onOpenBook();}});

        loadLibrary();

        view.setVisible(true);
    }

    // ---------- Bibliothek ----------

    /** Alle gespeicherten Buecher laden und im Tab Bibliothek anzeigen. */
    private void loadLibrary() {

        try {
            view.getLibraryTableModel().setBooks(dao.findAll());
        }catch (SQLException ex) {
            ex.printStackTrace();
            //exakte deutsch korrekte error msg von ki
            view.showError("Die Bibliothek konnte nicht geladen werden.\nBitte die App neu starten.");
        }

    }

    /** Ein Buch in der Bibliothek wurde angeklickt: Text und Status anzeigen. */
    private void onOpenBook() {
        Book bookToOpen = selectedLibraryBook();
        if (bookToOpen == null) {
            return;
        }
        try {
           String pro =  dao.findContent(bookToOpen.getGutenbergId());

           view.getReaderArea().setText(pro);
           view.getReaderArea().setCaretPosition(0);
        }catch (SQLException ex ){
            ex.printStackTrace();
            view.showError("konnte das zu öffnende buch nicht finden");
        };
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
        int index = view.getLibraryTable().getSelectedRow();
        if (index == -1) {
            return null;
        } else {
            return view.getLibraryTableModel().getBookAt(index);
        }
    }
}
