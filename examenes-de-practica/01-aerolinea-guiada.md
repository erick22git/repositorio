# Práctica guiada · Examen 01 (aerolínea integrada)

[← Exámenes de práctica](README.md) · Enunciado: [01-aerolinea-integrado.pdf](01-aerolinea-integrado.pdf) · Solución completa (ábrela al final): [ejercicio 14](../ejercicios/14-aerolinea-integrado/README.md)

Esta guía te lleva pieza por pieza con **la ruta exacta del archivo base**, **qué líneas cambiar** (antes → después), **qué bloque agregar** y **cómo probar**. Así se trabaja el día del examen: casi nunca se escribe desde cero, se parte de algo del repo y se adapta.

Cómo leer cada fase:
- **Qué aprendes:** el tema de la materia que practicas.
- **Abrir:** el archivo del repo que sirve de base.
- **Copiar como:** con qué nombre queda en tu proyecto.
- **Cambiar:** tabla con número de línea del archivo base, lo que dice y lo que debe decir.
- **Agregar:** código nuevo (solo lo que no está en la base).
- **✔ Control:** la prueba. No sigas sin que funcione.

---

## Fase 0 · Preparar todo (10 min)
| # | Qué | Dónde está la ayuda |
|---|---|---|
| 1 | XAMPP → **Start** en Apache y MySQL | [GUIA-PROGRAMAS 1](../GUIA-PROGRAMAS.md#1-xampp-primero-que-todo) |
| 2 | phpMyAdmin → crear **`bd_pasajeros`** y **`bd_vuelos`** | igual |
| 3 | `C:\guia\00-preparacion\sin-internet\nuevo-laravel.bat pasajeros` | [sin-internet](../00-preparacion/sin-internet/README.md) |
| 4 | `C:\guia\00-preparacion\sin-internet\nuevo-node.bat vuelos` | igual |
| 5 | NetBeans → proyecto **Aerolinea** (*Java with Ant*, **sin** Main Class) | [GUIA-PROGRAMAS 2.1](../GUIA-PROGRAMAS.md#21-crear-el-proyecto) |
| 6 | En ese proyecto: *Libraries → Add JAR/Folder* → `C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar` | [GUIA-PROGRAMAS 2.5](../GUIA-PROGRAMAS.md#25-agregar-un-jar-jgroups) |
| 7 | *Properties → Run → VM Options*: `-Djava.net.preferIPv4Stack=true` | igual |

✔ Control: existen `C:\examen\pasajeros\vendor` y `C:\examen\vuelos\node_modules`.

---

## Fase 1 · Leer, dibujar y ubicar en el repo (10 min)
Dibuja en papel una caja por programa y una flecha por comunicación. Después compara con este:

```
                  MOSTRADORES (JGroups)   SEGIP (TCP 5002)
                         ^ 6                 ^ 1
 Cliente Turista --RMI--> AEROLÍNEA (RMI 1099) --5 RMI--> BANCO (RMI 1100) --UDP--> ANTIFRAUDE (6789)
                         | 2 GraphQL   \ 3 REST+JWT
                         v              v
 App Forms --GraphQL--> VUELOS (Node 4000) --REST+token--> PASAJEROS (Laravel 8000) --4 SOAP--> MIGRACIÓN (C#)
 App Forms -------------------REST + JWT--------------------^
 Pantalla web --GraphQL--> VUELOS
```

**Cómo encontrar la base de cada pieza:**
1. Abre `README.md` → tabla **"Me piden… → voy a…"** y busca cada flecha.
2. "RMI que llama a un socket TCP y a otro RMI que llama a UDP" es **idéntico al final pasado** → [ejercicio 2, versión 2 (tours)](../ejercicios/2-rmi-sockets/README.md#versión-2--turismo-operadora-migración-banco-y-antifraude). Los archivos están en `ejercicios/2-rmi-sockets/v2-turismo/`.
3. Lo que el tour **no** tenía (Java → GraphQL, Java → REST con token, anular, roles, estados) está en `logica/README.md` → sección **"Integración"** y en `logica/integracion/`.

| Pieza | Programa | Archivo base exacto |
|---|---|---|
| SEGIP | NetBeans | `ejercicios/2-rmi-sockets/v2-turismo/ServidorMigracion.java` |
| ANTIFRAUDE | NetBeans | `ejercicios/2-rmi-sockets/v2-turismo/ServidorAntifraude.java` |
| BANCO | NetBeans | `v2-turismo/IBanco.java`, `BancoRMI.java`, `ServidorBanco.java`, `Pago.java`, `ClienteUDP.java` |
| AEROLÍNEA + Cliente | NetBeans | `v2-turismo/IOperadora.java`, `Operadora.java`, `ServidorOperadora.java`, `Voucher.java`, `Turista.java`, `ClienteTCP.java` + `logica/integracion/ClienteHttp.java` |
| MOSTRADORES | NetBeans | `plantillas/04-jgroups-java/Nodo.java` |
| MIGRACIÓN (SOAP) | Visual Studio | `plantillas/05-soap-csharp/App_Code/Servicio.cs` y `Servicio.asmx` |
| PASAJEROS (REST) | VS Code | `plantillas/06-rest-laravel/archivos/...` + `plantillas/07-jwt-laravel/archivos/...` + `logica/integracion/RolMiddleware.php` + `ejercicios/13-integrador-biblioteca/parte-b-biblioteca-laravel/app/Services/BibliotecaNacional.php` |
| VUELOS (GraphQL) | VS Code | `plantillas/08-graphql-node/*.js` + `logica/integracion/clienteRest.js` |
| App Aeropuerto | Visual Studio | `plantillas/11-cliente-forms-csharp/Form1.cs` |
| Pantalla web | VS Code | `plantillas/10-cliente-web/README.md` (el `index.html`) |

---

## Fase 2 · SEGIP por socket TCP (10 min)
**Qué aprendes:** servidor TCP multihilo con un protocolo de texto propio.
**Abrir:** `ejercicios/2-rmi-sockets/v2-turismo/ServidorMigracion.java`
**Copiar como:** `ServidorSegip.java` (en NetBeans: *New → Java Class* `ServidorSegip`, pegar todo).

**Cambiar:**
| Línea | Antes | Después |
|---|---|---|
| 5 | `public class ServidorMigracion {` | `public class ServidorSegip {` |
| 38–41 | `Map.of("123", "Bolivia", "456", "Peru", "11021654", "Bolivia")` | `Map.of("1001", "ANA FLORES:30", "1002", "PEDRO ROJAS:70", "1003", "LUIS VARGAS:45", "1004", "CARLA MENDOZA:25", "1005", "JORGE QUISPE:52")` |
| 43 | comentario `pasaporte:123 -> valido:Bolivia` | `ci:1001 -> valido:ANA FLORES:30 \| invalido` |
| 45 y 48 | `return "invalido:mensaje vacio";` / `"invalido:formato"` | `return "invalido";` (el PDF dice solo `invalido`) |
| 51–52 | `String pais = ...` / `"valido:" + pais : "invalido:no registrado"` | `String datos = REGISTRO.get(numero);` / `return datos != null ? "valido:" + datos : "invalido";` |

El puerto ya es **5002** (línea 7).

✔ Control: `Shift + F6` en `ServidorSegip`. Copia también `v2-turismo/ClienteTCP.java`, cambia en su línea 8 el `"hola"` por `"ci:1002"` y córrelo → `Respuesta: valido:PEDRO ROJAS:70`. Con `"ci:9999"` → `invalido`.

---

## Fase 3 · ANTIFRAUDE por socket UDP (10 min)
**Qué aprendes:** servidor UDP y una regla con memoria (contar por día).
**Abrir:** `ejercicios/2-rmi-sockets/v2-turismo/ServidorAntifraude.java` → **copiar igual**.

**Cambiar:** reemplaza el método `procesarSolicitud` (líneas **29–39**) por este. La idea del contador está en [logica → Contar cosas por día](../logica/README.md#contar-cosas-por-día-límite-de-intentos-máximo-de-cobros):
```java
static final java.util.Map<String, Integer> cobrosHoy = new java.util.HashMap<>();

// Protocolo:  riesgo:1005-500  ->  alto | bajo
static String procesarSolicitud(String mensaje) {
    try {
        String[] partes = mensaje.trim().substring(7).split("-");
        String ci = partes[0];
        double monto = Double.parseDouble(partes[1]);
        String clave = ci + "|" + java.time.LocalDate.now();
        int cantidad = cobrosHoy.getOrDefault(clave, 0);
        cobrosHoy.put(clave, cantidad + 1);
        return (monto > 5000 || cantidad >= 3) ? "alto" : "bajo";
    } catch (Exception e) {
        return "error:formato, use riesgo:ci-monto";
    }
}
```
`substring(7)` quita el texto `riesgo:` (7 letras).

✔ Control: copia `v2-turismo/ClienteUDP.java` y en su línea 8 pon `"riesgo:1005-500"`. Córrelo 4 veces → `bajo`, `bajo`, `bajo`, **`alto`**. Con `"riesgo:1001-6000"` → `alto`. **Reinicia el servidor** antes de seguir para que el contador vuelva a cero.

---

## Fase 4 · BANCO por RMI (15 min)
**Qué aprendes:** interfaz remota, objeto `Serializable` que viaja, servidor RMI que a la vez es cliente UDP, y un registro en otro puerto.
**Abrir y copiar igual:** `v2-turismo/IBanco.java`, `BancoRMI.java`, `ServidorBanco.java`, `Pago.java`, `ClienteUDP.java` (si no lo copiaste en la fase 3).

**`Pago.java`** (los atributos que pide el PDF):
| Línea | Antes | Después |
|---|---|---|
| 6–7 | `final boolean aprobado;` / `final String detalle;` | `final boolean aprobado;` / `final String codigoAutorizacion;` / `final String motivo;` |
| 9–12 | constructor con 2 datos | `public Pago(boolean aprobado, String codigoAutorizacion, String motivo) { ... }` asignando los 3 |
| agregar | — | `public String toString() { return aprobado ? "aprobado " + codigoAutorizacion : "rechazado: " + motivo; }` |

**`IBanco.java`**, línea 5: `Pago debitar(String pasaporte, double montoUSD)` → `Pago Cobrar(String ci, double montoBs)`.

**`BancoRMI.java`:**
| Línea | Antes | Después |
|---|---|---|
| 10 | `Map.of("123", 5000.0, "456", 100.0)` | `Map.of("1001", 3000.0, "1002", 2000.0, "1003", 9000.0, "1004", 200.0, "1005", 12000.0)` |
| agregar debajo de 10 | — | `private int correlativo = 0;` |
| 17 | `public synchronized Pago debitar(String pasaporte, double montoUSD)` | `public synchronized Pago Cobrar(String ci, double montoBs)` |
| 18–26 | (ver abajo) | **el orden cambia**: el PDF pide consultar el antifraude **antes** de mirar el saldo |

Cuerpo nuevo del método:
```java
Double saldo = saldos.get(ci);
if (saldo == null) return new Pago(false, "", "Cliente sin cuenta");

String riesgo = ClienteUDP.enviar("localhost", 6789, "riesgo:" + ci + "-" + montoBs);
if (riesgo.startsWith("ERROR")) return new Pago(false, "", "Servicio ANTIFRAUDE no disponible");
if (riesgo.equals("alto")) return new Pago(false, "", "Riesgo alto");
if (saldo < montoBs) return new Pago(false, "", "Saldo insuficiente");

saldos.put(ci, saldo - montoBs);
correlativo++;
return new Pago(true, String.format("A-%04d", correlativo), "");
```
`String.format("A-%04d", 1)` da `A-0001` ([logica → correlativos](../logica/README.md#códigos-correlativos-c-0001-r-0001-t-0001)).

**`ServidorBanco.java`:** no cambia (ya usa el **1100**).

✔ Control: copia `plantillas/03-rmi-java/ClienteRMI.java` como `PruebaBanco.java` y cambia el puerto a **1100**, el nombre a `"Banco"`, la interfaz a `IBanco` y la llamada a `Cobrar`. `Cobrar("1004", 450)` → `rechazado: Saldo insuficiente`; `Cobrar("1001", 900)` → `aprobado A-0001`. Reinicia Antifraude y Banco después.

---

## Fase 5 · MIGRACIÓN por SOAP en C# (10 min)
**Qué aprendes:** servicio SOAP (ASMX), objeto de respuesta y `SoapException`.
**Crear:** Visual Studio → *Sitio web vacío de ASP.NET (.NET Framework)* → *Agregar nuevo elemento → Servicio web (ASMX)* `Servicio.asmx` ([GUIA-PROGRAMAS 3.1](../GUIA-PROGRAMAS.md#31-servicio-soap-asmx--como-el-docente-app_code)).
**Abrir:** `plantillas/05-soap-csharp/App_Code/Servicio.cs` → pegar en tu `App_Code/Servicio.cs`.

**Cambiar:**
| Líneas | Antes | Después |
|---|---|---|
| 11–15 | `List<Dato> datos` con A1 y A2 | `private static Dictionary<string, string> arraigos = new Dictionary<string, string> { { "1003", "Orden judicial de arraigo" } };` |
| 19–43 | `Verificar`, `Buscar`, `Listar` | **un solo** método (abajo) |
| 47–52 | `class Dato` | `public class Resultado { public bool Arraigo { get; set; } public string Motivo { get; set; } }` |

```csharp
[WebMethod]
public Resultado VerificarArraigo(string ci)
{
    if (string.IsNullOrWhiteSpace(ci))
        throw new SoapException("El CI es obligatorio", SoapException.ClientFaultCode);
    foreach (char c in ci)
        if (!char.IsDigit(c)) throw new SoapException("El CI debe ser numerico", SoapException.ClientFaultCode);

    if (arraigos.ContainsKey(ci)) return new Resultado { Arraigo = true, Motivo = arraigos[ci] };
    return new Resultado { Arraigo = false, Motivo = "" };
}
```
Fija el puerto: clic en el sitio → `F4` → *Usar puerto dinámico = False* → *Número de puerto = 51305*.

✔ Control: `Ctrl + F5` → `http://localhost:51305/Servicio.asmx` → *VerificarArraigo* → `1003` → *Invocar* → `<Arraigo>true</Arraigo>`.
**Sin Visual Studio:** usa `plantillas/15-soap-java/ServidorSoap.java` con una sola operación `VerificarArraigo` (cómo agregar una operación: [plantilla 15](../plantillas/15-soap-java/README.md)).

---

## Fase 6 · PASAJEROS: REST en Laravel con JWT y roles (35 min)
**Qué aprendes:** CRUD REST, JWT (login + middleware), roles con 403, un REST que consume SOAP, y estados con 409/422.

### 6.1 Crear los archivos con artisan (en `C:\examen\pasajeros`)
`.env`: `DB_DATABASE=bd_pasajeros`. Luego:
```bash
php artisan install:api
php artisan make:migration add_role_to_users_table --table=users
php artisan make:model Pasajero -m
php artisan make:controller PasajeroController
php artisan make:controller LoginController
php artisan make:middleware JwtMiddleware
php artisan make:middleware RolMiddleware
```
Crea a mano la carpeta `app/Services`.

### 6.2 Qué copiar de dónde
| Tu archivo | Copiar de | Cambios |
|---|---|---|
| migración `add_role_to_users` | `ejercicios/12-elecciones/eleccion-api/database/migrations/2026_10_08_200000_add_role_to_users_table.php` | ninguno |
| migración `create_pasajeros` | `plantillas/06-rest-laravel/archivos/database/migrations/2026_01_01_000000_create_recursos_table.php` | tabla `pasajeros`; campos: `ci`, `nombre`, `vuelo`, `asientos` (unsignedInteger), `monto` (decimal 10,2), `estado` (default `'pendiente'`), `codigo_reserva` (nullable) |
| `app/Models/Pasajero.php` | `plantillas/06-rest-laravel/archivos/app/Models/Recurso.php` | `$fillable` con esos 7 campos |
| `LoginController.php` | `plantillas/07-jwt-laravel/archivos/app/Http/Controllers/LoginController.php` | línea 25: `'data' => ['id' => $user->id, 'email' => $user->email]` → agrega `'role' => $user->role` |
| `JwtMiddleware.php` | `plantillas/07-jwt-laravel/archivos/app/Http/Middleware/JwtMiddleware.php` | línea 23: `['usuario' => $decoded->data]` → `['user' => $decoded->data]` (el `RolMiddleware` lee `user`) |
| `RolMiddleware.php` | `logica/integracion/RolMiddleware.php` | ninguno |
| `app/Services/Migracion.php` | `ejercicios/13-integrador-biblioteca/parte-b-biblioteca-laravel/app/Services/BibliotecaNacional.php` | ver 6.3 |
| `DatabaseSeeder.php` | `ejercicios/12-elecciones/eleccion-api/database/seeders/DatabaseSeeder.php` | solo los usuarios: `admin@aeropuerto.bo` (admin), `sistema@aeropuerto.bo` (sistema), `operador@aeropuerto.bo` (operador) |

> Con esos dos cambios el token lleva el rol y el `RolMiddleware` puede decidir 403.

### 6.3 `Migracion.php` (copiado de `BibliotecaNacional.php`)
| Línea | Antes | Después |
|---|---|---|
| 7 | `class BibliotecaNacional` | `class Migracion` |
| 9 | `consultar($isbn)` | `verificar($ci)` |
| 11 | `env('SOAP_BIBLIOTECA', '.../BibliotecaNacional.asmx')` | `env('SOAP_MIGRACION', 'http://localhost:51305/Servicio.asmx')` |
| 14 | `<ConsultarIsbn ...><isbn>...` | `<VerificarArraigo xmlns="http://tempuri.org/"><ci>' . htmlspecialchars($ci) . '</ci></VerificarArraigo>` |
| 19 | `"http://tempuri.org/ConsultarIsbn"` | `"http://tempuri.org/VerificarArraigo"` |
| 35–45 | lee `ConsultarIsbnResult` | `$res = $body->children('http://tempuri.org/')->VerificarArraigoResponse->VerificarArraigoResult;` y `return ((string) $res->Arraigo === 'true') ? ['estado' => 'arraigo', 'mensaje' => (string) $res->Motivo] : ['estado' => 'libre'];` |

### 6.4 `PasajeroController.php`: los métodos y sus reglas
Copia la forma de `plantillas/06-rest-laravel/archivos/app/Http/Controllers/RecursoController.php`. Usa `Pasajero::find($id)` y responde 404 si no existe.
| Método | Ruta | Regla | Responde |
|---|---|---|---|
| `index` | `GET /pasajeros?vuelo=&estado=` | si viene `estado`, `whereIn('estado', explode(',', $request->estado))` | 200 lista |
| `store` | `POST /pasajeros` | 1) validar campos · 2) mismo `ci`+`vuelo` en `pendiente/confirmado/abordado` → **409** · 3) `Migracion::verificar` → `caido` **503**, `error` (Fault) **422**, `arraigo` **422** · 4) crear con `estado = 'pendiente'` | 201 |
| `confirmar` | `PUT /pasajeros/{id}/confirmar` | si no está `pendiente` → **409**; guardar `codigo_reserva` y `estado = 'confirmado'` | 200 |
| `destroy` | `DELETE /pasajeros/{id}` | si no está `pendiente` → **409**; **no borrar**: `estado = 'anulado'` | 200 |
| `abordar` | `PUT /pasajeros/{id}/abordar` | si no está `confirmado` → **422**; `estado = 'abordado'` | 200 |

### 6.5 `routes/api.php`
Parte de `plantillas/07-jwt-laravel/archivos/routes/api.php` y arma los grupos así ([logica → roles](../logica/README.md#integración-lo-que-más-mezcla-el-docente)):
```php
Route::post('/login', [LoginController::class, 'login']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::get('/pasajeros', [PasajeroController::class, 'index']);
    Route::middleware(RolMiddleware::class . ':sistema,admin')->group(function () {
        Route::post('/pasajeros', [PasajeroController::class, 'store']);
        Route::put('/pasajeros/{id}/confirmar', [PasajeroController::class, 'confirmar']);
        Route::delete('/pasajeros/{id}', [PasajeroController::class, 'destroy']);
    });
    Route::put('/pasajeros/{id}/abordar', [PasajeroController::class, 'abordar'])
        ->middleware(RolMiddleware::class . ':operador,admin');
});
```
`php artisan migrate:fresh --seed` y `php artisan serve`.

✔ Control (Postman, `Accept: application/json`):
| Prueba | Esperado |
|---|---|
| `GET /api/pasajeros` sin token | 401 |
| login con `operador@aeropuerto.bo` y `POST /api/pasajeros` | 403 |
| login con `sistema@...`, POST con `ci` 1003 | 422 arraigo |
| POST con `ci` 1001, vuelo OB-101, 2 asientos | 201 `pendiente` |
| el mismo POST otra vez | 409 |
| `DELETE /api/pasajeros/1` | 200 → `anulado`; otra vez → 409 |

---

## Fase 7 · VUELOS: GraphQL en Node (20 min)
**Qué aprendes:** esquema GraphQL (tipo, query, mutation), un campo calculado que llama a **otro servicio REST con token**, y estados.
**Abrir:** `plantillas/08-graphql-node/` → copiar `database.js`, `schema.js`, `server.js` a `C:\examen\vuelos`. Copiar `logica/integracion/clienteRest.js` como `pasajeros.js`.

**`database.js`:**
| Línea | Antes | Después |
|---|---|---|
| 4 | `'bd_examen'` | `'bd_vuelos'` |
| 11–19 | modelo `Recurso` | modelo `Vuelo`: `codigo`, `ruta`, `hora` (STRING), `precio` (FLOAT), `capacidad` (INTEGER), `estado` (default `'programado'`); `tableName: 'vuelos'` |
| 21 | `{ sequelize, Recurso }` | `{ sequelize, Vuelo }` |

**`server.js`:** líneas 4 y 22–27 → usar `Vuelo` y el `bulkCreate` con los **5 vuelos del PDF** (OB-404 con `estado: 'cancelado'`).

**`pasajeros.js`** (de `clienteRest.js`): el `USUARIO` es `sistema@aeropuerto.bo`. Agrega al final:
```javascript
async function ocupados(vuelo) {
  const lista = await pedir('GET', '/pasajeros?vuelo=' + vuelo + '&estado=pendiente,confirmado,abordado');
  return lista.reduce((suma, p) => suma + p.asientos, 0);
}
module.exports = { pedir, ocupados };
```
(borra el `module.exports` que ya tenía).

**`schema.js`:**
| Líneas | Antes | Después |
|---|---|---|
| 5 | `require('./database')` con `Recurso` | `const { Vuelo } = require('./database');` y `const { pedir, ocupados } = require('./pasajeros');` |
| 8–17 | `RecursoType` | `VueloType` con los campos del modelo **más** `disponibles: { type: GraphQLInt, resolve: async (v) => v.capacidad - await ocupados(v.codigo) }` |
| 23–37 | `recursos`, `recurso` | `vuelos(estado)` y `vuelo(codigo)` (si no existe: `throw new Error('No existe el vuelo ...')`) |
| 46–57 | `crearRecurso` | bórralo |
| 58–69 | `cambiarEstado` | queda, con la regla de abajo en el `// AQUI LOGICA` (línea 67) |

Regla de `cambiarEstado` ([logica → estados](../logica/README.md#estados-que-solo-avanzan-máquina-de-estados)):
```javascript
const SIGUIENTES = { programado: ['abordando', 'cancelado'], abordando: ['despegado', 'cancelado'], despegado: [], cancelado: [] };
if (!SIGUIENTES[r.estado].includes(args.estado)) throw new Error('No se puede pasar de ' + r.estado + ' a ' + args.estado);
if (args.estado === 'despegado') {
  const sinAbordar = await pedir('GET', '/pasajeros?vuelo=' + r.codigo + '&estado=confirmado');
  if (sinAbordar.length > 0) throw new Error('Hay ' + sinAbordar.length + ' pasajero(s) confirmados sin abordar');
}
```

✔ Control: `node server.js` → `http://localhost:4000/graphql`:
- `{ vuelos { codigo estado disponibles } }` → OB-101 con 4 disponibles, o menos si en la fase 6 quedó alguno `pendiente`.
- Apaga Laravel → el campo `disponibles` da el error "La API REST no responde".

---

## Fase 8 · AEROLÍNEA por RMI, la que une todo (30 min)
**Qué aprendes:** un servidor RMI que orquesta: llama a TCP, a GraphQL, a REST con token y a otro RMI, y **anula** si el pago falla.
**Abrir y copiar:** de `v2-turismo/`: `IOperadora.java` → `IAerolinea.java`, `Operadora.java` → `Aerolinea.java`, `ServidorOperadora.java` → `ServidorAerolinea.java`, `Voucher.java` → `Boleto.java`, `Turista.java` → `ClienteTurista.java`. De `logica/integracion/`: `ClienteHttp.java` sin cambios ([cómo se usa](../logica/README.md#cómo-usar-clientehttp-en-cualquier-proyecto-java)).

**`IAerolinea.java`**, línea 5: `Voucher comprarTour(String pasaporte, String codigoTour, int personas)` → `Boleto ComprarPasaje(String ci, String codigoVuelo, int asientos)`.

**`Boleto.java`:** los 7 atributos del PDF (`confirmado`, `codigoReserva`, `pasajero`, `vuelo`, `asientos`, `montoBs`, `motivo`), constructor con los 7 y un `toString()`. Agrega un atajo para los rechazos:
```java
public static Boleto rechazado(String vuelo, String motivo) {
    return new Boleto(false, "", "", vuelo, 0, 0, motivo);
}
```

**`ServidorAerolinea.java`**, línea 5: `"Operadora", new Operadora()` → `"Aerolinea", new Aerolinea()` (sigue en 1099).

**`Aerolinea.java`:**
| Línea | Antes | Después |
|---|---|---|
| 7 | `class Operadora ... implements IOperadora` | `class Aerolinea extends UnicastRemoteObject implements IAerolinea` |
| 10 | `Map<String, Double> PRECIOS` | borrar (el precio viene del GraphQL) y en su lugar: `private final ClienteHttp api = new ClienteHttp("http://localhost:8000/api", "sistema@aeropuerto.bo", "password");` y `private int correlativo = 0;` |
| 17 | `public Voucher comprarTour(...)` | `public synchronized Boleto ComprarPasaje(String ci, String codigoVuelo, int asientos)` |
| 18–33 | el cuerpo del tour | los 7 pasos de abajo |

```java
// 1) SEGIP (TCP), igual que la Operadora llamaba a Migracion (antes linea 22)
String segip = ClienteTCP.enviar("localhost", 5002, "ci:" + ci);
if (segip.startsWith("ERROR")) return Boleto.rechazado(codigoVuelo, "Servicio SEGIP no disponible");
if (!segip.startsWith("valido")) return Boleto.rechazado(codigoVuelo, "CI inválido");
String nombre = segip.split(":")[1];
int edad = Integer.parseInt(segip.split(":")[2]);

// 2) VUELOS (GraphQL desde Java)
double precio;
try {
    ClienteHttp.Respuesta g = ClienteHttp.graphql("http://localhost:4000/graphql",
            "{ vuelo(codigo: \"" + codigoVuelo + "\") { precio disponibles estado } }");
    if (ClienteHttp.errorGraphQL(g.cuerpo) != null) return Boleto.rechazado(codigoVuelo, "Vuelo inexistente");
    if (!g.valor("estado").equals("programado")) return Boleto.rechazado(codigoVuelo, "Vuelo no disponible");
    if (Integer.parseInt(g.valor("disponibles")) < asientos) return Boleto.rechazado(codigoVuelo, "Asientos insuficientes");
    precio = Double.parseDouble(g.valor("precio"));
} catch (Exception e) {
    return Boleto.rechazado(codigoVuelo, "Servicio VUELOS no disponible");
}

// 3) Monto
double monto = precio * asientos;
if (edad >= 65) monto = monto * 0.70;

// 4) PASAJEROS (REST con token): queda "pendiente"
String id;
try {
    ClienteHttp.Respuesta r = api.pedir("POST", "/pasajeros", "{\"ci\":\"" + ci + "\",\"nombre\":\"" + nombre
            + "\",\"vuelo\":\"" + codigoVuelo + "\",\"asientos\":" + asientos + ",\"monto\":" + monto + "}");
    if (r.codigo == 422) return Boleto.rechazado(codigoVuelo, "Pasajero con arraigo");
    if (r.codigo == 409) return Boleto.rechazado(codigoVuelo, "Pasajero ya registrado");
    if (r.codigo == 503) return Boleto.rechazado(codigoVuelo, "Servicio MIGRACIÓN no disponible");
    id = r.valor("id");
} catch (Exception e) {
    return Boleto.rechazado(codigoVuelo, "Servicio PASAJEROS no disponible");
}

// 5) BANCO (RMI en 1100), como la Operadora (antes lineas 27-33)
Pago pago;
try {
    IBanco banco = (IBanco) LocateRegistry.getRegistry("localhost", 1100).lookup("Banco");
    pago = banco.Cobrar(ci, monto);
} catch (Exception e) {
    pago = new Pago(false, "", "Servicio BANCO no disponible");
}

// 6) Si el pago falla: ANULAR lo registrado en el paso 4
if (!pago.aprobado) {
    try { api.pedir("DELETE", "/pasajeros/" + id, null); } catch (Exception e) { }
    return Boleto.rechazado(codigoVuelo, pago.motivo);
}

// 7) Confirmar y devolver el boleto
correlativo++;
String codigo = String.format("R-%04d", correlativo);
try { api.pedir("PUT", "/pasajeros/" + id + "/confirmar", "{\"codigo_reserva\":\"" + codigo + "\"}"); } catch (Exception e) { }
return new Boleto(true, codigo, nombre, codigoVuelo, asientos, monto, "");
```
(Si en `Pago` usaste `private` con getters, cambia `pago.aprobado` por `pago.isAprobado()` y lo mismo con `motivo`.)

**`ClienteTurista.java`:** línea 6 → `IAerolinea aerolinea = (IAerolinea) LocateRegistry.getRegistry("localhost", 1099).lookup("Aerolinea");`; pide CI, código de vuelo y asientos, y llama a `aerolinea.ComprarPasaje(...)`. Mete todo en un `while (true)` para comprar varias veces.

✔ Control: enciende SEGIP, Antifraude, Banco, el SOAP, Laravel y Node, luego `ServidorAerolinea` y `ClienteTurista`:
| Entrada | Esperado |
|---|---|
| 9999 · OB-101 · 1 | CI inválido |
| 1001 · OB-404 · 1 | Vuelo no disponible |
| 1004 · OB-101 · 1 | Saldo insuficiente (y en Postman ese pasajero queda **anulado**) |
| 1001 · OB-101 · 2 | `R-0001`, Bs 900 |
| 1002 · OB-202 · 2 | Bs 728 (70 años) |

---

## Fase 9 · MOSTRADORES con JGroups (15 min)
**Qué aprendes:** comunicación en grupo, estado replicado y que un servidor publique en el grupo.
**Abrir:** `plantillas/04-jgroups-java/Nodo.java` → copiar como `Mostrador.java`.

**`Mostrador.java`:**
| Línea | Antes | Después |
|---|---|---|
| 8 | `public class Nodo implements Receiver` | `public class Mostrador implements Receiver` |
| 10 | `"GrupoExamen"` | `"mostradores"` |
| 13 | `List<String> estado` | `Map<String, List<String>> estado = new HashMap<>();` (vuelo → pasajeros) |
| 26–28 | `estado.add(...)` | si el texto empieza con `PASAJERO:`: `String[] p = texto.split(":"); estado.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[2] + " " + p[3] + " (" + p[4] + ")");` |
| 36, 43–46 | `List<String>` en `getState`/`setState` | `Map<String, List<String>>` (`Util.objectToStream(new HashMap<>(estado), ...)`) |
| 69–70 | comando `/historial` | `/manifiesto OB-101`: `estado.getOrDefault(linea.substring(12).trim(), new ArrayList<>()).forEach(System.out::println);` |
| 81 | `new Nodo()` | `new Mostrador()` |

Agrega `import java.util.*;` arriba.

**`Aerolinea.java`** (que también entre al grupo):
1. Línea 7: `implements IAerolinea, Receiver` y arriba `import org.jgroups.*; import org.jgroups.util.Util; import java.io.*; import java.util.*;`.
2. Copia **en Aerolinea** los métodos `receive`, `getState` y `setState` de tu `Mostrador` con el mismo `Map` (sin imprimir). **Por qué:** si la Aerolínea es la coordinadora y no responde `getState`, el mostrador que llega tarde no recibe nada ([logica](../logica/README.md#un-servidor-que-publica-en-jgroups-y-también-guarda-el-estado)).
3. En el constructor:
   ```java
   canal = new JChannel("udp.xml"); canal.name("aerolinea"); canal.setReceiver(this);
   canal.connect("mostradores"); canal.getState(null, 10000);
   ```
   (dentro de `try/catch`).
4. Al final del paso 7, antes del `return`: `canal.send(new ObjectMessage(null, "PASAJERO:" + codigoVuelo + ":" + ci + ":" + nombre + ":" + asientos));` (dentro de `try/catch`).

✔ Control: dos mostradores (*Properties → Run → Arguments* `puerta1`, luego `puerta2`) ven cada compra al instante. Un tercero que entra al final muestra el manifiesto con `/manifiesto OB-101`.

---

## Fase 10 · App Aeropuerto en C# Forms (20 min)
**Qué aprendes:** C# consumiendo REST con token **y** GraphQL, y DataGridView.
**Crear:** *Aplicación de Windows Forms (.NET Framework)* + referencia `System.Web.Extensions` ([GUIA-PROGRAMAS 3.2](../GUIA-PROGRAMAS.md#32-cliente-windows-forms)).
**Abrir:** `plantillas/11-cliente-forms-csharp/Form1.cs` → pegar.

| Línea | Antes | Después |
|---|---|---|
| 16 | `REST = ".../api/recursos"` | `REST = "http://localhost:8000/api"` |
| 92 | `email = "admin@test.com", password = "123456"` | `email = "operador@aeropuerto.bo", password = "password"` |
| 123 | `"{ recursos { codigo nombre monto estado } }"` | `"{ vuelos { codigo ruta hora precio capacidad disponibles estado } }"` |
| 98–110 | `Consultar`, `Registrar` | **Abordar**: `Web().UploadString(REST + "/pasajeros/" + txtId.Text + "/abordar", "PUT", "{}")` |

**Agregar:**
- Un `DataGridView` (desde el *Cuadro de herramientas*).
- Para llenarlo con la lista que devuelve GraphQL: `ArrayList` → `DataTable` (columnas `codigo`, `ruta`, …) → `dgvVuelos.DataSource = tabla;`.
- Un botón "Cambiar estado" que mande la mutation `cambiarEstado` con el método `GraphQL()` de `ejercicios/10-clinica/cliente-forms/Form1.cs` (línea 124), que también lee los `errors`.

✔ Control: abordar un pasajero `pendiente` → "Error 422…"; despegar con confirmados sin abordar → el mensaje del GraphQL.

---

## Fase 11 · Pantalla pública (Ejercicio 2, 10 min)
**Abrir:** `plantillas/10-cliente-web/README.md` → el `index.html` → guardarlo como `C:\examen\vuelos\public\pantalla.html`.
**Cambiar:**
- La URL a `http://localhost:4000/graphql` y la query a `{ vuelos { hora codigo ruta disponibles estado } }`.
- Pintar una fila por vuelo con `class="${v.estado}"` y en el `<style>`: `.cancelado { color: red; font-weight: bold; }`.
- El `catch` muestra "Servicio de vuelos no disponible".
- Al final: `setInterval(cargar, 10000);`.

**En `server.js`** (Node), antes del `app.use('/graphql'...)`: `app.use(express.static(__dirname + '/public'));`.

✔ Control: `http://localhost:4000/pantalla.html`. Apaga Node: aparece el aviso; vuelve a encenderlo: la página se recupera sola.

---

## Fase 12 · Prueba final y defensa (10 min)
Orden de encendido: SEGIP → Antifraude → Banco → SOAP → Laravel → Node → Aerolínea → Mostradores → clientes.

| Caso | Esperado | Qué tema demuestra |
|---|---|---|
| CI 9999 | CI inválido | TCP |
| Vuelo XX-9 | Vuelo inexistente | Java → GraphQL (`errors`) |
| OB-404 | Vuelo no disponible | estados |
| OB-303 con 3 asientos | Asientos insuficientes | GraphQL → REST con token |
| CI 1003 | Pasajero con arraigo | REST → SOAP |
| CI 1004 | Saldo insuficiente + anulado en la API | RMI → RMI y compensación |
| CI 1001 dos veces en el mismo vuelo | Pasajero ya registrado | 409 |
| CI 1005, 4.º cobro del día | Riesgo alto | RMI → UDP con memoria |
| Banco apagado | Servicio BANCO no disponible + anulado | manejo de caídas |
| Mostrador nuevo | recibe el manifiesto | JGroups con estado |
| Operador hace POST | 403 | roles |

Preguntas de defensa probables: [defensa.md → Integración entre servicios](../defensa.md#integración-entre-servicios-ejercicios-6-y-8-a-13). La segura: **"¿qué pasa si el banco rechaza después de registrar al pasajero?"** → se anula con `DELETE` para no dejar registros a medias.

**Ahora sí:** abre el [ejercicio 14](../ejercicios/14-aerolinea-integrado/README.md) y compara archivo por archivo con lo tuyo.

## Si te trabas
| Problema | Dónde mirar |
|---|---|
| Error que no entiendes | [errores.md](../errores.md) |
| No sé dónde crear algo o cómo correrlo | [GUIA-PROGRAMAS.md](../GUIA-PROGRAMAS.md) |
| No sé programar una regla | [logica/README.md](../logica/README.md) |
| Más de 20 minutos en una fase | Mira **solo ese archivo** en el ejercicio 14 y sigue |
