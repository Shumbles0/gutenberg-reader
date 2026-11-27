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

    public int getGutenbergId() {
        return gutenbergId;
    }

    public String getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getLanguage() {
        return language;
    }

    public ReadStatus getStatus() {
        return status;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

    public String getDownloadedAt() {
        return downloadedAt;
    }

    public void setStatus(ReadStatus status) {
        this.status = status;
    }

    public void setDownloadedAt(String downloadedAt) {
        this.downloadedAt = downloadedAt;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }




    @Override
    public String toString() {
        return title + " " + author;
    }
}
