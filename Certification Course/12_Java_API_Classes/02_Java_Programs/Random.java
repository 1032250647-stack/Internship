import java.util.Scanner;

public class Random {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int start = sc.nextInt();
        int end = sc.nextInt();

        java.util.Random random = new java.util.Random();
        int number = random.nextInt(end - start + 1) + start;

        System.out.println(number);

        sc.close();
    }
}
