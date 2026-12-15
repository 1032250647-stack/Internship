import java.util.Scanner;

public class PrintingTriangle {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();

        printTriangle(n);

        sc.close();
    }

    public static void printTriangle(int n) {

        // Increasing part
        for (int row = 1; row <= n; row++) {

            for (int col = 1; col <= row; col++) {
                System.out.print(col + " ");
            }

            System.out.println();
        }

        // Decreasing part
        for (int row = n - 1; row >= 1; row--) {

            for (int col = 1; col <= row; col++) {
                System.out.print(col + " ");
            }

            System.out.println();
        }
    }
}