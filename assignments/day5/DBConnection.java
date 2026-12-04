import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/studentdb";
        String username = "root";
        String password = "Kakuli#17";

        return DriverManager.getConnection(url, username, password);
    }
}