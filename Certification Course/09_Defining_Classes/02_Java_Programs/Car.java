
import java.util.Scanner;

public class Car {

    private String brand;
    private String model;
    private int horsePower;

    // Parameterless constructor
    public Car() {
    }

    // Constructor with brand and model
    public Car(String brand, String model) {
        this.brand = brand;
        this.model = model;
    }

    // Constructor with all three parameters
    public Car(String brand, String model, int horsePower) {
        this.brand = brand;
        this.model = model;
        this.horsePower = horsePower;
    }

    // toString method
    @Override
    public String toString() {
        if (horsePower == 0) {
            return brand + ":" + model;
        }

        return brand + ":" + model + ":" + horsePower;
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        String brand = scanner.nextLine();
        String model = scanner.nextLine();

        String hpInput = "";

        if (scanner.hasNextLine()) {
            hpInput = scanner.nextLine();
        }

        Car car;

        if (hpInput.trim().isEmpty()) {
            car = new Car(brand, model);
        } else {
            int horsePower = Integer.parseInt(hpInput.trim());
            car = new Car(brand, model, horsePower);
        }

        System.out.println(car);

        scanner.close();
    }
}
