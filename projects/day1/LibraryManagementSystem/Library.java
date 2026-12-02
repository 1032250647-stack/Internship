
import java.io.Serializable;
import java.util.*;
public class Library implements Serializable{
    private Repository<Book> books = new Repository<>();
    private Repository<Member> members = new Repository<>();
    public void addBook(Book b) {
        books.add(b.getId(), b);
    }
    public void addMember(Member m) {
        members.add(m.getId(), m);
    }
    public void showBooks() {
        for (Book b : books.getAll()) {
            System.out.println(b);
        }
    }
    public void showMembers() {
        for (Member m : members.getAll()) {
            System.out.println(m);
        }
    }
    public void issueBook(int bookId, int memberId) {
        Book b = books.find(bookId);
        Member m = members.find(memberId);
        if (b == null || m == null) {
            System.out.println("Invalid book or member ID.");
        } 
        else if (!b.isAvailable()) {
            System.out.println("Book is already issued.");
        } 
        else {
            b.setAvailable(false);
            m.getIssuedBooks().add(b);
            System.out.println("Book issued successfully.");
        }
    }
    public void returnBook(int bookId, int memberId) {
        Book b = books.find(bookId);
        Member m = members.find(memberId);
        if (b == null || m == null || !m.getIssuedBooks().contains(b)) {
            System.out.println("Invalid return details.");
        } 
        else {
            m.getIssuedBooks().remove(b);
            b.setAvailable(true);
            System.out.println("Book returned successfully.");
        }
    }
    public void searchBook(String keyword) {
        boolean found = false;
        for (Book b : books.getAll()) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())
                    || b.getAuthor().toLowerCase().contains(keyword.toLowerCase())
                    || b.getCategory().equalsIgnoreCase(keyword)) {

                System.out.println(b);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No book found.");
        }
    }
    public void sortBooks() {
        ArrayList<Book> list = new ArrayList<>(books.getAll());
        list.sort(Comparator.comparing(Book::getTitle,
                String.CASE_INSENSITIVE_ORDER));
        for (Book b : list) {
            System.out.println(b);
        }
    }
    public void generateReport() {
        System.out.println("\n----- LIBRARY REPORT -----");
        System.out.println("Total books: " + books.getAll().size());
        System.out.println("Total members: " + members.getAll().size());
        int issued = 0;
        for (Book b : books.getAll()) {
            if (!b.isAvailable()) {
                issued++;
            }
        }
        System.out.println("Issued books: " + issued);
        System.out.println("Available books: "
                + (books.getAll().size() - issued));
    }
    public Collection<Member> getMembers() {
        return members.getAll();
    }
}

