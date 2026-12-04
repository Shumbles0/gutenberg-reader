package reader.data;

import reader.model.Book;
import reader.model.ReadStatus;

import java.sql.*;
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


        //sql string von ki
        String sql = """
        CREATE TABLE IF NOT EXISTS book (
            gutenberg_id  INTEGER PRIMARY KEY,
            title         TEXT NOT NULL,
            author        TEXT NOT NULL,
            language      TEXT,
            status        TEXT NOT NULL,
            rating        INTEGER,
            content       TEXT,
            downloaded_at TEXT
        )
        """;
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)){
            ps.executeUpdate();
        }


    }

    /**
     * Laedt alle Buecher (fuer den Tab Bibliothek).
     */
    public List<Book> findAll() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = """
        SELECT gutenberg_id, title, author, language, status, rating, downloaded_at
        FROM book
        ORDER BY title
        """;
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery();){

             while (rs.next()) {
                int id = rs.getInt("gutenberg_id");
                String title = rs.getString("title");
                String author = rs.getString("author");
                String language = rs.getString("language");
                ReadStatus status = ReadStatus.valueOf(rs.getString("status"));
                String downloadedAt = rs.getString("downloaded_at");
                //Integer damit man auch null als wert haben kann
                Integer rating = rs.getInt("rating");
                if(rs.wasNull()) {
                    rating = null;
                }


                Book book = new Book(id, title, author, language);
                book.setStatus(status);
                book.setDownloadedAt(downloadedAt);
                book.setRating(rating);

                books.add(book);
            }
        }
        return books;
    }

    /**
     * Laedt nur den Volltext eines Buches (beim Oeffnen im Reader).
     */
    public String findContent(int gutenbergId) throws SQLException {

        String sql = "SELECT content FROM book WHERE gutenberg_id = ?";


        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,gutenbergId);

            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return rs.getString("content");
                }
            }


        }
        return null;
    }

    /**
     * Prueft, ob ein Buch schon in der Bibliothek ist (verhindert doppelte Downloads).
     */
    public boolean exists(int gutenbergId) throws SQLException {
        String sql = "SELECT 1 FROM book WHERE gutenberg_id = ?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, gutenbergId);

            try (ResultSet rs = ps.executeQuery()){
                    return rs.next();
                }
            }
        }


    /**
     * Speichert ein neu heruntergeladenes Buch.
     */
    public void insert(Book book) throws SQLException {

        String sql = """
        INSERT INTO book (gutenberg_id, title, author, language, status, rating, content, downloaded_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
             ps.setInt(1, book.getGutenbergId());
             ps.setString(2, book.getTitle());
             ps.setString(3, book.getAuthor());
             ps.setString(4, book.getLanguage());
             ps.setString(5, book.getStatus().name());
             if (book.getRating() != null) {
                 ps.setInt(6, book.getRating());
             }
             else {
                 ps.setNull(6, Types.INTEGER);
             }
             ps.setString(7, book.getContent());
             ps.setString(8, book.getDownloadedAt());

            ps.executeUpdate();
        }

    }

    /**
     * Speichert geaenderten Status und Bewertung.
     */
    public void updateStatusAndRating(Book book) throws SQLException {
       String sql =  "UPDATE book SET status = ?, rating = ? WHERE gutenberg_id = ?";

       try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, book.getStatus().name());
            if (book.getRating() != null) {
                ps.setInt(2, book.getRating());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            ps.setInt(3, book.getGutenbergId());

            ps.executeUpdate();
       }
    }

    /**
     * Loescht genau ein Buch.
     */
    public void delete(int gutenbergId) throws SQLException {
        String sql = "DELETE FROM book WHERE gutenberg_id = ?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, gutenbergId);

            ps.executeUpdate();
        }
    }
}
