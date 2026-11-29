# Ejercicio 13 · Integrador de TODOS los temas: Biblioteca universitaria

[← Ejercicios](../README.md) · [Índice](../../README.md) · **[TIPO EXAMEN FINAL]** · probado (todo menos el C#)

Un solo enunciado que usa **todas** las tecnologías de la materia, como puede ser el examen final: socket TCP, socket UDP, RMI, JGroups, REST con JWT y roles, GraphQL, SOAP y tres clientes (Java de consola, web y, si quieres, Forms). Sirve para ensayar **el orden** en que se arma un examen así.

## Enunciado (estilo docente)
La biblioteca de la universidad necesita integrar sus sistemas:

**Parte A · Mostrador (Java)**
1. **Servidor de carnets** (socket **TCP**, puerto 5002). Protocolo `validar:RU` → `valido:Nombre:Carrera`, `invalido:no registrado`, `bloqueado:egresado` o `error:formato...`.
2. **Bitácora** (socket **UDP**, puerto 6789). Recibe eventos como `multa:RU:monto:motivo` o `pago:RU:monto` y responde `ok:N` (N = cantidad de eventos).
3. **Servicio de multas** (**RMI**, puerto 1099, nombre `Multas`) con `consultar(ru)`, `registrar(ru, monto, motivo)` y `pagar(ru, monto)`, que devuelven un objeto `Deuda`.
   - Antes de multar valida el RU con el servidor de carnets (**RMI → TCP**).
   - Cada multa o pago se anota en la bitácora (**RMI → UDP**).
   - Cada multa o pago se **avisa a todas las pantallas** de la biblioteca (**RMI → JGroups**).
   - No se puede pagar más de lo que se debe, ni montos ≤ 0.
4. **Pantallas de avisos** (**JGroups**, grupo `biblioteca`). Sin servidor central; una pantalla que llega tarde recibe los avisos anteriores (estado replicado).
5. **Mostrador** (cliente Java de consola): consulta, multa y cobra por RMI. Para **devolver un libro** llama a la API REST con token (**Java → REST + JWT**) y, si hubo retraso, registra la multa por RMI.

**Parte B · Servicios web**
6. **Biblioteca Nacional** (**SOAP** en C#, `ConsultarIsbn(isbn)` → `Ficha {Isbn, Titulo, Autor, Editorial, Anio, Existe}`; si el ISBN está mal escrito, *SOAP Fault*).
7. **API de la biblioteca** (**REST Laravel + JWT + roles**, base `bd_biblioteca`):
   - Login (`admin` y `bibliotecario`). Sin token → 401; rol sin permiso → 403.
   - **Libros**: solo `admin` registra. Al registrar, consulta el ISBN en el SOAP (**Laravel → SOAP**) y copia título, autor y editorial. ISBN inexistente o mal escrito → 422; SOAP apagado → 503.
   - **Préstamos**: valida el RU con el servidor de carnets (**Laravel → TCP**): no registrado o egresado → 422; TCP apagado → 503. Libro inexistente → 404; sin ejemplares disponibles o el mismo libro ya prestado → 409; más de 3 préstamos activos → 422. El plazo es de 7 días.
   - **Devolución** `PUT /prestamos/{id}/devolver`: calcula los días de retraso y la multa (Bs 2 por día). Si ya fue devuelto → 409.
8. **Catálogo** (**GraphQL en Node**, lee la **misma base**): buscar libros por título o autor con ejemplares disponibles, préstamos de un RU y los más prestados.
9. **Cliente web**: buscar en el catálogo (GraphQL), iniciar sesión, prestar y devolver (REST).

```
 PARTE A (Java)
                                       ┌──TCP "validar:RU"──> ServidorCarnet :5002 <──TCP──┐
 ClienteMostrador ──RMI──> ServidorMultas :1099 ──UDP "multa:..."──> ServidorBitacora :6789│
        │                         └──JGroups "biblioteca"──> PantallaAvisos (1, 2, 3...)    │
        │                                                                                   │
 PARTE B (web)                                                                              │
        └──REST + JWT (devolver)──┐                                                         │
 biblioteca.html ──REST + JWT────>├─> biblioteca-laravel :8000 ──TCP "validar:RU"───────────┘
        │                         │          └──SOAP ConsultarIsbn──> BibliotecaNacional (VS :51305 o Java :8086)
        └──GraphQL──> catalogo-graphql :4000 ──(lee la misma base)──> MySQL bd_biblioteca
```

## Qué tema cubre cada pieza
| Tema del examen | Pieza | Archivo principal |
|---|---|---|
| Socket TCP (servidor) | Carnets | `parte-a-java/ServidorCarnet.java` |
| Socket TCP (cliente desde Java y desde PHP) | Multas y Laravel validan el RU | `Multas.validarCarnet`, `app/Services/Carnet.php` |
| Socket UDP | Bitácora | `ServidorBitacora.java`, `Multas.bitacora` |
| RMI | Multas | `IMultas`, `Deuda`, `Multas`, `ServidorMultas` |
| JGroups | Pantallas | `PantallaAvisos.java`, `Multas.avisar` |
| REST + JWT + roles | API de la biblioteca | `LoginController`, `JwtMiddleware`, `LibroController`, `PrestamoController` |
| SOAP (servidor) | Biblioteca Nacional | `parte-b-soap-csharp/App_Code/BibliotecaNacional.cs` |
| SOAP (cliente desde Laravel) | Registrar libro | `app/Services/BibliotecaNacional.php` |
| GraphQL | Catálogo | `parte-b-catalogo-graphql/schema.js` |
| Cliente Java → REST | Devolver libro | `ClienteMostrador.java` (opción 4) |
| Cliente web | Catálogo y mostrador | `public/biblioteca.html` |

## ¿En qué programa hago cada parte?

| Pieza | Programa y dónde crearla | Cómo se corre |
|---|---|---|
| `parte-a-java` (los 8 `.java`) | NetBeans → *Java with Ant → Java Application* `C:\examen\java\Biblioteca`, sin Main Class, pegar las 8 clases + **Libraries → Add JAR/Folder** con el jar de JGroups ([cómo](../../GUIA-PROGRAMAS.md#2-netbeans-java-sockets-rmi-jgroups-restsoap-java)) | `Shift + F6` en el orden de abajo; `PantallaAvisos` con argumento (o consola) |
| `parte-b-soap-csharp` | Visual Studio (morado) → *Sitio web vacío de ASP.NET (.NET Framework)* → agregar *Servicio web (ASMX)* llamado **BibliotecaNacional** ([cómo](../../GUIA-PROGRAMAS.md#31-servicio-soap-asmx--como-el-docente-app_code)) | `Ctrl + F5`, fijar el puerto en **51305** |
| `parte-b-soap-java` (si no hay Visual Studio) | NetBeans, otro proyecto `BibliotecaNacionalJava` | `Shift + F6` en `ServidorBibliotecaNacional` (puerto 8086) |
| `parte-b-biblioteca-laravel` | VS Code → `nuevo-laravel.bat biblioteca` ([cómo](../../GUIA-PROGRAMAS.md#42-laravel-dónde-va-cada-archivo)) | `migrate:fresh --seed` y `serve` |
| `parte-b-catalogo-graphql` | VS Code → `nuevo-node.bat catalogo` ([cómo](../../GUIA-PROGRAMAS.md#43-node)) | `node server.js` |
| `public/biblioteca.html` | Va dentro del Laravel | `http://localhost:8000/biblioteca.html` |

## Por dónde empiezo (orden recomendado en el examen)
| # | Qué | Por qué en este orden | Tiempo aprox. |
|---|---|---|---|
| 0 | XAMPP (MySQL), crear `bd_biblioteca`; correr `nuevo-laravel.bat` y `nuevo-node.bat` | Lo que tarda en copiar se hace mientras lees | 5 min |
| 1 | **ServidorCarnet (TCP)** | No depende de nadie; lo usan RMI **y** Laravel | 10 min |
| 2 | **ServidorBitacora (UDP)** | No depende de nadie | 5 min |
| 3 | **IMultas, Deuda, Multas, ServidorMultas (RMI)** — primero **sin** JGroups | Depende de 1 y 2 | 20 min |
| 4 | **ClienteMostrador** opciones 1–3 | Probar el RMI completo | 10 min |
| 5 | **PantallaAvisos (JGroups)** y agregar `avisar` en Multas | Se agrega encima de lo que ya funciona | 15 min |
| 6 | **SOAP BibliotecaNacional** | No depende de nadie; lo usa Laravel | 10 min |
| 7 | **Laravel**: migraciones, modelos, seeder, login + JWT, libros (con SOAP), préstamos (con TCP), devolver | Depende de 1 y 6 | 40 min |
| 8 | **GraphQL** catálogo | Lee las tablas que creó Laravel | 15 min |
| 9 | **Clientes**: `biblioteca.html` y opción 4 del mostrador | Todo lo demás ya responde | 15 min |
| 10 | Prueba final con todo encendido + cada error | Para la defensa | 10 min |

> Regla: **primero lo que solo responde, al final lo que llama a otros**. Si te quedas sin tiempo, entrega piezas que funcionan solas (TCP, RMI, REST) antes que una cadena a medias.

## Paso a paso

### Paso 1 · Parte A en NetBeans
1. Proyecto `Biblioteca` (*Java with Ant*), sin Main Class.
2. *Libraries → Add JAR/Folder* → `C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar`.
3. Clic derecho en el proyecto → *Properties → Run → VM Options*: `-Djava.net.preferIPv4Stack=true`.
4. Crear las 8 clases (*New → Java Class*, paquete vacío) y pegar cada archivo de abajo.
5. Orden de ejecución (`Shift + F6` en cada una):
   1. `ServidorCarnet` 2. `ServidorBitacora` 3. `ServidorMultas` 4. `PantallaAvisos` (una o dos veces) 5. `ClienteMostrador`.

Por consola (dos o más pantallas con nombre):
```bat
cd C:\examen\java\Biblioteca\src
javac -cp C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar -d out *.java
set CP=out;C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar
java -cp out ServidorCarnet
java -cp out ServidorBitacora
java -Djava.net.preferIPv4Stack=true -cp %CP% ServidorMultas
java -Djava.net.preferIPv4Stack=true -cp %CP% PantallaAvisos sala
java -Djava.net.preferIPv4Stack=true -cp %CP% PantallaAvisos porteria
java -cp %CP% ClienteMostrador
```
(cada `java` en **su propia** ventana `cmd`; en la red de la facultad, si las pantallas no se ven, usa `tcp.xml` como dice la [plantilla 04](../../plantillas/04-jgroups-java/README.md#si-cada-nodo-se-ve-solo-red-de-la-facultad-o-wi-fi)).

RU de prueba del servidor de carnets:

| RU | Resultado |
|---|---|
| 111111 | `valido:Jhonn Llanos Rojas:Ciencias de la Computacion` |
| 222222 | `valido:Erick Mendoza Vargas:...` |
| 333333 | `valido:Maria Flores Cruz:Ingenieria de Sistemas` |
| 444444 | `bloqueado:egresado` |
| 999 | `invalido:no registrado` |

### Paso 2 · SOAP Biblioteca Nacional
**Con Visual Studio (como el docente):** sitio vacío → *Agregar nuevo elemento → Servicio web (ASMX)* con nombre **BibliotecaNacional** → pegar `App_Code/BibliotecaNacional.cs` → `Ctrl + F5` → `F4` sobre el sitio: puerto **51305** fijo.
Probar en el navegador: `http://localhost:51305/BibliotecaNacional.asmx` → *ConsultarIsbn* → `9786070000001` → *Invocar*.

**Sin Visual Studio:** el mismo contrato en Java, `ServidorBibliotecaNacional` (puerto 8086). En el `.env` de Laravel: `SOAP_BIBLIOTECA=http://localhost:8086/BibliotecaNacional.asmx`.

ISBN de prueba: `9786070000001` … `9786070000005` existen; `9780000000009` no existe; `12ab` da *Fault*.

### Paso 3 · API REST en Laravel
```bat
C:\guia\00-preparacion\sin-internet\nuevo-laravel.bat biblioteca
cd C:\examen\biblioteca
```
`.env`: `DB_DATABASE=bd_biblioteca` y, si el SOAP no está en 51305, `SOAP_BIBLIOTECA=http://localhost:PUERTO/BibliotecaNacional.asmx`.
```bash
php artisan install:api
php artisan make:migration add_role_to_users_table --table=users
php artisan make:model Libro -mc --api
php artisan make:model Prestamo -mc --api
php artisan make:controller LoginController
php artisan make:middleware JwtMiddleware
```
Crear a mano la carpeta `app/Services` con `Carnet.php` y `BibliotecaNacional.php`. Pegar el resto de archivos. Luego:
```bash
php artisan migrate:fresh --seed
php artisan serve
```
Usuarios (clave `password`): `admin@usfx.bo` (admin) y `bibliotecario@usfx.bo` (bibliotecario).

> `app/Services/BibliotecaNacional.php` arma el sobre SOAP a mano con `Http` (no necesita `extension=soap`). Con la extensión activa también sirve `new \SoapClient($url . '?WSDL')` → [logica](../../logica/README.md#consumir-servicios-desde-cualquier-lenguaje).

### Paso 4 · GraphQL del catálogo
```bat
C:\guia\00-preparacion\sin-internet\nuevo-node.bat catalogo
cd C:\examen\catalogo
node server.js
```
(copiando antes `database.js`, `schema.js`, `server.js`). No usa `sync()`: las tablas son de Laravel.

### Paso 5 · Probar todo (corrida real)
**REST** (Postman, `Accept: application/json`, Bearer token):

| Petición | Con | Resultado real |
|---|---|---|
| GET `/api/libros` | sin token | 401 `No autorizado Wrong number of segments` |
| POST `/api/libros` `{"codigo":"L004","isbn":"9786070000004","ejemplares":2}` | bibliotecario | 403 `Acceso denegado` |
| lo mismo | admin | 201, con `titulo: Base de Datos`, `autor: Abraham Silberschatz` **traídos del SOAP** |
| POST `/api/libros` con `isbn: 9780000000009` | admin | 422 `El ISBN 9780000000009 no existe en la Biblioteca Nacional` |
| POST `/api/libros` con `isbn: 12ab` | admin | 422 `El ISBN debe tener 10 o 13 digitos` (*Fault* del SOAP) |
| POST `/api/prestamos` `{"ru":"111111","codigo":"L003","fecha":"2026-11-01"}` | bibliotecario | 201, `fecha_limite: 2026-11-08` |
| lo mismo otra vez | | 409 `El estudiante ya tiene prestado Ingenieria de Software` |
| POST `/api/prestamos` `{"ru":"222222","codigo":"L003"}` | | 409 `No hay ejemplares disponibles de Ingenieria de Software` |
| `ru: 999` | | 422 `El RU 999 no esta registrado` |
| `ru: 444444` | | 422 `El estudiante esta egresado` |
| `codigo: X` | | 404 `No existe el libro X` |
| cuarto libro del mismo RU | | 422 `No puede tener mas de 3 libros prestados` |
| PUT `/api/prestamos/1/devolver` `{"fecha":"2026-11-12"}` | | 200, `dias_retraso: 4`, `multa: 8` |
| lo mismo otra vez | | 409 `El prestamo ya fue devuelto` |
| registrar libro con el SOAP apagado | admin | 503 `El servicio SOAP de la Biblioteca Nacional no responde` |
| prestar con el TCP apagado | | 503 `El servidor de carnets (TCP) no responde` |

**GraphQL** (`http://localhost:4000/graphql`):
```graphql
{ libros(texto: "tanen") { codigo titulo disponibles vecesPrestado } }
{ prestamosDe(ru: "111111") { id libro { codigo } fecha_limite fecha_devolucion multa vencido } }
{ masPrestados(limite: 2) { codigo vecesPrestado } }
```

**Mostrador Java + RMI + UDP + JGroups** (corrida real):
```
Sesion iniciada en la API de la biblioteca
1 -> 111111            Consulta | Jhonn Llanos Rojas (RU 111111) debe Bs 0.0 []
2 -> 222222, 15        Multa registrada | Erick Mendoza Vargas (RU 222222) debe Bs 15.0 [Libro manchado Bs 15.0]
1 -> 999               ERROR: El RU 999 no esta registrado
3 -> 222222, 50        ERROR: Solo debe Bs 15.0, no puede pagar Bs 50.0
3 -> 222222, 5         Pago registrado | Erick Mendoza Vargas (RU 222222) debe Bs 10.0
4 -> prestamo 3, 2026-12-20   Libro devuelto. Dias de retraso: 14   (la multa de Bs 28 se registra sola por RMI)
4 -> prestamo 3 otra vez      Error 409: El prestamo ya fue devuelto

Pantalla "sala":      >>> MULTA Erick Mendoza Vargas Bs 15.0 (Libro manchado)
                      >>> PAGO RU 222222 Bs 5.0, saldo Bs 10.0
                      >>> MULTA Jhonn Llanos Rojas Bs 28.0 (Retraso de 14 dias, prestamo 3)
Pantalla "porteria"   ** Avisos anteriores: 3   (llegó tarde y recibió el estado)
Bitacora UDP:         [1] multa:222222:15.0:Libro manchado  [2] pago:222222:5.0  [3] multa:111111:28.0:...
```

**Web:** `http://localhost:8000/biblioteca.html` → buscar, *Entrar*, *Prestar*, *Devolver* con una fecha posterior al límite (muestra la multa en rojo).

---

## Archivos · Parte A (Java)

#### ServidorCarnet.java (TCP)
```java
import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class ServidorCarnet {

    static final int PUERTO = 5002;
    static final Map<String, String[]> estudiantes = new HashMap<>();

    public static void main(String[] args) {
        estudiantes.put("111111", new String[]{"Jhonn Llanos Rojas", "Ciencias de la Computacion", "activo"});
        estudiantes.put("222222", new String[]{"Erick Mendoza Vargas", "Ciencias de la Computacion", "activo"});
        estudiantes.put("333333", new String[]{"Maria Flores Cruz", "Ingenieria de Sistemas", "activo"});
        estudiantes.put("444444", new String[]{"Carlos Rojas Paz", "Ingenieria de Sistemas", "egresado"});

        try (ServerSocket server = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de carnets (TCP) en el puerto " + PUERTO);
            while (true) {
                Socket client = server.accept();
                new Thread(() -> atender(client)).start();
            }
        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }

    static void atender(Socket client) {
        try (client;
             BufferedReader fromClient = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintStream toClient = new PrintStream(client.getOutputStream())) {
            String recibido = fromClient.readLine();
            String respuesta = procesarSolicitud(recibido);
            System.out.println("Llego: " + recibido + "  ->  " + respuesta);
            toClient.println(respuesta);
        } catch (Exception e) {
            System.out.println("Error con un cliente: " + e.getMessage());
        }
    }

    static String procesarSolicitud(String mensaje) {
        if (mensaje == null || !mensaje.contains(":")) return "error:formato, use validar:RU";
        String[] partes = mensaje.trim().split(":");
        if (!partes[0].equals("validar") || partes.length < 2) return "error:formato, use validar:RU";
        String[] e = estudiantes.get(partes[1]);
        if (e == null) return "invalido:no registrado";
        if (!e[2].equals("activo")) return "bloqueado:" + e[2];
        return "valido:" + e[0] + ":" + e[1];
    }
}
```

#### ServidorBitacora.java (UDP)
```java
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServidorBitacora {

    static final int PUERTO = 6789;
    static int total = 0;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Bitacora (UDP) en el puerto " + PUERTO);
            byte[] buffer = new byte[1000];
            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);
                String texto = new String(peticion.getData(), 0, peticion.getLength());
                total++;
                String hora = new SimpleDateFormat("HH:mm:ss").format(new Date());
                System.out.println("[" + total + "] " + hora + "  " + texto);

                byte[] respuesta = ("ok:" + total).getBytes();
                socket.send(new DatagramPacket(respuesta, respuesta.length, peticion.getAddress(), peticion.getPort()));
            }
        } catch (Exception e) {
            System.out.println("Error en la bitacora: " + e.getMessage());
        }
    }
}
```

#### IMultas.java (interfaz RMI)
```java
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IMultas extends Remote {
    Deuda consultar(String ru) throws RemoteException;
    Deuda registrar(String ru, double monto, String motivo) throws RemoteException;
    Deuda pagar(String ru, double monto) throws RemoteException;
}
```

#### Deuda.java (objeto que viaja por RMI)
```java
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Deuda implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean ok;
    private final String mensaje;
    private final String ru;
    private final String nombre;
    private final double total;
    private final List<String> detalle;

    public Deuda(boolean ok, String mensaje, String ru, String nombre, double total, List<String> detalle) {
        this.ok = ok;
        this.mensaje = mensaje;
        this.ru = ru;
        this.nombre = nombre;
        this.total = total;
        this.detalle = new ArrayList<>(detalle);
    }

    public static Deuda error(String mensaje) {
        return new Deuda(false, mensaje, "", "", 0, new ArrayList<>());
    }

    public boolean isOk() { return ok; }
    public String getMensaje() { return mensaje; }
    public String getRu() { return ru; }
    public String getNombre() { return nombre; }
    public double getTotal() { return total; }
    public List<String> getDetalle() { return detalle; }

    @Override
    public String toString() {
        if (!ok) return "ERROR: " + mensaje;
        return mensaje + " | " + nombre + " (RU " + ru + ") debe Bs " + total + " " + detalle;
    }
}
```

#### Multas.java (implementación RMI que usa TCP, UDP y JGroups)
```java
import java.io.*;
import java.net.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Multas extends UnicastRemoteObject implements IMultas, Receiver {

    private final Map<String, Double> deudas = new HashMap<>();
    private final Map<String, List<String>> detalles = new HashMap<>();
    private final Map<String, String> nombres = new HashMap<>();
    private final List<String> avisos = new ArrayList<>();
    private JChannel canal;

    public Multas() throws RemoteException {
        super();
        try {
            canal = new JChannel(System.getProperty("config", "udp.xml"));
            canal.name("multas");
            canal.setReceiver(this);
            canal.connect("biblioteca");
            canal.getState(null, 10000);
        } catch (Exception e) {
            System.out.println("Sin JGroups (las pantallas no recibiran avisos): " + e.getMessage());
            canal = null;
        }
    }

    @Override
    public void receive(Message msg) {
        synchronized (avisos) {
            avisos.add(msg.getObject());
        }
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
    }

    private String validarCarnet(String ru) {
        try (Socket s = new Socket("localhost", 5002);
             PrintStream toServer = new PrintStream(s.getOutputStream());
             BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            toServer.println("validar:" + ru);
            return fromServer.readLine();
        } catch (IOException e) {
            return "error:el servidor de carnets no responde";
        }
    }

    private void bitacora(String texto) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000);
            byte[] datos = texto.getBytes();
            socket.send(new DatagramPacket(datos, datos.length, InetAddress.getByName("localhost"), 6789));
            byte[] buffer = new byte[100];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);
        } catch (IOException e) {
            System.out.println("Bitacora no disponible: " + e.getMessage());
        }
    }

    private void avisar(String texto) {
        if (canal == null) return;
        try {
            canal.send(new ObjectMessage(null, texto));
        } catch (Exception e) {
            System.out.println("No se pudo avisar al grupo: " + e.getMessage());
        }
    }

    private Deuda armar(String ru, String mensaje) {
        return new Deuda(true, mensaje, ru, nombres.getOrDefault(ru, ""), deudas.getOrDefault(ru, 0.0),
                detalles.getOrDefault(ru, new ArrayList<>()));
    }

    @Override
    public synchronized Deuda consultar(String ru) throws RemoteException {
        String r = validarCarnet(ru);
        if (r.startsWith("error")) return Deuda.error(r.substring(6));
        if (r.startsWith("invalido")) return Deuda.error("El RU " + ru + " no esta registrado");
        String[] partes = r.split(":");
        if (partes[0].equals("valido")) nombres.put(ru, partes[1]);
        return armar(ru, "Consulta");
    }

    @Override
    public synchronized Deuda registrar(String ru, double monto, String motivo) throws RemoteException {
        if (monto <= 0) return Deuda.error("El monto debe ser mayor a 0");
        String r = validarCarnet(ru);
        if (r.startsWith("error")) return Deuda.error(r.substring(6));
        if (r.startsWith("invalido")) return Deuda.error("El RU " + ru + " no esta registrado");
        String[] partes = r.split(":");
        if (partes[0].equals("valido")) nombres.put(ru, partes[1]);

        deudas.put(ru, deudas.getOrDefault(ru, 0.0) + monto);
        detalles.computeIfAbsent(ru, k -> new ArrayList<>()).add(motivo + " Bs " + monto);
        bitacora("multa:" + ru + ":" + monto + ":" + motivo);
        avisar("MULTA " + nombres.getOrDefault(ru, ru) + " Bs " + monto + " (" + motivo + ")");
        return armar(ru, "Multa registrada");
    }

    @Override
    public synchronized Deuda pagar(String ru, double monto) throws RemoteException {
        double debe = deudas.getOrDefault(ru, 0.0);
        if (debe == 0) return Deuda.error("El RU " + ru + " no tiene deudas");
        if (monto <= 0) return Deuda.error("El monto debe ser mayor a 0");
        if (monto > debe) return Deuda.error("Solo debe Bs " + debe + ", no puede pagar Bs " + monto);
        deudas.put(ru, debe - monto);
        if (debe - monto == 0) detalles.remove(ru);
        bitacora("pago:" + ru + ":" + monto);
        avisar("PAGO RU " + ru + " Bs " + monto + ", saldo Bs " + (debe - monto));
        return armar(ru, "Pago registrado");
    }
}
```

> `Multas` también es un miembro del grupo JGroups (implementa `Receiver`). Por eso guarda los avisos y responde `getState`: si fuera el coordinador y no lo hiciera, la pantalla que llega tarde no recibiría el estado.

#### ServidorMultas.java
```java
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorMultas {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1099);
            reg.rebind("Multas", new Multas());
            System.out.println("Servidor RMI de multas listo en el puerto 1099 (nombre: Multas)");
        } catch (Exception e) {
            System.out.println("Error al iniciar: " + e.getMessage());
        }
    }
}
```

#### PantallaAvisos.java (JGroups)
```java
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
```

#### ClienteMostrador.java (cliente RMI y REST)
```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClienteMostrador {

    static final String API = "http://localhost:8000/api";
    static String token = "";
    static final HttpClient http = HttpClient.newHttpClient();

    static String valor(String json, String campo) {
        String buscar = "\"" + campo + "\":";
        int i = json.indexOf(buscar);
        if (i < 0) return "";
        i += buscar.length();
        if (json.charAt(i) == '"') {
            int fin = json.indexOf('"', i + 1);
            return json.substring(i + 1, fin);
        }
        int fin = i;
        while (fin < json.length() && ",}]".indexOf(json.charAt(fin)) < 0) fin++;
        return json.substring(i, fin);
    }

    static HttpResponse<String> pedir(String metodo, String ruta, String cuerpo) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(API + ruta))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(cuerpo));
        if (!token.isEmpty()) b.header("Authorization", "Bearer " + token);
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            Registry reg = LocateRegistry.getRegistry("localhost", 1099);
            IMultas multas = (IMultas) reg.lookup("Multas");

            HttpResponse<String> login = pedir("POST", "/login", "{\"email\":\"bibliotecario@usfx.bo\",\"password\":\"password\"}");
            if (login.statusCode() == 200) {
                token = valor(login.body(), "token");
                System.out.println("Sesion iniciada en la API de la biblioteca");
            } else {
                System.out.println("No se pudo iniciar sesion en la API (" + login.statusCode() + "), solo funcionan las opciones RMI");
            }

            while (true) {
                System.out.println();
                System.out.println("1. Consultar deuda (RMI)");
                System.out.println("2. Registrar multa manual (RMI)");
                System.out.println("3. Pagar multa (RMI)");
                System.out.println("4. Devolver libro (REST) y multar si hay retraso (RMI)");
                System.out.println("0. Salir");
                System.out.print("Opcion: ");
                String op = sc.nextLine().trim();
                if (op.equals("0")) break;

                if (op.equals("1")) {
                    System.out.print("RU: ");
                    System.out.println(multas.consultar(sc.nextLine().trim()));
                } else if (op.equals("2")) {
                    System.out.print("RU: ");
                    String ru = sc.nextLine().trim();
                    System.out.print("Monto: ");
                    double monto = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Motivo: ");
                    System.out.println(multas.registrar(ru, monto, sc.nextLine().trim()));
                } else if (op.equals("3")) {
                    System.out.print("RU: ");
                    String ru = sc.nextLine().trim();
                    System.out.print("Monto a pagar: ");
                    System.out.println(multas.pagar(ru, Double.parseDouble(sc.nextLine().trim())));
                } else if (op.equals("4")) {
                    System.out.print("Id del prestamo: ");
                    String id = sc.nextLine().trim();
                    System.out.print("Fecha de devolucion (AAAA-MM-DD, vacio = hoy): ");
                    String fecha = sc.nextLine().trim();
                    String cuerpo = fecha.isEmpty() ? "{}" : "{\"fecha\":\"" + fecha + "\"}";
                    HttpResponse<String> r = pedir("PUT", "/prestamos/" + id + "/devolver", cuerpo);
                    if (r.statusCode() != 200) {
                        System.out.println("Error " + r.statusCode() + ": " + valor(r.body(), "message"));
                        continue;
                    }
                    String ru = valor(r.body(), "ru");
                    int dias = Integer.parseInt(valor(r.body(), "dias_retraso"));
                    double multa = Double.parseDouble(valor(r.body(), "multa"));
                    System.out.println("Libro devuelto. Dias de retraso: " + dias);
                    if (multa > 0) {
                        System.out.println(multas.registrar(ru, multa, "Retraso de " + dias + " dias, prestamo " + id));
                    }
                } else {
                    System.out.println("Opcion no valida");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Debe escribir un numero");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
```

> `valor(json, campo)` saca un dato del JSON sin librerías (en el examen no hay Gson ni Jackson).

## Archivos · Parte B

### SOAP en C# (Visual Studio)

#### BibliotecaNacional.asmx
```aspx
<%@ WebService Language="C#" CodeBehind="~/App_Code/BibliotecaNacional.cs" Class="BibliotecaNacional" %>
```

#### App_Code/BibliotecaNacional.cs
```csharp
using System.Collections.Generic;
using System.Web.Services;
using System.Web.Services.Protocols;

public class Ficha
{
    public string Isbn { get; set; }
    public string Titulo { get; set; }
    public string Autor { get; set; }
    public string Editorial { get; set; }
    public int Anio { get; set; }
    public bool Existe { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class BibliotecaNacional : System.Web.Services.WebService
{
    static readonly Dictionary<string, Ficha> libros = new Dictionary<string, Ficha>
    {
        { "9786070000001", new Ficha { Isbn = "9786070000001", Titulo = "Sistemas Distribuidos", Autor = "Andrew Tanenbaum", Editorial = "Pearson", Anio = 2008, Existe = true } },
        { "9786070000002", new Ficha { Isbn = "9786070000002", Titulo = "Redes de Computadoras", Autor = "Andrew Tanenbaum", Editorial = "Pearson", Anio = 2012, Existe = true } },
        { "9786070000003", new Ficha { Isbn = "9786070000003", Titulo = "Ingenieria de Software", Autor = "Ian Sommerville", Editorial = "Addison Wesley", Anio = 2011, Existe = true } },
        { "9786070000004", new Ficha { Isbn = "9786070000004", Titulo = "Base de Datos", Autor = "Abraham Silberschatz", Editorial = "McGraw Hill", Anio = 2014, Existe = true } },
        { "9786070000005", new Ficha { Isbn = "9786070000005", Titulo = "Programacion en Java", Autor = "Luis Joyanes", Editorial = "McGraw Hill", Anio = 2011, Existe = true } }
    };

    [WebMethod]
    public Ficha ConsultarIsbn(string isbn)
    {
        if (isbn == null) isbn = "";
        isbn = isbn.Replace("-", "").Trim();
        if (isbn.Length != 10 && isbn.Length != 13)
        {
            throw new SoapException("El ISBN debe tener 10 o 13 digitos", SoapException.ClientFaultCode);
        }
        foreach (char c in isbn)
        {
            if (!char.IsDigit(c)) throw new SoapException("El ISBN solo debe tener numeros", SoapException.ClientFaultCode);
        }
        if (libros.ContainsKey(isbn)) return libros[isbn];
        return new Ficha { Isbn = isbn, Titulo = "", Autor = "", Editorial = "", Anio = 0, Existe = false };
    }

    [WebMethod]
    public int CantidadRegistrados()
    {
        return libros.Count;
    }
}
```

### SOAP en Java (mismo contrato, si no hay Visual Studio)

#### ServidorBibliotecaNacional.java
```java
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
```

### API REST en Laravel

#### database/migrations/…_add_role_to_users_table.php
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
            $table->string('role')->default('user');
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn('role');
        });
    }
};
```

#### database/migrations/…_create_libros_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('libros', function (Blueprint $table) {
            $table->id();
            $table->string('codigo', 20)->unique();
            $table->string('isbn', 13)->unique();
            $table->string('titulo');
            $table->string('autor');
            $table->string('editorial')->nullable();
            $table->unsignedInteger('anio')->nullable();
            $table->unsignedInteger('ejemplares');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('libros');
    }
};
```

#### database/migrations/…_create_prestamos_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('prestamos', function (Blueprint $table) {
            $table->id();
            $table->foreignId('libro_id')->constrained('libros');
            $table->string('ru', 10);
            $table->string('estudiante');
            $table->date('fecha_prestamo');
            $table->date('fecha_limite');
            $table->date('fecha_devolucion')->nullable();
            $table->unsignedInteger('dias_retraso')->default(0);
            $table->decimal('multa', 8, 2)->default(0);
            $table->string('registrado_por');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('prestamos');
    }
};
```

#### app/Models/Libro.php
```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Libro extends Model
{
    protected $fillable = ['codigo', 'isbn', 'titulo', 'autor', 'editorial', 'anio', 'ejemplares'];

    protected function casts(): array
    {
        return ['ejemplares' => 'integer', 'anio' => 'integer'];
    }

    public function prestamos()
    {
        return $this->hasMany(Prestamo::class);
    }

    public function prestados()
    {
        return $this->prestamos()->whereNull('fecha_devolucion')->count();
    }
}
```

#### app/Models/Prestamo.php
```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Prestamo extends Model
{
    protected $fillable = ['libro_id', 'ru', 'estudiante', 'fecha_prestamo', 'fecha_limite',
                           'fecha_devolucion', 'dias_retraso', 'multa', 'registrado_por'];

    protected function casts(): array
    {
        return [
            'fecha_prestamo' => 'date:Y-m-d',
            'fecha_limite' => 'date:Y-m-d',
            'fecha_devolucion' => 'date:Y-m-d',
            'dias_retraso' => 'integer',
            'multa' => 'float',
        ];
    }

    public function libro()
    {
        return $this->belongsTo(Libro::class);
    }
}
```

#### app/Services/Carnet.php (cliente TCP en PHP)
```php
<?php

namespace App\Services;

class Carnet
{
    public static function validar($ru)
    {
        $socket = @fsockopen('127.0.0.1', 5002, $errno, $errstr, 3);
        if (!$socket) {
            return ['estado' => 'caido', 'mensaje' => 'El servidor de carnets (TCP) no responde'];
        }
        fwrite($socket, "validar:" . $ru . "\n");
        $respuesta = trim(fgets($socket));
        fclose($socket);

        $partes = explode(':', $respuesta);
        if ($partes[0] == 'valido') {
            return ['estado' => 'valido', 'nombre' => $partes[1], 'carrera' => $partes[2]];
        }
        if ($partes[0] == 'bloqueado') {
            return ['estado' => 'bloqueado', 'mensaje' => 'El estudiante esta ' . $partes[1]];
        }
        return ['estado' => 'invalido', 'mensaje' => 'El RU ' . $ru . ' no esta registrado'];
    }
}
```

#### app/Services/BibliotecaNacional.php (cliente SOAP en PHP)
```php
<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class BibliotecaNacional
{
    public static function consultar($isbn)
    {
        $url = env('SOAP_BIBLIOTECA', 'http://localhost:51305/BibliotecaNacional.asmx');
        $sobre = '<?xml version="1.0" encoding="utf-8"?>'
            . '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>'
            . '<ConsultarIsbn xmlns="http://tempuri.org/"><isbn>' . htmlspecialchars($isbn) . '</isbn></ConsultarIsbn>'
            . '</soap:Body></soap:Envelope>';

        try {
            $r = Http::timeout(5)
                ->withHeaders(['SOAPAction' => '"http://tempuri.org/ConsultarIsbn"'])
                ->withBody($sobre, 'text/xml; charset=utf-8')
                ->post($url);
        } catch (\Exception $e) {
            return ['estado' => 'caido', 'mensaje' => 'El servicio SOAP de la Biblioteca Nacional no responde'];
        }

        $xml = simplexml_load_string($r->body());
        if ($xml === false) {
            return ['estado' => 'caido', 'mensaje' => 'Respuesta SOAP invalida'];
        }
        $body = $xml->children('http://schemas.xmlsoap.org/soap/envelope/')->Body;
        $fault = $body->children('http://schemas.xmlsoap.org/soap/envelope/')->Fault;
        if ($fault->count() > 0) {
            return ['estado' => 'error', 'mensaje' => (string) $fault->children()->faultstring];
        }
        $f = $body->children('http://tempuri.org/')->ConsultarIsbnResponse->ConsultarIsbnResult;
        if ((string) $f->Existe !== 'true') {
            return ['estado' => 'no_existe', 'mensaje' => 'El ISBN ' . $isbn . ' no existe en la Biblioteca Nacional'];
        }
        return [
            'estado' => 'ok',
            'titulo' => (string) $f->Titulo,
            'autor' => (string) $f->Autor,
            'editorial' => (string) $f->Editorial,
            'anio' => (int) $f->Anio,
        ];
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
        $usuario = User::where('email', $request->email)->first();
        if ($usuario == null) {
            return response()->json(['mensaje' => 'usuario invalido'], 400);
        }
        if (!Hash::check($request->password, $usuario->password)) {
            return response()->json(['mensaje' => 'Contraseña invalida'], 400);
        }

        $key = env('JWT_SECRET');
        $algoritmo = env('JWT_ALGORITHM');
        $time = time();
        $payload = [
            'iat' => $time,
            'exp' => $time + (60 * 60),
            'data' => [
                'user_id' => $usuario->id,
                'email' => $usuario->email,
                'name' => $usuario->name,
                'role' => $usuario->role
            ],
        ];
        $jwt = JWT::encode($payload, $key, $algoritmo);

        return response()->json([
            'mensaje' => 'Se logró autenticar al usuario',
            'token' => $jwt,
            'type' => 'bearer',
            'expires' => $time + (60 * 60),
            'usuario' => $usuario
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
            $autorizacion = $request->header('Authorization');
            $jwt = substr($autorizacion, 7);
            $key = env('JWT_SECRET');
            $algoritmo = env('JWT_ALGORITHM');
            $datos = JWT::decode($jwt, new Key($key, $algoritmo));
            $request->attributes->add(['user' => $datos->data]);
        } catch (\Exception $e) {
            return response()->json(['status' => 'No autorizado ' . $e->getMessage()], 401);
        }
        return $next($request);
    }
}
```

#### app/Http/Controllers/LibroController.php
```php
<?php

namespace App\Http\Controllers;

use App\Models\Libro;
use App\Services\BibliotecaNacional;
use Illuminate\Http\Request;

class LibroController extends Controller
{
    public function index()
    {
        $libros = Libro::orderBy('titulo')->get()->map(function ($l) {
            $l->disponibles = $l->ejemplares - $l->prestados();
            return $l;
        });
        return response()->json($libros, 200);
    }

    public function store(Request $request)
    {
        if ($request->attributes->get('user')->role !== 'admin') {
            return response()->json(['message' => 'Acceso denegado'], 403);
        }
        $datos = $request->validate([
            'codigo' => 'required|string|max:20|unique:libros,codigo',
            'isbn' => 'required|string|unique:libros,isbn',
            'ejemplares' => 'required|integer|min:1',
        ]);

        $ficha = BibliotecaNacional::consultar($datos['isbn']);
        if ($ficha['estado'] == 'caido') {
            return response()->json(['message' => $ficha['mensaje']], 503);
        }
        if ($ficha['estado'] != 'ok') {
            return response()->json(['message' => $ficha['mensaje']], 422);
        }

        $libro = Libro::create([
            'codigo' => $datos['codigo'],
            'isbn' => $datos['isbn'],
            'ejemplares' => $datos['ejemplares'],
            'titulo' => $ficha['titulo'],
            'autor' => $ficha['autor'],
            'editorial' => $ficha['editorial'],
            'anio' => $ficha['anio'],
        ]);
        return response()->json($libro, 201);
    }

    public function show($codigo)
    {
        $libro = Libro::where('codigo', $codigo)->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $codigo], 404);
        }
        $libro->disponibles = $libro->ejemplares - $libro->prestados();
        return response()->json($libro, 200);
    }

    public function update(Request $request, $codigo)
    {
        if ($request->attributes->get('user')->role !== 'admin') {
            return response()->json(['message' => 'Acceso denegado'], 403);
        }
        $libro = Libro::where('codigo', $codigo)->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $codigo], 404);
        }
        $datos = $request->validate(['ejemplares' => 'required|integer|min:1']);
        if ($datos['ejemplares'] < $libro->prestados()) {
            return response()->json(['message' => 'Hay ' . $libro->prestados() . ' ejemplares prestados'], 422);
        }
        $libro->update($datos);
        return response()->json($libro, 200);
    }

    public function destroy(Request $request, $codigo)
    {
        if ($request->attributes->get('user')->role !== 'admin') {
            return response()->json(['message' => 'Acceso denegado'], 403);
        }
        $libro = Libro::where('codigo', $codigo)->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $codigo], 404);
        }
        if ($libro->prestamos()->exists()) {
            return response()->json(['message' => 'El libro tiene prestamos registrados'], 409);
        }
        $libro->delete();
        return response()->json(['message' => 'Libro eliminado'], 200);
    }
}
```

#### app/Http/Controllers/PrestamoController.php
```php
<?php

