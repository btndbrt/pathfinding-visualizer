package btndbrt.ui;

/** The states of the program, as shown in the status bar (section 2.1 of the specification). */
public enum AppState {
    /** No search: the grid can be edited. */
    EDITING("Szerkesztés"),
    /** The animated search is running. */
    RUNNING("Keresés fut"),
    /** The search is paused, it can be continued or stepped. */
    PAUSED("Szüneteltetve"),
    /** The goal has been found, the path is shown. */
    DONE("Kész"),
    /** The search finished without reaching the goal. */
    NO_PATH("Nincs út");

    /** The name of the state shown in the status bar. */
    private final String label;

    /** The name of the state shown in the status bar. */
    AppState(String label) {
        this.label = label;
    }

    /** Returns the name of the state shown in the status bar. */
    @Override
    public String toString() {
        return label;
    }
}
