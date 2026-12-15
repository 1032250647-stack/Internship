import java.util.Scanner;
import java.util.Arrays;
import java.util.Comparator;

public class Largest3Numbers {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] input = sc.nextLine().split("\\s+");

        Integer[] numbers = new Integer[input.length];

        for (int i = 0; i < input.length; i++) {
            numbers[i] = Integer.parseInt(input[i]);
        }

        Arrays.stream(numbers)
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .forEach(System.out::println);

        sc.close();
    }
}