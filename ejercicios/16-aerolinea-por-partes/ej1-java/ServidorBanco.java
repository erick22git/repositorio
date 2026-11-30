import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorBanco {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1100);
            reg.rebind("Banco", new Banco());
            System.out.println("BANCO (RMI) listo en el puerto 1100");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
