package reader;

import reader.data.BookDao;
import reader.model.Book;
import reader.model.ReadStatus;

import java.io.File;

public class FeatureTest {
//Ki generierter code
    public static void main(String[] args) throws Exception {
        new File("test.db").delete();              // fresh start every run
        BookDao dao = new BookDao("test.db");
        dao.createTableIfMissing();

        Book book = new Book(1, "Testbuch", "Tester", "de");
        book.setContent("Hallo Welt");
        dao.insert(book);

        // onSave: status + rating
        book.setStatus(ReadStatus.GELESEN);
        book.setRating(4);
        dao.updateStatusAndRating(book);
        Book loaded = dao.findAll().get(0);
        check("Status gespeichert", loaded.getStatus() == ReadStatus.GELESEN);
        check("Bewertung gespeichert", Integer.valueOf(4).equals(loaded.getRating()));

        // "-" in the box -> null in the DB
        book.setRating(null);
        dao.updateStatusAndRating(book);
        check("Bewertung entfernt (null)", dao.findAll().get(0).getRating() == null);

        // onDelete
        dao.delete(1);
        check("Buch gelöscht", !dao.exists(1));
        check("Bibliothek leer", dao.findAll().isEmpty());
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "OK     " : "FEHLER ") + name);
    }
}