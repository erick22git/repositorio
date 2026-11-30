# Ejercicio 15 · Recetas médicas en línea (final de un semestre anterior)

[← Ejercicios](../README.md) · [Índice](../../README.md) · **[FINAL REAL DEL DOCENTE]** · probado (versiones A, B y C; clientes Java y web) · C# sin compilar

Enunciado original: [examenes-de-practica/03-recetas-medicas.pdf](../../examenes-de-practica/03-recetas-medicas.pdf).

## Cómo escribe el docente sus finales (y qué hacer con eso)
Este enunciado es típico del docente:
- **Dibujo con íconos** (médico, paciente, farmacia, SEGIP, "Central Registro") en vez de cajas con tecnologías.
- **Dice el protocolo** de cada flecha (SOAP, REST, GraphQL, socket TCP), **pero no siempre el lenguaje**. Aquí solo fija **Forms C#** para el médico.
- Un **"Central" con varias puertas** (REST + GraphQL + TCP) sobre **los mismos datos**.
- Reglas en lenguaje natural ("no ha sido utilizada", "vencida") que tú conviertes en validaciones y mensajes.

**Lo que el enunciado no dice lo decides tú, lo escribes al inicio de tu entrega y lo defiendes.** Decisiones tomadas aquí:

| No dice… | Decidimos | Por qué |
|---|---|---|
| En qué lenguaje va el Central | 3 versiones: A (todo Node), B (REST Laravel + GraphQL y TCP en Node), C (todo Laravel) | Ver la tabla "¿Qué versión elijo?" |
| En qué va el SEGIP | SOAP en **C# (ASMX)**, como siempre hace el docente; equivalente en Java si no hay Visual Studio | El docente siempre hace SOAP en C# |
| En qué va la farmacia | Cliente **Java de consola** (probado) y **C# Forms** | Necesita GraphQL **y** socket TCP: el navegador no puede abrir sockets |
| En qué va el paciente | **Página web** (HTML + JS) | El enunciado dice "Cliente Web" |
| Qué es "médico autorizado" | Login con matrícula y **JWT** para registrar o anular recetas | "Interacción segura" |
| Cuándo vence una receta | 30 días (o `dias` al emitir) | No lo dice; se defiende como regla de negocio |
| Para qué sirve el TCP "en tiempo real" | `vender` cambia el estado y **avisa** a los que hicieron `escuchar` | "notificaciones en tiempo real" |

## ¿Qué versión elijo?
| Versión | Central Registro | Cuándo conviene |
|---|---|---|
| **A · todo en Node** (recomendada) | **Un solo** `node server.js`: REST en `/api`, GraphQL en `/graphql`, TCP en el 5005 y la página del paciente | La más rápida: un proceso, una base, el TCP y el REST comparten los avisos. **Si no te dicen nada, esta** |
| **B · Laravel + Node** | REST en **Laravel** (`:8000`) + GraphQL y TCP en **Node** (`:4000`, `:5005`) sobre **la misma base** | Si piden REST en Laravel o el docente quiere ver Laravel. Laravel avisa al TCP con `fsockopen` |
| **C · todo en Laravel** | REST + GraphQL (webonyx) en `php artisan serve` y TCP con `php artisan tcp:recetas` | Si piden "todo en Laravel" o no se quiere usar Node |

```
 Médico (C# Forms) ──SOAP verificarCI──> SEGIP (C# ASMX)
        └──REST + JWT (POST /api/recetas)──┐
 Paciente (web) ──REST GET /api/recetas?ci=─┤
                                            ├──> CENTRAL REGISTRO ──> MySQL bd_recetas
 Farmacia (Java o C#) ──GraphQL validarReceta┤      (REST + GraphQL + socket TCP)
        └──socket TCP vender:COD:CI:FARMACIA┘
              (y "escuchar": avisos en tiempo real)
```

