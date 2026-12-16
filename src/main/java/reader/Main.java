package reader;

import reader.controller.MainController;
import reader.data.BookDao;
import reader.data.GutenbergClient;
import reader.view.MainView;

import javax.swing.*;

/**
 * Startpunkt der App. Erzeugt alle Objekte und verbindet sie.
 */
public class Main {

    public static void main(String[] args) {
        // Swing-Oberflaechen immer im Event-Dispatch-Thread starten
        SwingUtilities.invokeLater(() -> {
            BookDao dao = new BookDao("library.db");
            GutenbergClient client = new GutenbergClient();
            MainView view = new MainView();

            MainController controller = new MainController(view, dao, client);
            controller.start();





        });
    }
}
