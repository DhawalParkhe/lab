import java.io.*;
import java.net.*;

public class CalcServer {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5002);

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

        while (true) {

            String request = in.readUTF();

            if (request.equals("QUIT")) {
                out.writeUTF("BYE_ACK");
                break;
            }

            System.out.println("\nRequest received: " + request);

            String[] p = request.split(" ");

            String op = p[0];
            double a = Double.parseDouble(p[1]);
            double b = Double.parseDouble(p[2]);

            double result = calculate(op, a, b);

            out.writeUTF("Result: " + result);

            System.out.println("Result: " + result);
            System.out.println("ACK sent");
            System.out.println("ACK received");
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

    static double calculate(String op, double a, double b) {

        double rad = Math.toRadians(a);

        switch (op) {

            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return a / b;
            case "%": return a % b;

            case "sin": return Math.sin(rad);
            case "cos": return Math.cos(rad);
            case "tan": return Math.tan(rad);

            default: return Double.NaN;
        }
    }
}