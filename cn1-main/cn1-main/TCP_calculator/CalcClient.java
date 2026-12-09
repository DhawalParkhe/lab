import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalcClient {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n--- TCP HANDSHAKE ---");
        System.out.println("1. SYN sent");

        Socket socket = new Socket("localhost", 5002);

        System.out.println("2. SYN+ACK received");
        System.out.println("3. ACK sent");

        System.out.println("\nConnection established!");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        while (true) {

            System.out.println("\n----- CALCULATOR -----");
            System.out.println("1. Arithmetic");
            System.out.println("2. Trigonometry");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            if (choice == 0)
                break;

            String op;
            double a, b = 0;

            if (choice == 1) {

                System.out.print("Enter first number: ");
                a = sc.nextDouble();

                System.out.print("Enter operator (+ - * / %): ");
                op = sc.next();

                System.out.print("Enter second number: ");
                b = sc.nextDouble();

            } else if (choice == 2) {

                System.out.print("Enter function (sin cos tan): ");
                op = sc.next();

                System.out.print("Enter angle in degrees: ");
                a = sc.nextDouble();

            } else {
                continue;
            }

            String request = op + " " + a + " " + b;

            out.writeUTF(request);

            System.out.println("\nRequest sent: " + request);

            System.out.println(in.readUTF());
            System.out.println("ACK received");
            System.out.println("ACK sent");
        }

        out.writeUTF("QUIT");
        System.out.println(in.readUTF());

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