package reader.controller;

import reader.data.BookDao;
import reader.data.GutenbergClient;
import reader.model.Book;
import reader.model.ReadStatus;
import reader.view.MainView;

import javax.swing.*;
import java.net.http.HttpTimeoutException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;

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

    /**
     * Wird einmal von Main aufgerufen.
     */
    public void start() {


        try {
            dao.createTableIfMissing();
        } catch (SQLException ex) {
            ex.printStackTrace();
            //exakte deutsch korrekte error msg von ki
            view.showError("Die Datenbank konnte nicht erstellt werden." +
                    "\nBitte prüfen, ob der Projektordner beschreibbar ist.");
        }


        view.getSearchButton().addActionListener(e -> onSearch());
        view.getSearchField().addActionListener(e -> onSearch());
        view.getDeleteButton().addActionListener(e -> onDelete());
        view.getAddByIdButton().addActionListener(e -> onAddById());
        view.getDownloadButton().addActionListener(e -> onDownload());
        view.getSaveButton().addActionListener(e -> onSave());
        view.getLibraryTable().getSelectionModel().addListSelectionListener
                (e -> {
                    if (!e.getValueIsAdjusting()) {
                        onOpenBook();
                    }
                });

        loadLibrary();

        view.setVisible(true);
    }

    // ---------- Bibliothek ----------

    /**
     * Alle gespeicherten Buecher laden und im Tab Bibliothek anzeigen.
     */
    private void loadLibrary() {

        try {
            view.getLibraryTableModel().setBooks(dao.findAll());
        } catch (SQLException ex) {
            ex.printStackTrace();
            //exakte deutsch korrekte error msg von ki
            view.showError("Die Bibliothek konnte nicht geladen werden.\nBitte die App neu starten.");
        }

    }

    /**
     * Ein Buch in der Bibliothek wurde angeklickt: Text und Status anzeigen.
     */
    private void onOpenBook() {
        Book bookToOpen = selectedLibraryBook();
        if (bookToOpen == null) {
            return;
        }
        try {
            String pro = dao.findContent(bookToOpen.getGutenbergId());

            view.getReaderArea().setText(pro);
            view.getReaderArea().setCaretPosition(0);
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showError("konnte das zu öffnende buch nicht finden");
        }
        view.getDownloadedAtLabel().setText(bookToOpen.getDownloadedAt());
        view.getTitleLabel().setText(bookToOpen.getTitle());

        view.getStatusBox().setSelectedItem(bookToOpen.getStatus());
        Integer r = bookToOpen.getRating();
        view.getRatingBox().setSelectedItem(r == null ? "-" : r.toString());
    }

    /**
     * Status und Bewertung speichern.
     */
    private void onSave() {

        Book selectedBook = selectedLibraryBook();
        try {
            if (selectedBook == null) {
                view.showError("Kein Buch ausgewählt");
                return;
            }
            selectedBook.setStatus((ReadStatus) view.getStatusBox().getSelectedItem());

            String r = (String) view.getRatingBox().getSelectedItem();
            selectedBook.setRating(r == null || r.equals("-") ? null : Integer.parseInt(r));

            dao.updateStatusAndRating(selectedBook);
            loadLibrary();

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showError("Speichern fehlgeschlagen.");
        }
    }

    /**
     * Ausgewaehltes Buch loeschen.
     */
    private void onDelete() {
        Book selectedBook = selectedLibraryBook();
        try {
            if (selectedBook == null) {
                view.showError("Kein Buch ausgewählt");
                return;
            }
            // Frage string von ki
            if (view.confirm("Wollen Sie \"" + selectedBook.getTitle() + "\" wirklich löschen?")) {
                dao.delete(selectedBook.getGutenbergId());
                loadLibrary();
                view.getReaderArea().setText("");
                view.getTitleLabel().setText("");
                view.getDownloadedAtLabel().setText("");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showError("Löschen fehlgeschlagen");

        }
    }

    // ---------- Suchen ----------

    /**
     * Suche nach Titel oder Autor.
     */
    private void onSearch() {
        String term = view.getSearchField().getText().trim();
        if (term.isEmpty()) {
            view.showInputError("Bitte einen Suchbegriff eingeben", view.getSearchField());
            return;
        }
        view.showInputError(" ", view.getSearchField());
        view.setStatusText("Suche läuft …");
        view.getSearchButton().setEnabled(false);
        new SwingWorker<List<Book>, Void>() {

            @Override
            protected List<Book> doInBackground() throws Exception {
                return client.search(term);
            }

            @Override
            protected void done() {
                try {
                    view.getSearchButton().setEnabled(true);
                    List<Book> books = get();

                    view.getSearchTableModel().setBooks(books);
                    view.setStatusText(books.size() + " Treffer");
                } catch (InterruptedException | ExecutionException ex) {
                    ex.printStackTrace();
                    // fehler strings von ki
                    if (ex.getCause() instanceof HttpTimeoutException) {
                        view.showError("Gutendex antwortet gerade nicht (Zeitüberschreitung).\nBitte später erneut versuchen oder das Buch per ID hinzufügen.");
                    } else {
                        view.showError("Suche fehlgeschlagen.\nBitte Internetverbindung prüfen.");
                    }
                    view.setStatusText("Bereit");
                }
            }

        }.execute();
    }

    /**
     * Buch direkt ueber die Gutenberg-ID hinzufuegen.
     */
    private void onAddById() {
        Integer id = parseId(view.getIdField().getText());
        if (id == null) {
            return;
        }

        downloadAndSave(id, null);
    }

    /**
     * Ausgewaehltes Suchergebnis herunterladen und speichern.
     */
    private void onDownload() {
        int index = view.getSearchTable().getSelectedRow();
        if (index == -1) {
            view.showError("Bitte zuerst ein Buch in der Liste auswählen.");
            return;
        }
        Book book = view.getSearchTableModel().getBookAt(index);
        downloadAndSave(book.getGutenbergId(), book);

    }

    // ---------- Hilfsmethoden ----------

    /**
     * Prueft die Eingabe im ID-Feld.
     * Gibt die Zahl zurueck oder null (und zeigt dann eine Fehlermeldung).
     */
    private Integer parseId(String input) {
        input = input.trim();
        if (input.isEmpty()) {
            view.showInputError("Bitte eine Gutenberg-ID eingeben", view.getIdField());
            return null;
        }
        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            view.showInputError("Bitte eine gültige Gutenberg-ID eingeben", view.getIdField());
            return null;
        }
        if (id <= 0) {
            view.showInputError("Gutenberg-ID's sind positive zahlen", view.getIdField());
            return null;
        }
        view.showInputError(" ", view.getIdField());
        return id;

    }

    /**
     * Das in einer Tabelle ausgewaehlte Buch, oder null wenn nichts ausgewaehlt ist.
     */
    private Book selectedLibraryBook() {
        int index = view.getLibraryTable().getSelectedRow();
        if (index == -1) {
            return null;
        } else {
            return view.getLibraryTableModel().getBookAt(index);
        }
    }

    //helper
    private void downloadAndSave(int gutenbergId, Book knownBook) {

        try {
            if (dao.exists(gutenbergId)) {
                view.showError("Dieses Buch ist schon in der Bibliothek.");
                return;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showError("Die Bibliothek konnte nicht geprüft werden.");
            return;
        }

        view.setStatusText("Lade Buch mit ID " + gutenbergId + " ...");
        view.getDownloadButton().setEnabled(false);
        view.getAddByIdButton().setEnabled(false);

        new SwingWorker<Book, Void>() {

            @Override
            protected Book doInBackground() throws Exception {
                Book book = knownBook == null ? client.findById(gutenbergId) : knownBook;
                if (book == null) {
                    return null;
                }
                book.setContent(client.downloadText(gutenbergId));
                book.setDownloadedAt(LocalDate.now().toString());
                dao.insert(book);
                return book;
            }

            @Override
            protected void done() {
                view.getDownloadButton().setEnabled(true);
                view.getAddByIdButton().setEnabled(true);

                try {
                    Book book = get();
                    if (book == null) {
                        view.showInputError("Diese Gutenberg-ID gibt es nicht.",
                                view.getIdField());
                        view.setStatusText("Bereit");
                        return;
                    }
                    loadLibrary();
                    view.setStatusText(book.getTitle() + " wurde gespeichert");
                } catch (InterruptedException | ExecutionException ex) {
                    ex.printStackTrace();
                    Throwable cause = ex.getCause();

                    if (cause instanceof HttpTimeoutException) {
                        view.showError("Gutendex antwortet gerade nicht (Zeitüberschreitung).\nBitte später erneut versuchen.");
                    } else if (cause instanceof SQLException) {
                        view.showError("Das Buch konnte nicht gespeichert werden.");
                    } else {
                        view.showError("Das Buch konnte nicht geladen werden.\n" + (cause != null ? cause.getMessage() : " "));
                    }
                    view.setStatusText("Bereit");
                }
            }


        }.execute();

    }
}
