import java.util.Scanner;
import java.util.LinkedHashMap;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        LinkedHashMap<String, Student> students = new LinkedHashMap<>();

        while (true) {

            String input = sc.nextLine();

            if (input.equals("end")) {
                break;
            }

            String[] data = input.split("\\s+");

            String firstName = data[0];
            String lastName = data[1];
            int age = Integer.parseInt(data[2]);
            String hometown = data[3];

            String key = firstName + " " + lastName;

            Student student = new Student(firstName, lastName, age, hometown);

            students.put(key, student);
        }

        String city = sc.nextLine();

        for (Student student : students.values()) {

            if (student.hometown.equals(city)) {

                System.out.println(student.firstName + " "
                        + student.lastName + " is "
                        + student.age + " years old.");
            }
        }

        sc.close();
    }
}

class Student {

    String firstName;
    String lastName;
    int age;
    String hometown;

    public Student(String firstName, String lastName, int age, String hometown) {

        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.hometown = hometown;
    }
}