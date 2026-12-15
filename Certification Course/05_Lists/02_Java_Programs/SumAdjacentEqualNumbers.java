import java.util.ArrayList;
import java.util.Scanner;
import java.text.DecimalFormat;

public class SumAdjacentEqualNumbers {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] input = sc.nextLine().split("\\s+");

        ArrayList<Double> numbers = new ArrayList<>();

        for (String value : input) {
            numbers.add(Double.parseDouble(value));
        }

        int i = 0;

        while (i < numbers.size() - 1) {

            if (Double.compare(numbers.get(i), numbers.get(i + 1)) == 0) {

                double sum = numbers.get(i) + numbers.get(i + 1);

                numbers.set(i, sum);
                numbers.remove(i + 1);

                if (i > 0) {
                    i--;
                }

            } else {
                i++;
            }
        }

        DecimalFormat df = new DecimalFormat("0.################");

        for (double number : numbers) {
            System.out.print(df.format(number) + " ");
        }

        sc.close();
    }
}