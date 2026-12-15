import java.util.Scanner;

public class SumOfOddNumbers {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();

        int odd = 1;
        int sum = 0;

        for (int i = 1; i <= n; i++) {
            System.out.println(odd);

            sum = sum + odd;

            odd = odd + 2;
        }

        System.out.println("Sum: " + sum);

        sc.close();
    }
}