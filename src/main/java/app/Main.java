package app;

import javax.swing.SwingUtilities;

/** Starts the QuercusPro desktop application. */
public class Main {

    /**
     * Opens the SQLite-backed calendar workspace on the Swing event thread.
     *
     * @param args pass {@code --demo} to launch with isolated presentation data
     */
    public static void main(String[] args) {
        final boolean demoMode = args != null && java.util.Arrays.asList(args).contains("--demo");
        SwingUtilities.invokeLater(demoMode
                ? QuercusProApplication::startDemo
                : QuercusProApplication::start);
    }
}
