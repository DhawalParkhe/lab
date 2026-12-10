import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ReceiverARQ {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(3333);
        System.out.println("Stop-and-Wait ARQ Receiver Started");
        Socket socket = server.accept();

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("SYN received");
        System.out.println("SYN+ACK sent");
        System.out.println("ACK received");
        System.out.println("Connection established");

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner sc = new Scanner(System.in);
        int expectedSeq = 0;
        int expectedFrame = 1;

        while (true) {
            String data = in.readLine();
            if (data == null || data.equals("END"))
                break;
            String[] parts = data.split(":");
            int frame = Integer.parseInt(parts[0]);
            int seq = Integer.parseInt(parts[1]);

            System.out.println("\nFrame " + frame + " (Seq " + seq + ") received");
            System.out.print("Accept frame? (y/n): ");
            String choice = sc.nextLine();
            if (choice.equalsIgnoreCase("n")) {
                System.out.println("Frame " + frame + " dropped");
                continue;
            }
            if (frame == expectedFrame && seq == expectedSeq) {
                expectedFrame++;
                expectedSeq = 1 - expectedSeq;
            } else {
                System.out.println("Duplicate Frame " + frame + " discarded");
            }
            out.println("ACK:" + expectedSeq);
            System.out.println("ACK " + expectedSeq + " sent");
        }
        System.out.println("\nTransmission completed.");
        socket.close();
        server.close();
        sc.close();
    }
}
