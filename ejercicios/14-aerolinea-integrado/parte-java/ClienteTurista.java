import java.rmi.registry.LocateRegistry;
import java.util.Scanner;

public class ClienteTurista {
    public static void main(String[] args) {
        try {
            IAerolinea aerolinea = (IAerolinea) LocateRegistry.getRegistry("localhost", 1099).lookup("Aerolinea");
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.print("CI (vacio para salir): ");
                String ci = sc.nextLine().trim();
                if (ci.isEmpty()) break;
                System.out.print("Codigo de vuelo: ");
                String vuelo = sc.nextLine().trim();
                System.out.print("Asientos: ");
                int asientos = Integer.parseInt(sc.nextLine().trim());
                System.out.println(aerolinea.ComprarPasaje(ci, vuelo, asientos));
            }
        } catch (NumberFormatException e) {
            System.out.println("Los asientos deben ser un numero");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
