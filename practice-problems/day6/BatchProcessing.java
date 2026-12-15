
import java.sql.*;

public class BatchProcessing {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            String sql = "INSERT INTO batch_students (id, name, marks) VALUES (?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(sql);

            // First student
            pstmt.setInt(1, 1);
            pstmt.setString(2, "Alice");
            pstmt.setDouble(3, 85.5);
            pstmt.addBatch();

            // Second student
            pstmt.setInt(1, 2);
            pstmt.setString(2, "Bob");
            pstmt.setDouble(3, 90.0);
            pstmt.addBatch();

            // Third student
            pstmt.setInt(1, 3);
            pstmt.setString(2, "Charlie");
            pstmt.setDouble(3, 78.5);
            pstmt.addBatch();

            // Execute all operations together
            int[] results = pstmt.executeBatch();

            System.out.println("Batch executed successfully!");

            for (int result : results) {
                System.out.println("Rows affected: " + result);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
