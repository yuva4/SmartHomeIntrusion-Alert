// Server.java
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Server {
    private static final int DEFAULT_PORT = 5000;
    private static final Object fileLock = new Object();

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length >= 1) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException e) { System.out.println("Bad port, using " + DEFAULT_PORT); }
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Smart Home Server started. Waiting for sensors on port " + port + "...");
            while (true) {
                Socket clientSocket = serverSocket.accept(); // wait for a sensor
                System.out.println("Connected: " + clientSocket.getInetAddress().getHostAddress());
                new Thread(new ClientHandler(clientSocket)).start(); // handle each sensor in a new thread
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;
        public ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String line;
                while ((line = in.readLine()) != null) {
                    String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                    String output = "[" + time + "] " + socket.getInetAddress().getHostAddress() + " -> " + line;
                    System.out.println(output);       // print to console
                    writeToLog(output);               // save to alerts.txt
                }
            } catch (IOException e) {
                System.err.println("Connection closed: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }

    private static void writeToLog(String text) {
        synchronized(fileLock) {
            try (FileWriter fw = new FileWriter("alerts.txt", true);
                 BufferedWriter bw = new BufferedWriter(fw);
                 PrintWriter out = new PrintWriter(bw)) {
                out.println(text);
            } catch (IOException e) {
                System.err.println("Could not write to log: " + e.getMessage());
            }
        }
    }
}
