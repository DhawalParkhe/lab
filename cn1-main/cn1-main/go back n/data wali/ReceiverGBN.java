import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ReceiverGBN {

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(3333);
        System.out.println("Go-Back-N Receiver Started");
        Socket socket = server.accept();

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("SYN received");
        System.out.println("SYN+ACK sent");
        System.out.println("ACK received");
        System.out.println("Connection established");

        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        Scanner sc = new Scanner(System.in);
        int expected = 0;
        StringBuilder receivedData = new StringBuilder();

        while (true) {
            String data = in.readUTF();
            if (data.equals("END"))
                break;

            String[] parts = data.split(":", 3);
            int frame = Integer.parseInt(parts[0]);
            int seq = Integer.parseInt(parts[1]);
            String bits = parts[2];

            System.out.println("\nFrame " + frame +
                    " (Seq " + seq + ") received: " + bits);

            // Reject duplicate and out-of-order frames
            if (frame != expected) {
                if (frame < expected)
                    System.out.println("Duplicate frame discarded");
                else
                    System.out.println("Out-of-order frame discarded");

                out.writeInt(expected - 1);
                System.out.println("Cumulative ACK " + (expected - 1) + " sent");
                continue;
            }

            System.out.print("Accept frame? (y/n): ");
            String choice = sc.nextLine();
            if (choice.equalsIgnoreCase("n")) {
                System.out.println("Frame " + frame + " dropped");
                continue;
            }

            // Store accepted binary data
            receivedData.append(bits);
            out.writeInt(frame);
            System.out.println("ACK " + frame + " sent");
            expected++;
        }

        System.out.println("\nTransmission completed.");
        System.out.println("Received binary data: " + receivedData);
        socket.close();
        server.close();
        sc.close();
    }
}
