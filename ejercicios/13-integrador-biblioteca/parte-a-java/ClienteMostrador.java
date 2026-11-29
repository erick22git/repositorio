import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClienteMostrador {

    static final String API = "http://localhost:8000/api";
    static String token = "";
    static final HttpClient http = HttpClient.newHttpClient();

    static String valor(String json, String campo) {
        String buscar = "\"" + campo + "\":";
        int i = json.indexOf(buscar);
        if (i < 0) return "";
        i += buscar.length();
        if (json.charAt(i) == '"') {
            int fin = json.indexOf('"', i + 1);
            return json.substring(i + 1, fin);
        }
        int fin = i;
        while (fin < json.length() && ",}]".indexOf(json.charAt(fin)) < 0) fin++;
        return json.substring(i, fin);
    }

    static HttpResponse<String> pedir(String metodo, String ruta, String cuerpo) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(API + ruta))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(cuerpo));
        if (!token.isEmpty()) b.header("Authorization", "Bearer " + token);
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            Registry reg = LocateRegistry.getRegistry("localhost", 1099);
            IMultas multas = (IMultas) reg.lookup("Multas");

            HttpResponse<String> login = pedir("POST", "/login", "{\"email\":\"bibliotecario@usfx.bo\",\"password\":\"password\"}");
            if (login.statusCode() == 200) {
                token = valor(login.body(), "token");
                System.out.println("Sesion iniciada en la API de la biblioteca");
            } else {
                System.out.println("No se pudo iniciar sesion en la API (" + login.statusCode() + "), solo funcionan las opciones RMI");
            }

            while (true) {
                System.out.println();
                System.out.println("1. Consultar deuda (RMI)");
                System.out.println("2. Registrar multa manual (RMI)");
                System.out.println("3. Pagar multa (RMI)");
                System.out.println("4. Devolver libro (REST) y multar si hay retraso (RMI)");
                System.out.println("0. Salir");
                System.out.print("Opcion: ");
                String op = sc.nextLine().trim();
                if (op.equals("0")) break;

                if (op.equals("1")) {
                    System.out.print("RU: ");
                    System.out.println(multas.consultar(sc.nextLine().trim()));
                } else if (op.equals("2")) {
                    System.out.print("RU: ");
                    String ru = sc.nextLine().trim();
                    System.out.print("Monto: ");
                    double monto = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Motivo: ");
                    System.out.println(multas.registrar(ru, monto, sc.nextLine().trim()));
                } else if (op.equals("3")) {
                    System.out.print("RU: ");
                    String ru = sc.nextLine().trim();
                    System.out.print("Monto a pagar: ");
                    System.out.println(multas.pagar(ru, Double.parseDouble(sc.nextLine().trim())));
                } else if (op.equals("4")) {
                    System.out.print("Id del prestamo: ");
                    String id = sc.nextLine().trim();
                    System.out.print("Fecha de devolucion (AAAA-MM-DD, vacio = hoy): ");
                    String fecha = sc.nextLine().trim();
                    String cuerpo = fecha.isEmpty() ? "{}" : "{\"fecha\":\"" + fecha + "\"}";
                    HttpResponse<String> r = pedir("PUT", "/prestamos/" + id + "/devolver", cuerpo);
                    if (r.statusCode() != 200) {
                        System.out.println("Error " + r.statusCode() + ": " + valor(r.body(), "message"));
                        continue;
                    }
                    String ru = valor(r.body(), "ru");
                    int dias = Integer.parseInt(valor(r.body(), "dias_retraso"));
                    double multa = Double.parseDouble(valor(r.body(), "multa"));
                    System.out.println("Libro devuelto. Dias de retraso: " + dias);
                    if (multa > 0) {
                        System.out.println(multas.registrar(ru, multa, "Retraso de " + dias + " dias, prestamo " + id));
                    }
                } else {
                    System.out.println("Opcion no valida");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Debe escribir un numero");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
