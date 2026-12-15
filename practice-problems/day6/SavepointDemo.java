import java.sql.*;

public class SavepointDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            conn.setAutoCommit(false);

            try {
                // Deduct 1000 from Alice
                PreparedStatement p1 = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance - 1000 WHERE id = 1");
                p1.executeUpdate();

                // Create savepoint
                Savepoint sp = conn.setSavepoint("AfterDebit");

                // Add 1000 to Bob
                PreparedStatement p2 = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance + 1000 WHERE id = 2");
                p2.executeUpdate();

                // Roll back only to savepoint
                conn.rollback(sp);

                // Commit changes before savepoint
                conn.commit();

                System.out.println("Rolled back to savepoint!");

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}