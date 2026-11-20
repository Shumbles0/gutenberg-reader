package reader.view;

import reader.model.ReadStatus;

import javax.swing.*;

/**
 * Das Hauptfenster: ein JFrame mit zwei Tabs (Suchen, Bibliothek).
 * Nur Anzeige. Keine Logik, kein SQL, kein HTTP.
 * Der Controller holt sich die Buttons ueber die Getter und haengt Listener an.
 * Aufbau siehe Wireframe 1 und 2 im Bericht.
 */
public class MainView extends JFrame {

    // --- Tab Suchen ---
    private final JTextField searchField = new JTextField(30);
    private final JButton searchButton = new JButton("Suchen");
    private final JTextField idField = new JTextField(8);
    private final JButton addByIdButton = new JButton("Per ID hinzufügen");
    private final JLabel searchErrorLabel = new JLabel(" ");
    private final BookTableModel searchTableModel = new BookTableModel();
    private final JTable searchTable = new JTable(searchTableModel);
    private final JButton downloadButton = new JButton("Herunterladen");

    // --- Tab Bibliothek ---
    private final BookTableModel libraryTableModel = new BookTableModel();
    private final JTable libraryTable = new JTable(libraryTableModel);
    private final JTextArea readerArea = new JTextArea();
    private final JComboBox<ReadStatus> statusBox = new JComboBox<>(ReadStatus.values());
    private final JComboBox<String> ratingBox = new JComboBox<>(new String[]{"-", "1", "2", "3", "4", "5"});
    private final JButton saveButton = new JButton("Speichern");
    private final JButton deleteButton = new JButton("Löschen");

    // --- unten im Fenster ---
    private final JLabel statusLabel = new JLabel("Bereit");

    public MainView() {
        super("Gutenberg Reader");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Suchen", createSearchPanel());
        tabs.addTab("Bibliothek", createLibraryPanel());
        // TODO Schritt 3: tabs und statusLabel ins Fenster legen (BorderLayout: CENTER und SOUTH)

        setSize(900, 600);
        setLocationRelativeTo(null);  // Fenster in der Bildschirmmitte
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel();
        // TODO Schritt 3: Layout wie Wireframe 1
        //   oben: Label + searchField + searchButton
        //   darunter: Label + idField + addByIdButton + searchErrorLabel (rote Schrift)
        //   Mitte: searchTable in einer JScrollPane
        //   unten rechts: downloadButton
        // TODO Schritt 10: Labels mit setLabelFor(...) an die Felder binden,
        //   Mnemonics setzen (z. B. searchButton.setMnemonic('S')), Tooltip fuer idField
        return panel;
    }

    private JPanel createLibraryPanel() {
        JPanel panel = new JPanel();
        // TODO Schritt 3: Layout wie Wireframe 2
        //   links: libraryTable in JScrollPane, darunter statusBox, ratingBox, saveButton, deleteButton
        //   rechts: readerArea in JScrollPane (nicht editierbar, Zeilenumbruch an)
        return panel;
    }

    // ---------- Methoden, die der Controller aufruft ----------

    /** Rote Fehlermeldung unter dem Eingabefeld anzeigen (leerer Text = Meldung weg). */
    public void showInputError(String message) {
        // TODO Schritt 6: Text setzen; bei Fehler Rahmen von idField rot machen
    }

    /** Fehlermeldung als Dialog, z. B. bei Datenbank- oder Netzwerkfehlern. */
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Fehler", JOptionPane.ERROR_MESSAGE);
    }

    /** Ja/Nein-Frage, z. B. vor dem Loeschen. Gibt true zurueck bei "Ja". */
    public boolean confirm(String question) {
        // TODO Schritt 5: JOptionPane.showConfirmDialog(...) verwenden
        return false;
    }

    /** Text unten im Fenster setzen, z. B. "Lade Buch ..." */
    public void setStatusText(String text) {
        statusLabel.setText(text);
    }

    // TODO Schritt 3: Getter fuer alle Felder oben schreiben, die der Controller braucht
    //   (Buttons, Textfelder, Tabellen, TableModels, readerArea, statusBox, ratingBox)
}
