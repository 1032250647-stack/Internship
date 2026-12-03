
import java.io.Serializable;
import java.util.ArrayList;
public class Member implements Serializable {
    private int id;
    private String name;
    private ArrayList<Book> issuedBooks;
    public Member(int id, String name) {
        this.id = id;
        this.name = name;
        this.issuedBooks = new ArrayList<>();
    }
    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public ArrayList<Book> getIssuedBooks() {
        return issuedBooks;
    }
    @Override
    public String toString() {
        return id + " | " + name;
    }
}
