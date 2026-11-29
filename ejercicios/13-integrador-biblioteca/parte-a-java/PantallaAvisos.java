import java.io.*;
import java.util.ArrayList;
import java.util.List;
import org.jgroups.*;
import org.jgroups.util.Util;

public class PantallaAvisos implements Receiver {

    private JChannel canal;
    private final List<String> avisos = new ArrayList<>();

    @Override
    public void viewAccepted(View vista) {
        System.out.println("** Conectados: " + vista.getMembers());
    }

    @Override
    public void receive(Message msg) {
        String texto = msg.getObject();
        synchronized (avisos) {
            avisos.add(texto);
        }
        System.out.println(">>> " + texto);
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
        System.out.println("** Avisos anteriores: " + recibido.size());
        recibido.forEach(a -> System.out.println("    " + a));
    }

    void iniciar(String nombre) throws Exception {
        canal = new JChannel(System.getProperty("config", "udp.xml"));
        canal.name(nombre);
        canal.setReceiver(this);
        canal.connect("biblioteca");
        canal.getState(null, 10000);
        System.out.println("Pantalla " + nombre + " lista. Escriba un aviso para todos, o /salir");

        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        String linea;
        while ((linea = teclado.readLine()) != null) {
            if (linea.equals("/salir")) break;
            if (!linea.isBlank()) canal.send(new ObjectMessage(null, nombre + ": " + linea));
        }
        canal.close();
    }

    public static void main(String[] args) throws Exception {
        new PantallaAvisos().iniciar(args.length > 0 ? args[0] : "pantalla" + (int) (Math.random() * 100));
    }
}
