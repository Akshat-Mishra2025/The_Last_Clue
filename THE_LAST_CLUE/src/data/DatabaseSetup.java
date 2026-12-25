package data;

import exception.DataAccessException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import logic.CaseData;
import model.*;

/** Creates the tables from schema.sql and copies the authored cases into MySQL the first time. */
public final class DatabaseSetup {
    private DatabaseSetup() { }

    public static void init(String url, String user, String password) throws DataAccessException {
        try (Connection c = DriverManager.getConnection(url, user, password); Statement st = c.createStatement()) {
            for (String sql : readSchema()) st.execute(sql);
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM cases")) {
                rs.next();
                if (rs.getInt(1) == 0) seed(c);
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Database setup failed: " + e.getMessage(), e);
        }
    }

    private static List<String> readSchema() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (String line : Files.readAllLines(Paths.get("schema.sql"), StandardCharsets.UTF_8))
            if (!line.trim().startsWith("--")) sb.append(line).append('\n');
        List<String> statements = new ArrayList<>();
        for (String part : sb.toString().split(";")) {
            String s = part.trim(), up = s.toUpperCase();
            // The database itself comes from the JDBC url (createDatabaseIfNotExist=true), so skip these two.
            if (!s.isEmpty() && !up.startsWith("CREATE DATABASE") && !up.startsWith("USE ")) statements.add(s);
        }
        return statements;
    }

    private static void seed(Connection c) throws SQLException {
        c.setAutoCommit(false);
        try {
            for (Case k : CaseData.all()) {
                update(c, "INSERT INTO cases(id, title, story, difficulty, culprit) VALUES (?, ?, ?, ?, ?)",
                    k.getId(), k.getTitle(), k.getStory(), k.getDifficulty().name(), k.getCulprit());
                for (Suspect s : k.getSuspects()) person(c, k.getId(), "SUSPECT", s, s.getAlibi());
                for (Witness w : k.getWitnesses()) person(c, k.getId(), "WITNESS", w, w.getRole());
                for (Evidence e : k.getEvidence())
                    update(c, "INSERT INTO evidence(case_id, title, finding, evidence_type) VALUES (?, ?, ?, ?)",
                        k.getId(), e.getTitle(), e.getFinding(), e.getType().name());
            }
            c.commit();                       // all cases saved together, or none
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }

    private static void person(Connection c, int caseId, String type, Interviewee p, String detail) throws SQLException {
        int id;
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO people(case_id, person_type, name, detail) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, caseId);
            ps.setString(2, type);
            ps.setString(3, p.getName());
            ps.setString(4, detail);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); id = keys.getInt(1); }
        }
        for (String q : p.getQuestions()) update(c, "INSERT INTO answers(person_id, question, answer) VALUES (?, ?, ?)", id, q, p.answer(q));
    }

    private static void update(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            ps.executeUpdate();
        }
    }
}
