package reader.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import reader.model.Book;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Holt Daten aus dem Internet ueber die Gutendex-API (https://gutendex.com).
 * Kein Crawler: Gutenberg verbietet automatisches Crawlen der Hauptseite.
 *
 * Wichtig: Diese Methoden dauern lange (Netzwerk).
 * Der Controller ruft sie deshalb in einem SwingWorker auf, nie direkt im Button-Klick.
 */
public class GutenbergClient {

    private static final String API = "https://gutendex.com/books";

    // HttpClient ist seit Java 11 eingebaut, keine Extra-Bibliothek noetig
    private final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)  // Gutendex leitet weiter
            .build();

    /**
     * Sucht Buecher nach Titel oder Autor.
     * Beispiel-URL: https://gutendex.com/books?search=kafka
     */
    public List<Book> search(String term) throws IOException, InterruptedException {
        List<Book> books = new ArrayList<>();
        String encoded = URLEncoder.encode(term, StandardCharsets.UTF_8);
        String url = API + "/?search=" + encoded;

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20)).GET().build();

        HttpResponse<String> response = send(request);


        if (response.statusCode() != 200) {
            throw new IOException("Gutendex antwortet mit Status " + response.statusCode());
        }

        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray results = root.getAsJsonArray("results");
        for (JsonElement je : results) {
            if (!je.getAsJsonObject().get("media_type").getAsString().equals("Text")) {
                continue;
            }
            books.add(toBook(je.getAsJsonObject()));

        }

        return books;
    }
    //helper
    private JsonObject fetchBookJson(int gutenbergId) throws IOException, InterruptedException {
        String url = API + "/" + gutenbergId + "/";

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20)).GET().build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() != 200) {
            if (response.statusCode() == 404){
                return null;
            }else {
                throw new IOException("Gutendex antwortet mit Status " + response.statusCode());
            }
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    /**
     * Holt die Metadaten zu genau einer ID.
     * Beispiel-URL: https://gutendex.com/books/22367
     */
    public Book findById(int gutenbergId) throws IOException, InterruptedException {

        JsonObject root = fetchBookJson(gutenbergId);

        return root == null ? null : toBook(root);


    }

    /**
     * Laedt den Volltext eines Buches.
     */
    public String downloadText(int gutenbergId) throws IOException, InterruptedException {
        JsonObject root = fetchBookJson(gutenbergId);
        if (root == null) {
            throw new IOException("Dieses Buch gibt es nicht.");
        }
        JsonObject formats = root.getAsJsonObject("formats");
        String textUrl = null;
        for(String key : formats.keySet()) {
            String url = formats.get(key).getAsString();
            if (key.startsWith("text/plain") && !url.endsWith(".zip")) {
                textUrl = formats.get(key).getAsString();
                break;
            }
        }
    if (textUrl == null) {
        throw new IOException("Für dieses Buch gibt es keine Textversion.");
    }

        HttpRequest request = HttpRequest.newBuilder(URI.create(textUrl))
                .timeout(Duration.ofSeconds(45)).GET().build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() != 200) {
            throw new IOException("Gutenberg antwortet mit Status " + response.statusCode());
        }
        return response.body();


    }

    private Book toBook(JsonObject o) {
        int id = o.get("id").getAsInt();
        String title = o.get("title").getAsString();

        String author;
        if (o.getAsJsonArray("authors").isEmpty()) {
            author = "Unbekannt";
        }else {
            author = o.getAsJsonArray("authors").get(0).getAsJsonObject().get("name").getAsString();
        }

        String language;
        JsonArray langs = o.getAsJsonArray("languages");
        if (langs.isEmpty()){
            language = "Unbekannt";
        }else {
            language = langs.get(0).getAsString();
        }
        return new Book(id, title, author, language);
    }

    private HttpResponse<String> send (HttpRequest req) throws IOException, InterruptedException {
        try {
            return http.send(req, HttpResponse.BodyHandlers.ofString());
        }catch (HttpTimeoutException ex) {
            return http.send(req, HttpResponse.BodyHandlers.ofString());
        }
    }
}