namespace App\Http\Controllers;

use App\Models\Libro;
use App\Models\Prestamo;
use App\Services\Carnet;
use Carbon\Carbon;
use Illuminate\Http\Request;

class PrestamoController extends Controller
{
    const DIAS_PRESTAMO = 7;
    const MAXIMO_LIBROS = 3;
    const MULTA_POR_DIA = 2;

    public function index(Request $request)
    {
        $consulta = Prestamo::with('libro')->orderBy('id');
        if ($request->filled('ru')) {
            $consulta->where('ru', $request->ru);
        }
        if ($request->query('activos') == '1') {
            $consulta->whereNull('fecha_devolucion');
        }
        return response()->json($consulta->get(), 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ru' => 'required|string|max:10',
            'codigo' => 'required|string',
            'fecha' => 'nullable|date',
        ]);

        $libro = Libro::where('codigo', $datos['codigo'])->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $datos['codigo']], 404);
        }

        $carnet = Carnet::validar($datos['ru']);
        if ($carnet['estado'] == 'caido') {
            return response()->json(['message' => $carnet['mensaje']], 503);
        }
        if ($carnet['estado'] != 'valido') {
            return response()->json(['message' => $carnet['mensaje']], 422);
        }

        $activos = Prestamo::where('ru', $datos['ru'])->whereNull('fecha_devolucion');
        if ((clone $activos)->where('libro_id', $libro->id)->exists()) {
            return response()->json(['message' => 'El estudiante ya tiene prestado ' . $libro->titulo], 409);
        }
        if ($activos->count() >= self::MAXIMO_LIBROS) {
            return response()->json(['message' => 'No puede tener mas de ' . self::MAXIMO_LIBROS . ' libros prestados'], 422);
        }
        if ($libro->prestados() >= $libro->ejemplares) {
            return response()->json(['message' => 'No hay ejemplares disponibles de ' . $libro->titulo], 409);
        }

        $hoy = isset($datos['fecha']) ? Carbon::parse($datos['fecha']) : Carbon::today();
        $prestamo = Prestamo::create([
            'libro_id' => $libro->id,
            'ru' => $datos['ru'],
            'estudiante' => $carnet['nombre'],
            'fecha_prestamo' => $hoy->toDateString(),
            'fecha_limite' => $hoy->copy()->addDays(self::DIAS_PRESTAMO)->toDateString(),
            'registrado_por' => $request->attributes->get('user')->email,
        ]);
        return response()->json($prestamo->load('libro'), 201);
    }

    public function show($id)
    {
        $prestamo = Prestamo::with('libro')->find($id);
        if (!$prestamo) {
            return response()->json(['message' => 'No existe el prestamo ' . $id], 404);
        }
        return response()->json($prestamo, 200);
    }

    public function devolver(Request $request, $id)
    {
        $prestamo = Prestamo::find($id);
        if (!$prestamo) {
            return response()->json(['message' => 'No existe el prestamo ' . $id], 404);
        }
        if ($prestamo->fecha_devolucion) {
            return response()->json(['message' => 'El prestamo ya fue devuelto'], 409);
        }
        $request->validate(['fecha' => 'nullable|date']);

        $devolucion = $request->filled('fecha') ? Carbon::parse($request->fecha) : Carbon::today();
        if ($devolucion->lt($prestamo->fecha_prestamo)) {
            return response()->json(['message' => 'La fecha de devolucion es anterior al prestamo'], 422);
        }
        $dias = $devolucion->gt($prestamo->fecha_limite) ? (int) $prestamo->fecha_limite->diffInDays($devolucion) : 0;

        $prestamo->update([
            'fecha_devolucion' => $devolucion->toDateString(),
            'dias_retraso' => $dias,
            'multa' => $dias * self::MULTA_POR_DIA,
        ]);
        return response()->json($prestamo->fresh(), 200);
    }
}
```

#### database/seeders/DatabaseSeeder.php
```php
<?php

