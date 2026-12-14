import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        StudentGui.main(args);

        CRUDDemo app = new CRUDDemo();

        try {

            // CREATE
            int id1 = app.addStudent("Albara", 21);
            int id2 = app.addStudent("Buana", 23);

            // READ
            app.printAllStudents();

            // UPDATE
            app.updateStudent(id1, "Albara Putra", 22);

            // DELETE
            app.deleteStudent(id2);

            // READ AGAIN
            app.printAllStudents();

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }
}