import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Library library = fileManager.load();
        int choice = -1;
        int id, mid, bid;
        String title, author, category, name;
        double price;
        do {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. View Books");
            System.out.println("4. View Members");
            System.out.println("5. Issue Book");
            System.out.println("6. Return Book");
            System.out.println("7. Search Book");
            System.out.println("8. Sort Books");
            System.out.println("9. Generate Report");
            System.out.println("10. Export Report");
            System.out.println("0. Save and Exit");
            System.out.print("\nEnter your choice: ");
            choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1:
                    System.out.print("Enter Book ID: ");
                    id = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Title: ");
                    title = sc.nextLine();
                    System.out.print("Enter Author: ");
                    author = sc.nextLine();
                    System.out.print("Enter Category: ");
                    category = sc.nextLine();
                    System.out.print("Enter Price: ");
                    price = Double.parseDouble(sc.nextLine());
                    library.addBook(new Book(id, title, author, category, price));
                    break;
                case 2:
                    System.out.print("Enter Member ID: ");
                    mid = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Member Name: ");
                    name = sc.nextLine();
                    library.addMember(new Member(mid, name));
                    break;
                case 3:
                    library.showBooks();
                    break;
                case 4:
                    library.showMembers();
                    break;
                case 5:
                    System.out.print("Enter Book ID: ");
                    bid = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Member ID: ");
                    mid = Integer.parseInt(sc.nextLine());
                    library.issueBook(bid, mid);
                    break;
                case 6:
                    System.out.print("Enter Book ID: ");
                    bid = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Member ID: ");
                    mid = Integer.parseInt(sc.nextLine());
                    library.returnBook(bid, mid);
                    break;
                case 7:
                    System.out.print("Enter title, author or category: ");
                    library.searchBook(sc.nextLine());
                    break;
                case 8:
                    library.sortBooks();
                    break;
                case 9:
                    library.generateReport();
                    break;
                case 10:
                    fileManager.exportReport(library);
                    break;
                case 0:
                    fileManager.save(library);
                    System.out.println("Thank you for using the library system!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
        sc.close();
    }
}
