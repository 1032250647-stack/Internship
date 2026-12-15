import java.util.Scanner;

public class GreaterOfTwoNum {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String type = sc.nextLine();

        if (type.equals("int")) {

            int a = Integer.parseInt(sc.nextLine());
            int b = Integer.parseInt(sc.nextLine());

            System.out.println(getMax(a, b));

        } else if (type.equals("char")) {

            char a = sc.nextLine().charAt(0);
            char b = sc.nextLine().charAt(0);

            System.out.println(getMax(a, b));

        } else if (type.equals("String")) {

            String a = sc.nextLine();
            String b = sc.nextLine();

            System.out.println(getMax(a, b));
        }

        sc.close();
    }

    public static int getMax(int a, int b) {
        return a > b ? a : b;
    }

    public static char getMax(char a, char b) {
        return a > b ? a : b;
    }

    public static String getMax(String a, String b) {
        return a.compareTo(b) > 0 ? a : b;
    }
}