package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;

class DemoDataLoaderTest {
    @TempDir
    Path tempDirectory;

    @Test
    void seedsAnIsolatedDatabaseOnlyOnce() throws Exception {
        final Database database = new Database("jdbc:sqlite:" + tempDirectory.resolve("demo.db"));

        DemoDataLoader.seed(database);
        DemoDataLoader.seed(database);

        assertEquals(1, new SqliteCourseDataAccessObject(database).findAll().size());
        assertEquals(4, new SqliteEventDataAccessObject(database).findAll().size());
    }
}
