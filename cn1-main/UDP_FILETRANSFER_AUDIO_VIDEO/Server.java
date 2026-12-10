import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Server {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);
        Scanner sc = new Scanner(System.in);

        byte[] buffer = new byte[2048];

        System.out.println("UDP File Server Started");

        // Receive filename and file type
        DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String details = new String(packet.getData(),
                0, packet.getLength());

        String[] parts = details.split("\\|", 2);

        String filename = new File(parts[0]).getName();
        String type = parts[1];

        InetAddress ip = packet.getAddress();
        int port = packet.getPort();

        System.out.println("\nIncoming file: " + filename);
        System.out.println("File type: " + type);

        System.out.print("Accept file? (y/n): ");
        String answer = sc.nextLine();

        byte[] response = answer.getBytes();

        socket.send(new DatagramPacket(
                response, response.length, ip, port));

        if (answer.equalsIgnoreCase("y")) {

            new File("server_files").mkdirs();

            FileOutputStream out = new FileOutputStream(
                    "server_files/" + filename);

            System.out.println("Receiving file...");

            while (true) {

                packet = new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                if (!packet.getAddress().equals(ip) ||
                        packet.getPort() != port)
                    continue;

                // Empty datagram indicates EOF
                if (packet.getLength() == 0)
                    break;

                out.write(packet.getData(), 0, packet.getLength());
            }

            out.close();

            System.out.println("File reception completed");
            System.out.println("Saved: server_files/" + filename);

        } else {

            System.out.println("File rejected");
        }

        socket.close();
        sc.close();

        System.out.println("Socket closed");
    }
}