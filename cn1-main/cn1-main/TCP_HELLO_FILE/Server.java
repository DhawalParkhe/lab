import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        Scanner sc = new Scanner(System.in);
        System.out.println("Waiting for client...");
        Socket socket = server.accept();

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("SYN received");
        System.out.println("SYN+ACK sent");
        System.out.println("ACK received");
        System.out.println("Connection established!");

        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());


        while (true) {
            int choice = in.readByte();

            if (choice == 0) break;

            // HELLO / CHAT
            if (choice == 1) {
                System.out.println("\n--- CHAT STARTED ---");
                while (true) {
                    String msg = in.readUTF();
                    System.out.println("\nClient: " + msg);
                    System.out.println("Data received");

                    System.out.println("ACK sent ");
                    if (msg.equalsIgnoreCase("exit")) break;

                    System.out.print("You (Server): ");
                    msg = sc.nextLine();
                    out.writeUTF(msg);
                    System.out.println("Data sent");
                    System.out.println("ACK received ");

                    if (msg.equalsIgnoreCase("exit")) break;
                }
                System.out.println("Chat ended");
            }
            // FILE TRANSFER
            else if (choice == 2) {
                String filename = in.readUTF();
                long size = in.readLong();

                System.out.println("\nReceiving file: " + filename);

                File folder = new File("received_files");
                folder.mkdirs();
                filename = new File(filename).getName();
                File destination = new File(folder, filename);
                int number = 1;
                while (destination.exists()) {
                    destination = new File(folder, number++ + "_" + filename);
                }

                FileOutputStream file = new FileOutputStream(destination);
                byte[] buffer = new byte[4096];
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
        }

        System.out.println("\n--- TCP TERMINATION  ---");
        if (in.read() == -1) {
            System.out.println("FIN received");
            socket.shutdownOutput();
            System.out.println("ACK+FIN sent");
            System.out.println("ACK received");
        }
        socket.close();
        server.close();
        sc.close();
        System.out.println("Connection closed");
    }
}
