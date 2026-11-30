import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class ServidorAduana {

    static final int PUERTO = 8086;
    static final String RUTA = "/Aduana.asmx";
    static final String NS = "http://tempuri.org/";
    static final List<String> PROHIBIDOS = List.of("armas", "explosivos", "animales");

    static String operar(String op, Map<String, String> p) throws SoapFault {
        if (!op.equals("VerificarEquipaje")) throw new SoapFault("Client", "Operacion desconocida " + op);
        double peso;
        try {
            peso = Double.parseDouble(p.getOrDefault("pesoKg", "0").trim());
        } catch (NumberFormatException e) {
            throw new SoapFault("Client", "El peso debe ser un numero");
        }
        String contenido = p.getOrDefault("contenido", "").trim().toLowerCase();
        if (peso <= 0) throw new SoapFault("Client", "El peso debe ser mayor a 0");
        if (contenido.isEmpty()) throw new SoapFault("Client", "El contenido es obligatorio");
        if (PROHIBIDOS.contains(contenido)) return declaracion(false, 0, "Contenido prohibido");
        if (peso > 32) return declaracion(false, 0, "Excede el peso máximo por pieza");
        if (contenido.equals("electronica")) return declaracion(true, 50, "Electronica: paga impuesto de Bs 50");
        return declaracion(true, 0, "Sin observaciones");
    }

    static String declaracion(boolean permitido, double impuesto, String observacion) {
        return "<VerificarEquipajeResult><Permitido>" + permitido + "</Permitido><Impuesto>" + impuesto
                + "</Impuesto><Observacion>" + observacion + "</Observacion></VerificarEquipajeResult>";
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.createContext(RUTA, ServidorAduana::atender);
        server.start();
        System.out.println("SOAP ADUANA en http://localhost:" + PUERTO + RUTA + "   WSDL: ...?wsdl");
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
      <s:complexType name="Declaracion">
        <s:sequence>
          <s:element minOccurs="1" maxOccurs="1" name="Permitido" type="s:boolean"/>
          <s:element minOccurs="1" maxOccurs="1" name="Impuesto" type="s:double"/>
          <s:element minOccurs="0" maxOccurs="1" name="Observacion" type="s:string"/>
        </s:sequence>
      </s:complexType>
      <s:element name="VerificarEquipaje"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="ci" type="s:string"/>
        <s:element minOccurs="1" maxOccurs="1" name="pesoKg" type="s:double"/>
        <s:element minOccurs="0" maxOccurs="1" name="contenido" type="s:string"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="VerificarEquipajeResponse"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="VerificarEquipajeResult" type="tns:Declaracion"/>
      </s:sequence></s:complexType></s:element>
    </s:schema>
  </wsdl:types>
  <wsdl:message name="VerificarEquipajeSoapIn"><wsdl:part name="parameters" element="tns:VerificarEquipaje"/></wsdl:message>
  <wsdl:message name="VerificarEquipajeSoapOut"><wsdl:part name="parameters" element="tns:VerificarEquipajeResponse"/></wsdl:message>
  <wsdl:portType name="AduanaSoap">
    <wsdl:operation name="VerificarEquipaje">
      <wsdl:input message="tns:VerificarEquipajeSoapIn"/><wsdl:output message="tns:VerificarEquipajeSoapOut"/>
    </wsdl:operation>
  </wsdl:portType>
  <wsdl:binding name="AduanaSoap" type="tns:AduanaSoap">
    <soap:binding transport="http://schemas.xmlsoap.org/soap/http"/>
    <wsdl:operation name="VerificarEquipaje">
      <soap:operation soapAction="http://tempuri.org/VerificarEquipaje" style="document"/>
      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output>
    </wsdl:operation>
  </wsdl:binding>
  <wsdl:service name="Aduana">
    <wsdl:port name="AduanaSoap" binding="tns:AduanaSoap">
      <soap:address location="URL"/>
    </wsdl:port>
  </wsdl:service>
</wsdl:definitions>
""".replace("URL", url);
    }
}
