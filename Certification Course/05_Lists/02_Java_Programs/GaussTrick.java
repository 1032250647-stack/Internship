import java.util.ArrayList;
import java.util.Scanner;

public class GaussTrick {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] input = sc.nextLine().split("\\s+");

        ArrayList<Integer> numbers = new ArrayList<>();

        for (String value : input) {
            numbers.add(Integer.parseInt(value));
        }

        ArrayList<Integer> result = new ArrayList<>();

        int left = 0;
        int right = numbers.size() - 1;

        while (left <= right) {

            if (left == right) {
                result.add(numbers.get(left));
            } else {
                result.add(numbers.get(left) + numbers.get(right));
            }

            left++;
            right--;
        }

        for (int number : result) {
            System.out.print(number + " ");
        }

        sc.close();
    }
}