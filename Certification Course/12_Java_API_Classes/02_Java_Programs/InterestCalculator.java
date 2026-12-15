
import java.util.Scanner;
import java.math.BigDecimal;

public class InterestCalculator {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        BigDecimal amount = sc.nextBigDecimal();
        BigDecimal rate = sc.nextBigDecimal();

        BigDecimal interest = rate.divide(new BigDecimal("100"));

        BigDecimal total = amount.multiply(
                BigDecimal.ONE.add(interest));

        System.out.println(total.toPlainString());

        sc.close();
    }
}
