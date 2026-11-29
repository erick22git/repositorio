# Cómo resolver el examen paso a paso (cualquier enunciado)

[← Índice](README.md)

Esta es la receta general. Los ejercicios resueltos son **ejemplos** de esta receta; si el enunciado no se parece a ninguno, sigue estos pasos igual.

## Paso 0 · Primeros 5 minutos (antes de escribir código)
1. **Clonar** la guía: `git clone https://github.com/erick22git/repositorio C:\guia`.
2. Ver en qué programa va cada pieza: [GUIA-PROGRAMAS.md](GUIA-PROGRAMAS.md).
3. Preguntar al docente si se puede usar internet un rato para instalar → [Camino A o B](00-preparacion/sin-internet/README.md#qué-camino-uso-decidirlo-al-empezar-el-examen).
4. Encender **XAMPP → Apache y MySQL**.
5. Crear en `C:\examen` los proyectos base que vas a necesitar (`nuevo-laravel.bat`, `nuevo-node.bat`).

## Paso 1 · Leer el enunciado y dibujar
Subraya **cada programa** y **con qué tecnología habla**. Dibuja cajas y flechas en una hoja:

```
 [Cliente ¿web/C#/Java?] ──¿REST/GraphQL/SOAP?──> [Servicio A ¿Laravel/Node/C#/Java?] ──¿?──> [Servicio B] ──> [BD]
```

Por cada caja, responde:
| Pregunta | Ejemplo |
|---|---|
| ¿En qué lenguaje / framework? | "REST en Laravel" |
| ¿Qué datos guarda? (tabla y campos) | `pacientes(ci, nombres, apellidos, seguro)` |
| ¿Qué operaciones ofrece? | `GET /pacientes/{ci}`, `POST /pacientes` |
| ¿A quién llama? | "GraphQL llama al REST para validar el CI" |
| ¿Está protegido? (JWT, roles) | "solo admin crea → 403" |
| ¿Qué reglas de negocio? | "no repetir", "no pasar el cupo", "saldo suficiente" |

## Paso 2 · Buscar el ejercicio más parecido
| Lo que dibujaste se parece a… | Abre |
|---|---|
| Cliente → **un** REST con login | [9 transporte](ejercicios/9-transporte/README.md) (JWT a mano) · [12 elecciones](ejercicios/12-elecciones/README.md) (firebase + roles) |
| GraphQL **Node** → REST **Laravel** con token, cliente C# | [10 clínica](ejercicios/10-clinica/README.md) |
| GraphQL **Laravel** → REST **Node**, cliente web | [11 inscripciones](ejercicios/11-inscripciones/README.md) |
| Dos servicios leen **la misma base** (uno escribe, otro reporta) | [12 elecciones](ejercicios/12-elecciones/README.md), [8 cotizaciones](ejercicios/8-cotizaciones/README.md) |
| **SOAP** que consume REST y GraphQL | [6 central de pagos](ejercicios/6-central-pagos/README.md) (v0 = contrato oficial) |
| SOAP en **Java**, GraphQL en Laravel, REST en Node | [8 cotizaciones](ejercicios/8-cotizaciones/README.md) |
| SOAP + REST + GraphQL + web + Forms todo junto | [4 multas](ejercicios/4-multas/README.md), [5 hotel](ejercicios/5-reservas-hotel/README.md) |
| Sockets / RMI / JGroups | [1](ejercicios/1-sockets/README.md), [2](ejercicios/2-rmi-sockets/README.md), [3](ejercicios/3-pago-en-linea/README.md), [7](ejercicios/7-jgroups/README.md) |
| **Todos los temas juntos** (TCP, UDP, RMI, JGroups, REST+JWT, GraphQL, SOAP, clientes) | [13 biblioteca](ejercicios/13-integrador-biblioteca/README.md) |

Si no hay uno igual: arma cada caja con su **plantilla** (tabla del [índice](README.md#me-piden--voy-a)).

## Paso 3 · Construir de atrás hacia adelante
**El orden importa**: primero lo que **solo responde**, al final el cliente.

1. **Base de datos**: crear la base en phpMyAdmin (una por proyecto, o la misma si el enunciado dice "misma base").
2. **Servicio que no llama a nadie** (normalmente el REST con la tabla principal):
   - Laravel: `install:api` → `make:model X -m` (o `-mfsc --api`) → campos en la migración → `$fillable` → controlador → `routes/api.php` → seeder → `migrate:fresh --seed` → `serve`.
   - Node: `database.js` (modelo) → `server.js` o `schema.js` → `node server.js`.
3. **Probarlo solo** en Postman / GraphiQL: un caso bien y **cada** error (404, 409, 422, 401, 403).
4. **Servicio que llama al anterior**: copiar la función que llama (ver tabla de abajo), probar con el otro **encendido** y luego **apagado** (debe dar un mensaje claro, no caerse).
5. **Cliente** (web, Forms o Java): primero que muestre una lista; después los botones que crean / cambian.

### Cómo llamar a otro servicio (lo que más se repite)
| Desde | REST | GraphQL | Dónde está el código |
|---|---|---|---|
| Laravel | `Http::withToken($t)->get($url)` / `Http::post($url, [...])` | `Http::post($url, ['query' => '...', 'variables' => [...]])` | [11](ejercicios/11-inscripciones/README.md) `Esquema.php`, [logica/consumir](logica/README.md#consumir-servicios-desde-cualquier-lenguaje) |
| Node | `fetch(url, { headers: { Authorization: 'Bearer ' + token } })` | `fetch(url, { method: 'POST', body: JSON.stringify({ query, variables }) })` | [10](ejercicios/10-clinica/README.md) `laravel.js` |
| C# (Forms / ASMX) | `WebClient.DownloadString` / `UploadString` + `JavaScriptSerializer` | `UploadString(url, "POST", Json(new { query, variables }))` | [9](ejercicios/9-transporte/README.md), [10](ejercicios/10-clinica/README.md) `Form1.cs` |
| Java | `HttpClient` del JDK | igual, POST con JSON | [plantilla 12](plantillas/12-cliente-java/README.md), [8](ejercicios/8-cotizaciones/README.md) `soap-java` |
| Web (JS) | `fetch` | `fetch` POST | [11](ejercicios/11-inscripciones/README.md), [12](ejercicios/12-elecciones/README.md) `.html` |

### Reglas de negocio típicas y cómo se responden
| Regla | REST (código HTTP) | GraphQL / SOAP |
|---|---|---|
| No existe | 404 | `throw new Error(...)` / `UserError` / `SoapException` |
| Ya existe / repetido / ya pagado / ya vendido | 409 | error con mensaje |
| Datos mal / pasa el cupo / no alcanza el saldo | 422 (o 400) | error con mensaje |
| Sin token o token falso | 401 | — (si piden, revisar `context`) |
| Con token pero sin permiso (rol) | 403 | — |
| El otro servicio no responde | 502/503 o mensaje | "El servicio X no responde" (`try/catch`) |

Ejemplos de cada uno ya resueltos: cupo → [11](ejercicios/11-inscripciones/README.md); asiento vendido → [9](ejercicios/9-transporte/README.md); horario ocupado → [10](ejercicios/10-clinica/README.md); roles → [12](ejercicios/12-elecciones/README.md); saldo → [3](ejercicios/3-pago-en-linea/README.md), [logica](logica/README.md#laravel-débito-y-abono).

## Examen de TODOS los temas: ¿por dónde empiezo?

Ejemplo completo resuelto con este orden: [ejercicio 13 (biblioteca)](ejercicios/13-integrador-biblioteca/README.md).

### Regla 1 · Separa el examen en dos bloques que no dependen entre sí
| Bloque | Temas | Programa |
|---|---|---|
| **A · Java** | Socket TCP, socket UDP, RMI, JGroups | NetBeans |
| **B · Servicios web** | REST, JWT, GraphQL, SOAP, clientes web / Forms | VS Code + Visual Studio |

Casi siempre **A y B se pueden hacer por separado** y unirse al final (o no unirse). La pregunta "¿hago primero el JWT o el RMI?" se responde así: **son de bloques distintos**, empieza por el bloque que vale más puntos o que te sale más rápido, y **termínalo** antes de pasar al otro.

### Regla 2 · Dentro de cada bloque, primero lo que solo responde
**Bloque A:**
1. Servidores de socket **TCP / UDP** (no dependen de nadie).
2. **RMI**: interfaz → objeto `Serializable` → implementación (que llama a los sockets) → servidor → cliente.
3. **JGroups** al final (se agrega encima: los nodos solo reciben avisos o replican datos).

**Bloque B:**
1. **Base de datos** en phpMyAdmin.
2. **REST sin JWT**: migración → modelo → controlador → rutas → seeder. Probar en Postman.
3. **JWT** encima del REST que ya funciona: login + middleware + `->middleware(...)` en las rutas. Después los **roles** (403).
4. **GraphQL** (si lee la misma base, después del REST; si es independiente, puede ir antes).
5. **SOAP** (si otro servicio lo consume, hazlo **antes** que ese servicio).
6. **Clientes** (web, Forms, Java) al final.

> Si un servicio **llama** a otro, el llamado va **antes**. Dibuja las flechas: empieza por donde **no sale ninguna flecha**.

### Regla 3 · Plan de tiempo (examen de 3 horas)
| Minuto | Qué hago |
|---|---|
| 0 – 10 | Clonar, preguntar por internet ([Camino A/B](00-preparacion/sin-internet/README.md#qué-camino-uso-decidirlo-al-empezar-el-examen)), XAMPP, crear bases, correr `nuevo-laravel.bat` / `nuevo-node.bat`. Leer todo el enunciado y dibujar |
| 10 – 70 | **Bloque A** completo (o B, si vale más) |
| 70 – 150 | **Bloque B** completo |
| 150 – 170 | Unir bloques (si el enunciado lo pide) y clientes que faltan |
| 170 – 180 | Encender todo en orden, probar un caso bien y uno con error de cada regla |

Si a la mitad del tiempo vas atrasado: **entrega piezas que funcionan solas** (un TCP que responde, un REST con su CRUD) antes que una cadena entera a medias.

### Regla 4 · Antes de llamar al docente para la defensa
- [ ] Cada servidor encendido **en su ventana** (y sabes en qué puerto está).
- [ ] Tienes a mano un caso **bien** y **uno de cada error** (404, 409, 422, 401, 403, servicio apagado).
- [ ] Sabes explicar cada flecha del dibujo: qué tecnología, qué mensaje, qué responde.
- [ ] Repasaste [defensa.md](defensa.md).

## Paso 4 · Probar todo junto y preparar la defensa
1. Encender todo **en orden** (el README de cada ejercicio lo dice).
2. Hacer el flujo completo desde el cliente: caso bien + **un error de cada regla**.
3. Apagar un servicio y mostrar que el otro responde con mensaje claro.
4. Repasar [defensa.md](defensa.md). Preguntas casi seguras:
   - ¿Qué diferencia hay entre REST, GraphQL y SOAP? (recursos y verbos HTTP / una sola URL y pides los campos / XML con contrato WSDL)
   - ¿Para qué sirve el JWT y dónde se valida? (identidad sin sesión; en el middleware, con la clave secreta)
   - ¿Por qué 409 y no 400? (el dato está bien escrito, pero choca con el estado actual)
   - ¿Qué pasa si el otro servicio se cae? (mostrarlo)

## Si te trancas
| Problema | Ver |
|---|---|
| Un error que no entiendes | [errores.md](errores.md) |
| No arranca Laravel / Node sin internet | [sin-internet](00-preparacion/sin-internet/README.md) |
| No sé cómo agregar una regla | [logica](logica/README.md) |
| No sé cómo se llama algo | [01-conceptos](01-conceptos/README.md) |
