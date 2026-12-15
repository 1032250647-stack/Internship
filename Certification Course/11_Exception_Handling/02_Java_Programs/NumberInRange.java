
import java.util.Scanner;

public class NumberInRange {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int start = sc.nextInt();
        int end = sc.nextInt();

        System.out.println("Range: [" + start + "..." + end + "]");

        while (true) {

            String input = sc.next();

            try {

                int number = Integer.parseInt(input);

                if (number >= start && number <= end) {

                    System.out.println("Valid number: " + number);
                    break;

                } else {

                    System.out.println("Invalid number: " + number);
                }

            } catch (NumberFormatException e) {

                System.out.println("Invalid number: " + input);
            }
        }

        sc.close();
    }
}
