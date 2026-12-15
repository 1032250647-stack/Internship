
import java.sql.*;

public class ExecuteMethods {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // 1. executeQuery()
            System.out.println("----- executeQuery() -----");

            String sql1 = "SELECT * FROM products";
            PreparedStatement pstmt1 = conn.prepareStatement(sql1);

            ResultSet rs = pstmt1.executeQuery();

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " " +
                                rs.getString("name") + " " +
                                rs.getBigDecimal("price"));
            }

            // 2. executeUpdate()
            System.out.println("----- executeUpdate() -----");

            String sql2 = "UPDATE products SET price = ? WHERE name = ?";
            PreparedStatement pstmt2 = conn.prepareStatement(sql2);

            pstmt2.setBigDecimal(1, new java.math.BigDecimal("55000.00"));
            pstmt2.setString(2, "Laptop");

            int rows = pstmt2.executeUpdate();

            System.out.println(rows + " row(s) affected");

            // 3. execute()
            System.out.println("----- execute() -----");

            Statement stmt = conn.createStatement();

            boolean isResultSet = stmt.execute("SELECT * FROM products");

            if (isResultSet) {
                ResultSet rs2 = stmt.getResultSet();

                while (rs2.next()) {
                    System.out.println(rs2.getString("name"));
                }

            } else {
                int count = stmt.getUpdateCount();
                System.out.println(count + " row(s) affected");
            }

            // Close resources
            rs.close();
            pstmt1.close();
            pstmt2.close();
            stmt.close();
            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
