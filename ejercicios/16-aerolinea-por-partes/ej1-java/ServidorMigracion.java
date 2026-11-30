import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashSet;
import java.util.Set;

public class ServidorMigracion {

    static final int PUERTO = 6789;
    static final Set<String> arraigos = new HashSet<>();

    public static void main(String[] args) {
        arraigos.add("1003");
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("MIGRACION (UDP) en el puerto " + PUERTO);
            byte[] buffer = new byte[1000];
            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);
                String texto = new String(peticion.getData(), 0, peticion.getLength()).trim();
                String respuesta;
                if (!texto.startsWith("arraigo:")) {
                    respuesta = "error:formato, use arraigo:ci";
                } else {
                    respuesta = arraigos.contains(texto.substring(8).trim()) ? "arraigo" : "libre";
                }
                System.out.println(texto + "  ->  " + respuesta);
                byte[] datos = respuesta.getBytes();
                socket.send(new DatagramPacket(datos, datos.length, peticion.getAddress(), peticion.getPort()));
            }
        } catch (Exception e) {
            System.out.println("Error en migracion: " + e.getMessage());
        }
    }
}