## ¿En qué programa hago cada parte?
| Pieza | Programa y dónde crearla | Cómo se corre |
|---|---|---|
| `segip-soap-csharp` | Visual Studio (morado) → *Sitio web vacío de ASP.NET (.NET Framework)* → *Servicio web (ASMX)* llamado **Segip**, puerto fijo **51305** ([cómo](../../GUIA-PROGRAMAS.md#31-servicio-soap-asmx--como-el-docente-app_code)) | `Ctrl + F5` |
| `segip-soap-java` (si no hay Visual Studio) | NetBeans | `Shift + F6` en `ServidorSegipSoap` (8086) |
| `central-node` (versión A) | VS Code → `nuevo-node.bat central` ([cómo](../../GUIA-PROGRAMAS.md#43-node)) | `node server.js` |
| `version-b-laravel-rest` + `central-node/server-sin-rest.js` | VS Code → `nuevo-laravel.bat central-rest` y `nuevo-node.bat central-graphql` | `serve` y `node server-sin-rest.js` |
| `version-c-todo-laravel` (+ archivos de la B) | VS Code → `nuevo-laravel.bat central` | `serve` y, en otra terminal, `php artisan tcp:recetas` |
| `medico-forms` | Visual Studio → *Windows Forms (.NET Framework)* + `System.Web.Extensions` + **Referencia de servicio** al SEGIP con espacio de nombres `srSegip` ([cómo](../../GUIA-PROGRAMAS.md#33-consumir-un-soap-desde-forms-referencia-de-servicio)) | `F5` |
| `farmacia-forms` | Visual Studio → *Windows Forms (.NET Framework)* + `System.Web.Extensions` | `F5` |
| `clientes-java` (médico y farmacia de consola) | NetBeans, un proyecto con `ClienteHttp`, `ClienteMedico`, `ClienteFarmacia` | `Shift + F6` |
| `central-node/public/paciente.html` | Ya va dentro del Central (versión A) | `http://localhost:3000/paciente.html` |

## Por dónde empiezo
| # | Qué | Tiempo |
|---|---|---|
| 0 | Leer, decidir la versión (A si no dicen nada), XAMPP, base `bd_recetas`, `nuevo-node.bat central` | 10 min |
| 1 | **SEGIP SOAP** (no depende de nadie) | 10 min |
| 2 | **Central: modelo + REST** (login JWT, POST/GET recetas). Probar en Postman | 30 min |
| 3 | **Central: GraphQL** `validarReceta`, `receta`, `recetasDe` | 20 min |
| 4 | **Central: socket TCP** `vender`, `estado`, `escuchar` | 20 min |
| 5 | **Médico** (Forms): referencia SOAP + login + emitir | 25 min |
| 6 | **Farmacia** (Forms o Java): validar por GraphQL y vender por TCP | 25 min |
| 7 | **Paciente** (web) | 10 min |
| 8 | Probar cada caso: no existe, otro paciente, usada, vencida, anulada, sin token | 10 min |

La regla `validar(codigo, ci)` va en **un solo archivo** (`reglas.js`) y la usan el GraphQL y el TCP: así los dos dan **los mismos mensajes**.

## Paso a paso · versión A (todo en Node)
```bat
C:\guia\00-preparacion\sin-internet\nuevo-node.bat central
cd C:\examen\central
```
Copia `database.js`, `jwt.js`, `avisos.js`, `reglas.js`, `rest.js`, `schema.js`, `tcp.js`, `server.js` y la carpeta `public`. Base `bd_recetas` creada en phpMyAdmin.
```bash
node server.js
```
Crea las tablas, los médicos `MED-100` y `MED-200` (clave `123456`) y la receta **vencida** `REC-0001` del CI 1001.

> El JWT está hecho **a mano** con `crypto` (viene con Node), porque `jsonwebtoken` no está en la base sin internet. Es lo mismo que el `creartoken` del docente en Laravel.

**SEGIP:** Visual Studio, sitio vacío, *Servicio web (ASMX)* `Segip`, pegar `App_Code/Segip.cs`, `Ctrl + F5`, puerto 51305. CI válidos: 1001 a 1004.

**Médico (Forms):** proyecto Forms → referencia `System.Web.Extensions` → *Agregar → Referencia de servicio* → `http://localhost:51305/Segip.asmx?WSDL` → espacio de nombres **srSegip** → pegar `medico-forms/Form1.cs` → `F5`. Flujo: Iniciar sesión → CI → *Verificar en SEGIP* → nombre, diagnóstico, agregar medicamentos → *Emitir receta*.

**Farmacia:** `farmacia-forms/Form1.cs` (Forms) o `clientes-java` (consola). Al abrir, se queda **escuchando avisos** por TCP.

**Paciente:** `http://localhost:3000/paciente.html`.

## Paso a paso · versión B (REST en Laravel + GraphQL y TCP en Node)
> **Antes de elegir esta versión:** ejecuta `php -v`. Laravel necesita **PHP 8.2 o más**. Si sale 8.1 o menos, usa la **versión A** (todo en Node).

Las marcas: **[INGE]** está en la hoja de comandos del docente; **[EXTRA]** es de esta guía.

### 1. Crear Laravel (sin internet) [EXTRA]
```bat
C:\guia\00-preparacion\sin-internet\nuevo-laravel.bat central-rest
cd C:\examen\central-rest
code .
```
En XAMPP enciende Apache y MySQL, crea la base `bd_recetas` y en `.env` pon `DB_DATABASE=bd_recetas`.

### 2. Comandos, en este orden [INGE]
```bat
php artisan install:api
php artisan make:model Receta -msfc --api
php artisan make:controller LoginController
php artisan make:middleware JwtMiddleware
```
Si `install:api` pregunta por las migraciones, responde `no`.

### 3. Pegar el código
Abre `database/migrations/0001_01_01_000000_create_users_table.php` y, dentro de `Schema::create('users'`, debajo de `$table->id();`, agrega:
```php
$table->string('matricula', 20)->nullable()->unique();
$table->string('role')->default('medico');
```
Con esto **no** se usa el archivo `add_medico_to_users_table` de `version-b-laravel-rest`.

Copia los demás archivos de `version-b-laravel-rest`: la migración de recetas (dentro de la que creó artisan), `Receta.php`, `RecetaController.php`, `LoginController.php`, `JwtMiddleware.php`, `DatabaseSeeder.php` y `routes/api.php`.

### 4. Crear tablas y levantar [INGE]
```bat
php artisan migrate:fresh --seed
php artisan route:list --path=api
php artisan serve
```

### 5. GraphQL y TCP en Node
```bat
C:\guia\00-preparacion\sin-internet\nuevo-node.bat central-graphql
cd C:\examen\central-graphql
```
Copia de `central-node`: `database.js`, `jwt.js`, `avisos.js`, `reglas.js`, `schema.js`, `tcp.js` y `server-sin-rest.js`. **Renombra `server-sin-rest.js` a `server.js`** y ejecuta:
```bat
node server.js
```
GraphQL queda en el puerto 4000 y el TCP en el 5005. Node no crea tablas: las crea Laravel.

> `npm run dev` funciona si creaste el proyecto con `nuevo-node.bat`. Si extrajiste el ZIP a mano, usa `node server.js`.

### 6. Direcciones para los clientes
REST: `http://localhost:8000/api` · GraphQL: `http://localhost:4000/graphql`

Las columnas de la tabla `recetas` son **iguales** en Laravel y en Node (`created_at`/`updated_at` incluidos), por eso los dos trabajan sobre la misma base. Cuando Laravel emite o anula, avisa al TCP de Node con `avisar:...` (`fsockopen`).
## Paso a paso · versión C (todo en Laravel)
Igual que la B, pero sin Node:
- GraphQL: `version-c-todo-laravel/app/GraphQL/Esquema.php` + `GraphQLController` + `routes/api.php` (agrega `POST /api/graphql`).
- TCP: `version-b-laravel-rest/app/Console/Commands/ServidorTcp.php` → en **otra terminal** `php artisan tcp:recetas`.
- Clientes: REST y GraphQL en `http://localhost:8000/api/...`, TCP en el 5005.

> El TCP de PHP atiende **un cliente a la vez** y no tiene `escuchar` (PHP no maneja varias conexiones abiertas fácilmente). Si piden avisos en tiempo real, usa la A o la B.

## Pruebas (corridas reales)
**REST** (versión A):

| Petición | Resultado |
|---|---|
| `POST /api/login` clave mala | 401 `Matricula o password incorrectos` |
| `POST /api/recetas` sin token / token falso | 401 `Token invalido o ausente` |
| `POST /api/recetas` sin medicamentos | 400 `Debe recetar al menos un medicamento` |
| medicamento con cantidad 0 | 422 |
| receta correcta (MED-100, CI 1002) | 201 `REC-0002`, vence en 30 días |
| `GET /api/recetas?ci=1002` | 200 lista del paciente |
| `GET /api/recetas` sin CI | 400 · `GET /api/recetas/REC-0099` → 404 |
| `PUT /api/recetas/REC-0002/anular` con MED-200 | 403 `Solo el medico que la emitio puede anularla` |
| anular una vendida | 409 `La receta ya esta vendida` |

**GraphQL** `validarReceta(codigo, ci)`:
```
REC-0002 + 1002  habilitada: true  "Receta habilitada para la venta"
REC-0002 + 1001  false "La receta no fue emitida para el CI 1001"
REC-0099         false "La receta REC-0099 no existe"
REC-0001 + 1001  false "La receta vencio el 2026-02-04"
receta(REC-0002, 1009) -> errors: "La receta no fue emitida para el CI 1009"
```
**TCP:**
```
vender:REC-0002:1002:Farmacia Bolivia  -> ok:REC-0002:vendida
vender:REC-0002:1002:Farmacia Chavez   -> error:La receta ya fue utilizada en Farmacia Bolivia
vender:REC-0099:1001:F                 -> error:La receta REC-0099 no existe
vender:REC-0001:1001:F                 -> error:La receta vencio el 2026-02-04
vender:REC-0003:1004:F                 -> error:La receta fue anulada por el medico
estado:REC-0002                        -> estado:REC-0002:vendida
escuchar                               -> ok:escuchando avisos, luego: vendida:REC-0002:Farmacia Bolivia, emitida:REC-0003:1004, anulada:REC-0003
```
**Clientes Java:** médico con CI 9999 → "SEGIP: el CI 9999 no existe"; CI 1001 → "Receta registrada: REC-0004". Farmacia: REC-0004 con CI 1002 → "no fue emitida para el CI 1002"; con 1001 → habilitada → vender → "VENTA REGISTRADA" y llega el aviso `vendida:REC-0004:Farmacia Central`; otra vez → "ya fue utilizada".
**Web del paciente:** CI 1001 → "Tiene 2 receta(s)": REC-0004 VENDIDA y REC-0001 VENCIDA; CI 1003 → "No tiene recetas registradas".
**Versión B:** lo mismo con REST en Laravel; el TCP de Node recibe `emitida:REC-0002:1002` enviado por Laravel. **Versión C:** GraphQL en Laravel y `php artisan tcp:recetas` dan los mismos mensajes.

---

## Archivos · SEGIP

#### segip-soap-csharp/Segip.asmx
```aspx
<%@ WebService Language="C#" CodeBehind="~/App_Code/Segip.cs" Class="Segip" %>
```

#### segip-soap-csharp/App_Code/Segip.cs
```csharp
using System.Collections.Generic;
using System.Web.Services;

public class Persona
{
    public string Ci { get; set; }
    public string Nombres { get; set; }
    public string Apellidos { get; set; }
    public bool Existe { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class Segip : System.Web.Services.WebService
{
    static readonly Dictionary<string, string[]> personas = new Dictionary<string, string[]>
    {
        { "1001", new[] { "ANA", "FLORES ROJAS" } },
        { "1002", new[] { "PEDRO", "ROJAS PAZ" } },
        { "1003", new[] { "LUIS", "VARGAS CRUZ" } },
        { "1004", new[] { "CARLA", "MENDOZA SOTO" } }
    };

    [WebMethod]
    public bool verificarCI(string ci)
    {
        return ci != null && personas.ContainsKey(ci.Trim());
    }

    [WebMethod]
    public Persona obtenerPersona(string ci)
    {
        if (ci != null && personas.ContainsKey(ci.Trim()))
        {
            var p = personas[ci.Trim()];
            return new Persona { Ci = ci.Trim(), Nombres = p[0], Apellidos = p[1], Existe = true };
        }
        return new Persona { Ci = ci, Nombres = "", Apellidos = "", Existe = false };
    }
}
```

#### segip-soap-java/ServidorSegipSoap.java (mismo contrato)
```java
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
```

## Archivos · Central en Node (versión A)

#### database.js
```js
const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_recetas', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Medico = sequelize.define('Medico', {
  matricula:    { type: Sequelize.STRING(20), allowNull: false, unique: true },
  nombre:       { type: Sequelize.STRING(100), allowNull: false },
  especialidad: { type: Sequelize.STRING(60), allowNull: false },
  password:     { type: Sequelize.STRING(100), allowNull: false }
}, { tableName: 'medicos', timestamps: false });

const Receta = sequelize.define('Receta', {
  codigo:            { type: Sequelize.STRING(20), allowNull: false, unique: true },
  ci_paciente:       { type: Sequelize.STRING(15), allowNull: false },
  nombre_paciente:   { type: Sequelize.STRING(120), allowNull: false },
  matricula_medico:  { type: Sequelize.STRING(20), allowNull: false },
  diagnostico:       { type: Sequelize.STRING(255), allowNull: false },
  medicamentos:      { type: Sequelize.TEXT, allowNull: false },
  fecha_emision:     { type: Sequelize.DATEONLY, allowNull: false },
  fecha_vencimiento: { type: Sequelize.DATEONLY, allowNull: false },
  estado:            { type: Sequelize.STRING(15), allowNull: false, defaultValue: 'emitida' },
  farmacia:          { type: Sequelize.STRING(80), allowNull: true },
  fecha_venta:       { type: Sequelize.DATE, allowNull: true }
}, {
  tableName: 'recetas',
  timestamps: true,
  createdAt: 'created_at',
  updatedAt: 'updated_at'
});

async function datosIniciales() {
  const { cifrar } = require('./jwt');
  if (await Medico.count() === 0) {
    await Medico.bulkCreate([
      { matricula: 'MED-100', nombre: 'Dra. Carla Paredes', especialidad: 'Medicina General', password: cifrar('123456') },
      { matricula: 'MED-200', nombre: 'Dr. Raul Mendez', especialidad: 'Pediatria', password: cifrar('123456') }
    ]);
  }
  if (await Receta.count() === 0) {
    await Receta.create({
      codigo: 'REC-0001', ci_paciente: '1001', nombre_paciente: 'ANA FLORES', matricula_medico: 'MED-100',
      diagnostico: 'Faringitis', medicamentos: JSON.stringify([{ nombre: 'Amoxicilina 500 mg', cantidad: 21 }]),
      fecha_emision: '2026-01-05', fecha_vencimiento: '2026-02-04'
    });
  }
}

module.exports = { sequelize, Medico, Receta, datosIniciales };
```

#### jwt.js (JWT a mano con crypto)
```js
const crypto = require('crypto');

const SECRETO = 'clave_secreta_recetas_2026';

function base64url(texto) {
  return Buffer.from(texto).toString('base64').replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
}

function firmar(datos) {
  return crypto.createHmac('sha256', SECRETO).update(datos).digest('base64')
    .replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
}

function crearToken(payload, segundos) {
  const h = base64url(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const ahora = Math.floor(Date.now() / 1000);
  const p = base64url(JSON.stringify({ ...payload, iat: ahora, exp: ahora + (segundos || 3600) }));
  return h + '.' + p + '.' + firmar(h + '.' + p);
}

function verificarToken(token) {
  const partes = String(token || '').split('.');
  if (partes.length !== 3) return null;
  if (firmar(partes[0] + '.' + partes[1]) !== partes[2]) return null;
  const payload = JSON.parse(Buffer.from(partes[1].replace(/-/g, '+').replace(/_/g, '/'), 'base64').toString());
  if (payload.exp < Math.floor(Date.now() / 1000)) return null;
  return payload;
}

function cifrar(password) {
  return crypto.createHash('sha256').update(password).digest('hex');
}

function soloMedicos(req, res, next) {
  const auth = req.headers.authorization || '';
  const payload = verificarToken(auth.replace('Bearer ', ''));
  if (!payload) return res.status(401).json({ mensaje: 'Token invalido o ausente' });
  req.medico = payload;
  next();
}

module.exports = { crearToken, verificarToken, cifrar, soloMedicos };
```

#### avisos.js (lista de sockets que escuchan)
```js
const oyentes = new Set();

function agregar(socket) {
  oyentes.add(socket);
  socket.on('close', () => oyentes.delete(socket));
  socket.on('error', () => oyentes.delete(socket));
}

function avisar(texto) {
  console.log('[aviso] ' + texto);
  for (const s of oyentes) s.write(texto + '\n');
}

module.exports = { agregar, avisar };
```

#### reglas.js (la validación que usan GraphQL y TCP)
```js
const { Receta } = require('./database');

function hoy() {
  return new Date().toISOString().substring(0, 10);
}

async function validar(codigo, ci) {
  const r = await Receta.findOne({ where: { codigo } });
  if (!r) return { habilitada: false, motivo: 'La receta ' + codigo + ' no existe', receta: null };
  if (r.ci_paciente !== ci) return { habilitada: false, motivo: 'La receta no fue emitida para el CI ' + ci, receta: null };
  if (r.estado === 'vendida') return { habilitada: false, motivo: 'La receta ya fue utilizada en ' + r.farmacia, receta: r };
  if (r.estado === 'anulada') return { habilitada: false, motivo: 'La receta fue anulada por el medico', receta: r };
  if (r.fecha_vencimiento < hoy()) return { habilitada: false, motivo: 'La receta vencio el ' + r.fecha_vencimiento, receta: r };
  return { habilitada: true, motivo: 'Receta habilitada para la venta', receta: r };
}

module.exports = { validar, hoy };
```

#### rest.js
```js
const express = require('express');
const { Medico, Receta } = require('./database');
const { crearToken, cifrar, soloMedicos } = require('./jwt');
const { avisar } = require('./avisos');
const { hoy } = require('./reglas');

const router = express.Router();

function mostrar(r) {
  const datos = r.toJSON();
  datos.medicamentos = JSON.parse(datos.medicamentos);
  return datos;
}

router.post('/login', async (req, res) => {
  const { matricula, password } = req.body || {};
  const m = await Medico.findOne({ where: { matricula: matricula || '' } });
  if (!m || m.password !== cifrar(password || '')) {
    return res.status(401).json({ mensaje: 'Matricula o password incorrectos' });
  }
  const token = crearToken({ matricula: m.matricula, nombre: m.nombre });
  res.json({ token, type: 'bearer', medico: { matricula: m.matricula, nombre: m.nombre, especialidad: m.especialidad } });
});

router.post('/recetas', soloMedicos, async (req, res) => {
  const { ci, nombre, diagnostico, medicamentos, dias } = req.body || {};
  if (!ci || !nombre || !diagnostico) {
    return res.status(400).json({ mensaje: 'ci, nombre y diagnostico son obligatorios' });
  }
  if (!Array.isArray(medicamentos) || medicamentos.length === 0) {
    return res.status(400).json({ mensaje: 'Debe recetar al menos un medicamento' });
  }
  for (const m of medicamentos) {
    if (!m.nombre || !(m.cantidad > 0)) {
      return res.status(422).json({ mensaje: 'Cada medicamento necesita nombre y cantidad mayor a 0' });
    }
  }
  const validez = Number(dias) > 0 ? Number(dias) : 30;
  const vence = new Date();
  vence.setDate(vence.getDate() + validez);

  const total = await Receta.count();
  const codigo = 'REC-' + String(total + 1).padStart(4, '0');
  const r = await Receta.create({
    codigo,
    ci_paciente: ci,
    nombre_paciente: nombre,
    matricula_medico: req.medico.matricula,
    diagnostico,
    medicamentos: JSON.stringify(medicamentos),
    fecha_emision: hoy(),
    fecha_vencimiento: vence.toISOString().substring(0, 10)
  });
  avisar('emitida:' + codigo + ':' + ci);
  res.status(201).json(mostrar(r));
});

router.get('/recetas', async (req, res) => {
  if (!req.query.ci) return res.status(400).json({ mensaje: 'Indique el CI: /api/recetas?ci=1001' });
  const lista = await Receta.findAll({ where: { ci_paciente: req.query.ci }, order: [['id', 'DESC']] });
  res.json(lista.map(mostrar));
});

router.get('/recetas/:codigo', async (req, res) => {
  const r = await Receta.findOne({ where: { codigo: req.params.codigo } });
  if (!r) return res.status(404).json({ mensaje: 'No existe la receta ' + req.params.codigo });
  res.json(mostrar(r));
});

router.put('/recetas/:codigo/anular', soloMedicos, async (req, res) => {
  const r = await Receta.findOne({ where: { codigo: req.params.codigo } });
  if (!r) return res.status(404).json({ mensaje: 'No existe la receta ' + req.params.codigo });
  if (r.matricula_medico !== req.medico.matricula) {
    return res.status(403).json({ mensaje: 'Solo el medico que la emitio puede anularla' });
  }
  if (r.estado !== 'emitida') return res.status(409).json({ mensaje: 'La receta ya esta ' + r.estado });
  r.estado = 'anulada';
  await r.save();
  avisar('anulada:' + r.codigo);
  res.json(mostrar(r));
});

module.exports = router;
```

#### schema.js (GraphQL)
```js
const {
  GraphQLObjectType, GraphQLString, GraphQLInt, GraphQLBoolean,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Receta } = require('./database');
const { validar } = require('./reglas');

const MedicamentoType = new GraphQLObjectType({
  name: 'Medicamento',
  fields: {
    nombre:       { type: GraphQLString },
    cantidad:     { type: GraphQLInt },
    indicaciones: { type: GraphQLString }
  }
});

const RecetaType = new GraphQLObjectType({
  name: 'Receta',
  fields: {
    codigo:            { type: GraphQLString },
    ci_paciente:       { type: GraphQLString },
    nombre_paciente:   { type: GraphQLString },
    matricula_medico:  { type: GraphQLString },
    diagnostico:       { type: GraphQLString },
    fecha_emision:     { type: GraphQLString },
    fecha_vencimiento: { type: GraphQLString },
    estado:            { type: GraphQLString },
    farmacia:          { type: GraphQLString },
    medicamentos: {
      type: new GraphQLList(MedicamentoType),
      resolve: (r) => JSON.parse(r.medicamentos)
    }
  }
});

const ValidacionType = new GraphQLObjectType({
  name: 'Validacion',
  fields: {
    habilitada: { type: GraphQLBoolean },
    motivo:     { type: GraphQLString },
    receta:     { type: RecetaType }
  }
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    validarReceta: {
      type: ValidacionType,
      args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        ci:     { type: new GraphQLNonNull(GraphQLString) }
      },
      resolve: (parent, args) => validar(args.codigo, args.ci)
    },
    receta: {
      type: RecetaType,
      args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        ci:     { type: new GraphQLNonNull(GraphQLString) }
      },
      async resolve(parent, args) {
        const r = await Receta.findOne({ where: { codigo: args.codigo } });
        if (!r) throw new Error('La receta ' + args.codigo + ' no existe');
        if (r.ci_paciente !== args.ci) throw new Error('La receta no fue emitida para el CI ' + args.ci);
        return r;
      }
    },
    recetasDe: {
      type: new GraphQLList(RecetaType),
      args: { ci: { type: new GraphQLNonNull(GraphQLString) }, estado: { type: GraphQLString } },
      resolve(parent, args) {
        const where = { ci_paciente: args.ci };
        if (args.estado) where.estado = args.estado;
        return Receta.findAll({ where, order: [['id', 'DESC']] });
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery });
```

#### tcp.js (socket TCP)
```js
const net = require('net');
const { validar } = require('./reglas');
const avisos = require('./avisos');

const PUERTO_TCP = 5005;

async function procesar(linea, socket) {
  const partes = linea.trim().split(':');
  const comando = partes[0];

  if (comando === 'escuchar') {
    avisos.agregar(socket);
    return 'ok:escuchando avisos';
  }
  if (comando === 'avisar' && partes.length >= 2) {
    avisos.avisar(linea.trim().substring(7));
    return 'ok:aviso enviado';
  }
  if (comando === 'estado' && partes.length === 2) {
    const { Receta } = require('./database');
    const r = await Receta.findOne({ where: { codigo: partes[1] } });
    return r ? 'estado:' + r.codigo + ':' + r.estado : 'error:no existe la receta ' + partes[1];
  }
  if (comando === 'vender' && partes.length === 4) {
    const [, codigo, ci, farmacia] = partes;
    const v = await validar(codigo, ci);
    if (!v.habilitada) return 'error:' + v.motivo;
    v.receta.estado = 'vendida';
    v.receta.farmacia = farmacia;
    v.receta.fecha_venta = new Date();
    await v.receta.save();
    avisos.avisar('vendida:' + codigo + ':' + farmacia);
    return 'ok:' + codigo + ':vendida';
  }
  return 'error:comando desconocido. Use vender:CODIGO:CI:FARMACIA, estado:CODIGO, escuchar o avisar:TEXTO';
}

function iniciarTcp() {
  const servidor = net.createServer((socket) => {
    let resto = '';
    socket.on('data', async (datos) => {
      resto += datos.toString();
      let i;
      while ((i = resto.indexOf('\n')) >= 0) {
        const linea = resto.substring(0, i);
        resto = resto.substring(i + 1);
        if (!linea.trim()) continue;
        let respuesta;
        try {
          respuesta = await procesar(linea, socket);
        } catch (e) {
          respuesta = 'error:' + e.message;
        }
        console.log('[tcp] ' + linea.trim() + '  ->  ' + respuesta);
        socket.write(respuesta + '\n');
      }
    });
    socket.on('error', () => {});
  });
  servidor.listen(PUERTO_TCP, () => console.log('Socket TCP de recetas en el puerto ' + PUERTO_TCP));
}

module.exports = { iniciarTcp };
```

#### server.js
```js
const express = require('express');
const cors = require('cors');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const rest = require('./rest');
const { iniciarTcp } = require('./tcp');
const { sequelize, datosIniciales } = require('./database');

const app = express();
const PUERTO = 3000;

app.use(cors());
app.use(express.json());
app.use(express.static(__dirname + '/public'));
app.use('/api', rest);
app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  await sequelize.sync();
  await datosIniciales();
  app.listen(PUERTO, () => {
    console.log(`Central Registro: REST  http://localhost:${PUERTO}/api/recetas`);
    console.log(`                  GraphQL http://localhost:${PUERTO}/graphql`);
    console.log(`                  Paciente http://localhost:${PUERTO}/paciente.html`);
  });
  iniciarTcp();
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
```

#### server-sin-rest.js (para la versión B)
```js
const express = require('express');
const cors = require('cors');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const { iniciarTcp } = require('./tcp');
const { sequelize } = require('./database');

const app = express();
const PUERTO = 4000;

app.use(cors());
app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  app.listen(PUERTO, () => console.log(`GraphQL de recetas (version B) en http://localhost:${PUERTO}/graphql`));
  iniciarTcp();
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
```

#### package.json
```json
{
  "name": "central-recetas",
  "version": "1.0.0",
  "main": "server.js",
  "scripts": {
    "serve": "node server.js",
    "dev": "nodemon server.js"
  },
  "dependencies": {
    "cors": "^2.8.5",
    "express": "^4.22.3",
    "express-graphql": "^0.12.0",
    "graphql": "^15.11.0",
    "mysql2": "^3.9.7",
    "sequelize": "^6.37.3"
  },
  "devDependencies": {
    "nodemon": "^3.1.10"
  }
}
```

#### public/paciente.html (cliente web del paciente)
```html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Mis recetas</title>
  <style>
    body { font-family: Arial, sans-serif; max-width: 850px; margin: 20px auto; }
    table { border-collapse: collapse; width: 100%; margin-top: 10px; }
    th, td { border: 1px solid #999; padding: 6px; text-align: left; vertical-align: top; }
    .emitida { color: green; font-weight: bold; }
    .vendida, .anulada { color: #888; }
    .vencida { color: red; font-weight: bold; }
    #mensaje { font-weight: bold; margin-top: 8px; }
  </style>
</head>
<body>
  <h2>Consulta de recetas del paciente</h2>
  CI: <input id="ci" value="1001">
  <button onclick="consultar()">Consultar</button>
  <div id="mensaje"></div>
  <table>
    <thead><tr><th>Codigo</th><th>Fecha</th><th>Vence</th><th>Diagnostico</th><th>Medicamentos</th><th>Estado</th></tr></thead>
    <tbody id="recetas"></tbody>
  </table>

  <script>
    const API = 'http://localhost:3000/api';

    async function consultar() {
      const ci = document.getElementById('ci').value.trim();
      const m = document.getElementById('mensaje');
      document.getElementById('recetas').innerHTML = '';
      if (!ci) { m.textContent = 'Escriba su CI'; return; }
      try {
        const r = await fetch(API + '/recetas?ci=' + encodeURIComponent(ci), { headers: { Accept: 'application/json' } });
        const datos = await r.json();
        if (!r.ok) throw new Error(datos.mensaje || datos.message || ('Error ' + r.status));
        if (datos.length === 0) { m.textContent = 'No tiene recetas registradas en el sistema'; return; }
        m.textContent = 'Tiene ' + datos.length + ' receta(s) registrada(s)';
        const hoy = new Date().toISOString().substring(0, 10);
        document.getElementById('recetas').innerHTML = datos.map(x => {
          const estado = x.estado === 'emitida' && x.fecha_vencimiento < hoy ? 'vencida' : x.estado;
          const meds = x.medicamentos.map(md => md.nombre + ' x' + md.cantidad).join('<br>');
          return `<tr><td>${x.codigo}</td><td>${x.fecha_emision}</td><td>${x.fecha_vencimiento}</td>
                  <td>${x.diagnostico}</td><td>${meds}</td><td class="${estado}">${estado.toUpperCase()}</td></tr>`;
        }).join('');
      } catch (e) {
        m.textContent = 'No se pudo consultar: ' + e.message;
      }
    }
  </script>
</body>
</html>
```

> En las versiones B y C cambia `const API` a `http://localhost:8000/api` y abre el archivo con doble clic o ponlo en `public/` de Laravel.

## Archivos · versión B (REST en Laravel)

#### database/migrations/…_add_medico_to_users_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->string('matricula', 20)->nullable()->unique();
            $table->string('role')->default('medico');
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn(['matricula', 'role']);
        });
    }
};
```

#### database/migrations/…_create_recetas_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('recetas', function (Blueprint $table) {
            $table->id();
            $table->string('codigo', 20)->unique();
            $table->string('ci_paciente', 15);
            $table->string('nombre_paciente', 120);
            $table->string('matricula_medico', 20);
            $table->string('diagnostico');
            $table->text('medicamentos');
            $table->date('fecha_emision');
            $table->date('fecha_vencimiento');
            $table->string('estado', 15)->default('emitida');
            $table->string('farmacia', 80)->nullable();
            $table->dateTime('fecha_venta')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('recetas');
    }
};
```

#### app/Models/Receta.php
```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Receta extends Model
{
    protected $fillable = ['codigo', 'ci_paciente', 'nombre_paciente', 'matricula_medico', 'diagnostico',
                           'medicamentos', 'fecha_emision', 'fecha_vencimiento', 'estado', 'farmacia', 'fecha_venta'];

    protected function casts(): array
    {
        return ['medicamentos' => 'array', 'fecha_emision' => 'date:Y-m-d', 'fecha_vencimiento' => 'date:Y-m-d'];
    }
}
```

#### app/Http/Controllers/LoginController.php
```php
<?php

namespace App\Http\Controllers;

use App\Models\User;
use Firebase\JWT\JWT;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;

class LoginController extends Controller
{
    public function login(Request $request)
    {
        $request->validate(['matricula' => 'required', 'password' => 'required']);
        $medico = User::where('matricula', $request->matricula)->first();
        if (!$medico || !Hash::check($request->password, $medico->password)) {
            return response()->json(['mensaje' => 'Matricula o password incorrectos'], 401);
        }
        $time = time();
        $payload = [
            'iat' => $time,
            'exp' => $time + 3600,
            'data' => ['matricula' => $medico->matricula, 'nombre' => $medico->name, 'role' => $medico->role],
        ];
        return response()->json([
            'token' => JWT::encode($payload, env('JWT_SECRET'), env('JWT_ALGORITHM', 'HS256')),
            'type' => 'bearer',
            'medico' => ['matricula' => $medico->matricula, 'nombre' => $medico->name],
        ], 200);
    }
}
```

#### app/Http/Middleware/JwtMiddleware.php
```php
<?php

namespace App\Http\Middleware;

use Closure;
use Firebase\JWT\JWT;
use Firebase\JWT\Key;
use Illuminate\Http\Request;

class JwtMiddleware
{
    public function handle(Request $request, Closure $next)
    {
        try {
            $datos = JWT::decode((string) $request->bearerToken(), new Key(env('JWT_SECRET'), env('JWT_ALGORITHM', 'HS256')));
        } catch (\Exception $e) {
            return response()->json(['mensaje' => 'Token invalido o ausente'], 401);
        }
        if ($datos->data->role !== 'medico') {
            return response()->json(['mensaje' => 'Solo medicos autorizados'], 403);
        }
        $request->attributes->add(['medico' => $datos->data]);
        return $next($request);
    }
}
```

#### app/Http/Controllers/RecetaController.php
```php
<?php

namespace App\Http\Controllers;

use App\Models\Receta;
use Illuminate\Http\Request;

class RecetaController extends Controller
{
    private function avisar($texto)
    {
        $socket = @fsockopen('127.0.0.1', 5005, $errno, $errstr, 2);
        if ($socket) {
            fwrite($socket, 'avisar:' . $texto . "\n");
            fgets($socket);
            fclose($socket);
        }
    }

    public function index(Request $request)
    {
        if (!$request->filled('ci')) {
            return response()->json(['mensaje' => 'Indique el CI: /api/recetas?ci=1001'], 400);
        }
        return response()->json(Receta::where('ci_paciente', $request->ci)->orderByDesc('id')->get(), 200);
    }

    public function show($codigo)
    {
        $receta = Receta::where('codigo', $codigo)->first();
        if (!$receta) {
            return response()->json(['mensaje' => 'No existe la receta ' . $codigo], 404);
        }
        return response()->json($receta, 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ci' => 'required|string|max:15',
            'nombre' => 'required|string|max:120',
            'diagnostico' => 'required|string|max:255',
            'medicamentos' => 'required|array|min:1',
            'medicamentos.*.nombre' => 'required|string',
            'medicamentos.*.cantidad' => 'required|integer|min:1',
            'dias' => 'nullable|integer|min:1',
        ]);

        $codigo = 'REC-' . str_pad(Receta::count() + 1, 4, '0', STR_PAD_LEFT);
        $receta = Receta::create([
            'codigo' => $codigo,
            'ci_paciente' => $datos['ci'],
            'nombre_paciente' => $datos['nombre'],
            'matricula_medico' => $request->attributes->get('medico')->matricula,
            'diagnostico' => $datos['diagnostico'],
            'medicamentos' => $datos['medicamentos'],
            'fecha_emision' => now()->toDateString(),
            'fecha_vencimiento' => now()->addDays($datos['dias'] ?? 30)->toDateString(),
        ]);
        $this->avisar('emitida:' . $codigo . ':' . $datos['ci']);
        return response()->json($receta, 201);
    }

    public function anular(Request $request, $codigo)
    {
        $receta = Receta::where('codigo', $codigo)->first();
        if (!$receta) {
            return response()->json(['mensaje' => 'No existe la receta ' . $codigo], 404);
        }
        if ($receta->matricula_medico !== $request->attributes->get('medico')->matricula) {
            return response()->json(['mensaje' => 'Solo el medico que la emitio puede anularla'], 403);
        }
        if ($receta->estado !== 'emitida') {
            return response()->json(['mensaje' => 'La receta ya esta ' . $receta->estado], 409);
        }
        $receta->update(['estado' => 'anulada']);
        $this->avisar('anulada:' . $codigo);
        return response()->json($receta, 200);
    }
}
```

#### database/seeders/DatabaseSeeder.php
```php
<?php

namespace Database\Seeders;

use App\Models\Receta;
use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => 'Dra. Carla Paredes', 'email' => 'cparedes@salud.bo', 'matricula' => 'MED-100', 'password' => '123456']);
        User::factory()->create(['name' => 'Dr. Raul Mendez', 'email' => 'rmendez@salud.bo', 'matricula' => 'MED-200', 'password' => '123456']);

        Receta::create([
            'codigo' => 'REC-0001', 'ci_paciente' => '1001', 'nombre_paciente' => 'ANA FLORES', 'matricula_medico' => 'MED-100',
            'diagnostico' => 'Faringitis', 'medicamentos' => [['nombre' => 'Amoxicilina 500 mg', 'cantidad' => 21]],
            'fecha_emision' => '2026-01-05', 'fecha_vencimiento' => '2026-02-04',
        ]);
    }
}
```

#### routes/api.php
```php
<?php

use App\Http\Controllers\LoginController;
use App\Http\Controllers\RecetaController;
use App\Http\Middleware\JwtMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);

Route::get('/recetas', [RecetaController::class, 'index']);
Route::get('/recetas/{codigo}', [RecetaController::class, 'show']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::post('/recetas', [RecetaController::class, 'store']);
    Route::put('/recetas/{codigo}/anular', [RecetaController::class, 'anular']);
});
```

#### app/Console/Commands/ServidorTcp.php (TCP en PHP, para la versión C)
```php
<?php

namespace App\Console\Commands;

use App\Models\Receta;
use Illuminate\Console\Command;

class ServidorTcp extends Command
{
    protected $signature = 'tcp:recetas {--puerto=5005}';
    protected $description = 'Servidor socket TCP para vender recetas (cambia el estado a vendida)';

    private function procesar($linea)
    {
        $p = explode(':', trim($linea));
        if ($p[0] === 'estado' && count($p) === 2) {
            $r = Receta::where('codigo', $p[1])->first();
            return $r ? "estado:{$r->codigo}:{$r->estado}" : "error:no existe la receta {$p[1]}";
        }
        if ($p[0] === 'vender' && count($p) === 4) {
            [, $codigo, $ci, $farmacia] = $p;
            $r = Receta::where('codigo', $codigo)->first();
            if (!$r) return "error:La receta $codigo no existe";
            if ($r->ci_paciente !== $ci) return "error:La receta no fue emitida para el CI $ci";
            if ($r->estado === 'vendida') return "error:La receta ya fue utilizada en {$r->farmacia}";
            if ($r->estado === 'anulada') return 'error:La receta fue anulada por el medico';
            if ($r->fecha_vencimiento->lt(now()->startOfDay())) {
                return 'error:La receta vencio el ' . $r->fecha_vencimiento->toDateString();
            }
            $r->update(['estado' => 'vendida', 'farmacia' => $farmacia, 'fecha_venta' => now()]);
            return "ok:$codigo:vendida";
        }
        return 'error:comando desconocido. Use vender:CODIGO:CI:FARMACIA o estado:CODIGO';
    }

    public function handle()
    {
        $puerto = $this->option('puerto');
        $servidor = stream_socket_server("tcp://0.0.0.0:$puerto", $errno, $errstr);
        if (!$servidor) {
            $this->error("No se pudo abrir el puerto $puerto: $errstr");
            return 1;
        }
        $this->info("Socket TCP de recetas (PHP) en el puerto $puerto");
        while (true) {
            $cliente = @stream_socket_accept($servidor, -1);
            if (!$cliente) continue;
            $linea = fgets($cliente);
            if ($linea !== false && trim($linea) !== '') {
                $respuesta = $this->procesar($linea);
                $this->line(trim($linea) . '  ->  ' . $respuesta);
                fwrite($cliente, $respuesta . "\n");
            }
            fclose($cliente);
        }
    }
}
```

## Archivos · versión C (GraphQL en Laravel)

#### app/GraphQL/Esquema.php
```php
<?php

namespace App\GraphQL;

use App\Models\Receta;
use GraphQL\Error\UserError;
use GraphQL\Type\Definition\ObjectType;
use GraphQL\Type\Definition\Type;
use GraphQL\Type\Schema;

class Esquema
{
    public static function validar($codigo, $ci)
    {
        $r = Receta::where('codigo', $codigo)->first();
        if (!$r) return ['habilitada' => false, 'motivo' => "La receta $codigo no existe", 'receta' => null];
        if ($r->ci_paciente !== $ci) return ['habilitada' => false, 'motivo' => "La receta no fue emitida para el CI $ci", 'receta' => null];
        if ($r->estado === 'vendida') return ['habilitada' => false, 'motivo' => 'La receta ya fue utilizada en ' . $r->farmacia, 'receta' => $r];
        if ($r->estado === 'anulada') return ['habilitada' => false, 'motivo' => 'La receta fue anulada por el medico', 'receta' => $r];
        if ($r->fecha_vencimiento->lt(now()->startOfDay())) {
            return ['habilitada' => false, 'motivo' => 'La receta vencio el ' . $r->fecha_vencimiento->toDateString(), 'receta' => $r];
        }
        return ['habilitada' => true, 'motivo' => 'Receta habilitada para la venta', 'receta' => $r];
    }

    public static function crear(): Schema
    {
        $medicamento = new ObjectType([
            'name' => 'Medicamento',
            'fields' => [
                'nombre' => Type::string(),
                'cantidad' => Type::int(),
                'indicaciones' => Type::string(),
            ],
        ]);

        $receta = new ObjectType([
            'name' => 'Receta',
            'fields' => [
                'codigo' => Type::string(),
                'ci_paciente' => Type::string(),
                'nombre_paciente' => Type::string(),
                'matricula_medico' => Type::string(),
                'diagnostico' => Type::string(),
                'estado' => Type::string(),
                'farmacia' => Type::string(),
                'fecha_emision' => ['type' => Type::string(), 'resolve' => fn ($r) => $r->fecha_emision->toDateString()],
                'fecha_vencimiento' => ['type' => Type::string(), 'resolve' => fn ($r) => $r->fecha_vencimiento->toDateString()],
                'medicamentos' => ['type' => Type::listOf($medicamento), 'resolve' => fn ($r) => $r->medicamentos],
            ],
        ]);

        $validacion = new ObjectType([
            'name' => 'Validacion',
            'fields' => [
                'habilitada' => Type::boolean(),
                'motivo' => Type::string(),
                'receta' => $receta,
            ],
        ]);

        $query = new ObjectType([
            'name' => 'RootQueryType',
            'fields' => [
                'validarReceta' => [
                    'type' => $validacion,
                    'args' => ['codigo' => Type::nonNull(Type::string()), 'ci' => Type::nonNull(Type::string())],
                    'resolve' => fn ($root, $args) => self::validar($args['codigo'], $args['ci']),
                ],
                'receta' => [
                    'type' => $receta,
                    'args' => ['codigo' => Type::nonNull(Type::string()), 'ci' => Type::nonNull(Type::string())],
                    'resolve' => function ($root, $args) {
                        $r = Receta::where('codigo', $args['codigo'])->first();
                        if (!$r) throw new UserError('La receta ' . $args['codigo'] . ' no existe');
                        if ($r->ci_paciente !== $args['ci']) throw new UserError('La receta no fue emitida para el CI ' . $args['ci']);
                        return $r;
                    },
                ],
                'recetasDe' => [
                    'type' => Type::listOf($receta),
                    'args' => ['ci' => Type::nonNull(Type::string()), 'estado' => Type::string()],
                    'resolve' => function ($root, $args) {
                        $q = Receta::where('ci_paciente', $args['ci'])->orderByDesc('id');
                        if (!empty($args['estado'])) $q->where('estado', $args['estado']);
                        return $q->get();
                    },
                ],
            ],
        ]);

        return new Schema(['query' => $query]);
    }
}
```

#### app/Http/Controllers/GraphQLController.php
```php
<?php

namespace App\Http\Controllers;

use App\GraphQL\Esquema;
use GraphQL\GraphQL;
use Illuminate\Http\Request;

// Un solo endpoint:  POST /api/graphql   { "query": "...", "variables": {...} }
class GraphQLController extends Controller
{
    public function __invoke(Request $request)
    {
        $resultado = GraphQL::executeQuery(
            Esquema::crear(),
            $request->input('query'),
            null,
            null,
            $request->input('variables')
        );
        return response()->json($resultado->toArray());
    }
}
```

#### routes/api.php (versión C)
```php
<?php

use App\Http\Controllers\GraphQLController;
use App\Http\Controllers\LoginController;
use App\Http\Controllers\RecetaController;
use App\Http\Middleware\JwtMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);
Route::post('/graphql', GraphQLController::class);

Route::get('/recetas', [RecetaController::class, 'index']);
Route::get('/recetas/{codigo}', [RecetaController::class, 'show']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::post('/recetas', [RecetaController::class, 'store']);
    Route::put('/recetas/{codigo}/anular', [RecetaController::class, 'anular']);
});
```

## Archivos · clientes

#### medico-forms/Form1.cs
```csharp
using System;
using System.Collections.Generic;
using System.Drawing;
using System.IO;
using System.Net;
using System.Text;
using System.Web.Script.Serialization;
using System.Windows.Forms;

namespace WindowsFormsApp1
{
    public partial class Form1 : Form
    {
        const string API = "http://localhost:3000/api";

        string token = "";
        bool ciValidado = false;
        TextBox txtMatricula, txtPassword, txtCi, txtNombre, txtDiagnostico, txtMedicamento, txtCantidad, txtIndicaciones, txtResultado;
        ListBox lstMedicamentos;
        Label lblMedico, lblSegip;
        readonly List<Dictionary<string, object>> medicamentos = new List<Dictionary<string, object>>();

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
        }

        void ArmarPantalla()
        {
            Text = "Modulo del Medico - Recetas en linea";
            ClientSize = new Size(640, 560);

            txtMatricula = Caja("Matricula", 10, 10, "MED-100");
            txtPassword = Caja("Password", 10, 40, "123456");
            txtPassword.PasswordChar = '*';
            Boton("Iniciar sesion", 380, 8, (s, e) => Ejecutar(IniciarSesion));
            lblMedico = new Label { Location = new Point(380, 43), AutoSize = true };
            Controls.Add(lblMedico);

            txtCi = Caja("CI paciente", 10, 85, "");
            txtCi.TextChanged += (s, e) => { ciValidado = false; lblSegip.Text = ""; };
            Boton("Verificar en SEGIP", 380, 83, (s, e) => Ejecutar(VerificarSegip));
            lblSegip = new Label { Location = new Point(510, 88), AutoSize = true };
            Controls.Add(lblSegip);
            txtNombre = Caja("Nombre", 10, 115, "");
            txtDiagnostico = Caja("Diagnostico", 10, 145, "");

            txtMedicamento = Caja("Medicamento", 10, 185, "");
            txtCantidad = Caja("Cantidad", 10, 215, "");
            txtIndicaciones = Caja("Indicaciones", 10, 245, "");
            Boton("Agregar medicamento", 380, 213, (s, e) => Ejecutar(AgregarMedicamento));
            lstMedicamentos = new ListBox { Location = new Point(110, 280), Size = new Size(380, 80) };
            Controls.Add(lstMedicamentos);

            Boton("Emitir receta (REST)", 110, 370, (s, e) => Ejecutar(Emitir));
            Boton("Recetas del CI", 240, 370, (s, e) => Ejecutar(RecetasDelPaciente));

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, ScrollBars = ScrollBars.Vertical,
                                         Location = new Point(10, 410), Size = new Size(620, 140) };
            Controls.Add(txtResultado);
        }

        TextBox Caja(string titulo, int x, int y, string valor)
        {
            Controls.Add(new Label { Text = titulo, Location = new Point(x, y + 3), AutoSize = true });
            var t = new TextBox { Location = new Point(x + 100, y), Width = 260, Text = valor };
            Controls.Add(t);
            return t;
        }

        void Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 125 };
            b.Click += accion;
            Controls.Add(b);
        }

        void Ejecutar(Func<string> accion)
        {
            try { txtResultado.Text = accion(); }
            catch (WebException ex)
            {
                var r = ex.Response as HttpWebResponse;
                if (r == null) { txtResultado.Text = "El servidor no respondio: " + ex.Message; return; }
                string cuerpo = new StreamReader(r.GetResponseStream()).ReadToEnd();
                txtResultado.Text = "Error " + (int)r.StatusCode + ": " + Mensaje(cuerpo);
            }
            catch (Exception ex) { txtResultado.Text = "Error: " + ex.Message; }
        }

        static string Mensaje(string json)
        {
            try
            {
                var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(json);
                if (d.ContainsKey("mensaje")) return d["mensaje"].ToString();
                if (d.ContainsKey("message")) return d["message"].ToString();
            }
            catch { }
            return json;
        }

        WebClient Web()
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Accept"] = "application/json";
            w.Headers["Content-Type"] = "application/json";
            if (token != "") w.Headers["Authorization"] = "Bearer " + token;
            return w;
        }

        string IniciarSesion()
        {
            string r = Web().UploadString(API + "/login", "POST",
                new JavaScriptSerializer().Serialize(new { matricula = txtMatricula.Text, password = txtPassword.Text }));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            token = d["token"].ToString();
            var m = (Dictionary<string, object>)d["medico"];
            lblMedico.Text = m["nombre"].ToString();
            return "Sesion iniciada";
        }

        string VerificarSegip()
        {
            var segip = new srSegip.SegipSoapClient();
            ciValidado = segip.verificarCI(txtCi.Text.Trim());
            lblSegip.Text = ciValidado ? "CI VALIDO" : "CI NO EXISTE";
            lblSegip.ForeColor = ciValidado ? Color.Green : Color.Red;
            return ciValidado ? "SEGIP: el CI es valido, puede emitir la receta" : "SEGIP: el CI no existe, no se puede emitir la receta";
        }

        string AgregarMedicamento()
        {
            int cantidad;
            if (txtMedicamento.Text.Trim() == "") return "Escriba el medicamento";
            if (!int.TryParse(txtCantidad.Text, out cantidad) || cantidad <= 0) return "La cantidad debe ser un numero mayor a 0";
            medicamentos.Add(new Dictionary<string, object> {
                { "nombre", txtMedicamento.Text.Trim() }, { "cantidad", cantidad }, { "indicaciones", txtIndicaciones.Text.Trim() } });
            lstMedicamentos.Items.Add(txtMedicamento.Text.Trim() + " x" + cantidad + "  " + txtIndicaciones.Text.Trim());
            txtMedicamento.Clear(); txtCantidad.Clear(); txtIndicaciones.Clear();
            return "Medicamento agregado";
        }

        string Emitir()
        {
            if (token == "") return "Primero inicie sesion";
            if (!ciValidado) return "Primero verifique el CI en el SEGIP";
            if (medicamentos.Count == 0) return "Agregue al menos un medicamento";
            var cuerpo = new { ci = txtCi.Text.Trim(), nombre = txtNombre.Text.Trim(), diagnostico = txtDiagnostico.Text.Trim(), medicamentos };
            string r = Web().UploadString(API + "/recetas", "POST", new JavaScriptSerializer().Serialize(cuerpo));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            medicamentos.Clear();
            lstMedicamentos.Items.Clear();
            return "Receta registrada: " + d["codigo"] + Environment.NewLine + "Vence: " + d["fecha_vencimiento"];
        }

        string RecetasDelPaciente()
        {
            var lista = new JavaScriptSerializer().Deserialize<List<Dictionary<string, object>>>(
                Web().DownloadString(API + "/recetas?ci=" + Uri.EscapeDataString(txtCi.Text.Trim())));
            var sb = new StringBuilder();
            foreach (var r in lista)
                sb.AppendLine(r["codigo"] + "  " + r["fecha_emision"] + "  " + r["diagnostico"] + "  " + r["estado"]);
            return sb.Length == 0 ? "El paciente no tiene recetas" : sb.ToString();
        }
    }
}
```

#### farmacia-forms/Form1.cs
```csharp
using System;
using System.Collections;
using System.Collections.Generic;
using System.Drawing;
using System.IO;
using System.Net;
using System.Net.Sockets;
using System.Text;
using System.Threading;
using System.Web.Script.Serialization;
using System.Windows.Forms;

namespace WindowsFormsApp1
{
    public partial class Form1 : Form
    {
        const string GRAPHQL = "http://localhost:3000/graphql";
        const string HOST_TCP = "localhost";
        const int PUERTO_TCP = 5005;

        TextBox txtFarmacia, txtCodigo, txtCi, txtResultado;
        ListBox lstAvisos;
        Button btnVender;

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
            EscucharAvisos();
        }

        void ArmarPantalla()
        {
            Text = "Farmacia - Venta con receta";
            ClientSize = new Size(640, 520);

            txtFarmacia = Caja("Farmacia", 10, "Farmacia Bolivia");
            txtCodigo = Caja("Codigo receta", 40, "REC-0002");
            txtCi = Caja("CI paciente", 70, "1002");

            Boton("Validar (GraphQL)", 380, 38, (s, e) => Ejecutar(Validar));
            btnVender = Boton("Vender (TCP)", 380, 68, (s, e) => Ejecutar(Vender));
            btnVender.Enabled = false;
            txtCodigo.TextChanged += (s, e) => btnVender.Enabled = false;
            txtCi.TextChanged += (s, e) => btnVender.Enabled = false;

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, Location = new Point(10, 105), Size = new Size(620, 200) };
            Controls.Add(txtResultado);
            Controls.Add(new Label { Text = "Avisos en tiempo real (socket TCP)", Location = new Point(10, 315), AutoSize = true });
            lstAvisos = new ListBox { Location = new Point(10, 335), Size = new Size(620, 175) };
            Controls.Add(lstAvisos);
        }

        TextBox Caja(string titulo, int y, string valor)
        {
            Controls.Add(new Label { Text = titulo, Location = new Point(10, y + 3), AutoSize = true });
            var t = new TextBox { Location = new Point(110, y), Width = 250, Text = valor };
            Controls.Add(t);
            return t;
        }

        Button Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 140 };
            b.Click += accion;
            Controls.Add(b);
            return b;
        }

        void Ejecutar(Func<string> accion)
        {
            try { txtResultado.Text = accion(); }
            catch (Exception ex) { txtResultado.Text = "Error: " + ex.Message; }
        }

        Dictionary<string, object> GraphQL(string query, object variables)
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Content-Type"] = "application/json";
            string r = w.UploadString(GRAPHQL, "POST", new JavaScriptSerializer().Serialize(new { query, variables }));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            if (d.ContainsKey("errors"))
                throw new Exception(((Dictionary<string, object>)((ArrayList)d["errors"])[0])["message"].ToString());
            return (Dictionary<string, object>)d["data"];
        }

        string Validar()
        {
            var data = GraphQL(
                "query($c:String!,$ci:String!){ validarReceta(codigo:$c, ci:$ci){ habilitada motivo " +
                "receta { nombre_paciente diagnostico fecha_vencimiento medicamentos { nombre cantidad indicaciones } } } }",
                new { c = txtCodigo.Text.Trim(), ci = txtCi.Text.Trim() });
            var v = (Dictionary<string, object>)data["validarReceta"];
            bool habilitada = (bool)v["habilitada"];
            btnVender.Enabled = habilitada;
            var sb = new StringBuilder();
            sb.AppendLine((habilitada ? "HABILITADA: " : "NO SE PUEDE VENDER: ") + v["motivo"]);
            if (v["receta"] != null)
            {
                var r = (Dictionary<string, object>)v["receta"];
                sb.AppendLine("Paciente: " + r["nombre_paciente"] + "   Diagnostico: " + r["diagnostico"] + "   Vence: " + r["fecha_vencimiento"]);
                foreach (Dictionary<string, object> m in (ArrayList)r["medicamentos"])
                    sb.AppendLine("  - " + m["nombre"] + " x" + m["cantidad"] + "  " + m["indicaciones"]);
            }
            return sb.ToString();
        }

        string Vender()
        {
            using (var cliente = new TcpClient(HOST_TCP, PUERTO_TCP))
            {
                var stream = cliente.GetStream();
                var escritor = new StreamWriter(stream) { AutoFlush = true };
                var lector = new StreamReader(stream);
                escritor.WriteLine("vender:" + txtCodigo.Text.Trim() + ":" + txtCi.Text.Trim() + ":" + txtFarmacia.Text.Trim().Replace(":", " "));
                string respuesta = lector.ReadLine();
                btnVender.Enabled = false;
                return respuesta.StartsWith("ok") ? "VENTA REGISTRADA: " + respuesta : "No se pudo vender: " + respuesta.Substring(6);
            }
        }

        void EscucharAvisos()
        {
            var hilo = new Thread(() =>
            {
                try
                {
                    using (var cliente = new TcpClient(HOST_TCP, PUERTO_TCP))
                    {
                        var stream = cliente.GetStream();
                        new StreamWriter(stream) { AutoFlush = true }.WriteLine("escuchar");
                        var lector = new StreamReader(stream);
                        string linea;
                        while ((linea = lector.ReadLine()) != null)
                        {
                            string texto = DateTime.Now.ToString("HH:mm:ss") + "  " + linea;
                            Invoke(new Action(() => lstAvisos.Items.Insert(0, texto)));
                        }
                    }
                }
                catch (Exception ex)
                {
                    try { Invoke(new Action(() => lstAvisos.Items.Insert(0, "Sin avisos: " + ex.Message))); } catch { }
                }
            });
            hilo.IsBackground = true;
            hilo.Start();
        }
    }
}
```

#### clientes-java/ClienteMedico.java (SOAP + REST con token desde Java)
```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class ClienteMedico {

    static final String SOAP_SEGIP = "http://localhost:51305/Segip.asmx";
    static final String API = "http://localhost:3000/api";

    static boolean verificarCI(String ci) throws Exception {
        String sobre = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
                + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body>"
                + "<verificarCI xmlns=\"http://tempuri.org/\"><ci>" + ci + "</ci></verificarCI>"
                + "</soap:Body></soap:Envelope>";
        HttpRequest req = HttpRequest.newBuilder(URI.create(System.getProperty("segip", SOAP_SEGIP)))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "\"http://tempuri.org/verificarCI\"")
                .POST(HttpRequest.BodyPublishers.ofString(sobre))
                .build();
        String xml = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString()).body();
        int i = xml.indexOf("<verificarCIResult>") + "<verificarCIResult>".length();
        return xml.substring(i, xml.indexOf("</verificarCIResult>")).equals("true");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Matricula: ");
        String matricula = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();
        ClienteHttp api = new ClienteHttp(API, "matricula", matricula, password);
        try {
            api.login();
            System.out.println("Sesion iniciada");
        } catch (Exception e) {
            System.out.println("No se pudo iniciar sesion: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.print("\nCI del paciente (vacio para salir): ");
            String ci = sc.nextLine().trim();
            if (ci.isEmpty()) break;
            try {
                if (!verificarCI(ci)) {
                    System.out.println("SEGIP: el CI " + ci + " no existe, no se puede emitir la receta");
                    continue;
                }
            } catch (Exception e) {
                System.out.println("El SEGIP (SOAP) no responde");
                continue;
            }
            System.out.println("SEGIP: CI valido");
            System.out.print("Nombre del paciente: ");
            String nombre = sc.nextLine().trim();
            System.out.print("Diagnostico: ");
            String diagnostico = sc.nextLine().trim();
            System.out.print("Medicamento: ");
            String medicamento = sc.nextLine().trim();
            System.out.print("Cantidad: ");
            String cantidad = sc.nextLine().trim();

            String cuerpo = "{\"ci\":\"" + ci + "\",\"nombre\":\"" + ClienteHttp.escapar(nombre) + "\",\"diagnostico\":\""
                    + ClienteHttp.escapar(diagnostico) + "\",\"medicamentos\":[{\"nombre\":\"" + ClienteHttp.escapar(medicamento)
                    + "\",\"cantidad\":" + cantidad + "}]}";
            try {
                ClienteHttp.Respuesta r = api.pedir("POST", "/recetas", cuerpo);
                if (r.codigo == 201) {
                    System.out.println("Receta registrada: " + r.valor("codigo") + " (vence " + r.valor("fecha_vencimiento") + ")");
                } else {
                    System.out.println("Error " + r.codigo + ": " + r.valor("mensaje"));
                }
            } catch (Exception e) {
                System.out.println("El Central Registro (REST) no responde");
            }
        }
    }
}
```

#### clientes-java/ClienteFarmacia.java (GraphQL + TCP con avisos desde Java)
```java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteFarmacia {

    static final String GRAPHQL = "http://localhost:3000/graphql";
    static final String HOST_TCP = "localhost";
    static final int PUERTO_TCP = 5005;

    static String enviarTcp(String mensaje) throws IOException {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(HOST_TCP, PUERTO_TCP), 3000);
            s.setSoTimeout(5000);
            PrintStream toServer = new PrintStream(s.getOutputStream());
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()));
            toServer.println(mensaje);
            return fromServer.readLine();
        }
    }

    static void escucharAvisos() {
        Thread hilo = new Thread(() -> {
            try (Socket s = new Socket(HOST_TCP, PUERTO_TCP)) {
                PrintStream toServer = new PrintStream(s.getOutputStream());
                BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()));
                toServer.println("escuchar");
                String linea;
                while ((linea = fromServer.readLine()) != null) {
                    System.out.println("\n   [AVISO EN TIEMPO REAL] " + linea);
                }
            } catch (IOException e) {
                System.out.println("\n   [sin avisos: " + e.getMessage() + "]");
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Nombre de la farmacia: ");
        String farmacia = sc.nextLine().trim().replace(":", " ");
        escucharAvisos();

        while (true) {
            System.out.print("\nCodigo de receta (vacio para salir): ");
            String codigo = sc.nextLine().trim();
            if (codigo.isEmpty()) break;
            System.out.print("CI del paciente: ");
            String ci = sc.nextLine().trim();

            String query = "{ validarReceta(codigo: \"" + codigo + "\", ci: \"" + ci + "\") { habilitada motivo "
                    + "receta { nombre_paciente diagnostico fecha_vencimiento medicamentos { nombre cantidad } } } }";
            ClienteHttp.Respuesta r;
            try {
                r = ClienteHttp.graphql(GRAPHQL, query);
            } catch (Exception e) {
                System.out.println("El Central Registro (GraphQL) no responde");
                continue;
            }
            String error = ClienteHttp.errorGraphQL(r.cuerpo);
            if (error != null) {
                System.out.println("Error: " + error);
                continue;
            }
            System.out.println("Validacion: " + r.valor("motivo"));
            if (!r.valor("habilitada").equals("true")) continue;

            System.out.println("Paciente: " + r.valor("nombre_paciente") + " | " + r.valor("diagnostico")
                    + " | medicamento: " + r.valor("nombre") + " x" + r.valor("cantidad"));
            System.out.print("Vender? (s/n): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("s")) continue;
            try {
                String respuesta = enviarTcp("vender:" + codigo + ":" + ci + ":" + farmacia);
                System.out.println(respuesta.startsWith("ok") ? "VENTA REGISTRADA (" + respuesta + ")" : "No se pudo vender: " + respuesta.substring(6));
            } catch (IOException e) {
                System.out.println("El socket TCP del Central no responde");
            }
        }
    }
}
```

`clientes-java/ClienteHttp.java` es el mismo de [logica/integracion](../../logica/integracion/ClienteHttp.java) (login con campo `matricula`). Para usar el SEGIP en Java: `java -Dsegip=http://localhost:8086/Segip.asmx ClienteMedico`.

---

## Variantes que puede pedir el docente (paso a paso)
| Si piden… | Pasos |
|---|---|
| **El médico verifica en SEGIP también los datos** (no solo `bool`) | Usa `obtenerPersona(ci)` (ya está en el SOAP): en Forms `var p = segip.obtenerPersona(ci); txtNombre.Text = p.Nombres + " " + p.Apellidos;` |
| **Que el Central (no el médico) verifique en el SEGIP** | En `rest.js`, antes de crear: POST SOAP como `app/Services/Migracion.php` del [ejercicio 14](../14-aerolinea-integrado/README.md) pero en Node (`fetch` con el sobre XML y `SOAPAction`); si es `false` → 422 |
| **Venta parcial** (comprar solo algunos medicamentos) | Agrega `vendidos` a cada medicamento; TCP `vender:COD:CI:FARMACIA:Paracetamol:5`; la receta pasa a `vendida` solo cuando todos están completos |
| **Que la farmacia esté registrada / autorizada** | Tabla `farmacias` (código, nombre, habilitada); en `tcp.js` validar el 4.º campo; si no existe → `error:farmacia no autorizada` |
| **Que la farmacia también use token** | Login de farmacia en REST (rol `farmacia`) y el TCP recibe `vender:TOKEN:COD:CI`; verifica con `verificarToken` |
| **Notificar al paciente** cuando venden su receta | La página del paciente consulta cada 10 s (`setInterval`) o, si es Java/C#, `escuchar` por TCP y filtrar por su CI |
| **Médicos con especialidad** (pediatra solo receta a menores) | El SEGIP devuelve la edad (`obtenerPersona`); en `rest.js` si `especialidad === 'Pediatria' && edad >= 18` → 422 |
| **Reporte**: recetas vendidas por farmacia | GraphQL `ventasPorFarmacia(farmacia)` → `Receta.findAll({ where: { farmacia, estado: 'vendida' } })` |
| **El TCP en Java** (como en los parciales) | Java no tiene el driver de MySQL sin internet: haz que el servidor Java TCP **llame al REST** del Central (`PUT /api/recetas/{codigo}/vender` con `ClienteHttp`) en vez de tocar la base |
| **GraphQL con mutation** para vender (sin TCP) | `venderReceta(codigo, ci, farmacia)` en `schema.js` reusando `validar` y lo mismo que `tcp.js` |
| **Médico en web** en vez de Forms | Página HTML: el SOAP desde el navegador necesita CORS (ASMX no lo trae): mejor que el Central verifique en el SEGIP (fila 2) |
