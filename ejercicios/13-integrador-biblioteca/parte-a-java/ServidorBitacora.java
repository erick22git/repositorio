import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServidorBitacora {

    static final int PUERTO = 6789;
    static int total = 0;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Bitacora (UDP) en el puerto " + PUERTO);
            byte[] buffer = new byte[1000];
            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);
                String texto = new String(peticion.getData(), 0, peticion.getLength());
                total++;
                String hora = new SimpleDateFormat("HH:mm:ss").format(new Date());
                System.out.println("[" + total + "] " + hora + "  " + texto);

                byte[] respuesta = ("ok:" + total).getBytes();
                socket.send(new DatagramPacket(respuesta, respuesta.length, peticion.getAddress(), peticion.getPort()));
            }
        } catch (Exception e) {
            System.out.println("Error en la bitacora: " + e.getMessage());
        }
    }
}
