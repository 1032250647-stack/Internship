import java.sql.*;

public class CallableStatementDemo {
    public static void main(String[] args) {
        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/studentdb",
                    "root",
                    System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD"));

            CallableStatement cs = con.prepareCall("{CALL getStudent()}");

            ResultSet rs = cs.executeQuery();

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                                rs.getString("name"));
            }

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}