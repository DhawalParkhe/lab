import java.net.*;
import java.io.*;
import java.util.Scanner;

public class SenderGBN {

    static void showWindow(int base, int windowSize, int totalFrames) {

        System.out.print("Window: [ ");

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

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        System.out.print("\nEnter sequence number bits: ");
        int r = sc.nextInt();

        int ASN = (int) Math.pow(2, r);
        int windowSize = ASN - 1;

        System.out.println("Window size: " + windowSize);

        System.out.print("Enter number of frames: ");
        int totalFrames = sc.nextInt();

        int base = 0;
        int next = 0;

        System.out.println();
        showWindow(base, windowSize, totalFrames);

        while (base < totalFrames) {

            // Send frames within the window
            while (next < base + windowSize && next < totalFrames) {

                int seq = next % ASN;

                out.writeUTF(next + ":" + seq);

                System.out.println("Frame " + next +
                        " (Seq " + seq + ") sent");

                next++;
            }

            try {

                int ack = in.readInt();

                System.out.println("\nACK " + ack + " received");

                if (ack >= base) {

                    base = ack + 1;

                    System.out.print("Window slides -> ");
                    showWindow(base, windowSize, totalFrames);

                } else {

                    System.out.println("Duplicate ACK");
                }

            } catch (SocketTimeoutException e) {

                System.out.println("\nTimeout! Retransmitting from Frame "
                        + base);

                next = base;

                showWindow(base, windowSize, totalFrames);
            }
        }

        out.writeUTF("END");

        System.out.println("\nAll frames transmitted successfully.");

        socket.close();
        sc.close();
    }
}