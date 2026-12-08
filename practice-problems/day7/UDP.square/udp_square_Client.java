
import java.net.*;
import java.util.Scanner;

public class udp_square_Client {
    public static void main(String[] args) {
        try {
            DatagramSocket ds = new DatagramSocket();

            Scanner sc = new Scanner(System.in);

            System.out.print("Enter a number: ");
            int num = sc.nextInt();

            byte[] sendData = String.valueOf(num).getBytes();
            byte[] receiveData = new byte[1024];

            InetAddress serverAddress = InetAddress.getByName("localhost");

            DatagramPacket sendPacket = new DatagramPacket(
                    sendData,
                    sendData.length,
                    serverAddress,
                    5001);

            ds.send(sendPacket);

            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);

            ds.receive(receivePacket);

            String result = new String(
                    receivePacket.getData(),
                    0,
                    receivePacket.getLength());

            System.out.println("Square received from server: " + result);

            ds.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
