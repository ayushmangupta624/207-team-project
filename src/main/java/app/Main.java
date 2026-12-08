package app;

import frameworks_and_drivers.data_access.Database;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Starts QuercusPro.
 * Run with {@code --demo} to use a separate, pre-filled database instead of your own data.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        boolean demo = List.of(args).contains("--demo");
        SwingUtilities.invokeLater(() -> {
            try {
                Database db = Database.atDefaultLocation(demo ? "demo.db" : "quercuspro.db");
                db.initSchema();
                if (demo) {
                    SampleData.seedIfEmpty(db);
                }
                new QuercusProApp(db).show();
            } catch (IOException | SQLException e) {
                JOptionPane.showMessageDialog(null, "Could not open the database: " + e.getMessage(),
                        "QuercusPro", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
