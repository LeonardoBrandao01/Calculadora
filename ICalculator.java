import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ICalculator extends Remote {
    
    // Standard operations
    double add(double a, double b) throws RemoteException;
    double subtract(double a, double b) throws RemoteException;
    double multiply(double a, double b) throws RemoteException;
    double divide(double a, double b) throws RemoteException;

    // Advanced operations
    double root(double radicand, double index) throws RemoteException;
    double power(double base, double exponent) throws RemoteException;
    double percentage(double total, double percent) throws RemoteException;
    double modulo(double a, double b) throws RemoteException;
    
    // Factorial requires handling exceptions (e.g. negative numbers)
    long factorial(int n) throws RemoteException, IllegalArgumentException;

    // Base conversions
    String convertBase(String value, int fromBase, int toBase) throws RemoteException, NumberFormatException;
}
