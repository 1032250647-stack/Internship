import java.sql.*;
import java.math.BigDecimal;

public class ProductsDataTypes {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            String sql = "INSERT INTO products (name, price, created_date) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "Laptop");
            pstmt.setBigDecimal(2, new BigDecimal("45999.50"));
            pstmt.setDate(3, java.sql.Date.valueOf("2026-12-04"));
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " product inserted successfully!");
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
