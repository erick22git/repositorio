import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorMultas {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1099);
            reg.rebind("Multas", new Multas());
            System.out.println("Servidor RMI de multas listo en el puerto 1099 (nombre: Multas)");
        } catch (Exception e) {
            System.out.println("Error al iniciar: " + e.getMessage());
        }
    }
}
