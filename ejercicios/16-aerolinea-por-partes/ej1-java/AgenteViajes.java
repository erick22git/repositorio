import java.rmi.registry.LocateRegistry;
import java.util.List;
import java.util.Scanner;

public class AgenteViajes {
    public static void main(String[] args) {
        try {
            IAerolinea aerolinea = (IAerolinea) LocateRegistry.getRegistry("localhost", 1099).lookup("Aerolinea");
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.println("\n1. Reservar vuelo   2. Boletos de un CI   0. Salir");
                System.out.print("Opcion: ");
                String op = sc.nextLine().trim();
                if (op.equals("0")) break;
                try {
                    if (op.equals("1")) {
                        System.out.print("CI: ");
                        String ci = sc.nextLine().trim();
                        System.out.print("Codigo de vuelo: ");
                        String vuelo = sc.nextLine().trim();
                        System.out.print("Cantidad de asientos: ");
                        int cantidad = Integer.parseInt(sc.nextLine().trim());
                        System.out.println(aerolinea.ReservarVuelo(ci, vuelo, cantidad));
                    } else if (op.equals("2")) {
                        System.out.print("CI: ");
                        List<Boleto> lista = aerolinea.BoletosDe(sc.nextLine().trim());
                        if (lista.isEmpty()) System.out.println("No tiene boletos");
                        lista.forEach(System.out::println);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("La cantidad debe ser un numero");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: no se pudo conectar con la AEROLINEA (" + e.getMessage() + ")");
        }
    }
}
