import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CRUDDemo {

    // CREATE
    public int addStudent(String name, int age) throws SQLException {

        String sql = "INSERT INTO students(name, age) VALUES (?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setInt(2, age);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    System.out.println("Data berhasil ditambahkan. ID: " + id);
                    return id;
                }
            }
        }

        throw new SQLException("ID tidak berhasil diperoleh");
    }

    // READ
    public void printAllStudents() throws SQLException {

        String sql = "SELECT id, name, age FROM students ORDER BY id";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n=== DATA MAHASISWA ===");

            while (rs.next()) {
                System.out.printf("%d | %s | %d%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"));
            }
        }
    }

    // UPDATE
    public void updateStudent(int id, String name, int age)
            throws SQLException {

        String sql = "UPDATE students SET name=?, age=? WHERE id=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();

            System.out.println("Data berhasil diubah: " + rows);
        }
    }

    // DELETE
    public void deleteStudent(int id) throws SQLException {

        String sql = "DELETE FROM students WHERE id=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            System.out.println("Data berhasil dihapus: " + rows);
        }
    }
}