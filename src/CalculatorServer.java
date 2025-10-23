import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class CalculatorServer {
    private static AtomicInteger operationCounter = new AtomicInteger(0);
    private static AtomicInteger clientCounter = new AtomicInteger(0);

    public static void main(String[] args) {
        int port = 1234;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== SERVEUR CALCULATRICE MULTI-THREAD DÉMARRÉ ===");
            System.out.println("Port: " + port);
            System.out.println("En attente de clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientNumber = clientCounter.incrementAndGet();

                ClientHandler handler = new ClientHandler(clientSocket, clientNumber, operationCounter);
                Thread clientThread = new Thread(handler);
                clientThread.start();

                System.out.println("Client " + clientNumber + " connecté");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized void incrementCounter() {
        int count = operationCounter.incrementAndGet();
        System.out.println(">>> Opération n°" + count + " traitée");
    }
}