import java.util.Scanner;

public class EvenAndOddSubtraction {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] input = sc.nextLine().split(" ");

        int evenSum = 0;
        int oddSum = 0;

        for (int i = 0; i < input.length; i++) {

            int number = Integer.parseInt(input[i]);

            if (number % 2 == 0) {
                evenSum += number;
            } else {
                oddSum += number;
            }
        }

        System.out.println(evenSum - oddSum);

        sc.close();
    }
}