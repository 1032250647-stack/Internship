package com.college.notification;

import java.io.PrintWriter;
import java.net.Socket;

public class NotificationClient {

    public static void sendNotification(String message) {

        try (
            Socket socket = new Socket("localhost", 5000);
            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true
            )
        ) {

            output.println(message);

            if (output.checkError()) {
                System.out.println("Error while sending notification!");
            } else {
                System.out.println("Notification sent successfully!");
            }

        } catch (Exception e) {
            System.out.println("Could not send notification.");
            e.printStackTrace();
        }
    }
}