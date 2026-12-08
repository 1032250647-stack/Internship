import java.net.*;
import java.io.*;
import java.util.Scanner;

public class tcp_num_add_Client {
    public static void main(String[] args) {
        try {
            Socket s = new Socket("localhost", 5000);

            Scanner sc = new Scanner(System.in);

            DataInputStream dis = new DataInputStream(s.getInputStream());

            DataOutputStream dos = new DataOutputStream(s.getOutputStream());

            System.out.print("Enter first number: ");
            int num1 = sc.nextInt();

            System.out.print("Enter second number: ");
            int num2 = sc.nextInt();

            dos.writeInt(num1);
            dos.writeInt(num2);
            dos.flush();

            int sum = dis.readInt();

            System.out.println("Sum received from server: " + sum);

            dis.close();
            dos.close();
            s.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
