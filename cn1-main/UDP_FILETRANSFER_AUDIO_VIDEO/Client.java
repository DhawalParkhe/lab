import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    static String type(String name) {

        name = name.toLowerCase();

        if (name.endsWith(".txt"))
            return "TEXT";

        if (name.matches(".*\\.(py|java|c|cpp|sh|js)"))
            return "SCRIPT";

        if (name.matches(".*\\.(mp3|wav)"))
            return "AUDIO";

        if (name.matches(".*\\.(mp4|avi|mkv)"))
            return "VIDEO";

        return "INVALID";
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("UDP File Client");

        System.out.print("Enter file path: ");
        File file = new File(sc.nextLine().replace("\"", ""));

        if (!file.isFile()) {
            System.out.println("File not found");
            sc.close();
            return;
        }

        String fileType = type(file.getName());

        if (fileType.equals("INVALID")) {
            System.out.println("Unsupported file type");
            sc.close();
            return;
        }

        DatagramSocket socket = new DatagramSocket();

        socket.connect(InetAddress.getByName("localhost"), 5000);

        // Send filename and file type
        byte[] details = (file.getName() + "|" + fileType).getBytes();

        socket.send(new DatagramPacket(details, details.length));

        // Receive acceptance response
        byte[] buffer = new byte[1024];

        DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String response = new String(packet.getData(),
                0, packet.getLength());

        if (response.equalsIgnoreCase("y")) {

            System.out.println("File accepted by server");
            System.out.println("Sending file...");

            FileInputStream in = new FileInputStream(file);

            int n;

            while ((n = in.read(buffer)) != -1) {

                socket.send(new DatagramPacket(buffer, n));

                Thread.sleep(1);
            }

            // Send empty datagram to indicate EOF
            socket.send(new DatagramPacket(new byte[0], 0));

            in.close();

            System.out.println("File transmission completed");

        } else {

            System.out.println("File rejected by server");
        }

        socket.close();
        sc.close();

        System.out.println("Socket closed");
    }
}