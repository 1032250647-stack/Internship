import java.io.*;
public class fileManager {
    private static final String FILE = "library.dat";
    public static void save(Library library) {
        try {
            ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(FILE));
            out.writeObject(library);
            out.close();
            System.out.println("Library data saved.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
    public static Library load() {
        try {
            ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(FILE));
            Library library = (Library) in.readObject();
            in.close();
            return library;
        } catch (FileNotFoundException e) {
            return new Library();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data.");
            return new Library();
        }
    }
    public static void exportReport(Library library) {
        try {
            BufferedWriter writer = new BufferedWriter(
                    new FileWriter("LibraryReport.txt"));

            writer.write("LIBRARY MANAGEMENT REPORT");
            writer.newLine();
            for (Member m : library.getMembers()) {
                for (Book b : m.getIssuedBooks()) {
                    writer.write(m.getName() + " - " + b);
                    writer.newLine();
                }
            }
            writer.close();
            System.out.println("Report exported successfully.");
        } catch (IOException e) {
            System.out.println("Error exporting report.");
        }
    }
}

