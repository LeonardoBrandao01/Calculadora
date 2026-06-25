import java.net.InetAddress;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class CalculatorServer {

    public static void main(String[] args) {
        // Allow optional port argument: java CalculatorServer [port]
        int port = 1099;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Porta inválida: '" + args[0] + "'. Usando porta padrão 1099.");
            }
        }

        try {
            // Discover local IP address to display for the operator
            String localIP = "desconhecido";
            try {
                localIP = InetAddress.getLocalHost().getHostAddress();
            } catch (Exception ignored) {}

            // Create the calculator implementation
            CalculatorImpl obj = new CalculatorImpl();

            // Create (or reuse) the RMI registry on the chosen port
            Registry registry = LocateRegistry.createRegistry(port);

            // Bind the remote object
            registry.rebind("CalculatorService", obj);

            System.out.println("=================================================");
            System.out.println("  Servidor RMI da Calculadora iniciado com sucesso!");
            System.out.println("=================================================");
            System.out.println("  IP do servidor  : " + localIP);
            System.out.println("  Porta RMI       : " + port);
            System.out.println("  Serviço         : CalculatorService");
            System.out.println("-------------------------------------------------");
            System.out.println("  No cliente, informe o IP: " + localIP);
            System.out.println("  e a porta: " + port);
            System.out.println("=================================================");
            System.out.println("  Aguardando conexões...");

        } catch (Exception e) {
            System.err.println("Exceção no servidor da Calculadora: " + e.toString());
            e.printStackTrace();
        }
    }
}
