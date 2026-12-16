package reader;

import reader.data.BookDao;
import reader.model.Book;
import reader.model.ReadStatus;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;

/**
 * Fuellt library.db einmalig mit Beispieldaten fuer die Abgabe (Schritt 11).
 * Von KI geschrieben. Die Metadaten stehen fest im Code, weil Gutendex beim Erstellen
 * nicht erreichbar war; der Text kommt direkt von gutenberg.org.
 * Gespeichert wird ueber das normale BookDao, also genau wie beim Herunterladen in der App.
 */
public class SampleData {

    private record Sample(int id, String title, String author, String language,
                          ReadStatus status, Integer rating) {
    }

    private static final Sample[] SAMPLES = {
            new Sample(22367, "Die Verwandlung", "Kafka, Franz", "de", ReadStatus.GELESEN, 5),
            new Sample(2229, "Faust: Der Tragödie erster Teil", "Goethe, Johann Wolfgang von", "de", ReadStatus.UNGELESEN, null),
            new Sample(84, "Frankenstein; or, The modern Prometheus", "Shelley, Mary Wollstonecraft", "en", ReadStatus.AM_LESEN, null),
            new Sample(1342, "Pride and Prejudice", "Austen, Jane", "en", ReadStatus.GELESEN, 4),
            new Sample(11, "Alice's Adventures in Wonderland", "Carroll, Lewis", "en", ReadStatus.GELESEN, 3),
    };

    public static void main(String[] args) throws Exception {
        BookDao dao = new BookDao("library.db");
        dao.createTableIfMissing();

        HttpClient http = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        for (Sample s : SAMPLES) {
            if (dao.exists(s.id())) {
                System.out.println("schon vorhanden: " + s.title());
                continue;
            }
            HttpRequest request = HttpRequest.newBuilder(
                            URI.create("https://www.gutenberg.org/ebooks/" + s.id() + ".txt.utf-8"))
                    .timeout(Duration.ofSeconds(60)).GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("FEHLER " + response.statusCode() + ": " + s.title());
                continue;
            }

            Book book = new Book(s.id(), s.title(), s.author(), s.language());
            book.setStatus(s.status());
            book.setRating(s.rating());
            book.setContent(response.body());
            book.setDownloadedAt(LocalDate.now().toString());
            dao.insert(book);
            System.out.println("gespeichert: " + s.title() + " (" + response.body().length() + " Zeichen)");
        }
    }
}
