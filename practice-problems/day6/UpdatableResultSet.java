import java.sql.*;

public class UpdatableResultSet {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/practice";
        String user = "root";
        String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE);
            ResultSet rs = stmt.executeQuery(
                    "SELECT id, name, marks FROM student_marks ORDER BY id");
            System.out.println("----- Updating Student -----");
            while (rs.next()) {
                if (rs.getInt("id") == 101) {
                    rs.updateDouble("marks", 95.5);
                    rs.updateRow();
                    System.out.println("Student marks updated!");
                }
            }
            System.out.println("----- Inserting Student -----");
            rs.moveToInsertRow();
            rs.updateString("name", "New Student");
            rs.updateDouble("marks", 88.0);
            rs.insertRow();
            rs.moveToCurrentRow();
            System.out.println("New student inserted!");
            System.out.println("----- Deleting Student -----");
            rs.absolute(3);
            rs.deleteRow();
            System.out.println("Third row deleted!");
            System.out.println("----- Final Student Records -----");
            rs.close();
            rs = stmt.executeQuery(
                    "SELECT id, name, marks FROM student_marks ORDER BY id");
            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " " +
                                rs.getString("name") + " " +
                                rs.getDouble("marks"));
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
