package data;

import exception.DataAccessException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;
import logic.CaseData;
import model.Case;

/** Reads db.properties. db.mode=jdbc uses MySQL (cases and results); anything else, or a failure, uses local files. */
public final class RepositoryFactory {
    private RepositoryFactory() { }

    public static Storage create() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) { p.load(in); }
        catch (IOException e) { return fileStorage("db.properties not found"); }

        if (!"jdbc".equalsIgnoreCase(p.getProperty("db.mode", "file"))) return fileStorage("file mode");

        String url = p.getProperty("db.url", ""), user = p.getProperty("db.user", ""), password = p.getProperty("db.password", "");
        try {
            DatabaseSetup.init(url, user, password);                    // tables + first-run data
            List<Case> cases = new JdbcCaseRepository(url, user, password).findAll();
            if (cases.isEmpty()) throw new DataAccessException("The cases table is empty", null);
            return new Storage(new JdbcRepository(url, user, password), cases, "MySQL database");
        } catch (DataAccessException e) {
            System.err.println("MySQL unavailable, using local files. " + e.getMessage());
            return fileStorage("MySQL unavailable");
        }
    }

    private static Storage fileStorage(String why) {
        return new Storage(new FileRepository(), CaseData.all(), "Local files (" + why + ")");
    }
}