namespace Database\Seeders;

use App\Models\Libro;
use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => 'Administrador', 'email' => 'admin@usfx.bo', 'role' => 'admin']);
        User::factory()->create(['name' => 'Bibliotecario', 'email' => 'bibliotecario@usfx.bo', 'role' => 'bibliotecario']);

        Libro::create(['codigo' => 'L001', 'isbn' => '9786070000001', 'titulo' => 'Sistemas Distribuidos', 'autor' => 'Andrew Tanenbaum', 'editorial' => 'Pearson', 'anio' => 2008, 'ejemplares' => 2]);
        Libro::create(['codigo' => 'L002', 'isbn' => '9786070000002', 'titulo' => 'Redes de Computadoras', 'autor' => 'Andrew Tanenbaum', 'editorial' => 'Pearson', 'anio' => 2012, 'ejemplares' => 3]);
        Libro::create(['codigo' => 'L003', 'isbn' => '9786070000003', 'titulo' => 'Ingenieria de Software', 'autor' => 'Ian Sommerville', 'editorial' => 'Addison Wesley', 'anio' => 2011, 'ejemplares' => 1]);
    }
}
```

#### routes/api.php
```php
<?php

use App\Http\Controllers\LibroController;
use App\Http\Controllers\LoginController;
use App\Http\Controllers\PrestamoController;
use App\Http\Middleware\JwtMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::apiResource('libros', LibroController::class)->parameters(['libros' => 'codigo']);
    Route::apiResource('prestamos', PrestamoController::class)->only(['index', 'store', 'show']);
    Route::put('/prestamos/{id}/devolver', [PrestamoController::class, 'devolver']);
});
```

#### public/biblioteca.html
```html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Biblioteca</title>
  <style>
    body { font-family: Arial, sans-serif; max-width: 950px; margin: 20px auto; }
    section { border: 1px solid #999; padding: 10px; margin-bottom: 15px; }
    table { border-collapse: collapse; width: 100%; margin-top: 8px; }
    th, td { border: 1px solid #999; padding: 5px; text-align: left; }
    input { padding: 4px; }
    #mensaje { font-weight: bold; min-height: 20px; }
  </style>
</head>
<body>
  <h2>Biblioteca universitaria</h2>
  <div id="mensaje"></div>

  <section>
    <h3>Catalogo (GraphQL - Node)</h3>
    Buscar: <input id="texto" placeholder="titulo o autor">
    <button onclick="buscar()">Buscar</button>
    <table>
      <thead><tr><th>Codigo</th><th>Titulo</th><th>Autor</th><th>Disponibles</th></tr></thead>
      <tbody id="libros"></tbody>
    </table>
  </section>

  <section>
    <h3>Mostrador (REST - Laravel con JWT)</h3>
    Email: <input id="email" value="bibliotecario@usfx.bo">
    Password: <input id="password" type="password" value="password">
    <button onclick="login()">Entrar</button> <span id="usuario"></span>
    <p>
      RU: <input id="ru" value="111111" size="8">
      Codigo del libro: <input id="codigo" value="L001" size="6">
      <button onclick="prestar()">Prestar</button>
    </p>
    <p>
      Id del prestamo: <input id="idPrestamo" size="4">
      Fecha de devolucion: <input id="fecha" type="date">
      <button onclick="devolver()">Devolver</button>
    </p>
  </section>

  <section>
    <h3>Prestamos del estudiante (GraphQL)</h3>
    <button onclick="prestamosDe()">Ver prestamos del RU</button>
    <table>
      <thead><tr><th>Id</th><th>Libro</th><th>Prestado</th><th>Limite</th><th>Devuelto</th><th>Multa</th></tr></thead>
      <tbody id="prestamos"></tbody>
    </table>
  </section>

  <script>
    const API = '/api';
    const GRAPHQL = 'http://localhost:4000/graphql';
    let token = '';

    function mostrar(texto, error) {
      const m = document.getElementById('mensaje');
      m.textContent = texto;
      m.style.color = error ? 'red' : 'green';
    }

    async function rest(metodo, ruta, cuerpo) {
      const r = await fetch(API + ruta, {
        method: metodo,
        headers: { 'Content-Type': 'application/json', Accept: 'application/json', Authorization: 'Bearer ' + token },
        body: cuerpo ? JSON.stringify(cuerpo) : undefined
      });
      const datos = await r.json();
      if (!r.ok) throw new Error('Error ' + r.status + ': ' + (datos.message || datos.mensaje || datos.status));
      return datos;
    }

    async function graphql(query, variables) {
      const r = await fetch(GRAPHQL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ query, variables })
      });
      const d = await r.json();
      if (d.errors) throw new Error(d.errors[0].message);
      return d.data;
    }

    async function buscar() {
      try {
        const d = await graphql('query($t:String){ libros(texto:$t){ codigo titulo autor disponibles } }',
                                { t: document.getElementById('texto').value });
        document.getElementById('libros').innerHTML = d.libros.map(l =>
          `<tr><td>${l.codigo}</td><td>${l.titulo}</td><td>${l.autor}</td><td>${l.disponibles}</td></tr>`).join('');
      } catch (e) { mostrar('Catalogo: ' + e.message, true); }
    }

    async function login() {
      try {
        const d = await rest('POST', '/login', {
          email: document.getElementById('email').value,
          password: document.getElementById('password').value
        });
        token = d.token;
        document.getElementById('usuario').textContent = d.usuario.name + ' (' + d.usuario.role + ')';
        mostrar(d.mensaje, false);
      } catch (e) { mostrar(e.message, true); }
    }

    async function prestar() {
      try {
        const p = await rest('POST', '/prestamos', {
          ru: document.getElementById('ru').value,
          codigo: document.getElementById('codigo').value
        });
        document.getElementById('idPrestamo').value = p.id;
        mostrar(`Prestamo ${p.id}: "${p.libro.titulo}" a ${p.estudiante}, devolver hasta ${p.fecha_limite}`, false);
        buscar();
        prestamosDe();
      } catch (e) { mostrar(e.message, true); }
    }

    async function devolver() {
      try {
        const fecha = document.getElementById('fecha').value;
        const p = await rest('PUT', '/prestamos/' + document.getElementById('idPrestamo').value + '/devolver',
                             fecha ? { fecha } : {});
        mostrar(p.multa > 0
          ? `Devuelto con ${p.dias_retraso} dias de retraso: multa Bs ${p.multa} (registrarla en el mostrador Java)`
          : 'Devuelto a tiempo, sin multa', p.multa > 0);
        buscar();
        prestamosDe();
      } catch (e) { mostrar(e.message, true); }
    }

    async function prestamosDe() {
      try {
        const d = await graphql(`query($ru:String!){ prestamosDe(ru:$ru){
                                   id fecha_prestamo fecha_limite fecha_devolucion multa libro { titulo } } }`,
                                { ru: document.getElementById('ru').value });
        document.getElementById('prestamos').innerHTML = d.prestamosDe.map(p =>
          `<tr><td>${p.id}</td><td>${p.libro.titulo}</td><td>${p.fecha_prestamo}</td><td>${p.fecha_limite}</td>
           <td>${p.fecha_devolucion || '-'}</td><td>${p.multa}</td></tr>`).join('');
      } catch (e) { mostrar('Prestamos: ' + e.message, true); }
    }

    buscar();
  </script>
