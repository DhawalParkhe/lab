import java.net.*;
import java.io.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {

    static CopyOnWriteArrayList<DataOutputStream> clients =
            new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws Exception {

        try (ServerSocket server = new ServerSocket(3333)) {

            System.out.println("TCP Group Chat Server Started");
            System.out.println("Waiting for clients...");

            int id = 1;

            while (true) {

                Socket socket = server.accept();

                int clientId = id++;

                new Thread(() -> handleClient(socket, clientId)).start();
            }
        }
    }

    static void handleClient(Socket socket, int id) {

        DataOutputStream out = null;

        try {

            System.out.println("\n--- TCP HANDSHAKE: Client " + id + " ---");
            System.out.println("SYN received");
            System.out.println("SYN+ACK sent");
            System.out.println("ACK received");
            System.out.println("Connection established");

            DataInputStream in =
                    new DataInputStream(socket.getInputStream());

            out = new DataOutputStream(socket.getOutputStream());

            out.writeUTF("You are Client " + id);

            clients.add(out);

            broadcast(out, "Client " + id + " joined the chat");

            System.out.println("Client " + id + " connected");

            while (true) {

                String message = in.readUTF();

                if (message.equals("QUIT"))
                    break;

                if (message.equals("ACK")) {

                    System.out.println(
                            "[ACK RECEIVED] Client " + id);

                    continue;
                }

                message = message.substring(4);

                System.out.println("\n[DATA RECEIVED] Client "
                        + id + ": " + message);

                synchronized (out) {
                    out.writeUTF("ACK");
                }

                System.out.println("[ACK SENT] Client " + id);

                broadcast(out, "CHAT Client " + id + ": " + message);

                System.out.println("[MESSAGE BROADCAST]");
            }

        } catch (IOException e) {

            System.out.println("Client " + id + " disconnected");

        } finally {

            if (out != null) {

                clients.remove(out);

                broadcast(out, "Client " + id + " left the chat");
            }

            try {
                socket.close();
            } catch (IOException e) {}

            System.out.println("\nConnection closed: Client " + id);
        }
    }

    static void broadcast(DataOutputStream sender, String message) {

        for (DataOutputStream out : clients) {

            if (out != sender) {

                try {

                    synchronized (out) {
                        out.writeUTF(message);
                    }

                } catch (IOException e) {}
            }
        }
    }
}