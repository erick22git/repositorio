import java.io.*;
import java.net.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Aerolinea extends UnicastRemoteObject implements IAerolinea, Receiver {

    private final Map<String, Double> precios = new HashMap<>();
    private final Map<String, Integer> libres = new HashMap<>();
    private final Map<String, List<Boleto>> boletos = new HashMap<>();
    private final HashMap<String, List<String>> manifiesto = new HashMap<>();
    private JChannel canal;
    private int correlativo = 0;

    public Aerolinea() throws RemoteException {
        super();
        precios.put("OB-101", 450.0);
        precios.put("OB-202", 520.0);
        precios.put("OB-303", 980.0);
        libres.put("OB-101", 4);
        libres.put("OB-202", 3);
        libres.put("OB-303", 2);
        try {
            canal = new JChannel(System.getProperty("config", "udp.xml"));
            canal.name("aerolinea");
            canal.setReceiver(this);
            canal.connect("mostradores");
            canal.getState(null, 10000);
        } catch (Exception e) {
            System.out.println("Sin JGroups, los mostradores no recibiran avisos: " + e.getMessage());
            canal = null;
        }
    }

    private String consultarSegip(String ci) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 5002), 3000);
            s.setSoTimeout(3000);
            PrintStream toServer = new PrintStream(s.getOutputStream());
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()));
            toServer.println("ci:" + ci);
            String r = fromServer.readLine();
            return r == null ? "caido" : r;
        } catch (IOException e) {
            return "caido";
        }
    }

    private String consultarMigracion(String ci) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(3000);
            byte[] datos = ("arraigo:" + ci).getBytes();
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
    public synchronized Boleto ReservarVuelo(String ci, String codigoVuelo, int cantidad) throws RemoteException {
        System.out.println("ReservarVuelo " + ci + " " + codigoVuelo + " x" + cantidad);

        String segip = consultarSegip(ci);
        if (segip.equals("caido")) return Boleto.rechazado(codigoVuelo, "Servicio SEGIP no disponible");
        if (!segip.startsWith("valido")) return Boleto.rechazado(codigoVuelo, "CI inválido");
        String[] datos = segip.split(":");
        String nombre = datos[1];
        int edad = Integer.parseInt(datos[2]);

        String migracion = consultarMigracion(ci);
        if (migracion.equals("caido")) return Boleto.rechazado(codigoVuelo, "Servicio MIGRACIÓN no disponible");
        if (migracion.equals("arraigo")) return Boleto.rechazado(codigoVuelo, "Pasajero con arraigo");

        if (!precios.containsKey(codigoVuelo)) return Boleto.rechazado(codigoVuelo, "Vuelo inexistente");
        if (cantidad < 1 || libres.get(codigoVuelo) < cantidad) return Boleto.rechazado(codigoVuelo, "Asientos insuficientes");

        double monto = precios.get(codigoVuelo) * cantidad;
        if (edad >= 65) monto = monto * 0.70;
        if (cantidad >= 3) monto = monto * 0.90;
        monto = Math.round(monto * 100) / 100.0;

        Cobro cobro;
        try {
            IBanco banco = (IBanco) LocateRegistry.getRegistry("localhost", 1100).lookup("Banco");
            cobro = banco.Cobrar(ci, monto);
        } catch (Exception e) {
            return Boleto.rechazado(codigoVuelo, "Servicio BANCO no disponible");
        }
        if (!cobro.isAprobado()) return Boleto.rechazado(codigoVuelo, cobro.getMotivo());

        libres.put(codigoVuelo, libres.get(codigoVuelo) - cantidad);
        correlativo++;
        String codigo = String.format("R-%04d", correlativo);
        Boleto boleto = new Boleto(true, codigo, nombre, codigoVuelo, cantidad, monto, "");
        boletos.computeIfAbsent(ci, k -> new ArrayList<>()).add(boleto);
        System.out.println("  " + boleto + "  (" + cobro.getCodigoTransaccion() + ", quedan " + libres.get(codigoVuelo) + ")");
        avisar("PASAJERO:" + codigoVuelo + ":" + ci + ":" + nombre + ":" + cantidad);
        return boleto;
    }

    @Override
    public synchronized List<Boleto> BoletosDe(String ci) throws RemoteException {
        return new ArrayList<>(boletos.getOrDefault(ci, new ArrayList<>()));
    }

    private void avisar(String texto) {
        if (canal == null) return;
        try {
            canal.send(new ObjectMessage(null, texto));
        } catch (Exception e) {
            System.out.println("No se pudo avisar a los mostradores: " + e.getMessage());
        }
    }

    @Override
    public void receive(Message msg) {
        Manifiesto.aplicar(manifiesto, msg.getObject());
    }

    @Override
    public void getState(OutputStream salida) throws Exception {
        synchronized (manifiesto) {
            Util.objectToStream(new HashMap<>(manifiesto), new DataOutputStream(salida));
        }
    }

    @Override
    public void setState(InputStream entrada) throws Exception {
        HashMap<String, List<String>> recibido = Util.objectFromStream(new DataInputStream(entrada));
        synchronized (manifiesto) {
            manifiesto.clear();
            manifiesto.putAll(recibido);
        }
    }
}
