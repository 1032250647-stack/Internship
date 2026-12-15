
import java.sql.*;

public class ExceptionHandling {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // Create statement
            Statement stmt = conn.createStatement();

            // Execute an invalid query intentionally
            ResultSet rs = stmt.executeQuery("SELECT * FROM unknown_table");

            conn.close();

        } catch (SQLException e) {

            System.out.println("Error Code: " + e.getErrorCode());

            System.out.println("SQL State: " + e.getSQLState());

            System.out.println("Message: " + e.getMessage());

            // Print chained exceptions
            while (e != null) {
                e.printStackTrace();
                e = e.getNextException();
            }
        }
    }
}
