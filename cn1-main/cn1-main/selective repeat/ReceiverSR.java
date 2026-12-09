import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ReceiverSR {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(3333);

        System.out.println("Selective Repeat Receiver Started");

        Socket socket = server.accept();

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("SYN received");
        System.out.println("SYN+ACK sent");
        System.out.println("ACK received");
        System.out.println("Connection established");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        Scanner sc = new Scanner(System.in);

        int totalFrames = in.readInt();
        int windowSize = in.readInt();

        String[] buffer = new String[totalFrames];
        StringBuilder receivedData = new StringBuilder();

        int base = 0;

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

            // Handle duplicate frames
            if (buffer[frame] != null) {

                System.out.println("Duplicate frame discarded");

                out.writeInt(frame);

                System.out.println("ACK " + frame + " resent");
                continue;
            }

            if (frame < base || frame >= base + windowSize)
                continue;

            System.out.print("Accept frame? (y/n): ");
            String choice = sc.nextLine();

            if (choice.equalsIgnoreCase("n")) {

                System.out.println("Frame " + frame + " dropped");
                continue;
            }

            // Store frame in buffer
            buffer[frame] = bits;

            if (frame != base)
                System.out.println("Frame " + frame + " buffered");

            out.writeInt(frame);

            System.out.println("ACK " + frame + " sent");

            // Deliver frames in correct order
            while (base < totalFrames && buffer[base] != null) {

                receivedData.append(buffer[base]);

                System.out.println("Frame " + base + " delivered");

                base++;
            }
        }

        System.out.println("\nTransmission completed.");
        System.out.println("Received binary data: " + receivedData);

        socket.close();
        server.close();
        sc.close();
    }
}