</body>
</html>
```

### GraphQL en Node

#### database.js
```js
const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_biblioteca', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Libro = sequelize.define('Libro', {
  codigo:     Sequelize.STRING,
  isbn:       Sequelize.STRING,
  titulo:     Sequelize.STRING,
  autor:      Sequelize.STRING,
  editorial:  Sequelize.STRING,
  anio:       Sequelize.INTEGER,
  ejemplares: Sequelize.INTEGER
}, { tableName: 'libros', timestamps: false });

const Prestamo = sequelize.define('Prestamo', {
  libro_id:         Sequelize.INTEGER,
  ru:               Sequelize.STRING,
  estudiante:       Sequelize.STRING,
  fecha_prestamo:   Sequelize.DATEONLY,
  fecha_limite:     Sequelize.DATEONLY,
  fecha_devolucion: Sequelize.DATEONLY,
  dias_retraso:     Sequelize.INTEGER,
  multa:            Sequelize.FLOAT
}, { tableName: 'prestamos', timestamps: false });

Libro.hasMany(Prestamo, { foreignKey: 'libro_id' });
Prestamo.belongsTo(Libro, { foreignKey: 'libro_id' });

module.exports = { sequelize, Libro, Prestamo };
```

#### schema.js
```js
const {
  GraphQLObjectType, GraphQLString, GraphQLFloat, GraphQLInt, GraphQLBoolean,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Op } = require('sequelize');
