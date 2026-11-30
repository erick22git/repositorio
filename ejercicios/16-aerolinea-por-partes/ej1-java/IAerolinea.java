import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IAerolinea extends Remote {
    Boleto ReservarVuelo(String ci, String codigoVuelo, int cantidad) throws RemoteException;
    List<Boleto> BoletosDe(String ci) throws RemoteException;
}
