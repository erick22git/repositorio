import java.io.*;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Mostrador implements Receiver {

    private JChannel canal;
    private final HashMap<String, List<String>> manifiesto = new HashMap<>();

    @Override
    public void viewAccepted(View vista) {
        System.out.println("** Mostradores conectados: " + vista.getMembers() + "  coordinador: " + vista.getCoord());
    }

    @Override
    public void receive(Message msg) {
        String texto = msg.getObject();
        Manifiesto.aplicar(manifiesto, texto);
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
        HashMap<String, List<String>> recibido = Util.objectFromStream(new DataInputStream(entrada));
        synchronized (manifiesto) {
            manifiesto.clear();
            manifiesto.putAll(recibido);
        }
        System.out.println("** Manifiesto recibido de los otros mostradores: " + recibido.keySet());
    }

    void iniciar(String nombre) throws Exception {
        canal = new JChannel(System.getProperty("config", "udp.xml"));
        canal.name(nombre);
        canal.setReceiver(this);
        canal.connect("mostradores");
        canal.getState(null, 10000);
        System.out.println("Mostrador " + nombre + " listo. Comandos: /manifiesto VUELO, /abordar CI, /quien, /salir");

        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        String linea;
        while ((linea = teclado.readLine()) != null) {
            linea = linea.trim();
            if (linea.equals("/salir")) break;
            if (linea.equals("/quien")) {
                View v = canal.getView();
                System.out.println("Conectados: " + v.getMembers() + "  coordinador: " + v.getCoord());
            } else if (linea.startsWith("/manifiesto ")) {
                Manifiesto.imprimir(manifiesto, linea.substring(12).trim());
            } else if (linea.startsWith("/abordar ")) {
                String ci = linea.substring(9).trim();
                if (!Manifiesto.existe(manifiesto, ci)) {
                    System.out.println("El CI " + ci + " no esta en ningun manifiesto");
                } else {
                    canal.send(new ObjectMessage(null, "ABORDAR:" + ci));
                }
            } else if (!linea.isEmpty()) {
                System.out.println("Comando desconocido");
            }
        }
        canal.close();
    }

    public static void main(String[] args) throws Exception {
        new Mostrador().iniciar(args.length > 0 ? args[0] : "mostrador" + (int) (Math.random() * 100));
    }
}
