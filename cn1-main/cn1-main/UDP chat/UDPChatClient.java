import java.net.*;
import java.util.Scanner;

public class UDPChatClient {

    static void send(DatagramSocket socket, String message)
            throws Exception {

        byte[] data = message.getBytes();

        socket.send(new DatagramPacket(data, data.length));
    }

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();

        socket.connect(InetAddress.getByName("localhost"), 3333);

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        send(socket, "JOIN");

        System.out.println("Welcome " + name);
        System.out.println("Type /quit to exit\n");

        // Receiver thread
        Thread receiver = new Thread(() -> {

            try {

                byte[] buffer = new byte[2048];

                while (true) {

                    DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String message = new String(packet.getData(),
                            0, packet.getLength());

                    System.out.println("[DATA RECEIVED] " + message);
                }

            } catch (Exception e) {
                if (!socket.isClosed())
                    System.out.println("Receiving error");
            }
        });

        receiver.start();

        // Sending messages
        while (true) {

            String message = sc.nextLine();

            if (message.equalsIgnoreCase("/quit"))
                break;

            String data = name + ": " + message;

            if (data.getBytes().length > 1200) {
                System.out.println("Message too long");
                continue;
            }

            send(socket, data);

            System.out.println("[DATA SENT] " + message);
        }

        send(socket, "QUIT");

        socket.close();
        receiver.join();
        sc.close();

        System.out.println("Socket closed");
    }
}