package reader.view;

import reader.model.Book;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Verbindet eine Liste von Buechern mit einer JTable.
 * Wird fuer beide Tabellen benutzt (Suchergebnisse und Bibliothek).
 */
public class BookTableModel extends AbstractTableModel {

    private final String[] columns = {"ID", "Titel", "Autor", "Sprache", "Status"};
    private List<Book> books = new ArrayList<>();

    /** Neue Daten setzen und die Tabelle neu zeichnen lassen. */
    public void setBooks(List<Book> books) {
        this.books = books;
        fireTableDataChanged();
    }

    /** Buch in einer Tabellenzeile, z. B. fuer die Auswahl. */
    public Book getBookAt(int row) {
        return books.get(row);
    }

    @Override
    public int getRowCount() {
        return books.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Book book = books.get(row);
        return switch (column) {
            case 0 -> book.getGutenbergId();
            case 1 -> book.getTitle();
            case 2 -> book.getAuthor();
            case 3 -> book.getLanguage();
            case 4 -> book.getStatus();
            default -> null;

        };

    }
}
