import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("SYN sent");

        Socket socket = new Socket("localhost", 3333);

        System.out.println("SYN+ACK received");
        System.out.println("ACK sent");
        System.out.println("Connection established");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        System.out.println("\n--- GROUP CHAT ---");
        System.out.println(in.readUTF());
        System.out.println("Type /quit to disconnect");
        System.out.println("Type a message and press Enter.\n");

        // Receiver thread
        Thread receiver = new Thread(() -> {

            try {

                while (true) {

                    String message = in.readUTF();

                    if (message.equals("ACK")) {

                        System.out.println("[ACK RECEIVED] Server");

                    } else if (message.startsWith("CHAT ")) {

                        System.out.println("\n[DATA RECEIVED] "
                                + message.substring(5));

                        synchronized (out) {
                            out.writeUTF("ACK");
                        }

                        System.out.println("[ACK SENT]\n");

                    } else {

                        System.out.println("\n[INFO] " + message);
                    }
                }

            } catch (IOException e) {

                if (!socket.isClosed())
                    System.out.println("Server disconnected");
            }
        });

        receiver.setDaemon(true);
        receiver.start();

        // Main thread for sending messages
        while (true) {

            String message = sc.nextLine();

            synchronized (out) {

                if (message.equalsIgnoreCase("/quit")) {

                    out.writeUTF("QUIT");
                    break;
                }

                out.writeUTF("MSG " + message);
            }

            System.out.println("[DATA SENT] " + message);
        }

        socket.close();
        sc.close();

        System.out.println("\nTCP connection closed");
    }
}