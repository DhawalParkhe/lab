import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- TCP HANDSHAKE (Simulated) ---");
        System.out.println("SYN sent");
        Socket socket = new Socket("localhost", 5000);
        System.out.println("SYN+ACK received");
        System.out.println("ACK sent");
        System.out.println("Connection established!");

        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());


        while (true) {
            System.out.println("\n----- TCP APPLICATION -----");
            System.out.println("1. Hello / Chat");
            System.out.println("2. File Transfer");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine();

            if (choice.equals("0")) {
                out.writeByte(0);
                break;
            }
            // HELLO / CHAT
            if (choice.equals("1")) {
                out.writeByte(1);

                System.out.println("\n--- CHAT STARTED ---");
                System.out.println("Type 'exit' to end chat");
                while (true) {
                    System.out.print("\nYou: ");
                    String msg = sc.nextLine();
                    out.writeUTF(msg);
                    System.out.println("Data sent");

                    if (msg.equalsIgnoreCase("exit")) break;

                    msg = in.readUTF();
                    System.out.println("Server: " + msg);
                    System.out.println("Data received");
                    System.out.println("ACK received ");

                    System.out.println("ACK sent ");
                    if (msg.equalsIgnoreCase("exit")) break;
                }
                System.out.println("Chat ended");
            }
            // FILE TRANSFER
            else if (choice.equals("2")) {
                System.out.print("Enter file path: ");
                File file = new File(sc.nextLine().replace("\"", ""));
                if (!file.isFile()) {
                    System.out.println("File not found");
                    continue;
                }
                out.writeByte(2);
                out.writeUTF(file.getName());
                out.writeLong(file.length());

                System.out.println("\nSending file: " + file.getName());

                FileInputStream fileIn = new FileInputStream(file);
                byte[] buffer = new byte[4096];
                int count;
                while ((count = fileIn.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                }
                fileIn.close();
                if (in.readUTF().equals("FILE_OK")) {

                    System.out.println("File sent successfully!");
                    System.out.println("File ACK received");
                }
            }
        }

        System.out.println("\n--- TCP TERMINATION  ---");
        socket.shutdownOutput();
        System.out.println("FIN sent");
        if (in.read() == -1) {
            System.out.println("ACK+FIN received");
            System.out.println("ACK sent");
        }
        socket.close();
        sc.close();
        System.out.println("Connection closed");
    }
}
