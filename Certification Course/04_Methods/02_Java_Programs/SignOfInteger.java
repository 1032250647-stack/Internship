import java.util.Scanner;

public class SignOfInteger {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int num = sc.nextInt();
        sign(num);
        sc.close();
    }

    public static void sign(int num) {
        if (num < 0) {
            System.out.println("The number " + num + " is negative.");
        } else if (num > 0) {
            System.out.println("The number " + num + " is positive.");
        } else {
            System.out.println("The number " + num + " is zero.");
        }
    }
}
