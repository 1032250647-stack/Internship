import java.util.Scanner;

public class RepeatString {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String text = sc.nextLine();
        int count = Integer.parseInt(sc.nextLine());

        String result = repeatString(text, count);

        System.out.println(result);

        sc.close();
    }

    public static String repeatString(String text, int count) {

        String result = "";

        for (int i = 0; i < count; i++) {
            result += text;
        }

        return result;
    }
}