package laf2474;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Όλη η πρόσβαση στη βάση SQLite γίνεται από εδώ (και μόνο από εδώ),
 * πάντα με PreparedStatement.
 */
public class ItemDao {

    private static final String COLUMNS = "id, description, finder, location";

    private final String url;

    public ItemDao(String dbPath) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Ο SQLite JDBC driver δεν βρέθηκε.", e);
        }
        this.url = "jdbc:sqlite:" + dbPath;
    }

    /** Δημιουργεί τον πίνακα αν δεν υπάρχει (ίδιο σχήμα με το schema.sql). */
    public void createSchemaIfMissing() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS LostAndFound (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    description TEXT,
                    finder      TEXT NOT NULL,
                    location    TEXT
                )""";
        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    /** Επιστρέφει όλα τα αντικείμενα (νεότερα πρώτα). Αν το query δεν είναι κενό, φιλτράρει. */
    public List<Item> findAll(String query) throws SQLException {
        boolean search = query != null && !query.isBlank();
        String sql = "SELECT " + COLUMNS + " FROM LostAndFound"
                + (search
                    ? " WHERE description LIKE ? ESCAPE '\\' OR finder LIKE ? ESCAPE '\\' OR location LIKE ? ESCAPE '\\'"
                    : "")
                + " ORDER BY id DESC";

        List<Item> items = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (search) {
                String pattern = "%" + escapeLike(query.trim()) + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public Optional<Item> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM LostAndFound WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(String description, String finder, String location) throws SQLException {
        String sql = "INSERT INTO LostAndFound (description, finder, location) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setString(2, finder);
            ps.setString(3, location);
            ps.executeUpdate();
        }
    }

    /** @return true αν βρέθηκε και ενημερώθηκε εγγραφή με αυτό το id */
    public boolean update(int id, String description, String finder, String location) throws SQLException {
        String sql = "UPDATE LostAndFound SET description = ?, finder = ?, location = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setString(2, finder);
            ps.setString(3, location);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** @return true αν βρέθηκε και διαγράφηκε εγγραφή με αυτό το id */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM LostAndFound WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Ώστε τα % και _ που γράφει ο χρήστης να αναζητούνται ως απλοί χαρακτήρες. */
    static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static Item mapRow(ResultSet rs) throws SQLException {
        return new Item(rs.getInt("id"), rs.getString("description"),
                rs.getString("finder"), rs.getString("location"));
    }
}
