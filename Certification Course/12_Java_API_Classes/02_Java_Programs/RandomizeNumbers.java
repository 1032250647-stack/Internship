
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Random;

public class RandomizeNumbers {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<Integer> numbers = new ArrayList<>();

        while (true) {

            String input = sc.nextLine();

            if (input.equals("End")) {
                break;
            }

            numbers.add(Integer.parseInt(input));
        }

        Random random = new Random();

        for (int i = numbers.size() - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            int temp = numbers.get(i);
            numbers.set(i, numbers.get(j));
            numbers.set(j, temp);
        }

        for (int number : numbers) {
            System.out.println(number);
        }

        sc.close();
    }
}