const { Libro, Prestamo } = require('./database');

async function prestados(libroId) {
  return Prestamo.count({ where: { libro_id: libroId, fecha_devolucion: null } });
}

const LibroType = new GraphQLObjectType({
  name: 'Libro',
  fields: () => ({
    codigo:      { type: GraphQLString },
    isbn:        { type: GraphQLString },
    titulo:      { type: GraphQLString },
    autor:       { type: GraphQLString },
    editorial:   { type: GraphQLString },
    anio:        { type: GraphQLInt },
    ejemplares:  { type: GraphQLInt },
    disponibles: { type: GraphQLInt, resolve: async (l) => l.ejemplares - await prestados(l.id) },
    vecesPrestado: { type: GraphQLInt, resolve: (l) => Prestamo.count({ where: { libro_id: l.id } }) }
  })
});

const PrestamoType = new GraphQLObjectType({
  name: 'Prestamo',
  fields: () => ({
    id:               { type: GraphQLInt },
    ru:               { type: GraphQLString },
    estudiante:       { type: GraphQLString },
    fecha_prestamo:   { type: GraphQLString },
    fecha_limite:     { type: GraphQLString },
    fecha_devolucion: { type: GraphQLString },
    multa:            { type: GraphQLFloat },
    vencido: {
      type: GraphQLBoolean,
      resolve: (p) => !p.fecha_devolucion && p.fecha_limite < new Date().toISOString().substring(0, 10)
    },
    libro: { type: LibroType, resolve: (p) => Libro.findByPk(p.libro_id) }
  })
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    libros: {
      type: new GraphQLList(LibroType),
      args: { texto: { type: GraphQLString } },
      resolve(parent, args) {
        const where = {};
        if (args.texto) {
          where[Op.or] = [
            { titulo: { [Op.like]: '%' + args.texto + '%' } },
            { autor: { [Op.like]: '%' + args.texto + '%' } }
          ];
        }
        return Libro.findAll({ where, order: [['titulo', 'ASC']] });
      }
    },
    libro: {
      type: LibroType,
      args: { codigo: { type: new GraphQLNonNull(GraphQLString) } },
      async resolve(parent, args) {
        const l = await Libro.findOne({ where: { codigo: args.codigo } });
        if (!l) throw new Error('No existe el libro ' + args.codigo);
        return l;
      }
    },
    prestamosDe: {
      type: new GraphQLList(PrestamoType),
      args: { ru: { type: new GraphQLNonNull(GraphQLString) }, activos: { type: GraphQLBoolean } },
      resolve(parent, args) {
        const where = { ru: args.ru };
        if (args.activos) where.fecha_devolucion = null;
        return Prestamo.findAll({ where, order: [['id', 'ASC']] });
      }
    },
    masPrestados: {
      type: new GraphQLList(LibroType),
      args: { limite: { type: GraphQLInt } },
      async resolve(parent, args) {
        const libros = await Libro.findAll();
        const conteo = await Promise.all(libros.map(l => Prestamo.count({ where: { libro_id: l.id } })));
        return libros
          .map((l, i) => ({ l, n: conteo[i] }))
          .sort((a, b) => b.n - a.n)
          .slice(0, args.limite || 5)
          .map(x => x.l);
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery });
```

#### server.js
```js
const express = require('express');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const { sequelize } = require('./database');

const app = express();
const PUERTO = 4000;

app.use((req, res, next) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  app.listen(PUERTO, () => console.log(`Catalogo GraphQL en http://localhost:${PUERTO}/graphql`));
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
```

---

## Variantes que puede pedir el docente
| Si piden… | Cambia esto |
|---|---|
| Cliente Forms en vez de web | Login y préstamos como el [ejercicio 9](../9-transporte/README.md); catálogo con el método `GraphQL()` del [ejercicio 10](../10-clinica/README.md); ISBN con *Referencia de servicio* al ASMX |
| Que la multa se registre sola al devolver (sin el mostrador) | Laravel no habla RMI: hazlo con un **socket TCP** nuevo en Java que reciba `multa:RU:monto` y llame al RMI (puente), o pasa las multas a la API REST |
| Que la bitácora también reciba los préstamos | En `PrestamoController@store`: `$s = fsockopen('udp://127.0.0.1', 6789); fwrite($s, "prestamo:$ru:$codigo"); fclose($s);` |
| Reservar un libro sin ejemplares | Tabla `reservas` + al devolver, avisar por JGroups/bitácora al primero de la lista |
| Mutation en el GraphQL (préstamo desde el catálogo) | El resolver hace `fetch` a `POST /api/prestamos` con token, como `laravel.js` del [ejercicio 10](../10-clinica/README.md) |
| RMI en dos PCs | `LocateRegistry.getRegistry("IP_DEL_SERVIDOR", 1099)` en el cliente y `java.rmi.server.hostname` en el servidor ([00-preparacion E](../../00-preparacion/README.md#e-dos-computadoras-en-red)) |
