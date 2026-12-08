
import java.net.*;

public class udp_square_Server {
    public static void main(String[] args) {
        try {
            DatagramSocket ds = new DatagramSocket(5001);

            byte[] receiveData = new byte[1024];
            byte[] sendData;

            System.out.println("UDP Server is waiting for client...");

            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);

            ds.receive(receivePacket);

            String number = new String(
                    receivePacket.getData(),
                    0,
                    receivePacket.getLength());

            int num = Integer.parseInt(number);

            int square = num * num;

            String result = String.valueOf(square);
            sendData = result.getBytes();

            InetAddress clientAddress = receivePacket.getAddress();
            int clientPort = receivePacket.getPort();

            DatagramPacket sendPacket = new DatagramPacket(
                    sendData,
                    sendData.length,
                    clientAddress,
                    clientPort);

            ds.send(sendPacket);

            System.out.println("Number received: " + num);
            System.out.println("Square sent: " + square);

            ds.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
