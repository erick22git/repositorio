import java.io.*;
import java.net.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Multas extends UnicastRemoteObject implements IMultas, Receiver {

    private final Map<String, Double> deudas = new HashMap<>();
    private final Map<String, List<String>> detalles = new HashMap<>();
    private final Map<String, String> nombres = new HashMap<>();
    private final List<String> avisos = new ArrayList<>();
    private JChannel canal;

    public Multas() throws RemoteException {
        super();
        try {
            canal = new JChannel(System.getProperty("config", "udp.xml"));
            canal.name("multas");
            canal.setReceiver(this);
            canal.connect("biblioteca");
            canal.getState(null, 10000);
        } catch (Exception e) {
            System.out.println("Sin JGroups (las pantallas no recibiran avisos): " + e.getMessage());
            canal = null;
        }
    }

    @Override
    public void receive(Message msg) {
        synchronized (avisos) {
            avisos.add(msg.getObject());
        }
    }

    @Override
    public void getState(OutputStream salida) throws Exception {
        synchronized (avisos) {
            Util.objectToStream(avisos, new DataOutputStream(salida));
        }
    }

    @Override
    public void setState(InputStream entrada) throws Exception {
        List<String> recibido = Util.objectFromStream(new DataInputStream(entrada));
        synchronized (avisos) {
            avisos.clear();
            avisos.addAll(recibido);
        }
    }

    private String validarCarnet(String ru) {
        try (Socket s = new Socket("localhost", 5002);
             PrintStream toServer = new PrintStream(s.getOutputStream());
             BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            toServer.println("validar:" + ru);
            return fromServer.readLine();
        } catch (IOException e) {
            return "error:el servidor de carnets no responde";
        }
    }

    private void bitacora(String texto) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000);
            byte[] datos = texto.getBytes();
            socket.send(new DatagramPacket(datos, datos.length, InetAddress.getByName("localhost"), 6789));
            byte[] buffer = new byte[100];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);
        } catch (IOException e) {
            System.out.println("Bitacora no disponible: " + e.getMessage());
        }
    }

    private void avisar(String texto) {
        if (canal == null) return;
        try {
            canal.send(new ObjectMessage(null, texto));
        } catch (Exception e) {
            System.out.println("No se pudo avisar al grupo: " + e.getMessage());
        }
    }

    private Deuda armar(String ru, String mensaje) {
        return new Deuda(true, mensaje, ru, nombres.getOrDefault(ru, ""), deudas.getOrDefault(ru, 0.0),
                detalles.getOrDefault(ru, new ArrayList<>()));
    }

    @Override
    public synchronized Deuda consultar(String ru) throws RemoteException {
        String r = validarCarnet(ru);
        if (r.startsWith("error")) return Deuda.error(r.substring(6));
        if (r.startsWith("invalido")) return Deuda.error("El RU " + ru + " no esta registrado");
        String[] partes = r.split(":");
        if (partes[0].equals("valido")) nombres.put(ru, partes[1]);
        return armar(ru, "Consulta");
    }

    @Override
    public synchronized Deuda registrar(String ru, double monto, String motivo) throws RemoteException {
        if (monto <= 0) return Deuda.error("El monto debe ser mayor a 0");
        String r = validarCarnet(ru);
        if (r.startsWith("error")) return Deuda.error(r.substring(6));
        if (r.startsWith("invalido")) return Deuda.error("El RU " + ru + " no esta registrado");
        String[] partes = r.split(":");
        if (partes[0].equals("valido")) nombres.put(ru, partes[1]);

        deudas.put(ru, deudas.getOrDefault(ru, 0.0) + monto);
        detalles.computeIfAbsent(ru, k -> new ArrayList<>()).add(motivo + " Bs " + monto);
        bitacora("multa:" + ru + ":" + monto + ":" + motivo);
        avisar("MULTA " + nombres.getOrDefault(ru, ru) + " Bs " + monto + " (" + motivo + ")");
        return armar(ru, "Multa registrada");
    }

    @Override
    public synchronized Deuda pagar(String ru, double monto) throws RemoteException {
        double debe = deudas.getOrDefault(ru, 0.0);
        if (debe == 0) return Deuda.error("El RU " + ru + " no tiene deudas");
        if (monto <= 0) return Deuda.error("El monto debe ser mayor a 0");
        if (monto > debe) return Deuda.error("Solo debe Bs " + debe + ", no puede pagar Bs " + monto);
        deudas.put(ru, debe - monto);
        if (debe - monto == 0) detalles.remove(ru);
        bitacora("pago:" + ru + ":" + monto);
        avisar("PAGO RU " + ru + " Bs " + monto + ", saldo Bs " + (debe - monto));
        return armar(ru, "Pago registrado");
    }
}
