package data;

import exception.DataAccessException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.*;

/** Reads cases, people, answers and evidence back from MySQL and rebuilds the model objects. */
public class JdbcCaseRepository {
    private final String url, user, password;

    public JdbcCaseRepository(String url, String user, String password) {
        this.url = url; this.user = user; this.password = password;
    }

    public List<Case> findAll() throws DataAccessException {
        List<Case> cases = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(url, user, password);
             PreparedStatement caseStmt = c.prepareStatement("SELECT id, title, story, difficulty, culprit FROM cases ORDER BY id");
             PreparedStatement peopleStmt = c.prepareStatement("SELECT id, person_type, name, detail FROM people WHERE case_id = ? ORDER BY id");
             PreparedStatement answerStmt = c.prepareStatement("SELECT question, answer FROM answers WHERE person_id = ? ORDER BY id");
             PreparedStatement clueStmt = c.prepareStatement("SELECT title, finding, evidence_type FROM evidence WHERE case_id = ? ORDER BY id");
             ResultSet rs = caseStmt.executeQuery()) {
            while (rs.next()) {
                int caseId = rs.getInt(1);
                List<Suspect> suspects = new ArrayList<>();
                List<Witness> witnesses = new ArrayList<>();
                List<Evidence> evidence = new ArrayList<>();

                peopleStmt.setInt(1, caseId);
                try (ResultSet pr = peopleStmt.executeQuery()) {
                    while (pr.next()) {
                        boolean witness = "WITNESS".equals(pr.getString(2));
                        Interviewee p = witness ? new Witness(pr.getString(3), pr.getString(4))
                                                : new Suspect(pr.getString(3), pr.getString(4));
                        answerStmt.setInt(1, pr.getInt(1));
                        try (ResultSet ar = answerStmt.executeQuery()) {
                            while (ar.next()) p.ask(ar.getString(1), ar.getString(2));
                        }
                        if (witness) witnesses.add((Witness) p); else suspects.add((Suspect) p);
                    }
                }
                clueStmt.setInt(1, caseId);
                try (ResultSet er = clueStmt.executeQuery()) {
                    while (er.next()) {
                        evidence.add("DIGITAL".equals(er.getString(3))
                            ? new DigitalEvidence(er.getString(1), er.getString(2))
                            : new PhysicalEvidence(er.getString(1), er.getString(2)));
                    }
                }
                cases.add(new Case(caseId, rs.getString(2), rs.getString(3), Difficulty.valueOf(rs.getString(4)),
                    suspects, witnesses, evidence, rs.getString(5)));
            }
        } catch (SQLException e) { throw new DataAccessException("Could not load cases: " + e.getMessage(), e); }
        return cases;
    }
}
