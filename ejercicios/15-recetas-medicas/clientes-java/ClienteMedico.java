import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class ClienteMedico {

    static final String SOAP_SEGIP = "http://localhost:51305/Segip.asmx";
    static final String API = "http://localhost:3000/api";

    static boolean verificarCI(String ci) throws Exception {
        String sobre = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
                + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body>"
                + "<verificarCI xmlns=\"http://tempuri.org/\"><ci>" + ci + "</ci></verificarCI>"
                + "</soap:Body></soap:Envelope>";
        HttpRequest req = HttpRequest.newBuilder(URI.create(System.getProperty("segip", SOAP_SEGIP)))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "\"http://tempuri.org/verificarCI\"")
                .POST(HttpRequest.BodyPublishers.ofString(sobre))
                .build();
        String xml = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString()).body();
        int i = xml.indexOf("<verificarCIResult>") + "<verificarCIResult>".length();
        return xml.substring(i, xml.indexOf("</verificarCIResult>")).equals("true");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Matricula: ");
        String matricula = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();
        ClienteHttp api = new ClienteHttp(API, "matricula", matricula, password);
        try {
            api.login();
            System.out.println("Sesion iniciada");
        } catch (Exception e) {
            System.out.println("No se pudo iniciar sesion: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.print("\nCI del paciente (vacio para salir): ");
            String ci = sc.nextLine().trim();
            if (ci.isEmpty()) break;
            try {
                if (!verificarCI(ci)) {
                    System.out.println("SEGIP: el CI " + ci + " no existe, no se puede emitir la receta");
                    continue;
                }
            } catch (Exception e) {
                System.out.println("El SEGIP (SOAP) no responde");
                continue;
            }
            System.out.println("SEGIP: CI valido");
            System.out.print("Nombre del paciente: ");
            String nombre = sc.nextLine().trim();
            System.out.print("Diagnostico: ");
            String diagnostico = sc.nextLine().trim();
            System.out.print("Medicamento: ");
            String medicamento = sc.nextLine().trim();
            System.out.print("Cantidad: ");
            String cantidad = sc.nextLine().trim();

            String cuerpo = "{\"ci\":\"" + ci + "\",\"nombre\":\"" + ClienteHttp.escapar(nombre) + "\",\"diagnostico\":\""
                    + ClienteHttp.escapar(diagnostico) + "\",\"medicamentos\":[{\"nombre\":\"" + ClienteHttp.escapar(medicamento)
                    + "\",\"cantidad\":" + cantidad + "}]}";
            try {
                ClienteHttp.Respuesta r = api.pedir("POST", "/recetas", cuerpo);
                if (r.codigo == 201) {
                    System.out.println("Receta registrada: " + r.valor("codigo") + " (vence " + r.valor("fecha_vencimiento") + ")");
                } else {
                    System.out.println("Error " + r.codigo + ": " + r.valor("mensaje"));
                }
            } catch (Exception e) {
                System.out.println("El Central Registro (REST) no responde");
            }
        }
    }
}
