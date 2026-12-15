import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class TCPServer {

    private static final int PORT = 5000;
    private static final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Group Chat Server started on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void broadcast(String message) {
        for (PrintWriter writer : clients) {
            writer.println(message);
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            String name = "Unknown";
            PrintWriter out = null;
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
            ) {
                out = writer;
                name = in.readLine();
                if (name == null || name.trim().isEmpty()) {
                    return;
                }
                clients.add(out);
                System.out.println(name + " joined from " + socket.getRemoteSocketAddress());
                broadcast(name + " joined the chat.");

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equalsIgnoreCase("exit")) {
                        break;
                    }
                    broadcast(name + ": " + message);
                }
            } catch (IOException e) {
                System.out.println("Connection error for " + name + ": " + e.getMessage());
            } finally {
                if (out != null) {
                    clients.remove(out);
                    broadcast(name + " left the chat.");
                }
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
