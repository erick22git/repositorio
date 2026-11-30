# Ejercicio 16 · Examen por partes: pasajes (solo Java) + equipaje (servicios web)

[← Ejercicios](../README.md) · [Índice](../../README.md) · **[TIPO EXAMEN FINAL, DOS EJERCICIOS]** · probado (todo menos el C#)

Es la solución de [`examenes-de-practica/02-aerolinea-por-partes.pdf`](../../examenes-de-practica/02-aerolinea-por-partes.pdf). Tiene el mismo formato que el final de *tours* del semestre pasado: el **Ejercicio 1 es solo Java** (RMI + TCP + UDP + JGroups) y el **Ejercicio 2 es solo servicios web** (SOAP + REST con JWT y roles + GraphQL + Forms + página web). Los dos ejercicios **no se hablan entre sí**: puedes hacer uno completo y después el otro.

> Para practicar sin ver la solución: lee el enunciado, haz tu dibujo y resuélvelo; recién después compara con los archivos de abajo.

## ¿En qué programa hago cada parte?

| Pieza | Programa y dónde crearla | Cómo se corre |
|---|---|---|
| `ej1-java` (13 clases) | NetBeans → *Java with Ant → Java Application* `C:\examen\java\Pasajes`, **sin** Main Class + **Libraries → Add JAR/Folder** con el jar de JGroups ([cómo](../../GUIA-PROGRAMAS.md#2-netbeans-java-sockets-rmi-jgroups-restsoap-java)) | `Shift + F6` en el orden de abajo |
| `ej2-web/aduana-soap-csharp` | Visual Studio (morado) → *Sitio web vacío de ASP.NET (.NET Framework)* → *Agregar → Servicio web (ASMX)* llamado **Aduana**, puerto fijo **51305** ([cómo](../../GUIA-PROGRAMAS.md#31-servicio-soap-asmx--como-el-docente-app_code)) | `Ctrl + F5` |
| `ej2-web/aduana-soap-java` (si no hay Visual Studio) | NetBeans, **otro** proyecto | `Shift + F6` en `ServidorAduana` (puerto 8086) |
| `ej2-web/equipajes-laravel` | VS Code (azul) → `nuevo-laravel.bat equipajes` ([cómo](../../GUIA-PROGRAMAS.md#42-laravel-dónde-va-cada-archivo)) | `migrate:fresh --seed` y `serve` |
| `ej2-web/vuelos-graphql-node` | VS Code → `nuevo-node.bat vuelos` ([cómo](../../GUIA-PROGRAMAS.md#43-node)) | `node server.js` |
| `ej2-web/vuelos-graphql-node/public/pantalla.html` | Va dentro del Node (carpeta `public`) | `http://localhost:4000/pantalla.html` |
| `ej2-web/app-escritorio-forms` | Visual Studio → *Aplicación de Windows Forms (.NET Framework)* + referencia `System.Web.Extensions`, o abrir `proyecto-vs/ClienteForms.sln` ([cómo](../../GUIA-PROGRAMAS.md#32-cliente-windows-forms)) | `F5` |

## Enunciado

**Ejercicio 1 (35 puntos): venta de pasajes aéreos con pago bancario y mostradores replicados. Todo en JAVA.**

```
                                SEGIP (Socket TCP :5002)
                                  ^ 1: ci:numero
                                  |
 Agente de Viajes --ReservarVuelo--> Servidor Aerolínea (RMI :1099) --2: arraigo:ci--> MIGRACIÓN (Socket UDP :6789)
  (cliente RMI)                    |                 \
                                   | 4: PASAJERO:...  \ 3: Cobrar(ci, montoBs)
                                   v                   v
                         MOSTRADORES (nodos JGroups)   BANCO (RMI :1100)
```

1. **Agente de Viajes**: cliente RMI con menú; invoca `Boleto ReservarVuelo(ci, codigoVuelo, cantidad)` e imprime el boleto, y `List<Boleto> BoletosDe(ci)`.
2. **Servidor Aerolínea** (RMI 1099, nombre `Aerolinea`):
   - consulta al **SEGIP** por TCP con `ci:numero` → `valido:NOMBRE:EDAD` o `invalido`;
   - si es válido, consulta a **MIGRACIÓN** por UDP con `arraigo:ci` → `libre` o `arraigo` (con arraigo no viaja);
   - verifica que el vuelo exista y tenga asientos; **monto** = precio × cantidad; **65 años o más: −30 %**; **3 o más asientos: −10 % adicional** sobre el resultado;
   - cobra en el **BANCO** con `Cobro Cobrar(ci, montoBs)`;
   - si se confirma, **recién** descuenta los asientos y publica en el grupo JGroups `mostradores`: `PASAJERO:codigoVuelo:ci:nombre:asientos`.
3. **BANCO** (RMI 1100, nombre `Banco`): aprueba si alcanza el saldo y si con ese cobro el cliente **no supera Bs 4000 en el día** (suma de lo cobrado hoy al mismo CI). Códigos `T-0001`, `T-0002`…
4. **MOSTRADORES**: nodos JGroups del grupo `mostradores`, sin servidor central. Muestran cada pasajero al momento. Comandos: `/manifiesto OB-101`, `/abordar ci` (se marca en **todos**), `/quien` (conectados y coordinador). Un mostrador que entra tarde **recibe el manifiesto completo** (transferencia de estado).

Requisitos: clase `Cobro` (`aprobado`, `codigoTransaccion`, `motivo`, `saldoRestante`); clase `Boleto` (`confirmado`, `codigoReserva`, `pasajero`, `vuelo`, `asientos`, `montoBs`, `motivo`); códigos de reserva `R-0001`…; motivos **exactos**: `"CI inválido"`, `"Pasajero con arraigo"`, `"Vuelo inexistente"`, `"Asientos insuficientes"`, `"Saldo insuficiente"`, `"Límite diario excedido"`, `"Servicio X no disponible"` (X = SEGIP, MIGRACIÓN o BANCO). **Concurrencia:** si dos agentes compran el último asiento a la vez, solo uno lo logra.

| CI | Nombre (SEGIP) | Edad | Migración | Saldo banco |
|---|---|---|---|---|
| 1001 | ANA FLORES | 30 | libre | 3000 |
| 1002 | PEDRO ROJAS | 70 | libre | 2000 |
| 1003 | LUIS VARGAS | 45 | **arraigo** | 9000 |
| 1004 | CARLA MENDOZA | 25 | libre | **200** |
| 1005 | JORGE QUISPE | 52 | libre | 12000 |

| Vuelo | Ruta | Precio (Bs) | Asientos libres |
|---|---|---|---|
| OB-101 | Sucre - La Paz | 450 | 4 |
| OB-202 | Sucre - Santa Cruz | 520 | 3 |
| OB-303 | La Paz - Cobija | 980 | 2 |

**Ejercicio 2 (35 puntos): equipaje y estado de vuelos con servicios web.**

```
 App Escritorio ---REST + Bearer---> API EQUIPAJES ---VerificarEquipaje (SOAP)---> ADUANA
 (C# Forms)                          (Laravel + JWT)                               (C# ASMX)
      |                                    ^
      | GraphQL                            | REST + token (equipajes)
      v                                    |
 Pantalla Pública ---GraphQL---> SERVICIO VUELOS (GraphQL Node) ---> MySQL bd_aeropuerto
 (HTML/JS)  \---rastreo REST sin token---> API EQUIPAJES
```

1. **ADUANA** (SOAP C#): `Declaracion VerificarEquipaje(string ci, double pesoKg, string contenido)`; `Declaracion`: `Permitido`, `Impuesto`, `Observacion`.
   - `armas`, `explosivos` o `animales` → no permitido, `"Contenido prohibido"`;
   - más de 32 kg → no permitido, `"Excede el peso máximo por pieza"`;
   - `electronica` → permitido con impuesto Bs 50; otro contenido, impuesto 0;
   - peso ≤ 0 o contenido vacío → **SoapException** (error del cliente).
2. **API EQUIPAJES** (Laravel + JWT, roles `admin` y `operador`). Tabla `equipajes`: `codigo_etiqueta` (EQ-0001…), `ci`, `vuelo`, `peso_kg`, `contenido`, `impuesto`, `excedente`, `estado`.
   - `POST /api/login` → token. Sin token o token inválido: **401**.
   - `POST /api/equipajes` (operador o admin): consulta a la ADUANA; no permitido → **422** con la observación; Aduana apagada → **503**; máximo **2 piezas** por pasajero por vuelo → **409**; si el peso total del pasajero en ese vuelo pasa de **46 kg**, excedente **Bs 20 por kg** de más.
   - `PUT /api/equipajes/{codigo}/estado`: solo avanza `registrado → embarcado → entregado`; salto o retroceso → **422**.
   - `DELETE /api/equipajes/{codigo}`: solo **admin** (**403** para operador) y solo si está `registrado` (**409**).
   - `GET /api/equipajes/{codigo}/rastreo`: **sin token**, devuelve solo `vuelo` y `estado`.
3. **SERVICIO VUELOS** (GraphQL Node, tabla `vuelos`: `codigo`, `origen`, `destino`, `fecha`, `hora`, `estado`: programado, abordando, despegado, cancelado).
   - Queries `vuelos(estado)` y `vuelo(codigo)`; el campo `equipajes` de un vuelo se obtiene **llamando a la API EQUIPAJES** (el servicio inicia sesión y usa su token).
   - Mutation `cambiarEstado(codigo, estado)`: no pasa a `despegado` si hay equipajes `registrado` (`"Hay equipajes sin embarcar"`); un vuelo `cancelado` o `despegado` ya no cambia.
4. **APP ESCRITORIO** (C# Forms): login, registrar equipaje mostrando la observación o el impuesto, cambiar el estado de un equipaje y ver los vuelos en un `DataGridView` (GraphQL).
5. **PANTALLA PÚBLICA** (HTML + JS): vuelos del día por GraphQL **cada 10 s** y buscador de equipaje por etiqueta (rastreo REST sin token).

Requisitos: migraciones, modelos y seeders con **Faker** (al menos 5 vuelos y 2 usuarios, uno por rol); códigos 200, 201, 401, 403, 404, 409, 422 y 503; errores de GraphQL en `errors`; de SOAP como `SoapFault`; ningún componente se cae si otro está apagado.

## Por dónde empiezo (orden en el examen)

Primero lee los dos ejercicios y **haz los dos dibujos** ([COMO-RESOLVER, paso 1](../../COMO-RESOLVER.md)). Empieza por el que más dominas; aquí va el Ejercicio 1 primero porque no necesita XAMPP.

| # | Qué | Depende de | Tiempo |
|---|---|---|---|
| 0 | Proyecto NetBeans con el jar; XAMPP; base `bd_aeropuerto`; `nuevo-laravel.bat` y `nuevo-node.bat` | — | 10 min |
| 1 | `ServidorSegip` (TCP) y `ServidorMigracion` (UDP) | nadie | 10 min |
| 2 | `Cobro`, `IBanco`, `Banco`, `ServidorBanco` (RMI 1100) | nadie | 15 min |
| 3 | `Boleto`, `IAerolinea`, `Aerolinea` **sin JGroups**, `ServidorAerolinea`, `AgenteViajes` → probar todos los motivos | 1, 2 | 30 min |
| 4 | `Manifiesto`, `Mostrador` y el `avisar` en Aerolinea (JGroups) | 3 | 20 min |
| 5 | SOAP **Aduana** | nadie | 10 min |
| 6 | **Laravel**: login + JWT + `RolMiddleware` + equipajes (con SOAP) + seeders. Probar en Postman | 5 | 40 min |
| 7 | **GraphQL** vuelos (con `equipajes.js` que llama al REST) | 6 | 20 min |
| 8 | App Forms y pantalla web | 6, 7 | 25 min |
| 9 | Apagar un servicio y ver que todos responden un mensaje claro | todo | 5 min |

---

## Paso a paso · Ejercicio 1 (NetBeans)

1. *File → New Project → Java with Ant → Java Application*, nombre `Pasajes`, carpeta `C:\examen\java`, **sin** marcar *Create Main Class*.
2. Clic derecho en *Libraries → Add JAR/Folder* → `00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar` (del repo clonado).
3. Clic derecho en el proyecto → *Properties → Run → VM Options*: `-Djava.net.preferIPv4Stack=true`.
4. Clic derecho en *Source Packages → New → Java Class* para cada archivo de la sección **Archivos · Ejercicio 1** (mismo nombre, paquete vacío) y pega el código. Son 13: `ServidorSegip`, `ServidorMigracion`, `Cobro`, `IBanco`, `Banco`, `ServidorBanco`, `Boleto`, `IAerolinea`, `Manifiesto`, `Aerolinea`, `ServidorAerolinea`, `Mostrador`, `AgenteViajes`.
5. Ejecuta cada uno con clic derecho → *Run File* (`Shift + F6`), **en este orden**, cada uno queda en su pestaña de *Output*:
   `ServidorSegip` → `ServidorMigracion` → `ServidorBanco` → `ServidorAerolinea` → `Mostrador` → `AgenteViajes`.
6. Para un segundo mostrador: *Properties → Run → Main Class* `Mostrador`, *Arguments* `m2` → `F6` ([GUIA-PROGRAMAS 2.7](../../GUIA-PROGRAMAS.md#27-consola-cuando-netbeans-molesta-extra) si prefieres consola).

Consola (cada línea en su ventana, dentro de la carpeta con los `.java`):
```bat
set CP=out;C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar
javac -cp %CP% -d out *.java
java -cp out ServidorSegip
java -cp out ServidorMigracion
java -cp out ServidorBanco
java -Djava.net.preferIPv4Stack=true -cp %CP% ServidorAerolinea
java -Djava.net.preferIPv4Stack=true -cp %CP% Mostrador m1
java -cp %CP% AgenteViajes
```

**Qué cambié frente al [ejercicio 14](../14-aerolinea-integrado/README.md)** (si ya lo practicaste): Migración es **UDP** en vez de SOAP, el Banco controla el **límite diario** en vez de llamar a antifraude, los vuelos están en un `Map` dentro de la Aerolínea (no hay GraphQL) y los mostradores tienen `/abordar` replicado.

## Paso a paso · Ejercicio 2

### A. SOAP Aduana
**Visual Studio (morado):** *Archivo → Nuevo → Proyecto → Sitio web vacío de ASP.NET (.NET Framework)* → clic derecho en el sitio → *Agregar → Servicio web (ASMX)* → nombre `Aduana` → reemplaza `App_Code/Aduana.cs` con el de abajo → fija el puerto **51305** ([GUIA-PROGRAMAS 3.1](../../GUIA-PROGRAMAS.md#31-servicio-soap-asmx--como-el-docente-app_code)) → `Ctrl + F5`. Prueba en `http://localhost:51305/Aduana.asmx` → `VerificarEquipaje` con `1001`, `40`, `ropa` → `Excede el peso máximo por pieza`.

**Sin Visual Studio:** NetBeans, otro proyecto, clase `ServidorAduana` → `Shift + F6` (puerto 8086). En el `.env` de Laravel: `SOAP_ADUANA=http://localhost:8086/Aduana.asmx`.

### B. API EQUIPAJES (Laravel, VS Code)
1. XAMPP: *Start* en Apache y MySQL → phpMyAdmin → *Nueva* → base `bd_aeropuerto`.
2. Terminal (cmd) en la carpeta del repo:
```bat
cd C:\guia\00-preparacion\sin-internet
nuevo-laravel.bat equipajes
cd C:\examen\equipajes
code .
```
3. En `.env`: `DB_DATABASE=bd_aeropuerto` (y `SOAP_ADUANA=...` si no es 51305).
4. En la terminal de VS Code (`Ctrl + ñ`):
```bash
php artisan install:api
php artisan make:migration add_role_to_users_table --table=users
php artisan make:model Vuelo -m
php artisan make:model Equipaje -m
php artisan make:controller LoginController
php artisan make:controller EquipajeController
php artisan make:middleware JwtMiddleware
php artisan make:middleware RolMiddleware
```
5. Crea a mano la carpeta `app/Services` y dentro `Aduana.php` (clic derecho → *New File*).
6. Abre cada archivo que se creó y **reemplaza todo su contenido** por el de la sección **Archivos · Laravel** (las migraciones están en `database/migrations`, el nombre empieza con la fecha; busca el que termina en `_create_vuelos_table.php`, etc.). También `database/seeders/DatabaseSeeder.php` y `routes/api.php`.
7. Corre:
```bash
php artisan migrate:fresh --seed
php artisan serve
```
8. Postman: `POST http://localhost:8000/api/login` con `{"email":"operador@aeropuerto.bo","password":"password"}` → copiar el `token` → en las demás peticiones *Authorization → Bearer Token*. Probar la tabla de pruebas de abajo.

### C. SERVICIO VUELOS (Node, VS Code)
```bat
cd C:\guia\00-preparacion\sin-internet
nuevo-node.bat vuelos
cd C:\examen\vuelos
code .
```
Crea `database.js`, `equipajes.js`, `schema.js`, `server.js` y la carpeta `public` con `pantalla.html` (copiar de abajo). Usa **la misma base** `bd_aeropuerto` que Laravel: la tabla `vuelos` ya la creó el seeder (si arrancas Node primero, la crea Node con 5 vuelos). Corre `node server.js` y abre `http://localhost:4000/graphql`.

### D. Clientes
- **App Escritorio:** Visual Studio → abre `proyecto-vs/ClienteForms.sln` (o crea *Aplicación de Windows Forms (.NET Framework)*, agrega la referencia `System.Web.Extensions` y reemplaza `Form1.cs`) → `F5`. Login `operador@aeropuerto.bo` / `password`.
- **Pantalla pública:** `http://localhost:4000/pantalla.html` (la sirve el Node).

---

## Pruebas (corrida real)

**Ejercicio 1 · Agente de Viajes** (en este orden, con todo encendido):
```
1001 OB-101 1   BOLETO R-0001 | ANA FLORES | vuelo OB-101 | 1 asiento(s) | Bs 450.0
1002 OB-202 1   BOLETO R-0002 | PEDRO ROJAS | vuelo OB-202 | 1 asiento(s) | Bs 364.0     (70 años: -30 %)
1005 OB-101 3   BOLETO R-0003 | JORGE QUISPE | vuelo OB-101 | 3 asiento(s) | Bs 1215.0   (3 asientos: -10 %)
1005 OB-303 2   BOLETO R-0004 | JORGE QUISPE | vuelo OB-303 | 2 asiento(s) | Bs 1960.0
1005 OB-202 2   RECHAZADO (OB-202): Límite diario excedido     (1215 + 1960 + 1040 > 4000)
1004 OB-202 1   RECHAZADO (OB-202): Saldo insuficiente
1001 OB-303 1   RECHAZADO (OB-303): Asientos insuficientes
1003 OB-101 1   RECHAZADO (OB-101): Pasajero con arraigo
9999 OB-101 1   RECHAZADO (OB-101): CI inválido
1001 OB-999 1   RECHAZADO (OB-999): Vuelo inexistente
Opción 2, CI 1005   →  R-0003 y R-0004
SEGIP apagado      →  Servicio SEGIP no disponible
MIGRACIÓN apagada  →  Servicio MIGRACIÓN no disponible
BANCO apagado      →  Servicio BANCO no disponible
Dos agentes a la vez por los 2 últimos de OB-202: uno BOLETO R-0005, el otro Asientos insuficientes
```
**Mostradores:** `m1` muestra `>>> PASAJERO:OB-101:1001:ANA FLORES:1` al instante. `m2`, que entra al final, muestra `** Manifiesto recibido de los otros mostradores: [OB-303, OB-202, OB-101]`. En `m2`: `/abordar 1005` → en **m1** `/manifiesto OB-101` muestra `1005  JORGE QUISPE  3 asiento/s  ABORDADO`. `/abordar 7777` → `El CI 7777 no esta en ningun manifiesto`.

> En la consola de NetBeans las tildes pueden verse como `?` (`L?mite`): es solo la consola; el texto que viaja es el correcto.

**Ejercicio 2 · API EQUIPAJES** (con token de operador salvo que diga admin):

| Petición | Resultado |
|---|---|
| `GET /api/equipajes` sin token / con token `abc` | 401 |
| `POST` 1001, OB-101, 30 kg, ropa | 201 `EQ-0001`, impuesto 0, excedente 0, `Sin observaciones` |
| `POST` 1001, OB-101, 20 kg, electronica | 201 `EQ-0002`, impuesto **50**, excedente **80** (50 kg − 46 = 4 kg × 20) |
| `POST` tercera pieza de 1001 en OB-101 | 409 `El pasajero ya registro 2 piezas en el vuelo OB-101` |
| `POST` contenido `armas` | 422 `Contenido prohibido` |
| `POST` 35 kg | 422 `Excede el peso máximo por pieza` |
| `POST` peso 0 / contenido vacío | 422 `El peso debe ser mayor a 0` / `El contenido es obligatorio` (*SoapFault*) |
| `POST` vuelo `OB-999` | 404 `No existe el vuelo OB-999` |
| `PUT /equipajes/EQ-0001/estado` `entregado` (salto) | 422 `No se puede pasar de registrado a entregado` |
| `PUT ... embarcado` y luego `registrado` (retroceso) | 200 y luego 422 |
| `DELETE /equipajes/EQ-0002` con operador | 403 `Acceso denegado para el rol operador` |
| `DELETE /equipajes/EQ-0001` (embarcado) con admin | 409 |
| `DELETE` de uno `registrado` con admin | 200 `Equipaje EQ-0003 eliminado` |
| `GET /equipajes/EQ-0001/rastreo` sin token | 200 `{"vuelo":"OB-101","estado":"embarcado"}` |
| Aduana apagada | 503 `El servicio de la ADUANA no responde` |

**GraphQL:**
```
vuelo(codigo:"OB-101"){ equipajes {...} }   lista EQ-0001 (embarcado) y EQ-0002 (registrado)
cambiarEstado OB-101 abordando              ok
cambiarEstado OB-101 despegado              "Hay equipajes sin embarcar"
(embarcar EQ-0002 por REST)
cambiarEstado OB-101 despegado              ok
cambiarEstado OB-101 programado             "El vuelo OB-101 ya esta despegado y no cambia de estado"
cambiarEstado OB-404 abordando              "El vuelo OB-404 ya esta cancelado y no cambia de estado"
Laravel apagado: vuelos { equipajes }       los vuelos salen y cada equipajes trae el error "La API de equipajes (Laravel) no responde"
```
**Pantalla:** tabla de los 5 vuelos de hoy (OB-404 en rojo, CANCELADO); buscar `EQ-0001` → `Vuelo OB-101: su equipaje esta EMBARCADO`.

---

## Archivos · Ejercicio 1 (Java)

#### ServidorSegip.java (TCP :5002)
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

#### ServidorMigracion.java (UDP :6789)
```java
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashSet;
import java.util.Set;

public class ServidorMigracion {

    static final int PUERTO = 6789;
    static final Set<String> arraigos = new HashSet<>();

    public static void main(String[] args) {
        arraigos.add("1003");
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("MIGRACION (UDP) en el puerto " + PUERTO);
            byte[] buffer = new byte[1000];
            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);
                String texto = new String(peticion.getData(), 0, peticion.getLength()).trim();
                String respuesta;
                if (!texto.startsWith("arraigo:")) {
                    respuesta = "error:formato, use arraigo:ci";
                } else {
                    respuesta = arraigos.contains(texto.substring(8).trim()) ? "arraigo" : "libre";
                }
                System.out.println(texto + "  ->  " + respuesta);
                byte[] datos = respuesta.getBytes();
                socket.send(new DatagramPacket(datos, datos.length, peticion.getAddress(), peticion.getPort()));
            }
        } catch (Exception e) {
            System.out.println("Error en migracion: " + e.getMessage());
        }
    }
}
```

#### Cobro.java
```java
import java.io.Serializable;

public class Cobro implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean aprobado;
    private String codigoTransaccion;
    private String motivo;
    private double saldoRestante;

    public Cobro(boolean aprobado, String codigoTransaccion, String motivo, double saldoRestante) {
        this.aprobado = aprobado;
        this.codigoTransaccion = codigoTransaccion;
        this.motivo = motivo;
        this.saldoRestante = saldoRestante;
    }

    public boolean isAprobado() { return aprobado; }
    public String getCodigoTransaccion() { return codigoTransaccion; }
    public String getMotivo() { return motivo; }
    public double getSaldoRestante() { return saldoRestante; }

    @Override
    public String toString() {
        return aprobado ? "Cobro aprobado " + codigoTransaccion + ", saldo Bs " + saldoRestante : "Cobro rechazado: " + motivo;
    }
}
```

#### IBanco.java
```java
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IBanco extends Remote {
    Cobro Cobrar(String ci, double montoBs) throws RemoteException;
}
```

#### Banco.java (saldo + límite diario)
```java
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Banco extends UnicastRemoteObject implements IBanco {

    static final double LIMITE_DIARIO = 4000;

    private final Map<String, Double> saldos = new HashMap<>();
    private final Map<String, Double> cobradoHoy = new HashMap<>();
    private int correlativo = 0;

    public Banco() throws RemoteException {
        super();
        saldos.put("1001", 3000.0);
        saldos.put("1002", 2000.0);
        saldos.put("1003", 9000.0);
        saldos.put("1004", 200.0);
        saldos.put("1005", 12000.0);
    }

    @Override
    public synchronized Cobro Cobrar(String ci, double montoBs) throws RemoteException {
        System.out.println("Cobrar " + ci + " Bs " + montoBs);
        double saldo = saldos.getOrDefault(ci, 0.0);
        if (montoBs <= 0 || saldo < montoBs) return new Cobro(false, "", "Saldo insuficiente", saldo);

        String clave = ci + "|" + LocalDate.now();
        double yaCobrado = cobradoHoy.getOrDefault(clave, 0.0);
        if (yaCobrado + montoBs > LIMITE_DIARIO) return new Cobro(false, "", "Límite diario excedido", saldo);

        saldos.put(ci, saldo - montoBs);
        cobradoHoy.put(clave, yaCobrado + montoBs);
        correlativo++;
        String codigo = String.format("T-%04d", correlativo);
        System.out.println("  aprobado " + codigo + ", saldo Bs " + saldos.get(ci) + ", cobrado hoy Bs " + cobradoHoy.get(clave));
        return new Cobro(true, codigo, "", saldos.get(ci));
    }
}
```

#### ServidorBanco.java (registro 1100)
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
import java.util.List;

public interface IAerolinea extends Remote {
    Boleto ReservarVuelo(String ci, String codigoVuelo, int cantidad) throws RemoteException;
    List<Boleto> BoletosDe(String ci) throws RemoteException;
}
```

#### Manifiesto.java (lo usan Aerolinea y Mostrador)
```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Manifiesto {

    static void aplicar(HashMap<String, List<String>> manifiesto, String texto) {
        String[] p = texto.split(":");
        synchronized (manifiesto) {
            if (p[0].equals("PASAJERO") && p.length == 5) {
                manifiesto.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[2] + ":" + p[3] + ":" + p[4] + ":confirmado");
            } else if (p[0].equals("ABORDAR") && p.length == 2) {
                for (List<String> lista : manifiesto.values()) {
                    for (int i = 0; i < lista.size(); i++) {
                        if (lista.get(i).startsWith(p[1] + ":")) lista.set(i, lista.get(i).replace(":confirmado", ":abordado"));
                    }
                }
            }
        }
    }

    static boolean existe(Map<String, List<String>> manifiesto, String ci) {
        synchronized (manifiesto) {
            for (List<String> lista : manifiesto.values()) {
                for (String fila : lista) if (fila.startsWith(ci + ":")) return true;
            }
        }
        return false;
    }

    static void imprimir(Map<String, List<String>> manifiesto, String vuelo) {
        List<String> lista;
        synchronized (manifiesto) {
            lista = new ArrayList<>(manifiesto.getOrDefault(vuelo, new ArrayList<>()));
        }
        System.out.println("Manifiesto " + vuelo + " (" + lista.size() + " pasajero/s):");
        for (String fila : lista) {
            String[] p = fila.split(":");
            System.out.println("   " + p[0] + "  " + p[1] + "  " + p[2] + " asiento/s  " + p[3].toUpperCase());
        }
    }
}
```

#### Aerolinea.java (TCP + UDP + RMI + JGroups)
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

    private final Map<String, Double> precios = new HashMap<>();
    private final Map<String, Integer> libres = new HashMap<>();
    private final Map<String, List<Boleto>> boletos = new HashMap<>();
    private final HashMap<String, List<String>> manifiesto = new HashMap<>();
    private JChannel canal;
    private int correlativo = 0;

    public Aerolinea() throws RemoteException {
        super();
        precios.put("OB-101", 450.0);
        precios.put("OB-202", 520.0);
        precios.put("OB-303", 980.0);
        libres.put("OB-101", 4);
        libres.put("OB-202", 3);
        libres.put("OB-303", 2);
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
            String r = fromServer.readLine();
            return r == null ? "caido" : r;
        } catch (IOException e) {
            return "caido";
        }
    }

    private String consultarMigracion(String ci) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(3000);
            byte[] datos = ("arraigo:" + ci).getBytes();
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
    public synchronized Boleto ReservarVuelo(String ci, String codigoVuelo, int cantidad) throws RemoteException {
        System.out.println("ReservarVuelo " + ci + " " + codigoVuelo + " x" + cantidad);

        String segip = consultarSegip(ci);
        if (segip.equals("caido")) return Boleto.rechazado(codigoVuelo, "Servicio SEGIP no disponible");
        if (!segip.startsWith("valido")) return Boleto.rechazado(codigoVuelo, "CI inválido");
        String[] datos = segip.split(":");
        String nombre = datos[1];
        int edad = Integer.parseInt(datos[2]);

        String migracion = consultarMigracion(ci);
        if (migracion.equals("caido")) return Boleto.rechazado(codigoVuelo, "Servicio MIGRACIÓN no disponible");
        if (migracion.equals("arraigo")) return Boleto.rechazado(codigoVuelo, "Pasajero con arraigo");

        if (!precios.containsKey(codigoVuelo)) return Boleto.rechazado(codigoVuelo, "Vuelo inexistente");
        if (cantidad < 1 || libres.get(codigoVuelo) < cantidad) return Boleto.rechazado(codigoVuelo, "Asientos insuficientes");

        double monto = precios.get(codigoVuelo) * cantidad;
        if (edad >= 65) monto = monto * 0.70;
        if (cantidad >= 3) monto = monto * 0.90;
        monto = Math.round(monto * 100) / 100.0;

        Cobro cobro;
        try {
            IBanco banco = (IBanco) LocateRegistry.getRegistry("localhost", 1100).lookup("Banco");
            cobro = banco.Cobrar(ci, monto);
        } catch (Exception e) {
            return Boleto.rechazado(codigoVuelo, "Servicio BANCO no disponible");
        }
        if (!cobro.isAprobado()) return Boleto.rechazado(codigoVuelo, cobro.getMotivo());

        libres.put(codigoVuelo, libres.get(codigoVuelo) - cantidad);
        correlativo++;
        String codigo = String.format("R-%04d", correlativo);
        Boleto boleto = new Boleto(true, codigo, nombre, codigoVuelo, cantidad, monto, "");
        boletos.computeIfAbsent(ci, k -> new ArrayList<>()).add(boleto);
        System.out.println("  " + boleto + "  (" + cobro.getCodigoTransaccion() + ", quedan " + libres.get(codigoVuelo) + ")");
        avisar("PASAJERO:" + codigoVuelo + ":" + ci + ":" + nombre + ":" + cantidad);
        return boleto;
    }

    @Override
    public synchronized List<Boleto> BoletosDe(String ci) throws RemoteException {
        return new ArrayList<>(boletos.getOrDefault(ci, new ArrayList<>()));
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
        Manifiesto.aplicar(manifiesto, msg.getObject());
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
    }
}
```

#### ServidorAerolinea.java (registro 1099)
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
```

#### AgenteViajes.java (cliente RMI con menú)
```java
import java.rmi.registry.LocateRegistry;
import java.util.List;
import java.util.Scanner;

public class AgenteViajes {
    public static void main(String[] args) {
        try {
            IAerolinea aerolinea = (IAerolinea) LocateRegistry.getRegistry("localhost", 1099).lookup("Aerolinea");
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.println("\n1. Reservar vuelo   2. Boletos de un CI   0. Salir");
                System.out.print("Opcion: ");
                String op = sc.nextLine().trim();
                if (op.equals("0")) break;
                try {
                    if (op.equals("1")) {
                        System.out.print("CI: ");
                        String ci = sc.nextLine().trim();
                        System.out.print("Codigo de vuelo: ");
                        String vuelo = sc.nextLine().trim();
                        System.out.print("Cantidad de asientos: ");
                        int cantidad = Integer.parseInt(sc.nextLine().trim());
                        System.out.println(aerolinea.ReservarVuelo(ci, vuelo, cantidad));
                    } else if (op.equals("2")) {
                        System.out.print("CI: ");
                        List<Boleto> lista = aerolinea.BoletosDe(sc.nextLine().trim());
                        if (lista.isEmpty()) System.out.println("No tiene boletos");
                        lista.forEach(System.out::println);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("La cantidad debe ser un numero");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: no se pudo conectar con la AEROLINEA (" + e.getMessage() + ")");
        }
    }
}
```

## Archivos · SOAP Aduana

#### aduana-soap-csharp/Aduana.asmx
```aspx
<%@ WebService Language="C#" CodeBehind="~/App_Code/Aduana.cs" Class="Aduana" %>
```

#### aduana-soap-csharp/App_Code/Aduana.cs
```csharp
using System.Web.Services;
using System.Web.Services.Protocols;

public class Declaracion
{
    public bool Permitido { get; set; }
    public double Impuesto { get; set; }
    public string Observacion { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class Aduana : System.Web.Services.WebService
{
    static readonly string[] prohibidos = { "armas", "explosivos", "animales" };

    [WebMethod]
    public Declaracion VerificarEquipaje(string ci, double pesoKg, string contenido)
    {
        if (pesoKg <= 0)
            throw new SoapException("El peso debe ser mayor a 0", SoapException.ClientFaultCode);
        if (string.IsNullOrWhiteSpace(contenido))
            throw new SoapException("El contenido es obligatorio", SoapException.ClientFaultCode);

        string c = contenido.Trim().ToLower();
        foreach (string p in prohibidos)
        {
            if (c == p) return new Declaracion { Permitido = false, Impuesto = 0, Observacion = "Contenido prohibido" };
        }
        if (pesoKg > 32)
            return new Declaracion { Permitido = false, Impuesto = 0, Observacion = "Excede el peso m\u00e1ximo por pieza" };
        if (c == "electronica")
            return new Declaracion { Permitido = true, Impuesto = 50, Observacion = "Electronica: paga impuesto de Bs 50" };
        return new Declaracion { Permitido = true, Impuesto = 0, Observacion = "Sin observaciones" };
    }
}
```

#### aduana-soap-java/ServidorAduana.java (mismo contrato, sin Visual Studio)
```java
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
```

## Archivos · Laravel (equipajes-laravel)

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

#### database/migrations/…_create_vuelos_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (Schema::hasTable('vuelos')) {
            return;
        }
        Schema::create('vuelos', function (Blueprint $table) {
            $table->id();
            $table->string('codigo', 10)->unique();
            $table->string('origen');
            $table->string('destino');
            $table->date('fecha');
            $table->string('hora', 5);
            $table->string('estado')->default('programado');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('vuelos');
    }
};
```

#### database/migrations/…_create_equipajes_table.php
```php
<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('equipajes', function (Blueprint $table) {
            $table->id();
            $table->string('codigo_etiqueta', 10)->unique();
            $table->string('ci', 15);
            $table->string('vuelo', 10);
            $table->decimal('peso_kg', 6, 2);
            $table->string('contenido');
            $table->decimal('impuesto', 8, 2)->default(0);
            $table->decimal('excedente', 8, 2)->default(0);
            $table->string('estado')->default('registrado');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('equipajes');
    }
};
```

#### app/Models/Vuelo.php
```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Vuelo extends Model
{
    public $timestamps = false;
    protected $fillable = ['codigo', 'origen', 'destino', 'fecha', 'hora', 'estado'];
}
```

#### app/Models/Equipaje.php
```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Equipaje extends Model
{
    protected $fillable = ['codigo_etiqueta', 'ci', 'vuelo', 'peso_kg', 'contenido', 'impuesto', 'excedente', 'estado'];

    protected function casts(): array
    {
        return ['peso_kg' => 'float', 'impuesto' => 'float', 'excedente' => 'float'];
    }
}
```

#### database/seeders/DatabaseSeeder.php (Faker: 2 usuarios y 5 vuelos)
```php
<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\Vuelo;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => fake()->name(), 'email' => 'admin@aeropuerto.bo', 'role' => 'admin']);
        User::factory()->create(['name' => fake()->name(), 'email' => 'operador@aeropuerto.bo', 'role' => 'operador']);

        if (Vuelo::count() > 0) {
            return;
        }
        $ciudades = ['Sucre', 'La Paz', 'Santa Cruz', 'Cochabamba', 'Tarija', 'Cobija', 'Trinidad', 'Potosi'];
        $codigos = ['OB-101', 'OB-202', 'OB-303', 'OB-404', 'OB-505'];
        foreach ($codigos as $i => $codigo) {
            $origen = fake()->randomElement($ciudades);
            Vuelo::create([
                'codigo' => $codigo,
                'origen' => $origen,
                'destino' => fake()->randomElement(array_values(array_diff($ciudades, [$origen]))),
                'fecha' => now()->toDateString(),
                'hora' => sprintf('%02d:%02d', 7 + $i * 3, fake()->randomElement([0, 15, 30, 45])),
                'estado' => $codigo == 'OB-404' ? 'cancelado' : 'programado',
            ]);
        }
    }
}
```

#### app/Services/Aduana.php (Laravel → SOAP)
```php
<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class Aduana
{
    public static function verificar($ci, $pesoKg, $contenido)
    {
        $url = env('SOAP_ADUANA', 'http://localhost:51305/Aduana.asmx');
        $sobre = '<?xml version="1.0" encoding="utf-8"?>'
            . '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>'
            . '<VerificarEquipaje xmlns="http://tempuri.org/">'
            . '<ci>' . htmlspecialchars($ci) . '</ci>'
            . '<pesoKg>' . $pesoKg . '</pesoKg>'
            . '<contenido>' . htmlspecialchars($contenido) . '</contenido>'
            . '</VerificarEquipaje></soap:Body></soap:Envelope>';

        try {
            $r = Http::timeout(5)
                ->withHeaders(['SOAPAction' => '"http://tempuri.org/VerificarEquipaje"'])
                ->withBody($sobre, 'text/xml; charset=utf-8')
                ->post($url);
        } catch (\Exception $e) {
            return ['estado' => 'caido'];
        }

        $xml = @simplexml_load_string($r->body());
        if ($xml === false) {
            return ['estado' => 'caido'];
        }
        $body = $xml->children('http://schemas.xmlsoap.org/soap/envelope/')->Body;
        $fault = $body->children('http://schemas.xmlsoap.org/soap/envelope/')->Fault;
        if ($fault->count() > 0) {
            return ['estado' => 'rechazado', 'observacion' => (string) $fault->children()->faultstring];
        }
        $res = $body->children('http://tempuri.org/')->VerificarEquipajeResponse->VerificarEquipajeResult;
        if ((string) $res->Permitido !== 'true') {
            return ['estado' => 'rechazado', 'observacion' => (string) $res->Observacion];
        }
        return ['estado' => 'permitido', 'impuesto' => (float) $res->Impuesto, 'observacion' => (string) $res->Observacion];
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

#### app/Http/Controllers/EquipajeController.php
```php
<?php

namespace App\Http\Controllers;

use App\Models\Equipaje;
use App\Models\Vuelo;
use App\Services\Aduana;
use Illuminate\Http\Request;

class EquipajeController extends Controller
{
    const MAX_PIEZAS = 2;
    const PESO_LIBRE = 46;
    const BS_POR_KG = 20;
    const SIGUIENTE = ['registrado' => 'embarcado', 'embarcado' => 'entregado'];

    public function index(Request $request)
    {
        $consulta = Equipaje::orderBy('id');
        if ($request->filled('vuelo')) {
            $consulta->where('vuelo', $request->vuelo);
        }
        if ($request->filled('estado')) {
            $consulta->where('estado', $request->estado);
        }
        return response()->json($consulta->get(), 200);
    }

    public function show($codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        return response()->json($equipaje, 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ci' => 'required|string|max:15',
            'vuelo' => 'required|string|max:10',
            'peso_kg' => 'required|numeric',
            'contenido' => 'nullable|string',
        ]);
        $contenido = trim($datos['contenido'] ?? '');

        if (!Vuelo::where('codigo', $datos['vuelo'])->exists()) {
            return response()->json(['message' => 'No existe el vuelo ' . $datos['vuelo']], 404);
        }

        $piezas = Equipaje::where('ci', $datos['ci'])->where('vuelo', $datos['vuelo'])->get();
        if ($piezas->count() >= self::MAX_PIEZAS) {
            return response()->json(['message' => 'El pasajero ya registro ' . self::MAX_PIEZAS . ' piezas en el vuelo ' . $datos['vuelo']], 409);
        }

        $aduana = Aduana::verificar($datos['ci'], $datos['peso_kg'], $contenido);
        if ($aduana['estado'] == 'caido') {
            return response()->json(['message' => 'El servicio de la ADUANA no responde'], 503);
        }
        if ($aduana['estado'] == 'rechazado') {
            return response()->json(['message' => $aduana['observacion']], 422);
        }

        $pesoAnterior = $piezas->sum('peso_kg');
        $pesoTotal = $pesoAnterior + $datos['peso_kg'];
        $kgDeMas = max(0, $pesoTotal - self::PESO_LIBRE) - max(0, $pesoAnterior - self::PESO_LIBRE);

        $equipaje = Equipaje::create([
            'codigo_etiqueta' => 'TEMP-' . uniqid(),
            'ci' => $datos['ci'],
            'vuelo' => $datos['vuelo'],
            'peso_kg' => $datos['peso_kg'],
            'contenido' => $contenido,
            'impuesto' => $aduana['impuesto'],
            'excedente' => $kgDeMas * self::BS_POR_KG,
            'estado' => 'registrado',
        ]);
        $equipaje->update(['codigo_etiqueta' => sprintf('EQ-%04d', $equipaje->id)]);

        return response()->json(array_merge($equipaje->toArray(), ['observacion_aduana' => $aduana['observacion']]), 201);
    }

    public function cambiarEstado(Request $request, $codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        $nuevo = $request->input('estado');
        if (!isset(self::SIGUIENTE[$equipaje->estado]) || self::SIGUIENTE[$equipaje->estado] !== $nuevo) {
            return response()->json(['message' => 'No se puede pasar de ' . $equipaje->estado . ' a ' . ($nuevo ?? '(vacio)')], 422);
        }
        $equipaje->update(['estado' => $nuevo]);
        return response()->json($equipaje, 200);
    }

    public function destroy($codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        if ($equipaje->estado !== 'registrado') {
            return response()->json(['message' => 'Solo se elimina un equipaje registrado (esta ' . $equipaje->estado . ')'], 409);
        }
        $equipaje->delete();
        return response()->json(['message' => 'Equipaje ' . $codigo . ' eliminado'], 200);
    }

    public function rastreo($codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        return response()->json(['vuelo' => $equipaje->vuelo, 'estado' => $equipaje->estado], 200);
    }
}
```

#### routes/api.php
```php
<?php

use App\Http\Controllers\EquipajeController;
use App\Http\Controllers\LoginController;
use App\Http\Middleware\JwtMiddleware;
use App\Http\Middleware\RolMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);
Route::get('/equipajes/{codigo}/rastreo', [EquipajeController::class, 'rastreo']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::get('/equipajes', [EquipajeController::class, 'index']);
    Route::get('/equipajes/{codigo}', [EquipajeController::class, 'show']);

    Route::middleware(RolMiddleware::class . ':operador,admin')->group(function () {
        Route::post('/equipajes', [EquipajeController::class, 'store']);
        Route::put('/equipajes/{codigo}/estado', [EquipajeController::class, 'cambiarEstado']);
    });

    Route::delete('/equipajes/{codigo}', [EquipajeController::class, 'destroy'])
        ->middleware(RolMiddleware::class . ':admin');
});
```

## Archivos · Node (vuelos-graphql-node)

#### package.json
```json
{
  "name": "vuelos-graphql-equipajes",
  "version": "1.0.0",
  "main": "server.js",
  "scripts": {
    "serve": "node server.js",
    "dev": "nodemon server.js"
  },
  "dependencies": {
    "express": "^4.22.3",
    "express-graphql": "^0.12.0",
    "graphql": "^15.8.1",
    "mysql2": "^3.9.7",
    "sequelize": "^6.37.3"
  },
  "devDependencies": {
    "nodemon": "^3.1.10"
  }
}
```

#### database.js
```js
const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_aeropuerto', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Vuelo = sequelize.define('Vuelo', {
  codigo:  { type: Sequelize.STRING(10), allowNull: false, unique: true },
  origen:  { type: Sequelize.STRING, allowNull: false },
  destino: { type: Sequelize.STRING, allowNull: false },
  fecha:   { type: Sequelize.DATEONLY, allowNull: false },
  hora:    { type: Sequelize.STRING(5), allowNull: false },
  estado:  { type: Sequelize.STRING, allowNull: false, defaultValue: 'programado' }
}, { tableName: 'vuelos', timestamps: false });

async function datosIniciales() {
  if (await Vuelo.count() > 0) return;
  const hoy = new Date().toISOString().slice(0, 10);
  await Vuelo.bulkCreate([
    { codigo: 'OB-101', origen: 'Sucre', destino: 'La Paz', fecha: hoy, hora: '07:30' },
    { codigo: 'OB-202', origen: 'Sucre', destino: 'Santa Cruz', fecha: hoy, hora: '10:15' },
    { codigo: 'OB-303', origen: 'La Paz', destino: 'Cobija', fecha: hoy, hora: '13:40' },
    { codigo: 'OB-404', origen: 'Sucre', destino: 'Tarija', fecha: hoy, hora: '16:00', estado: 'cancelado' },
    { codigo: 'OB-505', origen: 'Sucre', destino: 'Cochabamba', fecha: hoy, hora: '18:20' }
  ]);
}

module.exports = { sequelize, Vuelo, datosIniciales };
```

#### equipajes.js (Node → REST con token)
```js
const API = 'http://127.0.0.1:8000/api';
const USUARIO = { email: 'operador@aeropuerto.bo', password: 'password' };

let token = '';

async function login() {
  const r = await fetch(API + '/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(USUARIO)
  });
  if (!r.ok) throw new Error('No pude iniciar sesion en la API de equipajes');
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
    if (!r.ok) throw new Error('Error ' + r.status + ' en la API de equipajes');
    return r.json();
  } catch (e) {
    if (e.message.startsWith('Error ') || e.message.startsWith('No pude')) throw e;
    throw new Error('La API de equipajes (Laravel) no responde');
  }
}

async function equipajesDe(vuelo, estado) {
  let ruta = '/equipajes?vuelo=' + encodeURIComponent(vuelo);
  if (estado) ruta += '&estado=' + estado;
  return pedir(ruta);
}

module.exports = { equipajesDe };
```

#### schema.js
```js
const {
  GraphQLObjectType, GraphQLString, GraphQLFloat, GraphQLInt,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Vuelo } = require('./database');
const { equipajesDe } = require('./equipajes');

const ESTADOS = ['programado', 'abordando', 'despegado', 'cancelado'];
const FINALES = ['despegado', 'cancelado'];

const EquipajeType = new GraphQLObjectType({
  name: 'Equipaje',
  fields: {
    codigo_etiqueta: { type: GraphQLString },
    ci:              { type: GraphQLString },
    peso_kg:         { type: GraphQLFloat },
    contenido:       { type: GraphQLString },
    impuesto:        { type: GraphQLFloat },
    excedente:       { type: GraphQLFloat },
    estado:          { type: GraphQLString }
  }
});

const VueloType = new GraphQLObjectType({
  name: 'Vuelo',
  fields: {
    codigo:  { type: GraphQLString },
    origen:  { type: GraphQLString },
    destino: { type: GraphQLString },
    fecha:   { type: GraphQLString },
    hora:    { type: GraphQLString },
    estado:  { type: GraphQLString },
    equipajes: {
      type: new GraphQLList(EquipajeType),
      resolve: (v) => equipajesDe(v.codigo)
    },
    totalEquipajes: {
      type: GraphQLInt,
      resolve: async (v) => (await equipajesDe(v.codigo)).length
    }
  }
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    vuelos: {
      type: new GraphQLList(VueloType),
      args: { estado: { type: GraphQLString }, fecha: { type: GraphQLString } },
      resolve(parent, args) {
        const where = {};
        if (args.estado) where.estado = args.estado;
        if (args.fecha) where.fecha = args.fecha;
        return Vuelo.findAll({ where, order: [['fecha', 'ASC'], ['hora', 'ASC']] });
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
        if (!ESTADOS.includes(args.estado)) {
          throw new Error('Estado no valido. Opciones: ' + ESTADOS.join(', '));
        }
        if (FINALES.includes(v.estado)) {
          throw new Error('El vuelo ' + v.codigo + ' ya esta ' + v.estado + ' y no cambia de estado');
        }
        if (v.estado === args.estado) {
          throw new Error('El vuelo ' + v.codigo + ' ya esta ' + v.estado);
        }
        if (args.estado === 'despegado') {
          const registrados = await equipajesDe(v.codigo, 'registrado');
          if (registrados.length > 0) throw new Error('Hay equipajes sin embarcar');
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

#### public/pantalla.html (Pantalla Pública)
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
    .abordando { color: #7CFC00; }
    .aviso { color: #ffb84d; font-weight: bold; min-height: 20px; }
    input, button { padding: 6px; }
  </style>
</head>
<body>
  <h2>Salidas de hoy - Aeropuerto</h2>
  <div id="aviso" class="aviso"></div>
  <table>
    <thead><tr><th>Hora</th><th>Vuelo</th><th>Origen</th><th>Destino</th><th>Estado</th></tr></thead>
    <tbody id="vuelos"></tbody>
  </table>
  <p>Actualizado: <span id="hora">-</span></p>

  <h3>Rastrear mi equipaje</h3>
  <input id="codigo" placeholder="EQ-0001">
  <button onclick="rastrear()">Buscar</button>
  <p id="rastreo"></p>

  <script>
    const GRAPHQL = 'http://localhost:4000/graphql';
    const REST = 'http://localhost:8000/api';

    function hoy() {
      const d = new Date();
      return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
    }

    async function cargar() {
      try {
        const r = await fetch(GRAPHQL, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            query: 'query($f:String){ vuelos(fecha:$f) { hora codigo origen destino estado } }',
            variables: { f: hoy() }
          })
        });
        const d = await r.json();
        if (d.errors) throw new Error(d.errors[0].message);
        const filas = d.data.vuelos.map(v =>
          `<tr class="${v.estado}"><td>${v.hora}</td><td>${v.codigo}</td><td>${v.origen}</td>
           <td>${v.destino}</td><td>${v.estado.toUpperCase()}</td></tr>`).join('');
        document.getElementById('vuelos').innerHTML = filas || '<tr><td colspan="5">No hay vuelos para hoy</td></tr>';
        document.getElementById('aviso').textContent = '';
      } catch (e) {
        document.getElementById('aviso').textContent = 'Servicio de vuelos no disponible (' + e.message + ')';
      }
      document.getElementById('hora').textContent = new Date().toLocaleTimeString();
    }

    async function rastrear() {
      const codigo = document.getElementById('codigo').value.trim();
      const salida = document.getElementById('rastreo');
      if (!codigo) { salida.textContent = 'Escriba el codigo de su etiqueta'; return; }
      try {
        const r = await fetch(REST + '/equipajes/' + encodeURIComponent(codigo) + '/rastreo', { headers: { Accept: 'application/json' } });
        const d = await r.json();
        salida.textContent = r.ok ? 'Vuelo ' + d.vuelo + ': su equipaje esta ' + d.estado.toUpperCase() : d.message;
      } catch (e) {
        salida.textContent = 'El servicio de equipajes no responde';
      }
    }

    cargar();
    setInterval(cargar, 10000);
  </script>
</body>
</html>
```

## Archivos · C# (App Escritorio)

#### app-escritorio-forms/Form1.cs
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
        TextBox txtEmail, txtPassword, txtCi, txtVuelo, txtPeso, txtContenido, txtCodigo, txtResultado;
        ComboBox cmbEstado;
        DataGridView dgvVuelos, dgvEquipajes;
        Label lblUsuario;

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
        }

        void ArmarPantalla()
        {
            Text = "App Escritorio - Equipajes";
            ClientSize = new Size(820, 640);

            txtEmail = Caja("Email", 10, 10, 180, "operador@aeropuerto.bo");
            txtPassword = Caja("Password", 300, 10, 100, "password");
            txtPassword.PasswordChar = '*';
            Boton("Iniciar sesion", 520, 8, (s, e) => Ejecutar(IniciarSesion));
            lblUsuario = new Label { Location = new Point(650, 13), AutoSize = true };
            Controls.Add(lblUsuario);

            Controls.Add(new Label { Text = "Registrar equipaje (REST + Aduana SOAP)", Location = new Point(10, 45), AutoSize = true });
            txtCi = Caja("CI", 10, 68, 100, "1001");
            txtVuelo = Caja("Vuelo", 220, 68, 80, "OB-202");
            txtPeso = Caja("Peso kg", 410, 68, 60, "20");
            txtContenido = Caja("Contenido", 580, 68, 120, "ropa");
            Boton("Registrar", 10, 98, (s, e) => Ejecutar(Registrar));

            Controls.Add(new Label { Text = "Cambiar estado de un equipaje (REST)", Location = new Point(10, 135), AutoSize = true });
            txtCodigo = Caja("Etiqueta", 10, 158, 100, "EQ-0001");
            cmbEstado = new ComboBox { Location = new Point(220, 158), Width = 120, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbEstado.Items.AddRange(new object[] { "embarcado", "entregado" });
            cmbEstado.SelectedIndex = 0;
            Controls.Add(cmbEstado);
            Boton("Cambiar estado", 350, 156, (s, e) => Ejecutar(CambiarEstado));

            Controls.Add(new Label { Text = "Vuelos (GraphQL)", Location = new Point(10, 195), AutoSize = true });
            Boton("Actualizar vuelos", 130, 190, (s, e) => Ejecutar(VerVuelos));
            dgvVuelos = Grilla(10, 220, 800, 150);
            dgvVuelos.SelectionChanged += (s, e) => { if (dgvVuelos.CurrentRow != null) Ejecutar(VerEquipajes); };

            Controls.Add(new Label { Text = "Equipajes del vuelo seleccionado (GraphQL)", Location = new Point(10, 378), AutoSize = true });
            dgvEquipajes = Grilla(10, 398, 800, 140);

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, Location = new Point(10, 548), Size = new Size(800, 82) };
            Controls.Add(txtResultado);
        }

        TextBox Caja(string titulo, int x, int y, int ancho, string valor)
        {
            Controls.Add(new Label { Text = titulo, Location = new Point(x, y + 3), AutoSize = true });
            var t = new TextBox { Location = new Point(x + 65, y), Width = ancho, Text = valor };
            Controls.Add(t);
            return t;
        }

        void Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 120 };
            b.Click += accion;
            Controls.Add(b);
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

        static Dictionary<string, object> Leer(string json)
        {
            return new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(json);
        }

        Dictionary<string, object> GraphQL(string query, object variables)
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Content-Type"] = "application/json";
            var d = Leer(w.UploadString(GRAPHQL, "POST", Json(new { query, variables })));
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

        string IniciarSesion()
        {
            var d = Leer(Web().UploadString(REST + "/login", "POST", Json(new { email = txtEmail.Text, password = txtPassword.Text })));
            token = d["token"].ToString();
            var u = (Dictionary<string, object>)d["usuario"];
            lblUsuario.Text = u["name"] + " (" + u["role"] + ")";
            return "Sesion iniciada. " + VerVuelos();
        }

        string Registrar()
        {
            if (token == "") return "Primero inicie sesion";
            double peso;
            if (!double.TryParse(txtPeso.Text, out peso)) return "El peso debe ser un numero";
            var d = Leer(Web().UploadString(REST + "/equipajes", "POST", Json(new
            {
                ci = txtCi.Text.Trim(), vuelo = txtVuelo.Text.Trim(), peso_kg = peso, contenido = txtContenido.Text.Trim()
            })));
            txtCodigo.Text = d["codigo_etiqueta"].ToString();
            return "Equipaje registrado: " + d["codigo_etiqueta"] + Environment.NewLine
                 + "Aduana: " + d["observacion_aduana"] + Environment.NewLine
                 + "Impuesto Bs " + d["impuesto"] + "   Excedente Bs " + d["excedente"];
        }

        string CambiarEstado()
        {
            if (token == "") return "Primero inicie sesion";
            var d = Leer(Web().UploadString(REST + "/equipajes/" + txtCodigo.Text.Trim() + "/estado", "PUT",
                                            Json(new { estado = cmbEstado.Text })));
            return "Equipaje " + d["codigo_etiqueta"] + " ahora esta " + d["estado"];
        }

        string VerVuelos()
        {
            var data = GraphQL("{ vuelos { codigo origen destino fecha hora estado } }", null);
            dgvVuelos.DataSource = Tabla((ArrayList)data["vuelos"], "codigo", "origen", "destino", "fecha", "hora", "estado");
            return "Vuelos actualizados";
        }

        string VerEquipajes()
        {
            string codigo = dgvVuelos.CurrentRow.Cells["codigo"].Value.ToString();
            var data = GraphQL("query($c:String!){ vuelo(codigo:$c){ equipajes { codigo_etiqueta ci peso_kg contenido impuesto excedente estado } } }",
                               new { c = codigo });
            var vuelo = (Dictionary<string, object>)data["vuelo"];
            dgvEquipajes.DataSource = Tabla((ArrayList)vuelo["equipajes"], "codigo_etiqueta", "ci", "peso_kg", "contenido", "impuesto", "excedente", "estado");
            return "Equipajes de " + codigo;
        }
    }
}
```

---

## Variantes que puede pedir el docente (paso a paso)

| Si cambia… | Qué tocas |
|---|---|
| **Descuento distinto** (por ejemplo menores de 12 años −50 %) | En `Aerolinea.ReservarVuelo`, la línea `if (edad >= 65) monto = monto * 0.70;`: cambia la condición y el factor. |
| **Límite por cantidad de cobros** en vez de monto | En `Banco`: cambia `Map<String, Double> cobradoHoy` por `Map<String, Integer>` y compara con el máximo (igual que `ServidorAntifraude` del [ejercicio 14](../14-aerolinea-integrado/README.md#servidorantifraudejava-udp-cuenta-cobros-por-día)). |
| **Migración por SOAP** en vez de UDP | Usa el ejercicio 14: `Migracion.cs` + desde Java un POST con el sobre XML ([plantilla 15](../../plantillas/15-soap-java/README.md)). |
| **Vuelos en GraphQL** en vez de un `Map` | Usa `ClienteHttp.graphql(...)` como en `Aerolinea.java` del [ejercicio 14](../14-aerolinea-integrado/README.md). |
| **Anular una reserva** (`AnularReserva(codigo)`) | Agrega el método en `IAerolinea` y `Aerolinea`: busca el boleto, devuelve los asientos a `libres` y publica `ANULADO:vuelo:ci` (en `Manifiesto.aplicar` borra la fila). Si piden devolver el dinero, agrega `Devolver(ci, monto)` en `IBanco`. |
| **Mostrador que no deja abordar dos veces** | En `Mostrador`, antes de enviar `ABORDAR:` revisa si la fila ya termina en `:abordado`. |
| **Otros límites del equipaje** (3 piezas, 23 kg, Bs 30 por kg) | Constantes `MAX_PIEZAS`, `PESO_LIBRE`, `BS_POR_KG` al inicio de `EquipajeController`. |
| **Más contenidos con impuesto** | En `Aduana.cs` (y `ServidorAduana.java`), agrega otro `if (c == "...")` con su impuesto. |
| **Estado del equipaje `perdido`** | Agrega en `SIGUIENTE` del controlador; si "perdido" puede venir de cualquier estado, valida aparte antes del `if`. |
| **GraphQL que también registre equipaje** (mutation) | Copia `pedir` de `equipajes.js` con `method: 'POST'` y body JSON; patrón completo en [logica/integracion/clienteRest.js](../../logica/integracion/clienteRest.js). |
| **Node con REST en vez de GraphQL** | [Plantilla 13](../../plantillas/13-rest-node/README.md): `app.get('/api/vuelos')` y `app.put('/api/vuelos/:codigo/estado')` con la misma lógica de `cambiarEstado`. |
| **App web en vez de Forms** | Copia `pantalla.html` y agrega el login con `fetch(REST + '/login')` guardando el token en una variable (ejemplo en [ejercicio 15, paciente.html](../15-recetas-medicas/README.md)). |
