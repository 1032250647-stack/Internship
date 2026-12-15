import java.util.Scanner;

public class RepeatStrings {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] words = sc.nextLine().split("\\s+");

        StringBuilder result = new StringBuilder();

        for (String word : words) {

            int length = word.length();

            for (int i = 0; i < length; i++) {
                result.append(word);
            }
        }

        System.out.println(result);

        sc.close();
    }
}