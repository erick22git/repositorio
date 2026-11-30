import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteFarmacia {

    static final String GRAPHQL = "http://localhost:3000/graphql";
    static final String HOST_TCP = "localhost";
    static final int PUERTO_TCP = 5005;

    static String enviarTcp(String mensaje) throws IOException {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(HOST_TCP, PUERTO_TCP), 3000);
            s.setSoTimeout(5000);
            PrintStream toServer = new PrintStream(s.getOutputStream());
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()));
            toServer.println(mensaje);
            return fromServer.readLine();
        }
    }

    static void escucharAvisos() {
        Thread hilo = new Thread(() -> {
            try (Socket s = new Socket(HOST_TCP, PUERTO_TCP)) {
                PrintStream toServer = new PrintStream(s.getOutputStream());
                BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()));
                toServer.println("escuchar");
                String linea;
                while ((linea = fromServer.readLine()) != null) {
                    System.out.println("\n   [AVISO EN TIEMPO REAL] " + linea);
                }
            } catch (IOException e) {
                System.out.println("\n   [sin avisos: " + e.getMessage() + "]");
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Nombre de la farmacia: ");
        String farmacia = sc.nextLine().trim().replace(":", " ");
        escucharAvisos();

        while (true) {
            System.out.print("\nCodigo de receta (vacio para salir): ");
            String codigo = sc.nextLine().trim();
            if (codigo.isEmpty()) break;
            System.out.print("CI del paciente: ");
            String ci = sc.nextLine().trim();

            String query = "{ validarReceta(codigo: \"" + codigo + "\", ci: \"" + ci + "\") { habilitada motivo "
                    + "receta { nombre_paciente diagnostico fecha_vencimiento medicamentos { nombre cantidad } } } }";
            ClienteHttp.Respuesta r;
            try {
                r = ClienteHttp.graphql(GRAPHQL, query);
            } catch (Exception e) {
                System.out.println("El Central Registro (GraphQL) no responde");
                continue;
            }
            String error = ClienteHttp.errorGraphQL(r.cuerpo);
            if (error != null) {
                System.out.println("Error: " + error);
                continue;
            }
            System.out.println("Validacion: " + r.valor("motivo"));
            if (!r.valor("habilitada").equals("true")) continue;

            System.out.println("Paciente: " + r.valor("nombre_paciente") + " | " + r.valor("diagnostico")
                    + " | medicamento: " + r.valor("nombre") + " x" + r.valor("cantidad"));
            System.out.print("Vender? (s/n): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("s")) continue;
            try {
                String respuesta = enviarTcp("vender:" + codigo + ":" + ci + ":" + farmacia);
                System.out.println(respuesta.startsWith("ok") ? "VENTA REGISTRADA (" + respuesta + ")" : "No se pudo vender: " + respuesta.substring(6));
            } catch (IOException e) {
                System.out.println("El socket TCP del Central no responde");
            }
        }
    }
}
