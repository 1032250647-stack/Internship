import java.util.*;

public class BackIn30Minutes {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int hours = sc.nextInt();
        int minutes = sc.nextInt();
        int totalMinutes = hours * 60 + minutes + 30;
        int newHours = (totalMinutes / 60) % 24;
        int newMinutes = totalMinutes % 60;
        System.out.printf("%d:%02d%n", newHours, newMinutes);
    }
}
