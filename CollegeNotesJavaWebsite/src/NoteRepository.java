import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** PostgreSQL-backed repository. Notes survive web-service restarts. */
public class NoteRepository {
    private final String jdbcUrl;

    public NoteRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    public void initialize() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS notes (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "subject TEXT NOT NULL, topic TEXT NOT NULL, content TEXT NOT NULL, " +
                "uploaded_by TEXT NOT NULL, uploader_id TEXT NOT NULL, " +
                "created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP)";
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    public Note add(String subject, String topic, String content,
                    String uploadedBy, String uploaderId) throws SQLException {
        String sql = "INSERT INTO notes(subject, topic, content, uploaded_by, uploader_id) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, subject);
            p.setString(2, topic);
            p.setString(3, content);
            p.setString(4, uploadedBy);
            p.setString(5, uploaderId);
            try (ResultSet rs = p.executeQuery()) {
                rs.next();
                return new Note(rs.getLong("id"), subject, topic, content, uploadedBy, uploaderId);
            }
        }
    }

    public List<Note> getAll() throws SQLException {
        List<Note> notes = new ArrayList<>();
        String sql = "SELECT id, subject, topic, content, uploaded_by, uploader_id FROM notes ORDER BY id";
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                notes.add(new Note(rs.getLong("id"), rs.getString("subject"),
                        rs.getString("topic"), rs.getString("content"),
                        rs.getString("uploaded_by"), rs.getString("uploader_id")));
            }
        }
        return notes;
    }
}
