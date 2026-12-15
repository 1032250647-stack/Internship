import java.util.Scanner;

public class SpecialNumbers {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int n = Integer.parseInt(sc.nextLine());

        for (int i = 1; i <= n; i++) {

            int number = i;
            int sum = 0;

            while (number > 0) {
                sum += number % 10;
                number = number / 10;
            }

            boolean isSpecial = (sum == 5 || sum == 7 || sum == 11);

            System.out.println(i + " -> " + (isSpecial ? "True" : "False"));
        }

        sc.close();
    }
}