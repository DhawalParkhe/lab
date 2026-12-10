import java.net.*;
import java.io.*;
import java.util.Scanner;

public class SenderGBN {

    static void showWindow(int base, int windowSize, int totalFrames) {
        System.out.print("[ ");
        for (int i = base; i < base + windowSize && i < totalFrames; i++) {
            System.out.print(i + " ");
        }
        System.out.println("]");
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("--- TCP HANDSHAKE ---");
        System.out.println("SYN sent");
        Socket socket = new Socket("localhost", 3333);
        System.out.println("SYN+ACK received");
        System.out.println("ACK sent");
        System.out.println("Connection established");

        socket.setSoTimeout(20000);
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        DataInputStream in = new DataInputStream(socket.getInputStream());

        System.out.print("\nEnter binary data: ");
        String data = sc.nextLine();
        System.out.print("Enter frame size (bits): ");
        int frameSize = sc.nextInt();
        System.out.print("Enter sequence number bits: ");
        int r = sc.nextInt();

        int ASN = (int) Math.pow(2, r);
        int windowSize = ASN - 1;
        int totalFrames = (int) Math.ceil((double) data.length() / frameSize);
        String[] frames = new String[totalFrames];

        // Divide binary data into frames
        for (int i = 0; i < totalFrames; i++) {
            int start = i * frameSize;
            int end = Math.min(start + frameSize, data.length());
            frames[i] = data.substring(start, end);
        }

        System.out.println("\nTotal frames: " + totalFrames);
        System.out.println("Window size: " + windowSize);
        int base = 0;
        int next = 0;

        System.out.print("\nWindow: ");
        showWindow(base, windowSize, totalFrames);

        while (base < totalFrames) {
            // Send frames within the window
            while (next < base + windowSize && next < totalFrames) {
                int seq = next % ASN;
                out.writeUTF(next + ":" + seq + ":" + frames[next]);
                System.out.println("Frame " + next +
                        " (Seq " + seq + ") sent: " + frames[next]);
                next++;
            }

            try {
                int ack = in.readInt();
                System.out.println("\nACK " + ack + " received");
                if (ack >= base && ack < next) {
                    base = ack + 1;
                    System.out.print("Window slides: ");
                    showWindow(base, windowSize, totalFrames);
                } else {
                    System.out.println("Duplicate ACK");
                }
            } catch (SocketTimeoutException e) {
                System.out.println("\nTimeout! Retransmitting from Frame " + base);
                next = base;
                System.out.print("Window: ");
                showWindow(base, windowSize, totalFrames);
            }
        }

        out.writeUTF("END");
        System.out.println("\nAll frames transmitted successfully.");
        socket.close();
        sc.close();
    }
}
