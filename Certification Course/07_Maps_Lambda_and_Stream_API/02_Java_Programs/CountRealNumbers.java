import java.util.Scanner;
import java.util.TreeMap;
import java.math.BigDecimal;

public class CountRealNumbers {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        TreeMap<BigDecimal, Integer> numbers = new TreeMap<>();

        while (sc.hasNext()) {

            BigDecimal number = new BigDecimal(sc.next());

            if (numbers.containsKey(number)) {
                numbers.put(number, numbers.get(number) + 1);
            } else {
                numbers.put(number, 1);
            }
        }

        for (BigDecimal key : numbers.keySet()) {

            System.out.println(
                    key.stripTrailingZeros().toPlainString()
                            + " -> " + numbers.get(key));
        }

        sc.close();
    }
}