import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;

public class RandomizeWords {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] words = sc.nextLine().split("\\s+");

        ArrayList<String> list = new ArrayList<>(Arrays.asList(words));

        Collections.shuffle(list);

        for (String word : list) {
            System.out.println(word);
        }

        sc.close();
    }
}