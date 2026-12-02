import java.io.Serializable;
public class Book implements Serializable{
    private int id;
    private String title;
    private String author;
    private String category;
    private double price;
    private boolean available;
    public Book(int id, String title, String author,String category, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.available = true;
    }
    public int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public String getCategory() {
        return category;
    }
    public double getPrice() {
        return price;
    }
    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
    @Override
    public String toString() {

        return id + " | " + title + " | " + author
                + " | " + category + " | " + price
                + " | " + (available ? "Available" : "Issued");
    }
}
