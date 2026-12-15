
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        System.out.println("Enter your Name :");
        String name = sc.nextLine();
         System.out.println("Enter your Age :");
        int age = Integer.parseInt(sc.nextLine());
        System.out.println("Enter your Grade :");
        double grade = Double.parseDouble(sc.nextLine());

        System.out.printf("Name: %s, Age: %d, Grade: %.2f%n",
                name, age, grade);

        sc.close();
    }
}




