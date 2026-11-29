import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class ServidorBibliotecaNacional {

    static final int PUERTO = 8086;
    static final String RUTA = "/BibliotecaNacional.asmx";
    static final String NS = "http://tempuri.org/";
    static final Map<String, String[]> LIBROS = new LinkedHashMap<>();

    static String ficha(String isbn, String[] l) {
        if (l == null) {
            return "<Isbn>" + isbn + "</Isbn><Titulo></Titulo><Autor></Autor><Editorial></Editorial><Anio>0</Anio><Existe>false</Existe>";
        }
        return "<Isbn>" + isbn + "</Isbn><Titulo>" + l[0] + "</Titulo><Autor>" + l[1] + "</Autor><Editorial>" + l[2]
                + "</Editorial><Anio>" + l[3] + "</Anio><Existe>true</Existe>";
    }

    static String operar(String op, Map<String, String> p) throws SoapFault {
        switch (op) {
            case "ConsultarIsbn": {
                String isbn = p.getOrDefault("isbn", "").replace("-", "").trim();
                if (isbn.length() != 10 && isbn.length() != 13) throw new SoapFault("Client", "El ISBN debe tener 10 o 13 digitos");
                if (!isbn.matches("\\d+")) throw new SoapFault("Client", "El ISBN solo debe tener numeros");
                return "<ConsultarIsbnResult>" + ficha(isbn, LIBROS.get(isbn)) + "</ConsultarIsbnResult>";
            }
            case "CantidadRegistrados":
                return "<CantidadRegistradosResult>" + LIBROS.size() + "</CantidadRegistradosResult>";
            default:
                throw new SoapFault("Client", "Operacion desconocida " + op);
        }
    }

    public static void main(String[] args) throws IOException {
        LIBROS.put("9786070000001", new String[]{"Sistemas Distribuidos", "Andrew Tanenbaum", "Pearson", "2008"});
        LIBROS.put("9786070000002", new String[]{"Redes de Computadoras", "Andrew Tanenbaum", "Pearson", "2012"});
        LIBROS.put("9786070000003", new String[]{"Ingenieria de Software", "Ian Sommerville", "Addison Wesley", "2011"});
        LIBROS.put("9786070000004", new String[]{"Base de Datos", "Abraham Silberschatz", "McGraw Hill", "2014"});
        LIBROS.put("9786070000005", new String[]{"Programacion en Java", "Luis Joyanes", "McGraw Hill", "2011"});
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.createContext(RUTA, ServidorBibliotecaNacional::atender);
        server.start();
        System.out.println("SOAP Biblioteca Nacional en http://localhost:" + PUERTO + RUTA + "   WSDL: ...?wsdl");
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
      <s:complexType name="Ficha">
        <s:sequence>
          <s:element minOccurs="0" maxOccurs="1" name="Isbn" type="s:string"/>
          <s:element minOccurs="0" maxOccurs="1" name="Titulo" type="s:string"/>
          <s:element minOccurs="0" maxOccurs="1" name="Autor" type="s:string"/>
          <s:element minOccurs="0" maxOccurs="1" name="Editorial" type="s:string"/>
          <s:element minOccurs="1" maxOccurs="1" name="Anio" type="s:int"/>
          <s:element minOccurs="1" maxOccurs="1" name="Existe" type="s:boolean"/>
        </s:sequence>
      </s:complexType>
      <s:element name="ConsultarIsbn"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="isbn" type="s:string"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="ConsultarIsbnResponse"><s:complexType><s:sequence>
        <s:element minOccurs="0" maxOccurs="1" name="ConsultarIsbnResult" type="tns:Ficha"/>
      </s:sequence></s:complexType></s:element>
      <s:element name="CantidadRegistrados"><s:complexType/></s:element>
      <s:element name="CantidadRegistradosResponse"><s:complexType><s:sequence>
        <s:element minOccurs="1" maxOccurs="1" name="CantidadRegistradosResult" type="s:int"/>
      </s:sequence></s:complexType></s:element>
    </s:schema>
  </wsdl:types>
  <wsdl:message name="ConsultarIsbnSoapIn"><wsdl:part name="parameters" element="tns:ConsultarIsbn"/></wsdl:message>
  <wsdl:message name="ConsultarIsbnSoapOut"><wsdl:part name="parameters" element="tns:ConsultarIsbnResponse"/></wsdl:message>
  <wsdl:message name="CantidadRegistradosSoapIn"><wsdl:part name="parameters" element="tns:CantidadRegistrados"/></wsdl:message>
  <wsdl:message name="CantidadRegistradosSoapOut"><wsdl:part name="parameters" element="tns:CantidadRegistradosResponse"/></wsdl:message>
  <wsdl:portType name="BibliotecaNacionalSoap">
    <wsdl:operation name="ConsultarIsbn">
      <wsdl:input message="tns:ConsultarIsbnSoapIn"/><wsdl:output message="tns:ConsultarIsbnSoapOut"/>
    </wsdl:operation>
    <wsdl:operation name="CantidadRegistrados">
      <wsdl:input message="tns:CantidadRegistradosSoapIn"/><wsdl:output message="tns:CantidadRegistradosSoapOut"/>
    </wsdl:operation>
  </wsdl:portType>
  <wsdl:binding name="BibliotecaNacionalSoap" type="tns:BibliotecaNacionalSoap">
    <soap:binding transport="http://schemas.xmlsoap.org/soap/http"/>
    <wsdl:operation name="ConsultarIsbn">
      <soap:operation soapAction="http://tempuri.org/ConsultarIsbn" style="document"/>
      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output>
    </wsdl:operation>
    <wsdl:operation name="CantidadRegistrados">
      <soap:operation soapAction="http://tempuri.org/CantidadRegistrados" style="document"/>
      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output>
    </wsdl:operation>
  </wsdl:binding>
  <wsdl:service name="BibliotecaNacional">
    <wsdl:port name="BibliotecaNacionalSoap" binding="tns:BibliotecaNacionalSoap">
      <soap:address location="URL"/>
    </wsdl:port>
  </wsdl:service>
</wsdl:definitions>
""".replace("URL", url);
    }
}
