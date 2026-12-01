package reader.data;

import reader.model.Book;

import java.sql.SQLException;

public class DaoTest {
    public static void main(String[] args) throws SQLException {
        BookDao dao = new BookDao("library.db");
        dao.createTableIfMissing();

        Book book = new Book(1, "Testbuch", "Test, Autor", "de");
        book.setContent("Das ist der Text des Testbuchs.\nZweite Zeile.");
        book.setDownloadedAt("2026-12-01");
        dao.insert(book);
    }
}
