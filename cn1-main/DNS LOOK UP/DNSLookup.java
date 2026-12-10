import java.net.*;
import java.util.Scanner;

public class DNSLookup {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n----- DNS LOOKUP -----");
            System.out.println("1. Domain Name to IP Address");
            System.out.println("2. IP Address to Hostname");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine();

            try {
                switch (choice) {

                    case "1":
                        System.out.print("Enter domain name: ");
                        String domain = sc.nextLine().trim();

                        InetAddress[] addresses =
                                InetAddress.getAllByName(domain);

                        for (InetAddress addr : addresses) {
                            System.out.println("IP: " +
                                    addr.getHostAddress());
                        }
                        break;

                    case "2":
                        System.out.print("Enter IP address: ");
                        String ip = sc.nextLine().trim();

                        if (!ip.matches("(\\d{1,3}\\.){3}\\d{1,3}")) {
                            System.out.println("Invalid IPv4 address");
                            break;
                        }

                        InetAddress addr = InetAddress.getByName(ip);

                        String hostname = addr.getCanonicalHostName();

                        if (hostname.equals(addr.getHostAddress())) {
                            System.out.println("No reverse DNS record found");
                        } else {
                            System.out.println("Hostname: " + hostname);
                        }
                        break;

                    case "3":
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice");
                }

            } catch (UnknownHostException e) {
                System.out.println("DNS lookup failed or invalid address");
            }
        }
    }
}