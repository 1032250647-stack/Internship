import java.util.Scanner;
import java.util.LinkedHashMap;
import java.util.ArrayList;

public class WordsSynonyms {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int n = Integer.parseInt(sc.nextLine());

        LinkedHashMap<String, ArrayList<String>> synonyms = new LinkedHashMap<>();

        for (int i = 0; i < n; i++) {

            String word = sc.nextLine();
            String synonym = sc.nextLine();

            if (!synonyms.containsKey(word)) {
                synonyms.put(word, new ArrayList<>());
            }

            synonyms.get(word).add(synonym);
        }

        for (String word : synonyms.keySet()) {

            System.out.println(
                    word + " - " +
                            String.join(", ", synonyms.get(word)));
        }

        sc.close();
    }
}