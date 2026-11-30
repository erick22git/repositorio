import java.io.*;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Mostrador implements Receiver {

    private JChannel canal;
    private final Map<String, List<String>> manifiesto = new HashMap<>();

    static void agregar(Map<String, List<String>> manifiesto, String texto) {
        if (!texto.startsWith("PASAJERO:")) return;
        String[] p = texto.split(":");
        synchronized (manifiesto) {
            manifiesto.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[2] + " " + p[3] + " (" + p[4] + " asiento/s)");
        }
    }

    @Override
    public void viewAccepted(View vista) {
        System.out.println("** Mostradores conectados: " + vista.getMembers() + "  coordinador: " + vista.getCoord());
    }

    @Override
    public void receive(Message msg) {
        String texto = msg.getObject();
        agregar(manifiesto, texto);
        System.out.println(">>> " + texto);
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
        System.out.println("** Manifiesto recibido: " + recibido.keySet());
    }

    void iniciar(String nombre) throws Exception {
        canal = new JChannel(System.getProperty("config", "udp.xml"));
        canal.name(nombre);
        canal.setReceiver(this);
        canal.connect("mostradores");
        canal.getState(null, 10000);
        System.out.println("Mostrador " + nombre + " listo. Comandos: /manifiesto VUELO, /quien, /salir");

        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        String linea;
        while ((linea = teclado.readLine()) != null) {
            linea = linea.trim();
            if (linea.equals("/salir")) break;
            if (linea.equals("/quien")) {
                View v = canal.getView();
                System.out.println("Conectados: " + v.getMembers() + "  coordinador: " + v.getCoord());
            } else if (linea.startsWith("/manifiesto")) {
                String vuelo = linea.substring(11).trim();
                List<String> lista;
                synchronized (manifiesto) {
                    lista = new ArrayList<>(manifiesto.getOrDefault(vuelo, new ArrayList<>()));
                }
                System.out.println("Manifiesto " + vuelo + " (" + lista.size() + "):");
                lista.forEach(p -> System.out.println("   " + p));
            }
        }
        canal.close();
    }

    public static void main(String[] args) throws Exception {
        new Mostrador().iniciar(args.length > 0 ? args[0] : "mostrador" + (int) (Math.random() * 100));
    }
}
