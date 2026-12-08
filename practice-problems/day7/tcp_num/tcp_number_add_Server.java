
import java.net.*;
import java.io.*;

public class tcp_number_add_Server {
    public static void main(String[] args) {
        try {
            ServerSocket ss = new ServerSocket(5000);

            System.out.println("Server is waiting for client...");

            Socket s = ss.accept();

            System.out.println("Client connected!");

            DataInputStream dis = new DataInputStream(s.getInputStream());

            DataOutputStream dos = new DataOutputStream(s.getOutputStream());

            int num1 = dis.readInt();
            int num2 = dis.readInt();

            int sum = num1 + num2;

            dos.writeInt(sum);
            dos.flush();

            System.out.println("Sum sent to client: " + sum);

            dis.close();
            dos.close();
            s.close();
            ss.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
