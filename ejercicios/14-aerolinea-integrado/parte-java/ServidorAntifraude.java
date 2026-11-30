import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ServidorAntifraude {

    static final int PUERTO = 6789;
    static final double MONTO_MAXIMO = 5000;
    static final int COBROS_POR_DIA = 3;
    static final Map<String, Integer> cobrosHoy = new HashMap<>();

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("ANTIFRAUDE (UDP) en el puerto " + PUERTO);
            byte[] buffer = new byte[1000];
            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);
                String texto = new String(peticion.getData(), 0, peticion.getLength()).trim();
                String respuesta = evaluar(texto);
                System.out.println(texto + "  ->  " + respuesta);
                byte[] datos = respuesta.getBytes();
                socket.send(new DatagramPacket(datos, datos.length, peticion.getAddress(), peticion.getPort()));
            }
        } catch (Exception e) {
            System.out.println("Error en antifraude: " + e.getMessage());
        }
    }

    static String evaluar(String texto) {
        if (!texto.startsWith("riesgo:") || !texto.contains("-")) return "error:formato, use riesgo:ci-monto";
        String[] partes = texto.substring(7).split("-");
        String ci = partes[0];
        double monto;
        try {
            monto = Double.parseDouble(partes[1]);
        } catch (Exception e) {
            return "error:monto invalido";
        }
        String clave = ci + "|" + LocalDate.now();
        int cantidad = cobrosHoy.getOrDefault(clave, 0);
        cobrosHoy.put(clave, cantidad + 1);
        if (monto > MONTO_MAXIMO || cantidad >= COBROS_POR_DIA) return "alto";
        return "bajo";
    }
}
