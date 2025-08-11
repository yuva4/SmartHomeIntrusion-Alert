// Client.java
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Client {
    private static final int SERVER_PORT = 5000; // same as server

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java Client <server-ip> <sensor-id> [auto <interval-ms>]");
            return;
        }

        String serverIp = args[0];
        String sensorId = args[1];
        boolean auto = false;
        int interval = 5000; // default 5 seconds

        if (args.length >= 4 && args[2].equalsIgnoreCase("auto")) {
            auto = true;
            try { interval = Integer.parseInt(args[3]); } catch (Exception e) {}
        }

        try (Socket socket = new Socket(serverIp, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to server " + serverIp + ". Sensor ID: " + sensorId);

            if (auto) {
                System.out.println("Auto mode ON: sending alert every " + interval + " ms. Press Ctrl+C to stop.");
                while (true) {
                    String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                    String msg = "ALERT|" + sensorId + "|" + timestamp + "|Motion detected";
                    out.println(msg);
                    Thread.sleep(interval);
                }
            } else {
                System.out.println("Type your alert message and press Enter. Type 'quit' to exit.");
                while (true) {
                    System.out.print("> ");
                    String text = scanner.nextLine();
                    if (text.equalsIgnoreCase("quit")) break;
                    String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                    String msg = "ALERT|" + sensorId + "|" + timestamp + "|" + text;
                    out.println(msg);
                }
            }

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}
