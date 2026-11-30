# Ejercicio 14 · Examen final integrado: venta de pasajes aéreos (Java + Laravel + Node + C#)

[← Ejercicios](../README.md) · [Índice](../../README.md) · **[TIPO EXAMEN FINAL, MEZCLADO]** · probado (todo menos el C#)

Es el formato del final del semestre pasado (un **solo sistema** con un diagrama), pero mezclando todas las tecnologías en **la misma cadena**. Lo nuevo frente a los otros ejercicios:
- **Java llama a GraphQL y a un REST con token.**
- **Si el pago se rechaza, se anula** lo que ya se registró en otro servicio.
- Hay **dos servidores RMI**, uno llama al otro.
- Hay **roles** con su propio middleware.
- Hay **estados que solo avanzan**.
- Antifraude **cuenta cobros por día**.

> Si quieres practicarlo sin ver la solución: el enunciado está abajo; resuélvelo y recién después compara con los archivos.

## ¿En qué programa hago cada parte?

| Pieza | Programa y dónde crearla | Cómo se corre |
|---|---|---|
| `parte-java` (13 clases) | NetBeans → *Java with Ant → Java Application* `C:\examen\java\Aerolinea`, sin Main Class + **Libraries → Add JAR/Folder** con el jar de JGroups ([cómo](../../GUIA-PROGRAMAS.md#2-netbeans-java-sockets-rmi-jgroups-restsoap-java)) | `Shift + F6` en el orden de abajo |
| `migracion-soap-csharp` | Visual Studio (morado) → *Sitio web vacío de ASP.NET (.NET Framework)* → *Servicio web (ASMX)* llamado **Migracion**, puerto fijo **51305** ([cómo](../../GUIA-PROGRAMAS.md#31-servicio-soap-asmx--como-el-docente-app_code)) | `Ctrl + F5` |
| `migracion-soap-java` (si no hay Visual Studio) | NetBeans, otro proyecto | `Shift + F6` en `ServidorMigracion` (puerto 8086) |
| `pasajeros-laravel` | VS Code → `nuevo-laravel.bat pasajeros` ([cómo](../../GUIA-PROGRAMAS.md#42-laravel-dónde-va-cada-archivo)) | `migrate:fresh --seed` y `serve` |
| `vuelos-graphql-node` | VS Code → `nuevo-node.bat vuelos` ([cómo](../../GUIA-PROGRAMAS.md#43-node)) | `node server.js` |
| `vuelos-graphql-node/public/pantalla.html` | Va dentro del Node | `http://localhost:4000/pantalla.html` |
| `app-aeropuerto-forms` | Visual Studio → *Windows Forms (.NET Framework)* + `System.Web.Extensions`, o abrir `proyecto-vs/ClienteForms.sln` ([cómo](../../GUIA-PROGRAMAS.md#32-cliente-windows-forms)) | `F5` |

## Enunciado

**Ejercicio 1 (60 puntos): Micro-sistema de venta de pasajes aéreos integrado.** Una aerolínea vende pasajes, cobra al pasajero a través de su banco, registra el manifiesto con control migratorio y publica el estado de los vuelos.

```
                       MOSTRADORES (JGroups)        SEGIP (TCP :5002)
                              ^ 6: PASAJERO:...       ^ 1: ci:numero
                              |                      /
 Cliente Turista --Comprar--> Servidor Aerolínea (RMI :1099) --5: Cobrar()--> BANCO (RMI :1100) --riesgo--> ANTIFRAUDE (UDP :6789)
   (RMI Java)                 |              \
                   2: vuelo() |               \ 3: POST /pasajeros (JWT)
                              v                v
 App Aeropuerto --GraphQL--> SERVICIO VUELOS --GET+token--> API PASAJEROS (Laravel :8000) --4: SOAP--> MIGRACIÓN (C# ASMX)
  (C# Forms) ---------------------------REST + JWT------------^
 Pantalla web --GraphQL--> SERVICIO VUELOS (Node :4000)
```

1. **Cliente Turista** (RMI): `Boleto ComprarPasaje(ci, codigoVuelo, asientos)` e imprime el boleto.
2. **Servidor Aerolínea** (RMI, `Aerolinea`), en este orden:
   1. **SEGIP** (TCP) `ci:numero` → `valido:NOMBRE:EDAD` / `invalido`.
   2. **SERVICIO VUELOS** (GraphQL **desde Java**) `vuelo(codigo){ precio disponibles estado }`: debe existir, estar `programado` y tener asientos.
   3. Monto = precio × asientos; 65 años o más → 30 % de descuento.
   4. **API PASAJEROS** `POST /api/pasajeros` (JWT, usuario de rol `sistema`) → queda `pendiente`.
   5. **BANCO** (RMI) `Pago Cobrar(ci, montoBs)`. Aprobado → `PUT /api/pasajeros/{id}/confirmar`; rechazado → `DELETE /api/pasajeros/{id}` (anular).
   6. Confirmado → **JGroups** grupo `mostradores`: `PASAJERO:vuelo:ci:nombre:asientos`.
3. **BANCO** (RMI): consulta **ANTIFRAUDE** (UDP) `riesgo:ci-monto` → `alto` si monto > 5000 o si el CI ya tuvo 3 cobros hoy; aprueba si riesgo bajo y saldo alcanza.
4. **API PASAJEROS** (Laravel + JWT, roles `admin`, `sistema`, `operador`): al registrar consulta **MIGRACIÓN** por SOAP (arraigo → 422; caído → 503); CI repetido en el vuelo → 409; solo `sistema`/`admin` registran, confirman y anulan (403); solo se anula un `pendiente` (409); `operador`/`admin` abordan, solo si está `confirmado` (422).
5. **MIGRACIÓN** (SOAP C#): `Resultado VerificarArraigo(string ci)` → `{Arraigo, Motivo}`; CI vacío o no numérico → `SoapException`.
6. **SERVICIO VUELOS** (GraphQL Node, tabla propia `vuelos`): `disponibles` = capacidad − asientos pendientes/confirmados/abordados (los pide al REST con su token). `cambiarEstado`: programado → abordando → despegado, o → cancelado; no despega si hay confirmados sin abordar.
7. **MOSTRADORES** (JGroups): muestran cada pasajero; `/manifiesto VUELO`, `/quien`; el que llega tarde recibe el manifiesto.
8. **App Aeropuerto** (C# Forms): login (REST), vuelos en DataGridView (GraphQL), abordar (REST), cambiar estado (GraphQL).

**Clases:** `Pago {aprobado, codigoAutorizacion, motivo}`, `Boleto {confirmado, codigoReserva, pasajero, vuelo, asientos, montoBs, motivo}`. Códigos R-0001… (reserva) y A-0001… (autorización). Motivos de rechazo: "CI inválido", "Vuelo inexistente", "Vuelo no disponible", "Asientos insuficientes", "Pasajero con arraigo", "Pasajero ya registrado", "Riesgo alto", "Saldo insuficiente", "Servicio X no disponible".

**Ejercicio 2 (10 puntos):** pantalla pública HTML que consulta el GraphQL cada 10 s, resalta cancelados y avisa si el servicio no responde.

Datos:

| CI | SEGIP | Edad | Migración | Saldo |
|---|---|---|---|---|
| 1001 | ANA FLORES | 30 | libre | 3000 |
| 1002 | PEDRO ROJAS | 70 | libre | 2000 |
| 1003 | LUIS VARGAS | 45 | **arraigo** | 9000 |
| 1004 | CARLA MENDOZA | 25 | libre | **200** |
| 1005 | JORGE QUISPE | 52 | libre | 12000 |

| Vuelo | Ruta | Precio | Capacidad | Estado |
|---|---|---|---|---|
| OB-101 | Sucre - La Paz | 450 | 4 | programado |
| OB-202 | Sucre - Santa Cruz | 520 | 3 | programado |
| OB-303 | La Paz - Cobija | 980 | 2 | programado |
| OB-404 | Sucre - Tarija | 400 | 5 | **cancelado** |
| OB-505 | Sucre - Cochabamba | 350 | 6 | programado |

Usuarios de la API (clave `password`): `admin@aeropuerto.bo`, `sistema@aeropuerto.bo` (lo usan Java y Node), `operador@aeropuerto.bo`.

## Por dónde empiezo (orden en el examen)
| # | Qué | Depende de | Tiempo |
|---|---|---|---|
| 0 | XAMPP, bases `bd_pasajeros` y `bd_vuelos`, `nuevo-laravel.bat`, `nuevo-node.bat`, proyecto NetBeans con el jar | — | 10 min |
| 1 | `ServidorSegip` (TCP) y `ServidorAntifraude` (UDP) | nadie | 15 min |
| 2 | `Pago`, `IBanco`, `Banco`, `ServidorBanco` (RMI 1100) | 1 | 15 min |
| 3 | SOAP **Migración** | nadie | 10 min |
| 4 | **Laravel**: login + JWT + `RolMiddleware` + pasajeros (con SOAP). Probar en Postman | 3 | 35 min |
| 5 | **GraphQL** vuelos (con `pasajeros.js` que llama al REST) | 4 | 20 min |
| 6 | `ClienteHttp`, `Boleto`, `IAerolinea`, `Aerolinea` **sin JGroups**, `ServidorAerolinea`, `ClienteTurista` | 1, 2, 4, 5 | 30 min |
| 7 | `Mostrador` (JGroups) y el `avisar` en Aerolinea | 6 | 15 min |
| 8 | App Forms y pantalla web | 4, 5 | 20 min |
| 9 | Prueba de cada motivo de rechazo y de un servicio apagado | todo | 10 min |

> Si vas corto de tiempo: con 1, 2 y 6 (sin el REST ni GraphQL, poniendo precio y capacidad en un `Map` dentro de `Aerolinea`) ya tienes la parte Java funcionando como el final pasado.

## Paso a paso

### 1. Parte Java (NetBeans)
1. Proyecto `Aerolinea` (*Java with Ant*), sin Main Class. *Libraries → Add JAR/Folder* → jar de JGroups. *Properties → Run → VM Options*: `-Djava.net.preferIPv4Stack=true`.
2. Pega las 13 clases (paquete vacío).
3. Orden (`Shift + F6`): `ServidorSegip` → `ServidorAntifraude` → `ServidorBanco` → (ya con Laravel y Node corriendo) `ServidorAerolinea` → `Mostrador` (una o dos veces) → `ClienteTurista`.

Consola (cada línea en su ventana):
```bat
set CP=out;C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar
javac -cp %CP% -d out *.java
java -cp out ServidorSegip
java -cp out ServidorAntifraude
java -cp out ServidorBanco
java -Djava.net.preferIPv4Stack=true -cp %CP% ServidorAerolinea
java -Djava.net.preferIPv4Stack=true -cp %CP% Mostrador puerta1
java -cp %CP% ClienteTurista
```

### 2. SOAP Migración
Visual Studio: sitio vacío → *Servicio web (ASMX)* `Migracion` → pegar `App_Code/Migracion.cs` → `Ctrl + F5` → puerto 51305 fijo. Probar `http://localhost:51305/Migracion.asmx` → `VerificarArraigo` con `1003`.
Sin Visual Studio: `ServidorMigracion.java` (puerto 8086) y en el `.env` de Laravel `SOAP_MIGRACION=http://localhost:8086/Migracion.asmx`.

### 3. API REST de pasajeros (Laravel)
```bat
C:\guia\00-preparacion\sin-internet\nuevo-laravel.bat pasajeros
cd C:\examen\pasajeros
```
`.env`: `DB_DATABASE=bd_pasajeros` (y `SOAP_MIGRACION` si no es 51305).
```bash
php artisan install:api
php artisan make:migration add_role_to_users_table --table=users
php artisan make:model Pasajero -m
php artisan make:controller PasajeroController
php artisan make:controller LoginController
php artisan make:middleware JwtMiddleware
php artisan make:middleware RolMiddleware
```
Crear `app/Services/Migracion.php` a mano. Pegar todo y:
```bash
php artisan migrate:fresh --seed
php artisan serve
```

### 4. GraphQL de vuelos (Node)
```bat
C:\guia\00-preparacion\sin-internet\nuevo-node.bat vuelos
cd C:\examen\vuelos
```
Base `bd_vuelos` creada en phpMyAdmin. Copiar `database.js`, `pasajeros.js`, `schema.js`, `server.js` y la carpeta `public`. `node server.js` crea la tabla y los 5 vuelos.

### 5. Clientes
- Turista: `ClienteTurista` (consola).
- Operador: App Forms (login `operador@aeropuerto.bo`).
- Pantalla: `http://localhost:4000/pantalla.html`.

## Pruebas (corrida real)
**Cliente Turista** (en este orden, con todo encendido):
```
9999 OB-101 1   RECHAZADO (OB-101): CI inválido
1001 XX-9   1   RECHAZADO (XX-9): Vuelo inexistente
1001 OB-404 1   RECHAZADO (OB-404): Vuelo no disponible
1001 OB-303 3   RECHAZADO (OB-303): Asientos insuficientes
1003 OB-101 1   RECHAZADO (OB-101): Pasajero con arraigo
1004 OB-101 1   RECHAZADO (OB-101): Saldo insuficiente        (queda "anulado" en la API)
1001 OB-101 2   BOLETO R-0001 | ANA FLORES | vuelo OB-101 | 2 asiento(s) | Bs 900.0
1001 OB-101 1   RECHAZADO (OB-101): Pasajero ya registrado
1002 OB-202 2   BOLETO R-0002 | PEDRO ROJAS | vuelo OB-202 | 2 asiento(s) | Bs 728.0   (70 años: -30 %)
1005 OB-303 1   BOLETO R-0003 | JORGE QUISPE ...
1005 OB-202 1   BOLETO R-0004 | JORGE QUISPE ...
1005 OB-101 1   BOLETO R-0005 | JORGE QUISPE ...
1005 OB-505 1   RECHAZADO (OB-505): Riesgo alto               (4.º cobro del día)
Banco apagado:   RECHAZADO (OB-505): Servicio BANCO no disponible   (y se anula en la API)
GraphQL apagado: RECHAZADO (OB-505): Servicio VUELOS no disponible
```
**Mostradores:** `puerta1` muestra `>>> PASAJERO:OB-101:1001:ANA FLORES:2` y los demás al instante; `puerta2`, que entra al final, recibe `** Manifiesto recibido: [OB-303, OB-202, OB-101]` y `/manifiesto OB-101` lista a ANA FLORES y JORGE QUISPE.

**API** (`GET /api/pasajeros` con token):
```
1 1001 OB-101 anulado      (prueba manual: POST y luego DELETE)
2 1004 OB-101 anulado      (saldo insuficiente)
3 1001 OB-101 confirmado   R-0001 A-0001
...
8 1005 OB-505 anulado      (riesgo alto)
```
| Petición | Con | Resultado |
|---|---|---|
| `GET /api/pasajeros` | sin token | 401 |
| `POST /api/pasajeros` | operador | 403 `Acceso denegado para el rol operador` |
| `POST` con `ci: 1003` | sistema | 422 `Pasajero con arraigo: Orden judicial de arraigo` |
| `POST` con `ci: ab` | sistema | 422 `El CI debe ser numerico` (*SoapFault*) |
| `POST` repetido | sistema | 409 |
| `PUT /api/pasajeros/1/abordar` (pendiente) | operador | 422 |
| `DELETE` a uno ya anulado | sistema | 409 |

**GraphQL:**
```
vuelos(estado:"programado")      OB-101 ocupados 3 disponibles 1, OB-202 0 disponibles, ...
cambiarEstado OB-101 despegado   "No se puede pasar de programado a despegado"
cambiarEstado OB-101 abordando   ok
cambiarEstado OB-101 despegado   "Hay 2 pasajero(s) confirmados sin abordar"
(abordar los 2 por REST)
cambiarEstado OB-101 despegado   ok
cambiarEstado OB-101 cancelado   "No se puede pasar de despegado a cancelado"
```

---

## Archivos · parte Java

#### ServidorSegip.java (TCP)
```java
import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class ServidorSegip {

    static final int PUERTO = 5002;
    static final Map<String, String> personas = new HashMap<>();

    public static void main(String[] args) {
        personas.put("1001", "ANA FLORES:30");
        personas.put("1002", "PEDRO ROJAS:70");
        personas.put("1003", "LUIS VARGAS:45");
        personas.put("1004", "CARLA MENDOZA:25");
        personas.put("1005", "JORGE QUISPE:52");

        try (ServerSocket server = new ServerSocket(PUERTO)) {
            System.out.println("SEGIP (TCP) en el puerto " + PUERTO);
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
            String respuesta = "invalido";
            if (recibido != null && recibido.startsWith("ci:")) {
                String datos = personas.get(recibido.substring(3).trim());
                if (datos != null) respuesta = "valido:" + datos;
            }
            System.out.println(recibido + "  ->  " + respuesta);
            toClient.println(respuesta);
        } catch (IOException e) {
            System.out.println("Error con un cliente: " + e.getMessage());
        }
    }
}
```

#### ServidorAntifraude.java (UDP, cuenta cobros por día)
```java
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ServidorAntifraude {

    static final int PUERTO = 6789;
    static final double MONTO_MAXIMO = 5000;
    static final int COBROS_POR_DIA = 3;
    static final Map<String, Integer> cobrosHoy = new HashMap<>();

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("ANTIFRAUDE (UDP) en el puerto " + PUERTO);
            byte[] buffer = new byte[1000];
            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);
                String texto = new String(peticion.getData(), 0, peticion.getLength()).trim();
                String respuesta = evaluar(texto);
                System.out.println(texto + "  ->  " + respuesta);
                byte[] datos = respuesta.getBytes();
                socket.send(new DatagramPacket(datos, datos.length, peticion.getAddress(), peticion.getPort()));
            }
        } catch (Exception e) {
            System.out.println("Error en antifraude: " + e.getMessage());
        }
    }

    static String evaluar(String texto) {
        if (!texto.startsWith("riesgo:") || !texto.contains("-")) return "error:formato, use riesgo:ci-monto";
        String[] partes = texto.substring(7).split("-");
        String ci = partes[0];
        double monto;
        try {
            monto = Double.parseDouble(partes[1]);
        } catch (Exception e) {
            return "error:monto invalido";
        }
        String clave = ci + "|" + LocalDate.now();
        int cantidad = cobrosHoy.getOrDefault(clave, 0);
        cobrosHoy.put(clave, cantidad + 1);
        if (monto > MONTO_MAXIMO || cantidad >= COBROS_POR_DIA) return "alto";
        return "bajo";
    }
}
```

#### Pago.java
```java
import java.io.Serializable;

public class Pago implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean aprobado;
    private String codigoAutorizacion;
    private String motivo;

    public Pago(boolean aprobado, String codigoAutorizacion, String motivo) {
        this.aprobado = aprobado;
        this.codigoAutorizacion = codigoAutorizacion;
        this.motivo = motivo;
    }

    public boolean isAprobado() { return aprobado; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public String getMotivo() { return motivo; }

    @Override
    public String toString() {
        return aprobado ? "Pago aprobado " + codigoAutorizacion : "Pago rechazado: " + motivo;
    }
}
```

#### IBanco.java
```java
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IBanco extends Remote {
    Pago Cobrar(String ci, double montoBs) throws RemoteException;
}
```

#### Banco.java (RMI que llama a UDP)
```java
import java.net.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class Banco extends UnicastRemoteObject implements IBanco {

    private final Map<String, Double> saldos = new HashMap<>();
    private int correlativo = 0;

    public Banco() throws RemoteException {
        super();
        saldos.put("1001", 3000.0);
        saldos.put("1002", 2000.0);
        saldos.put("1003", 9000.0);
        saldos.put("1004", 200.0);
        saldos.put("1005", 12000.0);
    }

    private String consultarRiesgo(String ci, double monto) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(3000);
            byte[] datos = ("riesgo:" + ci + "-" + monto).getBytes();
            socket.send(new DatagramPacket(datos, datos.length, InetAddress.getByName("localhost"), 6789));
            byte[] buffer = new byte[100];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);
            return new String(respuesta.getData(), 0, respuesta.getLength()).trim();
        } catch (Exception e) {
            return "caido";
        }
    }

    @Override
    public synchronized Pago Cobrar(String ci, double montoBs) throws RemoteException {
        System.out.println("Cobrar " + ci + " Bs " + montoBs);
        if (!saldos.containsKey(ci)) return new Pago(false, "", "Cliente sin cuenta");
        if (montoBs <= 0) return new Pago(false, "", "Monto invalido");

        String riesgo = consultarRiesgo(ci, montoBs);
        if (riesgo.equals("caido")) return new Pago(false, "", "Servicio ANTIFRAUDE no disponible");
        if (riesgo.equals("alto")) return new Pago(false, "", "Riesgo alto");
        if (saldos.get(ci) < montoBs) return new Pago(false, "", "Saldo insuficiente");

        saldos.put(ci, saldos.get(ci) - montoBs);
        correlativo++;
        String codigo = String.format("A-%04d", correlativo);
        System.out.println("  aprobado " + codigo + ", saldo Bs " + saldos.get(ci));
        return new Pago(true, codigo, "");
    }
}
```

#### ServidorBanco.java (registro en el puerto 1100)
```java
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorBanco {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1100);
            reg.rebind("Banco", new Banco());
            System.out.println("BANCO (RMI) listo en el puerto 1100");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
```

#### Boleto.java
```java
import java.io.Serializable;

public class Boleto implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean confirmado;
    private String codigoReserva;
    private String pasajero;
    private String vuelo;
    private int asientos;
    private double montoBs;
    private String motivo;

    public Boleto(boolean confirmado, String codigoReserva, String pasajero, String vuelo, int asientos, double montoBs, String motivo) {
        this.confirmado = confirmado;
        this.codigoReserva = codigoReserva;
        this.pasajero = pasajero;
        this.vuelo = vuelo;
        this.asientos = asientos;
        this.montoBs = montoBs;
        this.motivo = motivo;
    }

    public static Boleto rechazado(String vuelo, String motivo) {
        return new Boleto(false, "", "", vuelo, 0, 0, motivo);
    }

    public boolean isConfirmado() { return confirmado; }
    public String getCodigoReserva() { return codigoReserva; }
    public String getPasajero() { return pasajero; }
    public String getVuelo() { return vuelo; }
    public int getAsientos() { return asientos; }
    public double getMontoBs() { return montoBs; }
    public String getMotivo() { return motivo; }

    @Override
    public String toString() {
        if (!confirmado) return "RECHAZADO (" + vuelo + "): " + motivo;
        return "BOLETO " + codigoReserva + " | " + pasajero + " | vuelo " + vuelo + " | " + asientos
                + " asiento(s) | Bs " + montoBs;
    }
}
```

#### IAerolinea.java
```java
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IAerolinea extends Remote {
    Boleto ComprarPasaje(String ci, String codigoVuelo, int asientos) throws RemoteException;
}
```

#### ClienteHttp.java (Java → REST con token y Java → GraphQL)
```java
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
    private final String email;
    private final String password;
    private String token = "";

    public ClienteHttp(String base, String email, String password) {
        this.base = base;
        this.email = email;
        this.password = password;
    }

    public void login() throws Exception {
        Respuesta r = enviar("POST", "/login", "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}", false);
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
```

#### Aerolinea.java (TCP + GraphQL + REST + RMI + JGroups, con anulación)
```java
import java.io.*;
import java.net.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import org.jgroups.*;
import org.jgroups.util.Util;

public class Aerolinea extends UnicastRemoteObject implements IAerolinea, Receiver {

    static final String GRAPHQL = "http://localhost:4000/graphql";
    static final String API = "http://localhost:8000/api";

    private final ClienteHttp pasajeros = new ClienteHttp(API, "sistema@aeropuerto.bo", "password");
    private final Map<String, List<String>> manifiesto = new HashMap<>();
    private JChannel canal;
    private int correlativo = 0;

    public Aerolinea() throws RemoteException {
        super();
        try {
            canal = new JChannel(System.getProperty("config", "udp.xml"));
            canal.name("aerolinea");
            canal.setReceiver(this);
            canal.connect("mostradores");
            canal.getState(null, 10000);
        } catch (Exception e) {
            System.out.println("Sin JGroups, los mostradores no recibiran avisos: " + e.getMessage());
            canal = null;
        }
    }

    private String consultarSegip(String ci) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 5002), 3000);
            s.setSoTimeout(3000);
            PrintStream toServer = new PrintStream(s.getOutputStream());
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(s.getInputStream()));
            toServer.println("ci:" + ci);
            return fromServer.readLine();
        } catch (IOException e) {
            return "caido";
        }
    }

    @Override
    public synchronized Boleto ComprarPasaje(String ci, String codigoVuelo, int asientos) throws RemoteException {
        System.out.println("ComprarPasaje " + ci + " " + codigoVuelo + " x" + asientos);
        if (asientos < 1) return Boleto.rechazado(codigoVuelo, "Cantidad de asientos invalida");

        String segip = consultarSegip(ci);
        if (segip.equals("caido")) return Boleto.rechazado(codigoVuelo, "Servicio SEGIP no disponible");
        if (!segip.startsWith("valido")) return Boleto.rechazado(codigoVuelo, "CI inválido");
        String[] datos = segip.split(":");
        String nombre = datos[1];
        int edad = Integer.parseInt(datos[2]);

        double precio;
        try {
            ClienteHttp.Respuesta r = ClienteHttp.graphql(GRAPHQL,
                    "{ vuelo(codigo: \"" + codigoVuelo + "\") { precio disponibles estado } }");
            String error = ClienteHttp.errorGraphQL(r.cuerpo);
            if (error != null) return Boleto.rechazado(codigoVuelo, "Vuelo inexistente");
            if (!r.valor("estado").equals("programado")) return Boleto.rechazado(codigoVuelo, "Vuelo no disponible");
            if (Integer.parseInt(r.valor("disponibles")) < asientos) return Boleto.rechazado(codigoVuelo, "Asientos insuficientes");
            precio = Double.parseDouble(r.valor("precio"));
        } catch (Exception e) {
            return Boleto.rechazado(codigoVuelo, "Servicio VUELOS no disponible");
        }

        double monto = precio * asientos;
        if (edad >= 65) monto = monto * 0.70;
        monto = Math.round(monto * 100) / 100.0;

        String idPasajero;
        try {
            String cuerpo = "{\"ci\":\"" + ci + "\",\"nombre\":\"" + nombre + "\",\"vuelo\":\"" + codigoVuelo
                    + "\",\"asientos\":" + asientos + ",\"monto\":" + monto + "}";
            ClienteHttp.Respuesta r = pasajeros.pedir("POST", "/pasajeros", cuerpo);
            if (r.codigo == 422) return Boleto.rechazado(codigoVuelo, "Pasajero con arraigo");
            if (r.codigo == 409) return Boleto.rechazado(codigoVuelo, "Pasajero ya registrado");
            if (r.codigo == 503) return Boleto.rechazado(codigoVuelo, "Servicio MIGRACIÓN no disponible");
            if (r.codigo != 201) return Boleto.rechazado(codigoVuelo, "Error " + r.codigo + " en PASAJEROS");
            idPasajero = r.valor("id");
        } catch (Exception e) {
            return Boleto.rechazado(codigoVuelo, "Servicio PASAJEROS no disponible");
        }

        Pago pago;
        try {
            IBanco banco = (IBanco) LocateRegistry.getRegistry("localhost", 1100).lookup("Banco");
            pago = banco.Cobrar(ci, monto);
        } catch (Exception e) {
            pago = new Pago(false, "", "Servicio BANCO no disponible");
        }

        if (!pago.isAprobado()) {
            try {
                pasajeros.pedir("DELETE", "/pasajeros/" + idPasajero, null);
            } catch (Exception e) {
                System.out.println("No se pudo anular al pasajero " + idPasajero + ": " + e.getMessage());
            }
            return Boleto.rechazado(codigoVuelo, pago.getMotivo());
        }

        correlativo++;
        String codigo = String.format("R-%04d", correlativo);
        try {
            pasajeros.pedir("PUT", "/pasajeros/" + idPasajero + "/confirmar",
                    "{\"codigo_reserva\":\"" + codigo + "\",\"autorizacion\":\"" + pago.getCodigoAutorizacion() + "\"}");
        } catch (Exception e) {
            System.out.println("No se pudo confirmar en PASAJEROS: " + e.getMessage());
        }
        avisar("PASAJERO:" + codigoVuelo + ":" + ci + ":" + nombre + ":" + asientos);
        return new Boleto(true, codigo, nombre, codigoVuelo, asientos, monto, "");
    }

    private void avisar(String texto) {
        if (canal == null) return;
        try {
            canal.send(new ObjectMessage(null, texto));
        } catch (Exception e) {
            System.out.println("No se pudo avisar a los mostradores: " + e.getMessage());
        }
    }

    @Override
    public void receive(Message msg) {
        Mostrador.agregar(manifiesto, msg.getObject());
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
    }
}
```

#### ServidorAerolinea.java
```java
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorAerolinea {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1099);
            reg.rebind("Aerolinea", new Aerolinea());
            System.out.println("AEROLINEA (RMI) lista en el puerto 1099");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
```

#### Mostrador.java (JGroups)
```java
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
```

#### ClienteTurista.java
```java
import java.rmi.registry.LocateRegistry;
import java.util.Scanner;

public class ClienteTurista {
    public static void main(String[] args) {
        try {
            IAerolinea aerolinea = (IAerolinea) LocateRegistry.getRegistry("localhost", 1099).lookup("Aerolinea");
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.print("CI (vacio para salir): ");
                String ci = sc.nextLine().trim();
                if (ci.isEmpty()) break;
                System.out.print("Codigo de vuelo: ");
                String vuelo = sc.nextLine().trim();
                System.out.print("Asientos: ");
                int asientos = Integer.parseInt(sc.nextLine().trim());
                System.out.println(aerolinea.ComprarPasaje(ci, vuelo, asientos));
            }
        } catch (NumberFormatException e) {
            System.out.println("Los asientos deben ser un numero");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
```

## Archivos · SOAP

#### migracion-soap-csharp/Migracion.asmx
```aspx
<%@ WebService Language="C#" CodeBehind="~/App_Code/Migracion.cs" Class="Migracion" %>
```

#### migracion-soap-csharp/App_Code/Migracion.cs
```csharp
using System.Collections.Generic;
using System.Web.Services;
using System.Web.Services.Protocols;

public class Resultado
{
    public bool Arraigo { get; set; }
    public string Motivo { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class Migracion : System.Web.Services.WebService
{
    static readonly Dictionary<string, string> arraigos = new Dictionary<string, string>
    {
        { "1003", "Orden judicial de arraigo" }
    };

    [WebMethod]
    public Resultado VerificarArraigo(string ci)
    {
        if (string.IsNullOrWhiteSpace(ci))
            throw new SoapException("El CI es obligatorio", SoapException.ClientFaultCode);
        foreach (char c in ci)
        {
            if (!char.IsDigit(c)) throw new SoapException("El CI debe ser numerico", SoapException.ClientFaultCode);
        }
        if (arraigos.ContainsKey(ci)) return new Resultado { Arraigo = true, Motivo = arraigos[ci] };
        return new Resultado { Arraigo = false, Motivo = "" };
    }
}
```

#### migracion-soap-java/ServidorMigracion.java (mismo contrato)
```java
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
```

## Archivos · Laravel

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

#### database/migrations/…_create_pasajeros_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pasajeros', function (Blueprint $table) {
            $table->id();
            $table->string('ci', 15);
            $table->string('nombre');
            $table->string('vuelo', 10);
            $table->unsignedInteger('asientos');
            $table->decimal('monto', 10, 2);
            $table->string('estado')->default('pendiente');
            $table->string('codigo_reserva')->nullable();
            $table->string('autorizacion')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pasajeros');
    }
};
```

#### app/Models/Pasajero.php
```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Pasajero extends Model
{
    protected $fillable = ['ci', 'nombre', 'vuelo', 'asientos', 'monto', 'estado', 'codigo_reserva', 'autorizacion'];

    protected function casts(): array
    {
        return ['asientos' => 'integer', 'monto' => 'float'];
    }
}
```

#### app/Services/Migracion.php (cliente SOAP)
```php
<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class Migracion
{
    public static function verificar($ci)
    {
        $url = env('SOAP_MIGRACION', 'http://localhost:51305/Migracion.asmx');
        $sobre = '<?xml version="1.0" encoding="utf-8"?>'
            . '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>'
            . '<VerificarArraigo xmlns="http://tempuri.org/"><ci>' . htmlspecialchars($ci) . '</ci></VerificarArraigo>'
            . '</soap:Body></soap:Envelope>';

        try {
            $r = Http::timeout(5)
                ->withHeaders(['SOAPAction' => '"http://tempuri.org/VerificarArraigo"'])
                ->withBody($sobre, 'text/xml; charset=utf-8')
                ->post($url);
        } catch (\Exception $e) {
            return ['estado' => 'caido'];
        }

        $xml = simplexml_load_string($r->body());
        if ($xml === false) {
            return ['estado' => 'caido'];
        }
        $body = $xml->children('http://schemas.xmlsoap.org/soap/envelope/')->Body;
        $fault = $body->children('http://schemas.xmlsoap.org/soap/envelope/')->Fault;
        if ($fault->count() > 0) {
            return ['estado' => 'error', 'mensaje' => (string) $fault->children()->faultstring];
        }
        $res = $body->children('http://tempuri.org/')->VerificarArraigoResponse->VerificarArraigoResult;
        if ((string) $res->Arraigo === 'true') {
            return ['estado' => 'arraigo', 'mensaje' => (string) $res->Motivo];
        }
        return ['estado' => 'libre'];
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

#### app/Http/Middleware/RolMiddleware.php
```php
<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;

class RolMiddleware
{
    public function handle(Request $request, Closure $next, ...$roles)
    {
        $usuario = $request->attributes->get('user');
        if (!$usuario || !in_array($usuario->role, $roles)) {
            return response()->json(['message' => 'Acceso denegado para el rol ' . ($usuario->role ?? 'desconocido')], 403);
        }
        return $next($request);
    }
}
```

#### app/Http/Controllers/PasajeroController.php
```php
<?php

namespace App\Http\Controllers;

use App\Models\Pasajero;
use App\Services\Migracion;
use Illuminate\Http\Request;

class PasajeroController extends Controller
{
    public function index(Request $request)
    {
        $consulta = Pasajero::orderBy('id');
        if ($request->filled('vuelo')) {
            $consulta->where('vuelo', $request->vuelo);
        }
        if ($request->filled('estado')) {
            $consulta->whereIn('estado', explode(',', $request->estado));
        }
        return response()->json($consulta->get(), 200);
    }

    public function show($id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        return response()->json($pasajero, 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ci' => 'required|string|max:15',
            'nombre' => 'required|string',
            'vuelo' => 'required|string|max:10',
            'asientos' => 'required|integer|min:1',
            'monto' => 'required|numeric|min:0',
        ]);

        $repetido = Pasajero::where('ci', $datos['ci'])->where('vuelo', $datos['vuelo'])
            ->whereIn('estado', ['pendiente', 'confirmado', 'abordado'])->exists();
        if ($repetido) {
            return response()->json(['message' => 'El pasajero ya esta registrado en el vuelo ' . $datos['vuelo']], 409);
        }

        $migracion = Migracion::verificar($datos['ci']);
        if ($migracion['estado'] == 'caido') {
            return response()->json(['message' => 'El servicio de MIGRACION no responde'], 503);
        }
        if ($migracion['estado'] == 'error') {
            return response()->json(['message' => $migracion['mensaje']], 422);
        }
        if ($migracion['estado'] == 'arraigo') {
            return response()->json(['message' => 'Pasajero con arraigo: ' . $migracion['mensaje']], 422);
        }

        $pasajero = Pasajero::create($datos + ['estado' => 'pendiente']);
        return response()->json($pasajero, 201);
    }

    public function confirmar(Request $request, $id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        if ($pasajero->estado !== 'pendiente') {
            return response()->json(['message' => 'Solo se confirma un pasajero pendiente (esta ' . $pasajero->estado . ')'], 409);
        }
        $datos = $request->validate(['codigo_reserva' => 'required|string', 'autorizacion' => 'nullable|string']);
        $pasajero->update($datos + ['estado' => 'confirmado']);
        return response()->json($pasajero, 200);
    }

    public function destroy($id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        if ($pasajero->estado !== 'pendiente') {
            return response()->json(['message' => 'Solo se anula un pasajero pendiente (esta ' . $pasajero->estado . ')'], 409);
        }
        $pasajero->update(['estado' => 'anulado']);
        return response()->json(['message' => 'Pasajero anulado'], 200);
    }

    public function abordar($id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        if ($pasajero->estado !== 'confirmado') {
            return response()->json(['message' => 'Solo aborda un pasajero confirmado (esta ' . $pasajero->estado . ')'], 422);
        }
        $pasajero->update(['estado' => 'abordado']);
        return response()->json($pasajero, 200);
    }
}
```

#### database/seeders/DatabaseSeeder.php
```php
<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => 'Administrador', 'email' => 'admin@aeropuerto.bo', 'role' => 'admin']);
        User::factory()->create(['name' => 'Servidor Aerolinea', 'email' => 'sistema@aeropuerto.bo', 'role' => 'sistema']);
        User::factory()->create(['name' => fake()->name(), 'email' => 'operador@aeropuerto.bo', 'role' => 'operador']);
    }
}
```

#### routes/api.php
```php
<?php

use App\Http\Controllers\LoginController;
use App\Http\Controllers\PasajeroController;
use App\Http\Middleware\JwtMiddleware;
use App\Http\Middleware\RolMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::get('/pasajeros', [PasajeroController::class, 'index']);
    Route::get('/pasajeros/{id}', [PasajeroController::class, 'show']);

    Route::middleware(RolMiddleware::class . ':sistema,admin')->group(function () {
        Route::post('/pasajeros', [PasajeroController::class, 'store']);
        Route::put('/pasajeros/{id}/confirmar', [PasajeroController::class, 'confirmar']);
        Route::delete('/pasajeros/{id}', [PasajeroController::class, 'destroy']);
    });

    Route::put('/pasajeros/{id}/abordar', [PasajeroController::class, 'abordar'])
        ->middleware(RolMiddleware::class . ':operador,admin');
});
```

> `RolMiddleware::class . ':sistema,admin'` pasa los roles permitidos como parámetros al `handle(..., ...$roles)`. Va **después** de `JwtMiddleware` (necesita el usuario del token).

## Archivos · Node

#### database.js
```js
const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_vuelos', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Vuelo = sequelize.define('Vuelo', {
  codigo:    { type: Sequelize.STRING(10), allowNull: false, unique: true },
  ruta:      { type: Sequelize.STRING(80), allowNull: false },
  hora:      { type: Sequelize.STRING(5), allowNull: false },
  precio:    { type: Sequelize.FLOAT, allowNull: false },
  capacidad: { type: Sequelize.INTEGER, allowNull: false },
  estado:    { type: Sequelize.STRING(15), allowNull: false, defaultValue: 'programado' }
}, { tableName: 'vuelos', timestamps: false });

async function datosIniciales() {
  if (await Vuelo.count() > 0) return;
  await Vuelo.bulkCreate([
    { codigo: 'OB-101', ruta: 'Sucre - La Paz', hora: '07:30', precio: 450, capacidad: 4 },
    { codigo: 'OB-202', ruta: 'Sucre - Santa Cruz', hora: '10:15', precio: 520, capacidad: 3 },
    { codigo: 'OB-303', ruta: 'La Paz - Cobija', hora: '13:40', precio: 980, capacidad: 2 },
    { codigo: 'OB-404', ruta: 'Sucre - Tarija', hora: '16:00', precio: 400, capacidad: 5, estado: 'cancelado' },
    { codigo: 'OB-505', ruta: 'Sucre - Cochabamba', hora: '18:20', precio: 350, capacidad: 6 }
  ]);
}

module.exports = { sequelize, Vuelo, datosIniciales };
```

#### pasajeros.js (Node → REST con token)
```js
const API = 'http://127.0.0.1:8000/api';
const USUARIO = { email: 'sistema@aeropuerto.bo', password: 'password' };

let token = '';

async function login() {
  const r = await fetch(API + '/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(USUARIO)
  });
  if (!r.ok) throw new Error('No pude iniciar sesion en la API de pasajeros');
  token = (await r.json()).token;
}

async function pedir(ruta) {
  try {
    if (!token) await login();
    let r = await fetch(API + ruta, { headers: { Accept: 'application/json', Authorization: 'Bearer ' + token } });
    if (r.status === 401) {
      await login();
      r = await fetch(API + ruta, { headers: { Accept: 'application/json', Authorization: 'Bearer ' + token } });
    }
    if (!r.ok) throw new Error('Error ' + r.status + ' en la API de pasajeros');
    return r.json();
  } catch (e) {
    if (e.message.startsWith('Error ')) throw e;
    throw new Error('La API de pasajeros (Laravel) no responde');
  }
}

async function pasajerosDe(vuelo, estados) {
  return pedir('/pasajeros?vuelo=' + encodeURIComponent(vuelo) + '&estado=' + estados);
}

async function ocupados(vuelo) {
  const lista = await pasajerosDe(vuelo, 'pendiente,confirmado,abordado');
  return lista.reduce((suma, p) => suma + p.asientos, 0);
}

module.exports = { pasajerosDe, ocupados };
```

#### schema.js
```js
const {
  GraphQLObjectType, GraphQLString, GraphQLFloat, GraphQLInt,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Vuelo } = require('./database');
const { pasajerosDe, ocupados } = require('./pasajeros');

const SIGUIENTES = {
  programado: ['abordando', 'cancelado'],
  abordando: ['despegado', 'cancelado'],
  despegado: [],
  cancelado: []
};

const PasajeroType = new GraphQLObjectType({
  name: 'Pasajero',
  fields: {
    id:             { type: GraphQLInt },
    ci:             { type: GraphQLString },
    nombre:         { type: GraphQLString },
    asientos:       { type: GraphQLInt },
    estado:         { type: GraphQLString },
    codigo_reserva: { type: GraphQLString }
  }
});

const VueloType = new GraphQLObjectType({
  name: 'Vuelo',
  fields: {
    codigo:      { type: GraphQLString },
    ruta:        { type: GraphQLString },
    hora:        { type: GraphQLString },
    precio:      { type: GraphQLFloat },
    capacidad:   { type: GraphQLInt },
    estado:      { type: GraphQLString },
    ocupados:    { type: GraphQLInt, resolve: (v) => ocupados(v.codigo) },
    disponibles: { type: GraphQLInt, resolve: async (v) => v.capacidad - await ocupados(v.codigo) },
    pasajeros: {
      type: new GraphQLList(PasajeroType),
      resolve: (v) => pasajerosDe(v.codigo, 'confirmado,abordado')
    }
  }
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    vuelos: {
      type: new GraphQLList(VueloType),
      args: { estado: { type: GraphQLString } },
      resolve(parent, args) {
        const where = args.estado ? { estado: args.estado } : {};
        return Vuelo.findAll({ where, order: [['hora', 'ASC']] });
      }
    },
    vuelo: {
      type: VueloType,
      args: { codigo: { type: new GraphQLNonNull(GraphQLString) } },
      async resolve(parent, args) {
        const v = await Vuelo.findOne({ where: { codigo: args.codigo } });
        if (!v) throw new Error('No existe el vuelo ' + args.codigo);
        return v;
      }
    }
  }
});

const Mutation = new GraphQLObjectType({
  name: 'Mutation',
  fields: {
    cambiarEstado: {
      type: VueloType,
      args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        estado: { type: new GraphQLNonNull(GraphQLString) }
      },
      async resolve(parent, args) {
        const v = await Vuelo.findOne({ where: { codigo: args.codigo } });
        if (!v) throw new Error('No existe el vuelo ' + args.codigo);
        if (!(args.estado in SIGUIENTES)) {
          throw new Error('Estado no valido. Opciones: ' + Object.keys(SIGUIENTES).join(', '));
        }
        if (!SIGUIENTES[v.estado].includes(args.estado)) {
          throw new Error('No se puede pasar de ' + v.estado + ' a ' + args.estado);
        }
        if (args.estado === 'despegado') {
          const sinAbordar = await pasajerosDe(v.codigo, 'confirmado');
          if (sinAbordar.length > 0) {
            throw new Error('Hay ' + sinAbordar.length + ' pasajero(s) confirmados sin abordar');
          }
        }
        v.estado = args.estado;
        await v.save();
        return v;
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery, mutation: Mutation });
```

#### server.js
```js
const express = require('express');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const { sequelize, datosIniciales } = require('./database');

const app = express();
const PUERTO = 4000;

app.use((req, res, next) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

app.use(express.static(__dirname + '/public'));
app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  await sequelize.sync();
  await datosIniciales();
  app.listen(PUERTO, () => {
    console.log(`GraphQL de vuelos en http://localhost:${PUERTO}/graphql`);
    console.log(`Pantalla publica en http://localhost:${PUERTO}/pantalla.html`);
  });
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
```

#### public/pantalla.html (Ejercicio 2)
```html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Vuelos del dia</title>
  <style>
    body { font-family: Arial, sans-serif; max-width: 900px; margin: 20px auto; background: #111; color: #eee; }
    table { border-collapse: collapse; width: 100%; }
    th, td { border-bottom: 1px solid #555; padding: 8px; text-align: left; }
    .cancelado { color: #ff5c5c; font-weight: bold; }
    .despegado { color: #888; }
    #aviso { color: #ffb84d; font-weight: bold; min-height: 20px; }
  </style>
</head>
<body>
  <h2>Salidas - Aeropuerto</h2>
  <div id="aviso"></div>
  <table>
    <thead><tr><th>Hora</th><th>Vuelo</th><th>Ruta</th><th>Disponibles</th><th>Estado</th></tr></thead>
    <tbody id="vuelos"></tbody>
  </table>
  <p>Actualizado: <span id="hora">-</span></p>

  <script>
    const GRAPHQL = 'http://localhost:4000/graphql';

    async function cargar() {
      try {
        const r = await fetch(GRAPHQL, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ query: '{ vuelos { hora codigo ruta disponibles estado } }' })
        });
        const d = await r.json();
        if (d.errors) throw new Error(d.errors[0].message);
        document.getElementById('vuelos').innerHTML = d.data.vuelos.map(v =>
          `<tr class="${v.estado}"><td>${v.hora}</td><td>${v.codigo}</td><td>${v.ruta}</td>
           <td>${v.estado === 'programado' ? v.disponibles : '-'}</td><td>${v.estado.toUpperCase()}</td></tr>`).join('');
        document.getElementById('aviso').textContent = '';
      } catch (e) {
        document.getElementById('aviso').textContent = 'Servicio de vuelos no disponible (' + e.message + ')';
      }
      document.getElementById('hora').textContent = new Date().toLocaleTimeString();
    }

    cargar();
    setInterval(cargar, 10000);
  </script>
</body>
</html>
```

## Archivos · C#

#### app-aeropuerto-forms/Form1.cs
```csharp
using System;
using System.Collections;
using System.Collections.Generic;
using System.Data;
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
        const string REST = "http://localhost:8000/api";
        const string GRAPHQL = "http://localhost:4000/graphql";

        string token = "";
        TextBox txtEmail, txtPassword, txtResultado;
        DataGridView dgvVuelos, dgvPasajeros;
        ComboBox cmbEstado;
        Label lblUsuario;

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
        }

        void ArmarPantalla()
        {
            Text = "App Aeropuerto - Operador";
            ClientSize = new Size(820, 600);

            Controls.Add(new Label { Text = "Email", Location = new Point(10, 13), AutoSize = true });
            txtEmail = new TextBox { Location = new Point(60, 10), Width = 180, Text = "operador@aeropuerto.bo" };
            Controls.Add(txtEmail);
            Controls.Add(new Label { Text = "Password", Location = new Point(250, 13), AutoSize = true });
            txtPassword = new TextBox { Location = new Point(315, 10), Width = 110, Text = "password", PasswordChar = '*' };
            Controls.Add(txtPassword);
            Boton("Iniciar sesion", 435, 8, (s, e) => Ejecutar(IniciarSesion));
            lblUsuario = new Label { Location = new Point(560, 13), AutoSize = true };
            Controls.Add(lblUsuario);

            Controls.Add(new Label { Text = "Vuelos (GraphQL)", Location = new Point(10, 45), AutoSize = true });
            dgvVuelos = Grilla(10, 65, 800, 170);
            dgvVuelos.SelectionChanged += (s, e) => { if (dgvVuelos.CurrentRow != null) Ejecutar(VerPasajeros); };

            Boton("Actualizar vuelos", 10, 242, (s, e) => Ejecutar(VerVuelos));
            cmbEstado = new ComboBox { Location = new Point(140, 244), Width = 120, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbEstado.Items.AddRange(new object[] { "abordando", "despegado", "cancelado" });
            cmbEstado.SelectedIndex = 0;
            Controls.Add(cmbEstado);
            Boton("Cambiar estado", 270, 242, (s, e) => Ejecutar(CambiarEstado));

            Controls.Add(new Label { Text = "Pasajeros del vuelo seleccionado", Location = new Point(10, 280), AutoSize = true });
            dgvPasajeros = Grilla(10, 300, 800, 170);
            Boton("Abordar pasajero (REST)", 10, 477, (s, e) => Ejecutar(Abordar));

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, Location = new Point(10, 510), Size = new Size(800, 80) };
            Controls.Add(txtResultado);
        }

        DataGridView Grilla(int x, int y, int w, int h)
        {
            var g = new DataGridView
            {
                Location = new Point(x, y), Size = new Size(w, h), ReadOnly = true, AllowUserToAddRows = false,
                SelectionMode = DataGridViewSelectionMode.FullRowSelect, MultiSelect = false,
                AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
            };
            Controls.Add(g);
            return g;
        }

        void Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 120 };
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
                if (d.ContainsKey("message")) return d["message"].ToString();
                if (d.ContainsKey("mensaje")) return d["mensaje"].ToString();
                if (d.ContainsKey("status")) return d["status"].ToString();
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

        static string Json(object o) { return new JavaScriptSerializer().Serialize(o); }

        Dictionary<string, object> GraphQL(string query, object variables)
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Content-Type"] = "application/json";
            string r = w.UploadString(GRAPHQL, "POST", Json(new { query, variables }));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            if (d.ContainsKey("errors"))
            {
                var primero = (Dictionary<string, object>)((ArrayList)d["errors"])[0];
                throw new Exception(primero["message"].ToString());
            }
            return (Dictionary<string, object>)d["data"];
        }

        static DataTable Tabla(ArrayList filas, params string[] columnas)
        {
            var t = new DataTable();
            foreach (var c in columnas) t.Columns.Add(c);
            foreach (Dictionary<string, object> f in filas)
            {
                var valores = new object[columnas.Length];
                for (int i = 0; i < columnas.Length; i++) valores[i] = f.ContainsKey(columnas[i]) ? f[columnas[i]] : "";
                t.Rows.Add(valores);
            }
            return t;
        }

        string VueloSeleccionado()
        {
            if (dgvVuelos.CurrentRow == null) throw new Exception("Seleccione un vuelo");
            return dgvVuelos.CurrentRow.Cells["codigo"].Value.ToString();
        }

        string IniciarSesion()
        {
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(
                Web().UploadString(REST + "/login", "POST", Json(new { email = txtEmail.Text, password = txtPassword.Text })));
            token = d["token"].ToString();
            var u = (Dictionary<string, object>)d["usuario"];
            lblUsuario.Text = u["name"] + " (" + u["role"] + ")";
            return "Sesion iniciada. " + VerVuelos();
        }

        string VerVuelos()
        {
            var data = GraphQL("{ vuelos { codigo ruta hora precio capacidad disponibles estado } }", null);
            dgvVuelos.DataSource = Tabla((ArrayList)data["vuelos"], "codigo", "ruta", "hora", "precio", "capacidad", "disponibles", "estado");
            return "Vuelos actualizados";
        }

        string VerPasajeros()
        {
            var data = GraphQL("query($c:String!){ vuelo(codigo:$c){ pasajeros { id ci nombre asientos estado codigo_reserva } } }",
                               new { c = VueloSeleccionado() });
            var vuelo = (Dictionary<string, object>)data["vuelo"];
            dgvPasajeros.DataSource = Tabla((ArrayList)vuelo["pasajeros"], "id", "ci", "nombre", "asientos", "estado", "codigo_reserva");
            return "Pasajeros de " + VueloSeleccionado();
        }

        string Abordar()
        {
            if (token == "") return "Primero inicie sesion";
            if (dgvPasajeros.CurrentRow == null) return "Seleccione un pasajero";
            string id = dgvPasajeros.CurrentRow.Cells["id"].Value.ToString();
            Web().UploadString(REST + "/pasajeros/" + id + "/abordar", "PUT", "{}");
            string msg = "Pasajero " + id + " abordado";
            VerPasajeros();
            return msg;
        }

        string CambiarEstado()
        {
            var data = GraphQL("mutation($c:String!,$e:String!){ cambiarEstado(codigo:$c, estado:$e){ codigo estado } }",
                               new { c = VueloSeleccionado(), e = cmbEstado.Text });
            var v = (Dictionary<string, object>)data["cambiarEstado"];
            string msg = "Vuelo " + v["codigo"] + " ahora esta " + v["estado"];
            VerVuelos();
            return msg;
        }
    }
}
```

---

## Variantes que puede pedir el docente (paso a paso)

### A. Cambian la tecnología de un nodo
| Si piden… | Pasos |
|---|---|
| **BANCO en SOAP (C#)** en vez de RMI | 1) ASMX con `[WebMethod] Pago Cobrar(string ci, double montoBs)` (clase `Pago` con propiedades públicas). 2) Antifraude desde C#: `var udp = new UdpClient(); udp.Client.ReceiveTimeout = 3000; byte[] b = Encoding.UTF8.GetBytes("riesgo:" + ci + "-" + montoBs); udp.Send(b, b.Length, "localhost", 6789); IPEndPoint ep = null; string r = Encoding.UTF8.GetString(udp.Receive(ref ep));` (usings `System.Net`, `System.Net.Sockets`, `System.Text`). 3) En `Aerolinea` reemplaza el `lookup` por un POST SOAP como [SoapDesdeJava](../../logica/README.md#soapdesdejavajava) y lee `<aprobado>`/`<motivo>` con `ClienteHttp.valor` adaptado o `indexOf` |
| **MIGRACIÓN por socket TCP** en vez de SOAP | Copia `ServidorSegip` con el protocolo `arraigo:ci` → `libre`/`arraigo`. En Laravel usa `fsockopen` como `Carnet.php` del [ejercicio 13](../13-integrador-biblioteca/README.md) |
| **VUELOS en REST** (Node o Laravel) en vez de GraphQL | Node: [plantilla 13](../../plantillas/13-rest-node/README.md) con `GET /api/vuelos/:codigo` que devuelve `precio`, `disponibles`, `estado`. En `Aerolinea`: `ClienteHttp` sin token (`new ClienteHttp(...)` y un `pedir` con `GET`), o un `HttpClient` simple |
| **PASAJEROS en GraphQL** en vez de REST | Mutations `registrarPasajero`, `confirmar`, `anular` ([plantilla 08](../../plantillas/08-graphql-node/README.md) o [14](../../plantillas/14-graphql-laravel/README.md)). En `Aerolinea` cambia `pasajeros.pedir(...)` por `ClienteHttp.graphql(...)` y revisa `errorGraphQL` |
| **Cliente Turista en C# Forms** | C# no habla RMI. Agrega a la API una ruta `POST /api/compras` que haga lo de `Aerolinea` (con `Http`), o pon un **socket TCP** en Java delante de `Aerolinea` (`comprar:ci:vuelo:asientos`) y en C# usa `TcpClient` |
| **Mostradores en sockets** en vez de JGroups | Servidor TCP que guarda la lista de mostradores conectados y reenvía cada aviso a todos (como el chat de [ejercicio 1 v5](../1-sockets/README.md)) |

### B. Cambian o agregan reglas
| Si piden… | Pasos |
|---|---|
| **Precio en USD** con tipo de cambio de otro servicio | Nuevo nodo (por ejemplo GraphQL `cotizacion(fecha)` del [ejercicio 8](../8-cotizaciones/README.md)); en `Aerolinea` después del paso 3: `monto = monto * tipoCambio`; si no responde → "Servicio COTIZACIÓN no disponible" |
| **Descuento por cantidad** (3 o más asientos, 10 %) | En `Aerolinea`, después del descuento por edad: `if (asientos >= 3) monto = monto * 0.90;` |
| **Límite diario de monto** en el banco | En `Banco`: `Map<String, Double> cobradoHoy` con clave `ci + "|" + LocalDate.now()`; si `cobrado + monto > 4000` → `new Pago(false, "", "Límite diario excedido")`; sumar solo si aprueba ([integración](../../logica/README.md#contar-cosas-por-día-límite-de-intentos-máximo-de-cobros)) |
| **Devolver / cancelar un pasaje** (reembolso) | `IBanco.Devolver(ci, monto, codigoAutorizacion)` que suma al saldo; `IAerolinea.CancelarPasaje(codigoReserva)`; en la API `PUT /pasajeros/{id}/cancelar` (solo `confirmado`, si no 409); aviso JGroups `CANCELADO:...` y el mostrador lo quita del manifiesto |
| **Máximo de pasajes por persona** | En `PasajeroController@store`: contar `confirmado`+`pendiente` del CI → si ≥ N, 422 |
| **Lista de espera** cuando no hay asientos | Tabla `espera` en la API; al cancelar o anular, avisar por JGroups al primero |
| **Guardar los boletos en archivo** | [GuardarEnArchivo](../../logica/README.md#java-guardar-en-archivo) dentro de `Aerolinea` después de confirmar |
| **Que el GraphQL pida token** | `graphqlHTTP(req => ({ schema, context: { auth: req.headers.authorization } }))` y en el resolver verificar; en Java agrega el header en `ClienteHttp.graphql` |

### C. Si el examen es como el del semestre pasado (solo Java)
Es el [ejercicio 2, versión 2 (turismo)](../2-rmi-sockets/README.md#versión-2--turismo-operadora-migración-banco-y-antifraude): Turista → Operadora (RMI) → Migración (TCP), Banco (RMI) → Antifraude (UDP). Este ejercicio 14 es lo mismo **más** la parte web.
