package reader.data;

import reader.model.Book;

import java.io.IOException;
import java.util.List;

public class ClientTest {

    public static void main(String[] args) throws Exception {
        GutenbergClient client = new GutenbergClient();

        // search: normal term
        List<Book> books = client.search("kafka");
        check("Suche liefert Treffer", !books.isEmpty());
        for (Book b : books) {
            System.out.println("   " + b.getGutenbergId() + " | " + b.getTitle() + " | " + b.getAuthor() + " | " + b.getLanguage());
        }
        check("Autor ohne JSON-Reste", books.stream().noneMatch(b -> b.getAuthor().contains("{") || b.getAuthor().contains("\"")));
        check("Sprache ohne Anführungszeichen", books.stream().noneMatch(b -> b.getLanguage().contains("\"")));

        // search: space + umlaut (tests URLEncoder)
        check("Suche mit Leerzeichen/Umlaut stürzt nicht ab", client.search("Faust Goethe") != null);

        // findById: existing ID
        Book frankenstein = client.findById(84);
        check("ID 84 gefunden", frankenstein != null);
        check("ID 84 ist Frankenstein", frankenstein != null && frankenstein.getTitle().startsWith("Frankenstein"));
        check("Autor ist Shelley", frankenstein != null && frankenstein.getAuthor().startsWith("Shelley"));

        // findById: non-existent ID (works with return null AND with an exception)
        try {
            check("Unbekannte ID gibt null", client.findById(999999999) == null);
        } catch (IOException ex) {
            System.out.println("INFO   Unbekannte ID wirft: " + ex.getMessage());
        }
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "OK     " : "FEHLER ") + name);
    }
}