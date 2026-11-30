import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class ServidorSegip {

    static final int PUERTO = 5002;
    static final Map<String, String> personas = new HashMap<>();

    public static void main(String[] args) {
        personas.put("1001", "ANA FLORES:30");
        personas.put("1002", "PEDRO ROJAS:70");
        personas.put("1003", "LUIS VARGAS:45");
        personas.put("1004", "CARLA MENDOZA:25");
        personas.put("1005", "JORGE QUISPE:52");

        try (ServerSocket server = new ServerSocket(PUERTO)) {
            System.out.println("SEGIP (TCP) en el puerto " + PUERTO);
            while (true) {
                Socket client = server.accept();
                new Thread(() -> atender(client)).start();
            }
        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }

    static void atender(Socket client) {
        try (client;
             BufferedReader fromClient = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintStream toClient = new PrintStream(client.getOutputStream())) {
            String recibido = fromClient.readLine();
            String respuesta = "invalido";
            if (recibido != null && recibido.startsWith("ci:")) {
                String datos = personas.get(recibido.substring(3).trim());
                if (datos != null) respuesta = "valido:" + datos;
            }
            System.out.println(recibido + "  ->  " + respuesta);
            toClient.println(respuesta);
        } catch (IOException e) {
            System.out.println("Error con un cliente: " + e.getMessage());
        }
    }
}
