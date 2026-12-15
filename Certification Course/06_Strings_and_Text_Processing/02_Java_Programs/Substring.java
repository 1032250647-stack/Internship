import java.util.Scanner;

public class Substring {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String removeWord = sc.nextLine();
        String text = sc.nextLine();

        text = text.replace(removeWord, "");

        System.out.println(text);

        sc.close();
    }
}