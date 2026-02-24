import java.io.*;
import java.net.*;

public class SimpleDateClient {

    private static final String HOST = "10.209.220.90";
    private static final int PORT = 6031;

    public static void main(String[] args) {

        try {
            Socket socket = new Socket(HOST, PORT);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader console = new BufferedReader(
                    new InputStreamReader(System.in));

            // Thread to read server messages
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null)
                        System.out.println(msg);
                } catch (Exception e) {}
            }).start();

            // Send messages
            String msg;
            while ((msg = console.readLine()) != null) {
                out.println(msg);
            }

        } catch (Exception e) {
            System.out.println("Client error: " + e);
        }
    }
}