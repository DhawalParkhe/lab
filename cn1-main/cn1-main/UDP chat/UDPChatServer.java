import java.net.*;
import java.util.ArrayList;

public class UDPChatServer {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(3333);

        ArrayList<SocketAddress> clients = new ArrayList<>();

        System.out.println("UDP Group Chat Server Started");

        byte[] buffer = new byte[2048];

        while (true) {

            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String message = new String(packet.getData(),
                    0, packet.getLength());

            SocketAddress sender = packet.getSocketAddress();

            if (message.equals("JOIN")) {

                if (!clients.contains(sender)) {
                    clients.add(sender);
                    System.out.println("New client joined");
                }

                continue;
            }

            if (message.equals("QUIT")) {

                clients.remove(sender);
                System.out.println("Client left");
                continue;
            }

            System.out.println("[DATA RECEIVED] " + message);

            byte[] data = message.getBytes();

            // Broadcast to all other clients
            for (SocketAddress client : clients) {

                if (!client.equals(sender)) {

                    DatagramPacket sendPacket =
                            new DatagramPacket(data, data.length, client);

                    socket.send(sendPacket);
                }
            }

            System.out.println("[MESSAGE BROADCAST]");
        }
    }
}