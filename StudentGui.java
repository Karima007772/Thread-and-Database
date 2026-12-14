import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentGui extends JFrame {

    private JTextField tfName, tfAge;
    private JButton btnAdd, btnDelete, btnRefresh;
    private JTable table;
    private DefaultTableModel model;

    public StudentGui() {

        super("Student Management - JDBC + Swing");

        // --- Top Panel ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));

        inputPanel.add(new JLabel("Name:"));
        tfName = new JTextField(15);
        inputPanel.add(tfName);

        inputPanel.add(new JLabel("Age:"));
        tfAge = new JTextField(5);
        inputPanel.add(tfAge);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel();

        btnAdd = new JButton("Add");
        btnDelete = new JButton("Delete");
        btnRefresh = new JButton("Refresh");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        // --- Table ---
        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Age"}, 0
        );

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        // --- Layout ---
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Event Listeners ---
        btnAdd.addActionListener(e -> addStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnRefresh.addActionListener(e -> loadStudents());

        // --- Frame Setup ---
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadStudents();
        setVisible(true);
    }

    // --- Load table data from DB ---
    private void loadStudents() {

        model.setRowCount(0);

        String sql = "SELECT * FROM students";

        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age")
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading data: " + e.getMessage()
            );
        }
    }

    // --- Add new student ---
    private void addStudent() {

        String name = tfName.getText().trim();
        String ageText = tfAge.getText().trim();

        if (name.isEmpty() || ageText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all fields"
            );

            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Age must be a number"
            );

            return;
        }

        String sql =
                "INSERT INTO students (name, age) VALUES (?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Student added successfully!"
            );

            tfName.setText("");
            tfAge.setText("");

            loadStudents();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error adding data: " + e.getMessage()
            );
        }
    }

    // --- Delete selected student ---
    private void deleteStudent() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a row to delete"
            );

            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);

        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Student deleted!"
            );

            loadStudents();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error deleting data: " + e.getMessage()
            );
        }
    }

    // --- Main GUI ---
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new StudentGui()
        );
    }
}