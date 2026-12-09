import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SenderARQ {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.println("--- TCP HANDSHAKE ---");
        System.out.println("SYN sent");
        Socket socket = new Socket("localhost", 3333);
        System.out.println("SYN+ACK received");
        System.out.println("ACK sent");
        System.out.println("Connection established");
        socket.setSoTimeout(20000);

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        System.out.print("\nEnter number of frames: ");
        int n = sc.nextInt();
        int seq = 0;

        for (int frame = 1; frame <= n; frame++) {
            System.out.println();
            while (true) {
                out.println(frame + ":" + seq);
                System.out.println("Frame " + frame + " (Seq " + seq + ") sent");
                try {
                    String ack = in.readLine();
                    if (ack == null) {
                        socket.close();
                        sc.close();
                        return;
                    }
                    if (ack.equals("ACK:" + (1 - seq))) {
                        System.out.println("ACK " + (1 - seq) + " received");
                        seq = 1 - seq;
                        break;
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("Timeout! Retransmitting Frame " + frame);
                }
            }
        }
        out.println("END");
        System.out.println("\nAll frames transmitted successfully.");
        socket.close();
        sc.close();
    }
}
