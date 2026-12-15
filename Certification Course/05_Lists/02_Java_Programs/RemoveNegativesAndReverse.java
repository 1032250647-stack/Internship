import java.util.ArrayList;
import java.util.Scanner;

public class RemoveNegativesAndReverse {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] input = sc.nextLine().split("\\s+");

        ArrayList<Integer> numbers = new ArrayList<>();

        for (String value : input) {

            int number = Integer.parseInt(value);

            if (number >= 0) {
                numbers.add(number);
            }
        }

        if (numbers.isEmpty()) {
            System.out.println("empty");
        } else {

            for (int i = numbers.size() - 1; i >= 0; i--) {
                System.out.print(numbers.get(i) + " ");
            }
        }

        sc.close();
    }
}