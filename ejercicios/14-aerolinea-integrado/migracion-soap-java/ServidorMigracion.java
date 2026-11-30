import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class ServidorMigracion {

    static final int PUERTO = 8086;
    static final String RUTA = "/Migracion.asmx";
    static final String NS = "http://tempuri.org/";
    static final Map<String, String> ARRAIGOS = new HashMap<>();

    static String operar(String op, Map<String, String> p) throws SoapFault {
        if (!op.equals("VerificarArraigo")) throw new SoapFault("Client", "Operacion desconocida " + op);
        String ci = p.getOrDefault("ci", "").trim();
        if (ci.isEmpty()) throw new SoapFault("Client", "El CI es obligatorio");
        if (!ci.matches("\\d+")) throw new SoapFault("Client", "El CI debe ser numerico");
        String motivo = ARRAIGOS.get(ci);
        return "<VerificarArraigoResult><Arraigo>" + (motivo != null) + "</Arraigo><Motivo>"
                + (motivo == null ? "" : motivo) + "</Motivo></VerificarArraigoResult>";
    }

    public static void main(String[] args) throws IOException {
        ARRAIGOS.put("1003", "Orden judicial de arraigo");
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.createContext(RUTA, ServidorMigracion::atender);
        server.start();
        System.out.println("SOAP MIGRACION en http://localhost:" + PUERTO + RUTA + "   WSDL: ...?wsdl");
    }

    static synchronized void atender(HttpExchange ex) throws IOException {
        if (ex.getRequestMethod().equals("GET")) {
            responder(ex, 200, wsdl("http://localhost:" + PUERTO + RUTA));
            return;
        }
        try {
            Document doc = DocumentBuilderFactory.newDefaultNSInstance().newDocumentBuilder().parse(ex.getRequestBody());
            Element body = (Element) doc.getElementsByTagNameNS("*", "Body").item(0);
            Element operacion = null;
            for (Node n = body.getFirstChild(); n != null; n = n.getNextSibling()) {
                if (n instanceof Element) { operacion = (Element) n; break; }
            }
            Map<String, String> params = new HashMap<>();
            for (Node n = operacion.getFirstChild(); n != null; n = n.getNextSibling()) {
                if (n instanceof Element) params.put(n.getLocalName(), n.getTextContent());
            }
            String op = operacion.getLocalName();
            System.out.println("Llego " + op + " " + params);
            responder(ex, 200, sobre("<" + op + "Response xmlns=\"" + NS + "\">" + operar(op, params) + "</" + op + "Response>"));
        } catch (SoapFault f) {
            responder(ex, 500, sobre("<soap:Fault><faultcode>soap:" + f.codigo + "</faultcode><faultstring>"
                    + f.getMessage() + "</faultstring></soap:Fault>"));
        } catch (Exception e) {
            responder(ex, 500, sobre("<soap:Fault><faultcode>soap:Server</faultcode><faultstring>"
                    + e.getMessage() + "</faultstring></soap:Fault>"));
        }
    }

    static String sobre(String contenido) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">"
                + "<soap:Body>" + contenido + "</soap:Body></soap:Envelope>";
    }

    static void responder(HttpExchange ex, int codigo, String xml) throws IOException {
        byte[] b = xml.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
        ex.sendResponseHeaders(codigo, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }

    static class SoapFault extends Exception {
        final String codigo;
        SoapFault(String codigo, String mensaje) { super(mensaje); this.codigo = codigo; }
    }

    static String wsdl(String url) {
        return """
<?xml version="1.0" encoding="utf-8"?>
<wsdl:definitions xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/" xmlns:tns="http://tempuri.org/"
    xmlns:s="http://www.w3.org/2001/XMLSchema" xmlns:wsdl="http://schemas.xmlsoap.org/wsdl/"
    targetNamespace="http://tempuri.org/">
  <wsdl:types>
    <s:schema elementFormDefault="qualified" targetNamespace="http://tempuri.org/">
      <s:complexType name="Resultado">
        <s:sequence>
          <s:element minOccurs="1" maxOccurs="1" name="Arraigo" type="s:boolean"/>
          <s:element minOccurs="0" maxOccurs="1" name="Motivo" type="s:string"/>
        </s:sequence>
      </s:complexType>
      <s:element name="VerificarArraigo"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="ci" type="s:string"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="VerificarArraigoResponse"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="VerificarArraigoResult" type="tns:Resultado"/>
      </s:sequence></s:complexType></s:element>
    </s:schema>
  </wsdl:types>
  <wsdl:message name="VerificarArraigoSoapIn"><wsdl:part name="parameters" element="tns:VerificarArraigo"/></wsdl:message>
  <wsdl:message name="VerificarArraigoSoapOut"><wsdl:part name="parameters" element="tns:VerificarArraigoResponse"/></wsdl:message>
  <wsdl:portType name="MigracionSoap">
    <wsdl:operation name="VerificarArraigo">
      <wsdl:input message="tns:VerificarArraigoSoapIn"/><wsdl:output message="tns:VerificarArraigoSoapOut"/>
    </wsdl:operation>
  </wsdl:portType>
  <wsdl:binding name="MigracionSoap" type="tns:MigracionSoap">
    <soap:binding transport="http://schemas.xmlsoap.org/soap/http"/>
    <wsdl:operation name="VerificarArraigo">
      <soap:operation soapAction="http://tempuri.org/VerificarArraigo" style="document"/>
      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output>
    </wsdl:operation>
  </wsdl:binding>
  <wsdl:service name="Migracion">
    <wsdl:port name="MigracionSoap" binding="tns:MigracionSoap">
      <soap:address location="URL"/>
    </wsdl:port>
  </wsdl:service>
</wsdl:definitions>
""".replace("URL", url);
    }
}
