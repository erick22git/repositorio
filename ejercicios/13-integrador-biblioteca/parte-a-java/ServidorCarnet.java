import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class ServidorCarnet {

    static final int PUERTO = 5002;
    static final Map<String, String[]> estudiantes = new HashMap<>();

    public static void main(String[] args) {
        estudiantes.put("111111", new String[]{"Jhonn Llanos Rojas", "Ciencias de la Computacion", "activo"});
        estudiantes.put("222222", new String[]{"Erick Mendoza Vargas", "Ciencias de la Computacion", "activo"});
        estudiantes.put("333333", new String[]{"Maria Flores Cruz", "Ingenieria de Sistemas", "activo"});
        estudiantes.put("444444", new String[]{"Carlos Rojas Paz", "Ingenieria de Sistemas", "egresado"});

        try (ServerSocket server = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de carnets (TCP) en el puerto " + PUERTO);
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
            String respuesta = procesarSolicitud(recibido);
            System.out.println("Llego: " + recibido + "  ->  " + respuesta);
            toClient.println(respuesta);
        } catch (Exception e) {
            System.out.println("Error con un cliente: " + e.getMessage());
        }
    }

    static String procesarSolicitud(String mensaje) {
        if (mensaje == null || !mensaje.contains(":")) return "error:formato, use validar:RU";
        String[] partes = mensaje.trim().split(":");
        if (!partes[0].equals("validar") || partes.length < 2) return "error:formato, use validar:RU";
        String[] e = estudiantes.get(partes[1]);
        if (e == null) return "invalido:no registrado";
        if (!e[2].equals("activo")) return "bloqueado:" + e[2];
        return "valido:" + e[0] + ":" + e[1];
    }
}
