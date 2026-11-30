import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class ServidorSegipSoap {

    static final int PUERTO = 8086;
    static final String RUTA = "/Segip.asmx";
    static final String NS = "http://tempuri.org/";
    static final Map<String, String[]> PERSONAS = new HashMap<>();

    static String operar(String op, Map<String, String> p) throws SoapFault {
        String ci = p.getOrDefault("ci", "").trim();
        String[] persona = PERSONAS.get(ci);
        if (op.equals("verificarCI")) {
            return "<verificarCIResult>" + (persona != null) + "</verificarCIResult>";
        }
        if (op.equals("obtenerPersona")) {
            if (persona == null) {
                return "<obtenerPersonaResult><Ci>" + ci + "</Ci><Nombres></Nombres><Apellidos></Apellidos><Existe>false</Existe></obtenerPersonaResult>";
            }
            return "<obtenerPersonaResult><Ci>" + ci + "</Ci><Nombres>" + persona[0] + "</Nombres><Apellidos>" + persona[1]
                    + "</Apellidos><Existe>true</Existe></obtenerPersonaResult>";
        }
        throw new SoapFault("Client", "Operacion desconocida " + op);
    }

    public static void main(String[] args) throws IOException {
        PERSONAS.put("1001", new String[]{"ANA", "FLORES ROJAS"});
        PERSONAS.put("1002", new String[]{"PEDRO", "ROJAS PAZ"});
        PERSONAS.put("1003", new String[]{"LUIS", "VARGAS CRUZ"});
        PERSONAS.put("1004", new String[]{"CARLA", "MENDOZA SOTO"});
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.createContext(RUTA, ServidorSegipSoap::atender);
        server.start();
        System.out.println("SOAP SEGIP en http://localhost:" + PUERTO + RUTA + "   WSDL: ...?wsdl");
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
      <s:complexType name="Persona">
        <s:sequence>
          <s:element minOccurs="0" maxOccurs="1" name="Ci" type="s:string"/>
          <s:element minOccurs="0" maxOccurs="1" name="Nombres" type="s:string"/>
          <s:element minOccurs="0" maxOccurs="1" name="Apellidos" type="s:string"/>
          <s:element minOccurs="1" maxOccurs="1" name="Existe" type="s:boolean"/>
        </s:sequence>
      </s:complexType>
      <s:element name="verificarCI"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="ci" type="s:string"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="verificarCIResponse"><s:complexType><s:sequence>
        <s:element minOccurs="1" maxOccurs="1" name="verificarCIResult" type="s:boolean"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="obtenerPersona"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="ci" type="s:string"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="obtenerPersonaResponse"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="obtenerPersonaResult" type="tns:Persona"/>
      </s:sequence></s:complexType></s:element>
    </s:schema>
  </wsdl:types>
  <wsdl:message name="verificarCISoapIn"><wsdl:part name="parameters" element="tns:verificarCI"/></wsdl:message>
  <wsdl:message name="verificarCISoapOut"><wsdl:part name="parameters" element="tns:verificarCIResponse"/></wsdl:message>
  <wsdl:message name="obtenerPersonaSoapIn"><wsdl:part name="parameters" element="tns:obtenerPersona"/></wsdl:message>
  <wsdl:message name="obtenerPersonaSoapOut"><wsdl:part name="parameters" element="tns:obtenerPersonaResponse"/></wsdl:message>
  <wsdl:portType name="SegipSoap">
    <wsdl:operation name="verificarCI">
      <wsdl:input message="tns:verificarCISoapIn"/><wsdl:output message="tns:verificarCISoapOut"/>
    </wsdl:operation>
    <wsdl:operation name="obtenerPersona">
      <wsdl:input message="tns:obtenerPersonaSoapIn"/><wsdl:output message="tns:obtenerPersonaSoapOut"/>
    </wsdl:operation>
  </wsdl:portType>
  <wsdl:binding name="SegipSoap" type="tns:SegipSoap">
    <soap:binding transport="http://schemas.xmlsoap.org/soap/http"/>
    <wsdl:operation name="verificarCI">
      <soap:operation soapAction="http://tempuri.org/verificarCI" style="document"/>
      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output>
    </wsdl:operation>
    <wsdl:operation name="obtenerPersona">
      <soap:operation soapAction="http://tempuri.org/obtenerPersona" style="document"/>
      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output>
    </wsdl:operation>
  </wsdl:binding>
  <wsdl:service name="Segip">
    <wsdl:port name="SegipSoap" binding="tns:SegipSoap">
      <soap:address location="URL"/>
    </wsdl:port>
  </wsdl:service>
</wsdl:definitions>
""".replace("URL", url);
    }
}
