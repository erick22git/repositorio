import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorAerolinea {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1099);
            reg.rebind("Aerolinea", new Aerolinea());
            System.out.println("AEROLINEA (RMI) lista en el puerto 1099");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
