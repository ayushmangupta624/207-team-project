package frameworks_and_drivers.data_access;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens connections to the SQLite database file and runs the schema in {@code schema.sql}.
 * This is the only class in the project that knows the JDBC URL.
 */
public final class Database {

    private final String url;

    /**
     * Creates a database handle for the given JDBC URL.
     *
     * @param url a JDBC SQLite URL such as {@code jdbc:sqlite:/path/to/file.db}
     */
    public Database(String url) {
        this.url = url;
    }

    /**
     * Creates a database stored at {@code ~/.quercuspro/quercuspro.db}, creating the folder if needed.
     *
     * @return a database handle at the default location
     * @throws IOException if the folder cannot be created
     */
    public static Database atDefaultLocation() throws IOException {
        final Path dir = Paths.get(System.getProperty("user.home"), ".quercuspro");
        Files.createDirectories(dir);
        return new Database("jdbc:sqlite:" + dir.resolve("quercuspro.db"));
    }

    /**
     * Creates a separate SQLite database for the repeatable presentation demo.
     *
     * @return a database handle under {@code ~/.quercuspro-demo/}
     * @throws IOException if the folder cannot be created
     */
    public static Database atDemoLocation() throws IOException {
        final Path dir = Paths.get(System.getProperty("user.home"), ".quercuspro-demo");
        Files.createDirectories(dir);
        return new Database("jdbc:sqlite:" + dir.resolve("quercuspro-demo.db"));
    }

    /**
     * Opens a connection with foreign keys enabled (SQLite ignores them by default).
     *
     * @return an open JDBC connection; the caller must close it
     * @throws SQLException if the connection cannot be opened
     */
    public Connection connect() throws SQLException {
        final Connection conn = DriverManager.getConnection(url);
        try (Statement s = conn.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /**
     * Runs every statement in {@code schema.sql}. Safe to call on every launch.
     *
     * @throws IOException if the schema resource cannot be read
     * @throws SQLException if a statement fails
     */
    public void initSchema() throws IOException, SQLException {
        final String sql;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IOException("schema.sql not found on the classpath");
            }
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = connect(); Statement s = conn.createStatement()) {
            for (String stmt : sql.split(";")) {
                if (!stmt.isBlank()) {
                    s.execute(stmt);
                }
            }
        }
    }
}
