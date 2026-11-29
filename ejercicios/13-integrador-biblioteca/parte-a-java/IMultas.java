import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IMultas extends Remote {
    Deuda consultar(String ru) throws RemoteException;
    Deuda registrar(String ru, double monto, String motivo) throws RemoteException;
    Deuda pagar(String ru, double monto) throws RemoteException;
}
