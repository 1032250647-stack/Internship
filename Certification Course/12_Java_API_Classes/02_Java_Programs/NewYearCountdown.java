
import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class NewYearCountdown {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String input = sc.nextLine();

        LocalDate date = LocalDate.parse(input);

        LocalDateTime currentDate = date.atStartOfDay();

        LocalDateTime newYear = LocalDate.of(
                date.getYear() + 1, 1, 1).atStartOfDay();

        long days = ChronoUnit.DAYS.between(
                currentDate, newYear);

        System.out.println(days);

        sc.close();
    }
}
