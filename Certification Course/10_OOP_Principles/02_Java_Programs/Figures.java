import java.util.*;

interface Movable {
}

abstract class Figure implements Movable {
    public abstract double calcArea();
}

class Circle extends Figure {
    private double radius;

    public Circle(double radius) {
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public double calcArea() {
        return Math.PI * radius * radius;
    }

    public String toString() {
        return String.format(
                "Circle(radius=%.2f, area=%.2f)", radius, calcArea());
    }
}

class Rectangle extends Figure {
    private double width;
    private double height;

    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double calcArea() {
        return width * height;
    }

    public String toString() {
        return String.format(
                "Rectangle(width=%.2f, height=%.2f, area=%.2f)",
                width, height, calcArea());
    }
}

class FilledRectangle extends Rectangle {
    private String color;

    public FilledRectangle(double width, double height, String color) {
        super(width, height);
        this.color = color;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String toString() {
        return String.format(
                "FilledRectangle(width=%.2f, height=%.2f, color=%s, area=%.2f)",
                getWidth(), getHeight(), color, calcArea());
    }
}

public class Figures {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<Figure> figures = new ArrayList<>();

        while (true) {
            String command = sc.next();

            if (command.equals("stop")) {
                break;
            }

            if (command.equals("circle")) {
                double radius = sc.nextDouble();
                figures.add(new Circle(radius));

            } else if (command.equals("rect")) {
                double width = sc.nextDouble();
                double height = sc.nextDouble();
                figures.add(new Rectangle(width, height));

            } else if (command.equals("fillRect")) {
                double width = sc.nextDouble();
                double height = sc.nextDouble();
                String color = sc.next();
                figures.add(new FilledRectangle(width, height, color));
            }
        }

        for (int i = 0; i < figures.size(); i++) {
            for (int j = i + 1; j < figures.size(); j++) {

                if (figures.get(i).calcArea() > figures.get(j).calcArea()) {
                    Figure temp = figures.get(i);
                    figures.set(i, figures.get(j));
                    figures.set(j, temp);
                }
            }
        }

        for (Figure figure : figures) {
            System.out.println(figure);
        }

        sc.close();
    }
}
