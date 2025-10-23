import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private int clientNumber;
    private AtomicInteger operationCounter;

    public ClientHandler(Socket socket, int clientNumber, AtomicInteger counter) {
        this.clientSocket = socket;
        this.clientNumber = clientNumber;
        this.operationCounter = counter;
    }

    @Override
    public void run() {
        try (ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream())) {

            System.out.println("Thread démarré pour Client " + clientNumber);

            while (true) {

                Operation operation = (Operation) in.readObject();


                double result = calculate(operation);
                operation.setResult(result);


                CalculatorServer.incrementCounter();


                out.writeObject(operation);
                out.flush();

                System.out.println("Client " + clientNumber + " : " + operation);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Client " + clientNumber + " déconnecté");
        }
    }

    private double calculate(Operation op) {
        double op1 = op.getOperand1();
        double op2 = op.getOperand2();
        char operator = op.getOperator();

        switch (operator) {
            case '+': return op1 + op2;
            case '-': return op1 - op2;
            case '*': return op1 * op2;
            case '/':
                if (op2 != 0) return op1 / op2;
                else throw new ArithmeticException("Division par zéro");
            default: throw new IllegalArgumentException("Opérateur invalide: " + operator);
        }
    }
}