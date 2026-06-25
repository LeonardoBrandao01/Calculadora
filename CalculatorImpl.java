import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class CalculatorImpl extends UnicastRemoteObject implements ICalculator {

    protected CalculatorImpl() throws RemoteException {
        super();
    }

    @Override
    public double add(double a, double b) throws RemoteException {
        return a + b;
    }

    @Override
    public double subtract(double a, double b) throws RemoteException {
        return a - b;
    }

    @Override
    public double multiply(double a, double b) throws RemoteException {
        return a * b;
    }

    @Override
    public double divide(double a, double b) throws RemoteException {
        if (b == 0) {
            throw new RemoteException("Divisão por zero não é permitida.");
        }
        return a / b;
    }

    @Override
    public double root(double radicand, double index) throws RemoteException {
        if (index == 0) {
            throw new RemoteException("O índice da raiz não pode ser zero.");
        }
        // Handle negative radicand with even index
        if (radicand < 0 && index % 2 == 0) {
            throw new RemoteException("Raiz de número negativo com índice par não é um número real.");
        }
        return Math.pow(radicand, 1.0 / index);
    }

    @Override
    public double power(double base, double exponent) throws RemoteException {
        return Math.pow(base, exponent);
    }

    @Override
    public double percentage(double total, double percent) throws RemoteException {
        return (total * percent) / 100.0;
    }

    @Override
    public double modulo(double a, double b) throws RemoteException {
        if (b == 0) {
            throw new RemoteException("Módulo por zero não é permitido.");
        }
        return a % b;
    }

    @Override
    public long factorial(int n) throws RemoteException, IllegalArgumentException {
        if (n < 0) {
            throw new IllegalArgumentException("Fatorial não é definido para números negativos.");
        }
        if (n > 20) {
            throw new IllegalArgumentException("Fatorial excede o limite (n > 20).");
        }
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    @Override
    public String convertBase(String value, int fromBase, int toBase) throws RemoteException, NumberFormatException {
        // Convert string from fromBase to base 10 integer, then to toBase string
        long decimalValue = Long.parseLong(value, fromBase);
        return Long.toString(decimalValue, toBase).toUpperCase();
    }
}
