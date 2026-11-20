package reader.model;

/**
 * Ein Buch. Entspricht einer Zeile in der Tabelle "book".
 * Kennt weder Swing noch SQL.
 */
public class Book {

    private final int gutenbergId;   // Primaerschluessel, kommt von Gutenberg
    private final String title;
    private final String author;
    private final String language;   // z. B. "de"
    private ReadStatus status;
    private Integer rating;          // 1-5, null = nicht bewertet
    private String content;          // Volltext, null solange nicht heruntergeladen
    private String downloadedAt;     // Datum als Text, z. B. "2026-11-20"

    public Book(int gutenbergId, String title, String author, String language) {
        this.gutenbergId = gutenbergId;
        this.title = title;
        this.author = author;
        this.language = language;
        this.status = ReadStatus.UNGELESEN;
    }

    // TODO Schritt 1: Getter fuer alle Felder schreiben
    //                 (IntelliJ: Alt+Insert -> Getter)

    // TODO Schritt 1: Setter nur fuer Felder, die sich aendern duerfen:
    //                 status, rating, content, downloadedAt

    // TODO Schritt 1: toString() ueberschreiben (Titel - Autor), hilft beim Debuggen
}
