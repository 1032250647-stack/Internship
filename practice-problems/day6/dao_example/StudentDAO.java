
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    String url = "jdbc:mysql://localhost:3306/practice";
    String user = "root";
    String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

    // Insert student
    public void insertStudent(Student student) {

        String sql = "INSERT INTO dao_students VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, student.getId());
            pstmt.setString(2, student.getName());
            pstmt.setDouble(3, student.getMarks());

            pstmt.executeUpdate();

            System.out.println("Student inserted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Display all students
    public void displayStudents() {

        String sql = "SELECT * FROM dao_students";

        try (Connection conn = DriverManager.getConnection(url, user, password);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " " +
                                rs.getString("name") + " " +
                                rs.getDouble("marks"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
