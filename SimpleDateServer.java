import java.io.*;
import java.net.*;
import java.util.*;

public class SimpleDateServer {

    private static final int PORT = 6031;

    // LIST to store clients
    private static List<ClientHandler> clients =
            Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        System.out.println("SimpleDateServer running on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();   // THREAD
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e);
        }
    }

    // Broadcast message
    public static void broadcast(String msg) {
        synchronized (clients) {
            for (ClientHandler c : clients)
                c.out.println(msg);
        }
        System.out.println(msg);
    }

    // Check duplicate names
    public static boolean nameExists(String name) {
        synchronized (clients) {
            for (ClientHandler c : clients)
                if (c.clientName.equalsIgnoreCase(name))
                    return true;
        }
        return false;
    }

    // THREAD class
    static class ClientHandler extends Thread {

        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String clientName;

        ClientHandler(Socket s) {
            socket = s;
        }

        public void run() {
            try {
                in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Ask name
                while (true) {
                    out.println("Enter your name:");
                    clientName = in.readLine();

                    if (clientName == null) return;

                    if (!nameExists(clientName))
                        break;

                    out.println("Name already exists. Try another.");
                }

                clients.add(this);
                broadcast(clientName + " joined.");

                String msg;
                while ((msg = in.readLine()) != null) {

                    if (msg.equalsIgnoreCase("bye"))
                        break;

                    broadcast(clientName + ": " + msg);
                }

            } catch (Exception e) {
                System.out.println("Client error " + e);
            } finally {
                try {
                    clients.remove(this);
                    broadcast(clientName + " left.");
                    socket.close();
                } catch (Exception e) {}
            }
        }
    }
}