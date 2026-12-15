import java.util.Scanner;

public class MultiplyEvensByOdds {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int number = sc.nextInt();

        System.out.println(getMultipleOfEvensAndOdds(number));

        sc.close();
    }

    public static int getMultipleOfEvensAndOdds(int number) {

        int evenSum = getSumOfEvenDigits(number);
        int oddSum = getSumOfOddDigits(number);

        return evenSum * oddSum;
    }

    public static int getSumOfEvenDigits(int number) {

        int sum = 0;
        number = Math.abs(number);

        while (number > 0) {

            int digit = number % 10;

            if (digit % 2 == 0) {
                sum += digit;
            }

            number /= 10;
        }

        return sum;
    }

    public static int getSumOfOddDigits(int number) {

        int sum = 0;
        number = Math.abs(number);

        while (number > 0) {

            int digit = number % 10;

            if (digit % 2 != 0) {
                sum += digit;
            }

            number /= 10;
        }

        return sum;
    }
}