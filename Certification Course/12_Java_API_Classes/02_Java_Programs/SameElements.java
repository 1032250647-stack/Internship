
import java.util.Scanner;
import java.util.Arrays;

public class SameElements {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] firstInput = sc.nextLine().split("\\s+");
        String[] secondInput = sc.nextLine().split("\\s+");

        int[] first = new int[firstInput.length];
        int[] second = new int[secondInput.length];

        for (int i = 0; i < first.length; i++) {
            first[i] = Integer.parseInt(firstInput[i]);
        }

        for (int i = 0; i < second.length; i++) {
            second[i] = Integer.parseInt(secondInput[i]);
        }

        Arrays.sort(first);
        Arrays.sort(second);

        if (Arrays.equals(first, second)) {
            System.out.println("Yes");
        } else {
            System.out.println("No");
        }

        sc.close();
    }
}
