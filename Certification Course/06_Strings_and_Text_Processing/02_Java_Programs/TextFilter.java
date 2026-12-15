import java.util.Scanner;

public class TextFilter {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] bannedWords = sc.nextLine().split(", ");
        String text = sc.nextLine();

        for (String word : bannedWords) {

            String replacement = "*".repeat(word.length());

            text = text.replace(word, replacement);
        }

        System.out.println(text);

        sc.close();
    }
}