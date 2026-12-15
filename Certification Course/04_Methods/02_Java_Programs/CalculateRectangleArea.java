import java.util.Scanner;

public class CalculateRectangleArea {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int width = sc.nextInt();
        int height = sc.nextInt();

        int area = calculateArea(width, height);

        System.out.println(area);

        sc.close();
    }

    public static int calculateArea(int width, int height) {

        int area = width * height;

        return area;
    }
}