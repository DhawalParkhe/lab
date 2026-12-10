import java.io.*;
import java.net.*;

public class MediaFileServer {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5001);

        System.out.println("Waiting for client...");
        Socket socket = server.accept();

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("1. SYN received");
        System.out.println("2. SYN+ACK sent");
        System.out.println("3. ACK received");

        System.out.println("\nConnection established!");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        File folder = new File("received_files");
        folder.mkdirs();

        while (true) {

            String type = in.readUTF();

            if (type.equals("QUIT"))
                break;

            String filename = in.readUTF();
            long size = in.readLong();

            System.out.println("\n--- " + type + " TRANSFER ---");
            System.out.println("Receiving file: " + filename);

            File destination = new File(folder,
                    new File(filename).getName());

            FileOutputStream file =
                    new FileOutputStream(destination);

            byte[] buffer = new byte[64 * 1024];

            while (size > 0) {

                int count = (int) Math.min(buffer.length, size);

                in.readFully(buffer, 0, count);

                file.write(buffer, 0, count);

                size -= count;
            }

            file.close();

            System.out.println("File received successfully!");
            System.out.println("Saved at: " + destination);

            out.writeUTF("FILE_OK");

            System.out.println("File ACK sent");
        }

        System.out.println("\n--- TCP TERMINATION ---");

        if (in.read() == -1) {

            System.out.println("1. FIN received");

            socket.shutdownOutput();

            System.out.println("2. ACK+FIN sent");
            System.out.println("3. ACK received");
        }

        socket.close();
        server.close();

        System.out.println("Connection closed");
    }
}