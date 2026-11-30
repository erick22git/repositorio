import java.net.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class Banco extends UnicastRemoteObject implements IBanco {

    private final Map<String, Double> saldos = new HashMap<>();
    private int correlativo = 0;

    public Banco() throws RemoteException {
        super();
        saldos.put("1001", 3000.0);
        saldos.put("1002", 2000.0);
        saldos.put("1003", 9000.0);
        saldos.put("1004", 200.0);
        saldos.put("1005", 12000.0);
    }

    private String consultarRiesgo(String ci, double monto) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(3000);
            byte[] datos = ("riesgo:" + ci + "-" + monto).getBytes();
            socket.send(new DatagramPacket(datos, datos.length, InetAddress.getByName("localhost"), 6789));
            byte[] buffer = new byte[100];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);
            return new String(respuesta.getData(), 0, respuesta.getLength()).trim();
        } catch (Exception e) {
            return "caido";
        }
    }

    @Override
    public synchronized Pago Cobrar(String ci, double montoBs) throws RemoteException {
        System.out.println("Cobrar " + ci + " Bs " + montoBs);
        if (!saldos.containsKey(ci)) return new Pago(false, "", "Cliente sin cuenta");
        if (montoBs <= 0) return new Pago(false, "", "Monto invalido");

        String riesgo = consultarRiesgo(ci, montoBs);
        if (riesgo.equals("caido")) return new Pago(false, "", "Servicio ANTIFRAUDE no disponible");
        if (riesgo.equals("alto")) return new Pago(false, "", "Riesgo alto");
        if (saldos.get(ci) < montoBs) return new Pago(false, "", "Saldo insuficiente");

        saldos.put(ci, saldos.get(ci) - montoBs);
        correlativo++;
        String codigo = String.format("A-%04d", correlativo);
        System.out.println("  aprobado " + codigo + ", saldo Bs " + saldos.get(ci));
        return new Pago(true, codigo, "");
    }
}
