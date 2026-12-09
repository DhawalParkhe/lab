import java.io.*;
import java.net.*;
import java.util.Scanner;

public class MediaFileClient {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("1. SYN sent");

        Socket socket = new Socket("localhost", 5001);

        System.out.println("2. SYN+ACK received");
        System.out.println("3. ACK sent");

        System.out.println("\nConnection established!");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        while (true) {

            System.out.println("\n----- MEDIA FILE TRANSFER -----");
            System.out.println("1. Transfer Audio (.mp3)");
            System.out.println("2. Transfer Video (.mp4)");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine();

            if (choice.equals("0"))
                break;

            String type, extension;

            if (choice.equals("1")) {
                type = "AUDIO";
                extension = ".mp3";

            } else if (choice.equals("2")) {
                type = "VIDEO";
                extension = ".mp4";

            } else {
                continue;
            }

            System.out.print("Enter file path: ");

            File file = new File(
                    sc.nextLine().replace("\"", ""));

            if (!file.isFile()) {
                System.out.println("File not found");
                continue;
            }

            // Check file extension
            if (!file.getName().toLowerCase().endsWith(extension)) {
                System.out.println("Only " + extension + " files allowed");
                continue;
            }

            // Send file information
            out.writeUTF(type);
            out.writeUTF(file.getName());
            out.writeLong(file.length());

            System.out.println("\n--- " + type + " TRANSFER ---");
            System.out.println("Sending file: " + file.getName());

            FileInputStream fileIn = new FileInputStream(file);

            byte[] buffer = new byte[64 * 1024];
            int count;

            while ((count = fileIn.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }

            fileIn.close();
            out.flush();

            if (in.readUTF().equals("FILE_OK")) {

                System.out.println("File sent successfully!");
                System.out.println("File ACK received");
            }
        }

        out.writeUTF("QUIT");

        System.out.println("\n--- TCP TERMINATION ---");

        socket.shutdownOutput();

        System.out.println("1. FIN sent");

        if (in.read() == -1) {

            System.out.println("2. ACK+FIN received");
            System.out.println("3. ACK sent");
        }

        socket.close();
        sc.close();

        System.out.println("Connection closed");
    }
}