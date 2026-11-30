import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ClienteHttp {

    public static class Respuesta {
        public final int codigo;
        public final String cuerpo;

        Respuesta(int codigo, String cuerpo) {
            this.codigo = codigo;
            this.cuerpo = cuerpo;
        }

        public String valor(String campo) {
            return ClienteHttp.valor(cuerpo, campo);
        }

        @Override
        public String toString() {
            return codigo + " " + cuerpo;
        }
    }

    private static final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    private final String base;
    private final String campoUsuario;
    private final String usuario;
    private final String password;
    private String token = "";

    public ClienteHttp(String base, String email, String password) {
        this(base, "email", email, password);
    }

    public ClienteHttp(String base, String campoUsuario, String usuario, String password) {
        this.base = base;
        this.campoUsuario = campoUsuario;
        this.usuario = usuario;
        this.password = password;
    }

    public void login() throws Exception {
        Respuesta r = enviar("POST", "/login", "{\"" + campoUsuario + "\":\"" + usuario + "\",\"password\":\"" + password + "\"}", false);
        if (r.codigo != 200) throw new Exception("Login fallido (" + r.codigo + ")");
        token = r.valor("token");
    }

    public Respuesta pedir(String metodo, String ruta, String cuerpoJson) throws Exception {
        if (token.isEmpty()) login();
        Respuesta r = enviar(metodo, ruta, cuerpoJson, true);
        if (r.codigo == 401) {
            login();
            r = enviar(metodo, ruta, cuerpoJson, true);
        }
        return r;
    }

    private Respuesta enviar(String metodo, String ruta, String cuerpoJson, boolean conToken) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + ruta))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .method(metodo, cuerpoJson == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(cuerpoJson));
        if (conToken) b.header("Authorization", "Bearer " + token);
        HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
        return new Respuesta(r.statusCode(), r.body());
    }

    public static Respuesta graphql(String url, String query) throws Exception {
        String json = "{\"query\":\"" + escapar(query) + "\"}";
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
        return new Respuesta(r.statusCode(), r.body());
    }

    public static String errorGraphQL(String json) {
        if (!json.contains("\"errors\"")) return null;
        return valor(json.substring(json.indexOf("\"errors\"")), "message");
    }

    public static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }

    public static String valor(String json, String campo) {
        String buscar = "\"" + campo + "\":";
        int i = json.indexOf(buscar);
        if (i < 0) return "";
        i += buscar.length();
        while (json.charAt(i) == ' ') i++;
        if (json.charAt(i) == '"') {
            int fin = json.indexOf('"', i + 1);
            return json.substring(i + 1, fin);
        }
        int fin = i;
        while (fin < json.length() && ",}]".indexOf(json.charAt(fin)) < 0) fin++;
        return json.substring(i, fin).trim();
    }
}
