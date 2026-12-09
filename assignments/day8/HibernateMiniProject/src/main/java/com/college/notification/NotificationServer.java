package com.college.notification;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class NotificationServer {

    public static void main(String[] args) {

        int port = 5000;

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Notification Server started!");
            System.out.println("Waiting for registration notifications...");

            while (true) {

                Socket socket = serverSocket.accept();

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                String message = input.readLine();

                System.out.println("\nNew Notification Received:");
                System.out.println(message);

                socket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}