import java.sql.*;
import java.util.Scanner;

public class StudentDB {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add New Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student Details");
            System.out.println("5. Delete Student");
            System.out.println("6. Display Table Metadata");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    searchStudent();
                    break;

                case 4:
                    updateStudent();
                    break;

                case 5:
                    deleteStudent();
                    break;

                case 6:
                    displayMetadata();
                    break;

                case 7:
                    System.out.println("Exiting Student Management System...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);

        sc.close();
    }

    public static void addStudent() {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "INSERT INTO student_management (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            sc.nextLine(); // Clear the input buffer

            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            System.out.print("Enter Age: ");
            int age = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Course: ");
            String course = sc.nextLine();

            System.out.print("Enter Marks: ");
            double marks = sc.nextDouble();

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student added successfully!");
            }

            ps.close();

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void viewStudents() {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM student_management";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== STUDENT RECORDS =====");

            while (rs.next()) {

                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Course: " + rs.getString("course"));
                System.out.println("Marks: " + rs.getDouble("marks"));

                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void searchStudent() {

        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine();

            System.out.println("1. Search by ID");
            System.out.println("2. Search by Name");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            String sql;

            if (choice == 1) {
                sql = "SELECT * FROM student_management WHERE id = ?";
            } else if (choice == 2) {
                sql = "SELECT * FROM student_management WHERE name LIKE ?";
            } else {
                System.out.println("Invalid choice!");
                return;
            }

            PreparedStatement ps = con.prepareStatement(sql);

            if (choice == 1) {
                System.out.print("Enter Student ID: ");
                int id = sc.nextInt();
                ps.setInt(1, id);
            } else {
                System.out.print("Enter Student Name: ");
                String name = sc.nextLine();
                ps.setString(1, "%" + name + "%");
            }

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Course: " + rs.getString("course"));
                System.out.println("Marks: " + rs.getDouble("marks"));
            }

            if (!found) {
                System.out.println("Student not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void updateStudent() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Student ID to update: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter New Course: ");
            String course = sc.nextLine();

            System.out.print("Enter New Marks: ");
            double marks = sc.nextDouble();

            String sql = "UPDATE student_management SET course = ?, marks = ? WHERE id = ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, course);
            ps.setDouble(2, marks);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student updated successfully!");
            } else {
                System.out.println("Student ID not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void deleteStudent() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Student ID to delete: ");
            int id = sc.nextInt();

            String sql = "DELETE FROM student_management WHERE id = ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student deleted successfully!");
            } else {
                System.out.println("Student ID not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void displayMetadata() {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM student_management";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            ResultSetMetaData md = rs.getMetaData();

            int columns = md.getColumnCount();

            System.out.println("\n===== TABLE METADATA =====");

            for (int i = 1; i <= columns; i++) {

                System.out.println("Column Name: " + md.getColumnName(i));
                System.out.println("Data Type: " + md.getColumnTypeName(i));
                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

}