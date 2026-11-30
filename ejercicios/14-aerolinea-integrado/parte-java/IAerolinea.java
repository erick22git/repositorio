import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IAerolinea extends Remote {
    Boleto ComprarPasaje(String ci, String codigoVuelo, int asientos) throws RemoteException;
}
