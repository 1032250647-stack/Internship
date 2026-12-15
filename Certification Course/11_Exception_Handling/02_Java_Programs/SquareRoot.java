
import java.util.Scanner;

public class SquareRoot {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            int number = Integer.parseInt(sc.nextLine());

            if (number < 0) {
                throw new IllegalArgumentException();
            }

            double result = Math.sqrt(number);

            System.out.printf("%.2f%n", result);

        } catch (Exception e) {

            System.out.println("Invalid");

        } finally {

            System.out.println("Goodbye");
            sc.close();
        }
    }
}
