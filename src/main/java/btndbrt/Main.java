package btndbrt;

import javax.swing.SwingUtilities;

import btndbrt.ui.MainFrame;

/** The entry point of the program. */
public class Main {

    /** Opens the main window. */
    public static void main(String[] args) {
        // Swing components must be created on the event dispatch thread
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
