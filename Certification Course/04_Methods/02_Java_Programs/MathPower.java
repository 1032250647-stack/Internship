import java.util.Scanner;

public class MathPower {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        double number = sc.nextDouble();
        int power = sc.nextInt();

        double result = mathPower(number, power);

        System.out.println(result);

        sc.close();
    }

    public static double mathPower(double number, int power) {

        double result = 1;

        for (int i = 0; i < Math.abs(power); i++) {
            result *= number;
        }

        if (power < 0) {
            result = 1 / result;
        }

        return result;
    }
}