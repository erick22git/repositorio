import java.io.*;
import java.net.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Aerolinea extends UnicastRemoteObject implements IAerolinea, Receiver {

    static final String GRAPHQL = "http://localhost:4000/graphql";
    static final String API = "http://localhost:8000/api";

    private final ClienteHttp pasajeros = new ClienteHttp(API, "sistema@aeropuerto.bo", "password");
    private final Map<String, List<String>> manifiesto = new HashMap<>();
    private JChannel canal;
    private int correlativo = 0;

    public Aerolinea() throws RemoteException {
        super();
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
            return fromServer.readLine();
        } catch (IOException e) {
            return "caido";
        }
    }

    @Override
    public synchronized Boleto ComprarPasaje(String ci, String codigoVuelo, int asientos) throws RemoteException {
        System.out.println("ComprarPasaje " + ci + " " + codigoVuelo + " x" + asientos);
        if (asientos < 1) return Boleto.rechazado(codigoVuelo, "Cantidad de asientos invalida");

        String segip = consultarSegip(ci);
        if (segip.equals("caido")) return Boleto.rechazado(codigoVuelo, "Servicio SEGIP no disponible");
        if (!segip.startsWith("valido")) return Boleto.rechazado(codigoVuelo, "CI inválido");
        String[] datos = segip.split(":");
        String nombre = datos[1];
        int edad = Integer.parseInt(datos[2]);

        double precio;
        try {
            ClienteHttp.Respuesta r = ClienteHttp.graphql(GRAPHQL,
                    "{ vuelo(codigo: \"" + codigoVuelo + "\") { precio disponibles estado } }");
            String error = ClienteHttp.errorGraphQL(r.cuerpo);
            if (error != null) return Boleto.rechazado(codigoVuelo, "Vuelo inexistente");
            if (!r.valor("estado").equals("programado")) return Boleto.rechazado(codigoVuelo, "Vuelo no disponible");
            if (Integer.parseInt(r.valor("disponibles")) < asientos) return Boleto.rechazado(codigoVuelo, "Asientos insuficientes");
            precio = Double.parseDouble(r.valor("precio"));
        } catch (Exception e) {
            return Boleto.rechazado(codigoVuelo, "Servicio VUELOS no disponible");
        }

        double monto = precio * asientos;
        if (edad >= 65) monto = monto * 0.70;
        monto = Math.round(monto * 100) / 100.0;

        String idPasajero;
        try {
            String cuerpo = "{\"ci\":\"" + ci + "\",\"nombre\":\"" + nombre + "\",\"vuelo\":\"" + codigoVuelo
                    + "\",\"asientos\":" + asientos + ",\"monto\":" + monto + "}";
            ClienteHttp.Respuesta r = pasajeros.pedir("POST", "/pasajeros", cuerpo);
            if (r.codigo == 422) return Boleto.rechazado(codigoVuelo, "Pasajero con arraigo");
            if (r.codigo == 409) return Boleto.rechazado(codigoVuelo, "Pasajero ya registrado");
            if (r.codigo == 503) return Boleto.rechazado(codigoVuelo, "Servicio MIGRACIÓN no disponible");
            if (r.codigo != 201) return Boleto.rechazado(codigoVuelo, "Error " + r.codigo + " en PASAJEROS");
            idPasajero = r.valor("id");
        } catch (Exception e) {
            return Boleto.rechazado(codigoVuelo, "Servicio PASAJEROS no disponible");
        }

        Pago pago;
        try {
            IBanco banco = (IBanco) LocateRegistry.getRegistry("localhost", 1100).lookup("Banco");
            pago = banco.Cobrar(ci, monto);
        } catch (Exception e) {
            pago = new Pago(false, "", "Servicio BANCO no disponible");
        }

        if (!pago.isAprobado()) {
            try {
                pasajeros.pedir("DELETE", "/pasajeros/" + idPasajero, null);
            } catch (Exception e) {
                System.out.println("No se pudo anular al pasajero " + idPasajero + ": " + e.getMessage());
            }
            return Boleto.rechazado(codigoVuelo, pago.getMotivo());
        }

        correlativo++;
        String codigo = String.format("R-%04d", correlativo);
        try {
            pasajeros.pedir("PUT", "/pasajeros/" + idPasajero + "/confirmar",
                    "{\"codigo_reserva\":\"" + codigo + "\",\"autorizacion\":\"" + pago.getCodigoAutorizacion() + "\"}");
        } catch (Exception e) {
            System.out.println("No se pudo confirmar en PASAJEROS: " + e.getMessage());
        }
        avisar("PASAJERO:" + codigoVuelo + ":" + ci + ":" + nombre + ":" + asientos);
        return new Boleto(true, codigo, nombre, codigoVuelo, asientos, monto, "");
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
        Mostrador.agregar(manifiesto, msg.getObject());
    }

    @Override
    public void getState(OutputStream salida) throws Exception {
        synchronized (manifiesto) {
            Util.objectToStream(new HashMap<>(manifiesto), new DataOutputStream(salida));
        }
    }

    @Override
    public void setState(InputStream entrada) throws Exception {
        Map<String, List<String>> recibido = Util.objectFromStream(new DataInputStream(entrada));
        synchronized (manifiesto) {
            manifiesto.clear();
            manifiesto.putAll(recibido);
        }
    }
}
