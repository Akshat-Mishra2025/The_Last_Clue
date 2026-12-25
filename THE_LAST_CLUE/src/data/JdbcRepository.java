package data;

import exception.DataAccessException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ResultRecord;

/** Works with any database that has a JDBC driver jar in lib/ (MySQL, PostgreSQL, SQLite...). */
public class JdbcRepository implements Repository<ResultRecord> {
    private final String url, user, password;

    public JdbcRepository(String url, String user, String password) {
        this.url = url; this.user = user; this.password = password;
    }

    private Connection connect() throws SQLException { return DriverManager.getConnection(url, user, password); }

    private int detectiveId(Connection c, String name) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM detectives WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detectives(name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); return keys.getInt(1); }
        }
    }

    @Override public void add(ResultRecord r) throws DataAccessException {
        try (Connection c = connect()) {
            int did = detectiveId(c, r.getDetective());
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO results(detective_id, case_title, score, solved) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, did);
                ps.setString(2, r.getCaseTitle());
                ps.setInt(3, r.getScore());
                ps.setBoolean(4, r.isSolved());
                ps.executeUpdate();
            }
        } catch (SQLException e) { throw new DataAccessException("Could not save result: " + e.getMessage(), e); }
    }

    @Override public List<ResultRecord> findAll() throws DataAccessException {
        String sql = "SELECT r.id, d.name, r.case_title, r.score, r.solved, r.played_at "
                   + "FROM results r JOIN detectives d ON d.id = r.detective_id ORDER BY r.id";
        List<ResultRecord> list = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ResultRecord(rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getInt(4), rs.getBoolean(5), rs.getString(6)));
            }
        } catch (SQLException e) { throw new DataAccessException("Could not read history: " + e.getMessage(), e); }
        return list;
    }

    @Override public boolean delete(int id) throws DataAccessException {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM results WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DataAccessException("Could not delete: " + e.getMessage(), e); }
    }
}
