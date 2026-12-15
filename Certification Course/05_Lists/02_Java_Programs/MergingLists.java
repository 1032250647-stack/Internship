import java.util.ArrayList;
import java.util.Scanner;

public class MergingLists {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] firstInput = sc.nextLine().split("\\s+");
        String[] secondInput = sc.nextLine().split("\\s+");

        ArrayList<Integer> list1 = new ArrayList<>();
        ArrayList<Integer> list2 = new ArrayList<>();

        for (String value : firstInput) {
            list1.add(Integer.parseInt(value));
        }

        for (String value : secondInput) {
            list2.add(Integer.parseInt(value));
        }

        ArrayList<Integer> result = new ArrayList<>();

        int maxSize = Math.max(list1.size(), list2.size());

        for (int i = 0; i < maxSize; i++) {

            if (i < list1.size()) {
                result.add(list1.get(i));
            }

            if (i < list2.size()) {
                result.add(list2.get(i));
            }
        }

        for (int number : result) {
            System.out.print(number + " ");
        }

        sc.close();
    }
}