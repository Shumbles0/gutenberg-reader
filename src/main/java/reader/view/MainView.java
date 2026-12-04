package reader.view;

import reader.model.ReadStatus;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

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
    private final Border defaultBorder = idField.getBorder();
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
    private final JLabel titleLabel = new JLabel(" ");
    private final JLabel downloadedAtLabel = new JLabel(" ");

    // --- unten im Fenster ---
    private final JLabel statusLabel = new JLabel("Bereit");

    public MainView() {
        super("Gutenberg Reader");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Suchen", createSearchPanel());
        tabs.addTab("Bibliothek", createLibraryPanel());
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        setSize(900, 600);
        setLocationRelativeTo(null);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    private JPanel createSearchPanel() {
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Suchbegriff (Titel oder Autor):"));
        searchRow.add(searchField);
        searchRow.add(searchButton);

        JPanel idRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        idRow.add(new JLabel("Gutenberg-ID:"));
        idRow.add(idField);
        idRow.add(addByIdButton);
        searchErrorLabel.setForeground(Color.RED);
        idRow.add(searchErrorLabel);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(searchRow);
        form.add(idRow);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomRow.add(downloadButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(searchTable), BorderLayout.CENTER);
        panel.add(bottomRow, BorderLayout.SOUTH);





        // TODO Schritt 10: Labels mit setLabelFor(...) an die Felder binden,
        //   Mnemonics setzen (z. B. searchButton.setMnemonic('S')), Tooltip fuer idField
        return panel;
    }

    private JPanel createLibraryPanel() {

        readerArea.setEditable(false);
        readerArea.setLineWrap(true);
        readerArea.setWrapStyleWord(true);

        libraryTable.removeColumn(libraryTable.getColumnModel().getColumn(3)); // lang
        libraryTable.removeColumn(libraryTable.getColumnModel().getColumn(2)); // author
        libraryTable.removeColumn(libraryTable.getColumnModel().getColumn(0)); // id

        Dimension size = new Dimension(120, statusBox.getPreferredSize().height);


        JLabel statusTitle = new JLabel("Status");
        statusTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusBox.setPreferredSize(size);
        statusBox.setMaximumSize(size);

        JPanel statusPart = new JPanel();
        statusPart.setLayout(new BoxLayout(statusPart, BoxLayout.Y_AXIS));
        statusPart.add(statusTitle);
        statusPart.add(statusBox);

        JLabel ratingTitle = new JLabel("Bewertung (1-5)");
        ratingTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        ratingBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        ratingBox.setPreferredSize(size);
        ratingBox.setMaximumSize(size);

        JPanel ratingPart = new JPanel();
        ratingPart.setLayout(new BoxLayout(ratingPart, BoxLayout.Y_AXIS));
        ratingPart.add(ratingTitle);
        ratingPart.add(ratingBox);


        JPanel boxRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boxRow.add(statusPart);
        boxRow.add(ratingPart);


        saveButton.setPreferredSize(size);
        deleteButton.setPreferredSize(size);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(saveButton);
        buttonRow.add(deleteButton);

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.add(boxRow);
        controls.add(buttonRow);

        JPanel left = new JPanel(new BorderLayout());
        left.add(new JScrollPane(libraryTable), BorderLayout.CENTER);
        left.add(controls, BorderLayout.SOUTH);


        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(titleLabel);
        header.add(downloadedAtLabel);

        JPanel right = new JPanel(new BorderLayout());
        right.add(header, BorderLayout.NORTH);
        right.add(new JScrollPane(readerArea), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    // ---------- Methoden, die der Controller aufruft ----------

    /** Rote Fehlermeldung unter dem Eingabefeld anzeigen (1 space = Meldung weg). */
    public void showInputError(String message, JTextField field) {
        searchErrorLabel.setText(message.isBlank() ? " " : message);
        idField.setBorder(defaultBorder);
        searchField.setBorder(defaultBorder);
        if (!message.isBlank()) {
            field.setBorder(BorderFactory.createLineBorder(Color.RED, 2, true));
        }
    }

    /** Fehlermeldung als Dialog, z. B. bei Datenbank- oder Netzwerkfehlern. */
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Fehler", JOptionPane.ERROR_MESSAGE);
    }

    /** Ja/Nein-Frage, z. B. vor dem Loeschen. Gibt true zurueck bei "Ja". */
    public boolean confirm(String question) {
        int answer = JOptionPane.showConfirmDialog(this,
                question, "Bestätigen", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;


    }

    /** Text unten im Fenster setzen, z. B. "Lade Buch ..." */
    public void setStatusText(String text) {
        statusLabel.setText(text);
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }

    public JLabel getDownloadedAtLabel() {
        return downloadedAtLabel;
    }

    public JLabel getTitleLabel() {
        return titleLabel;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JComboBox<String> getRatingBox() {
        return ratingBox;
    }

    public JComboBox<ReadStatus> getStatusBox() {
        return statusBox;
    }

    public JTextArea getReaderArea() {
        return readerArea;
    }

    public JTable getLibraryTable() {
        return libraryTable;
    }

    public BookTableModel getLibraryTableModel() {
        return libraryTableModel;
    }

    public JButton getDownloadButton() {
        return downloadButton;
    }

    public JTable getSearchTable() {
        return searchTable;
    }

    public BookTableModel getSearchTableModel() {
        return searchTableModel;
    }

    public JLabel getSearchErrorLabel() {
        return searchErrorLabel;
    }

    public JButton getAddByIdButton() {
        return addByIdButton;
    }

    public JTextField getIdField() {
        return idField;
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JTextField getSearchField() {
        return searchField;
    }
}
