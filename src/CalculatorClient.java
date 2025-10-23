import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class CalculatorClient {
    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 1234;

        try (Socket socket = new Socket(hostname, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== CLIENT CALCULATRICE CONNECTÉ ===");
            System.out.println("Format: nombre opérateur nombre (ex: 5 + 3)");
            System.out.println("Tapez 'quit' pour quitter");

            while (true) {
                System.out.print("Opération > ");
                String input = scanner.nextLine();

                if ("quit".equalsIgnoreCase(input)) break;

                try {

                    String[] parts = input.split(" ");
                    double op1 = Double.parseDouble(parts[0]);
                    char operator = parts[1].charAt(0);
                    double op2 = Double.parseDouble(parts[2]);


                    Operation operation = new Operation(op1, op2, operator);
                    out.writeObject(operation);
                    out.flush();


                    Operation result = (Operation) in.readObject();
                    System.out.println("Résultat: " + result);

                } catch (Exception e) {
                    System.out.println("Erreur: Format invalide. Utilisez: 5 + 3");
                }
            }

        } catch (Exception e) {
            System.err.println("Erreur de connexion: " + e.getMessage());
        }
    }
}