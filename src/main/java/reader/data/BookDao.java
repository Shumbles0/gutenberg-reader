package reader.data;

import reader.model.Book;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Datenzugriff (DAO = Data Access Object).
 * Die EINZIGE Klasse mit SQL. Alle anderen Klassen arbeiten nur mit Book-Objekten.
 *
 * Regeln aus dem Auftrag:
 * - Benutzereingaben immer mit PreparedStatement (Platzhalter ?)
 * - Connection, Statement und ResultSet mit try-with-resources schliessen
 * - Fehler als SQLException nach oben geben; der Controller zeigt die Meldung
 */
public class BookDao {

    private final String url;

    public BookDao(String dbFile) {
        this.url = "jdbc:sqlite:" + dbFile;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Legt die Tabelle an, falls sie noch nicht existiert.
     */
    public void createTableIfMissing() throws SQLException {
        // TODO Schritt 2: CREATE TABLE IF NOT EXISTS book (...)
        //   Spalten: gutenberg_id INTEGER PRIMARY KEY, title TEXT NOT NULL,
        //   author TEXT NOT NULL, language TEXT, status TEXT NOT NULL,
        //   rating INTEGER, content TEXT, downloaded_at TEXT
    }

    /**
     * Laedt alle Buecher (fuer den Tab Bibliothek).
     */
    public List<Book> findAll() throws SQLException {
        List<Book> books = new ArrayList<>();
        // TODO Schritt 2: SELECT ohne content (der Text ist gross, er wird erst beim Oeffnen geladen)
        // TODO Schritt 2: pro Zeile ein Book bauen; status mit ReadStatus.valueOf(...) umwandeln
        return books;
    }

    /**
     * Laedt nur den Volltext eines Buches (beim Oeffnen im Reader).
     */
    public String findContent(int gutenbergId) throws SQLException {
        // TODO Schritt 2: SELECT content FROM book WHERE gutenberg_id = ?
        return null;
    }

    /**
     * Prueft, ob ein Buch schon in der Bibliothek ist (verhindert doppelte Downloads).
     */
    public boolean exists(int gutenbergId) throws SQLException {
        // TODO Schritt 2: SELECT 1 FROM book WHERE gutenberg_id = ?
        return false;
    }

    /**
     * Speichert ein neu heruntergeladenes Buch.
     */
    public void insert(Book book) throws SQLException {
        // TODO Schritt 2: INSERT INTO book (...) VALUES (?, ?, ?, ...)
        //   status als Text speichern: book.getStatus().name()
        //   rating kann null sein -> dann ps.setNull(..., Types.INTEGER), sonst setInt(...)
    }

    /**
     * Speichert geaenderten Status und Bewertung.
     */
    public void updateStatusAndRating(Book book) throws SQLException {
        // TODO Schritt 2: UPDATE book SET status = ?, rating = ? WHERE gutenberg_id = ?
    }

    /**
     * Loescht genau ein Buch.
     */
    public void delete(int gutenbergId) throws SQLException {
        // TODO Schritt 2: DELETE FROM book WHERE gutenberg_id = ?
    }
}
