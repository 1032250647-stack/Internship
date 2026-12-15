import java.util.Scanner;

public class WordFilter {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] words = sc.nextLine().split("\\s+");

        for (String word : words) {

            if (word.length() % 2 == 0) {
                System.out.println(word);
            }
        }

        sc.close();
    }
}