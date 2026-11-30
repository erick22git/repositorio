import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IBanco extends Remote {
    Cobro Cobrar(String ci, double montoBs) throws RemoteException;
}
