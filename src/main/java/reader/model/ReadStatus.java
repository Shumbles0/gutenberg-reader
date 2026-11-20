package reader.model;

/**
 * Lesestatus eines Buches. Als enum statt freiem Text,
 * damit keine Tippfehler wie "gelsen" in der Datenbank landen.
 */
public enum ReadStatus {
    UNGELESEN("Ungelesen"),
    AM_LESEN("Am Lesen"),
    GELESEN("Gelesen");

    private final String label;

    ReadStatus(String label) {
        this.label = label;
    }

    /** Text, der in der Oberflaeche angezeigt wird. */
    @Override
    public String toString() {
        return label;
    }
}
