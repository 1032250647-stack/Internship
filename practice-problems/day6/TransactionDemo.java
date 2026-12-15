
import java.sql.*;

public class TransactionDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // Disable auto-commit
            conn.setAutoCommit(false);

            try {
                // Deduct 5000 from Alice
                String debit = "UPDATE accounts SET balance = balance - 5000 WHERE id = 1";

                PreparedStatement pstmt1 = conn.prepareStatement(debit);
                pstmt1.executeUpdate();

                // Add 5000 to Bob
                String credit = "UPDATE accounts SET balance = balance + 5000 WHERE id = 2";

                PreparedStatement pstmt2 = conn.prepareStatement(credit);
                pstmt2.executeUpdate();

                // Save both changes
                conn.commit();

                System.out.println("Transaction committed successfully!");

            } catch (SQLException e) {

                // Undo changes if an error occurs
                conn.rollback();

                System.out.println("Transaction rolled back!");
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
