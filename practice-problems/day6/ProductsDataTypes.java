
import java.sql.*;
import java.math.BigDecimal;

public class ProductsDataTypes {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = "Kakuli#17";

        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // SQL query
            String sql = "INSERT INTO products (name, price, created_date) VALUES (?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(sql);

            // Set values
            pstmt.setString(1, "Laptop");

            pstmt.setBigDecimal(2, new BigDecimal("45999.50"));

            pstmt.setDate(3, java.sql.Date.valueOf("2026-12-04"));

            // Execute query
            int rows = pstmt.executeUpdate();

            System.out.println(rows + " product inserted successfully!");

            pstmt.close();
            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
