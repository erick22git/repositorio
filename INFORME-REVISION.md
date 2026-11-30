# Informe de revisión del repositorio

[← Índice](README.md)

Revisión completa de la guía (commit `e403223`, 189 archivos): se leyó cada archivo y se ejecutaron los ejercicios que se podían correr en Linux. Nada de lo que ya estaba bien se reescribió; solo se corrigió lo que fallaba y se **agregaron** carpetas nuevas.

## 1. Qué hay y cómo está

La guía está **muy bien armada**: índice "me piden → voy a", conceptos, defensa, errores, `logica/`, 12 plantillas y 7 ejercicios con versiones. Los ejercicios 3, 4 y 5 se corrieron de punta a punta y funcionan.

Problemas encontrados:

| # | Problema | Consecuencia |
|---|---|---|
| 1 | El repo trae **solo código para copiar**: ni `vendor`, ni `node_modules`, ni el jar de JGroups | Por eso se clona en segundos. En el examen (internet solo para clonar) `composer`, `npm` y Maven **no descargan**: Laravel y Node no arrancan si la PC no tiene ya un proyecto base preparado |
| 2 | `preparar-con-internet.bat` y `00-preparacion/README.md` instalan `graphql` **sin versión** | npm instala `graphql` 16 y `express-graphql` 0.12 falla con `ERESOLVE` |
| 3 | El ejercicio 6 (central de pagos) no sigue el **contrato oficial** del enunciado: `verDeuda(CI, primerApellido, segundoApellido, nombres)`, `PagarDeuda(Deuda c)` y SEGIP con `CI, Nombres, PrimerApellido, SegundoApellido` | Si piden exactamente ese enunciado, hay que adaptar a mano |
| 4 | Faltan combinaciones que el docente dijo que pueden caer: REST en Node, GraphQL en Laravel, SOAP en Java, C# consumiendo GraphQL, un servicio que llama a otro con token | Hay que improvisar en el examen |
| 5 | Faltan ejercicios reales: Práctica 5 (cotizaciones), control de aforo del 1er parcial, `transporte` del repo del docente | — |
| 6 | No hay proyectos de Visual Studio listos (`.sln` / `.csproj`) | Hay que crear el proyecto y agregar referencias a mano |
| 7 | En Windows, `git status` muestra todos los archivos modificados | Solo son finales de línea (CRLF); `git diff --ignore-cr-at-eol` no muestra cambios. No afecta |

## 2. Qué se corrigió (archivos que ya existían)

| Archivo | Cambio |
|---|---|
| `00-preparacion/preparar-con-internet.bat` | npm con versiones fijas: `express@4 express-graphql@0.12.0 graphql@15 mysql2 sequelize cors`; composer agrega `webonyx/graphql-php` |
| `00-preparacion/README.md` | Enlace a `sin-internet`, aviso de versiones, atajos `nuevo-laravel.bat` / `nuevo-node.bat` en D.2 y D.3, fila del jar de JGroups |
| `README.md` | Filas nuevas en "Me piden…", ejercicios 8–10, puertos 3000 y 8086, qué se probó en esta revisión |
| `plantillas/README.md`, `ejercicios/README.md` | Tablas con las plantillas 13–16 y ejercicios 8–10 |
| `ejercicios/6-central-pagos/README.md` | Sección "Versión 0 · contrato oficial" al inicio de la tabla |
| `ejercicios/7-jgroups/README.md` | Sección "Versión 4 · Control de aforo" |
| `errores.md` | `ERESOLVE`, versión de PHP, `GraphQL\GraphQL not found`, `exists` 422, `fetch is not defined`, errores de GraphQL con 200 |

## 3. Qué se agregó

| Carpeta | Qué es | Probado |
|---|---|---|
| `00-preparacion/sin-internet/` | **Camino A** (si el docente deja usar internet un rato: instalar una vez y copiar la carpeta) y **Camino B**: `base-laravel.zip` (Laravel 12 + Sanctum + firebase/php-jwt + webonyx, con `vendor`, 38 MB), `base-node.zip` (express 4, express-graphql 0.12, graphql 15, mysql2, sequelize, cors, nodemon, 7 MB), `libs/jgroups-5.5.6.Final.jar`, `nuevo-laravel.bat`, `nuevo-node.bat`, README paso a paso | Sí (bases armadas y usadas en todos los ejercicios nuevos) |
| `plantillas/13-rest-node` | CRUD REST con Express + Sequelize, códigos 201/400/404/409/422 | Sí |
| `plantillas/14-graphql-laravel` | GraphQL en Laravel con webonyx (`POST /api/graphql`) y `graphiql.html` offline | Sí |
| `plantillas/15-soap-java` | Servidor SOAP 1.1 en Java **sin librerías** (HttpServer + WSDL escrito a mano, estilo ASMX) | Sí, con un cliente SOAP real (zeep) y con cliente Java |
| `plantillas/16-proyectos-visual-studio` | `SitioServicio.sln` (ASMX) y `ClienteForms.sln` (Forms 4.7.2 con System.Web.Extensions y System.ServiceModel) | **No compilado** (sin C# en Linux) |
| `ejercicios/6-central-pagos/v0-oficial` | Contrato exacto del enunciado: SEGIP GraphQL, SOAP C# `verDeuda`/`PagarDeuda(Deuda c)`, cliente Forms | SEGIP sí; C# no compilado |
| `ejercicios/7-jgroups/v4-aforo` | Control de aforo del 1er parcial (JGroups) | Sí, dos nodos con `tcp.xml` |
| `ejercicios/8-cotizaciones` | Práctica 5: GraphQL Laravel + REST Node + SOAP Java sobre la misma base | Sí, todas las pruebas obligatorias |
| `ejercicios/9-transporte` | `transporte` del docente resuelto: salidas y asientos, JWT **a mano** como en su resolución, 422/409/401/404, cliente Forms | Laravel sí (12 pruebas); C# no compilado |
| `ejercicios/11-inscripciones` | GraphQL en **Laravel** que llama a REST en **Node** (`Http::get`): cupo, deuda, habilitado, máximo 4 materias; cliente web | Sí (Node, Laravel y la página en navegador real) |
| `ejercicios/12-elecciones` | El `elecicion-api` del docente completo: roles admin/jurado/user (403), actas por mesa (409/422), GraphQL Node que lee la misma base y calcula resultados y segunda vuelta; cliente web | Sí (Laravel, Node y la página en navegador real) |
| `COMO-RESOLVER.md` | Receta paso a paso para cualquier enunciado: primeros 5 minutos, dibujo, orden de construcción, cómo llamar a otro servicio, qué código HTTP devolver | — |
| `ejercicios/10-clinica` | Variante tipo examen: REST pacientes (Laravel + firebase JWT), GraphQL citas (Node) que **llama al REST con token**, cliente C# que consume **REST y GraphQL** | Laravel y Node sí (15 pruebas, incluida "Laravel apagado"); C# no compilado |

Cada carpeta nueva tiene su README con: enunciado, dibujo, orden de arranque, comandos paso a paso, **todo el código** dentro del README (para copiar desde GitHub), tabla de pruebas con el resultado real y variantes.

## 4. Pendiente / a revisar en Windows

- Abrir y compilar en Visual Studio los `.sln` de la plantilla 16 y los `proyecto-vs` de los ejercicios 9 y 10.
- Probar `nuevo-laravel.bat` / `nuevo-node.bat` en la PC del laboratorio (usan `tar`, que viene en Windows 10/11).
- La base de Laravel pide **PHP 8.2+**: confirmar la versión de XAMPP del laboratorio.
- Los zips pesan ~45 MB en total: el clon ya no es instantáneo, pero sigue siendo rápido y **funciona sin internet**.
- `AGENTS.md` pide que ninguna IA edite: estos cambios los revisa y sube una persona (commit manual).

## 5. Segunda revisión (antes del último commit)

| Qué | Detalle |
|---|---|
| `GUIA-PROGRAMAS.md` (nuevo) | Qué programa usar para cada pieza (NetBeans, Visual Studio morado, VS Code azul, XAMPP, Postman, SoapUI), dónde guardar las carpetas y clic por clic: crear proyecto, agregar clases, correr varios a la vez, argumentos, jar, ASMX con puerto fijo, Forms, referencia de servicio, terminal cmd, dónde va cada archivo de Laravel y Node |
| Tabla "¿En qué programa hago cada parte?" | Agregada al inicio de los ejercicios 1 a 13; línea **Programa:** al inicio de las plantillas 01 a 16 |
| `COMO-RESOLVER.md` | Sección "Examen de TODOS los temas: ¿por dónde empiezo?": bloques A (Java) y B (web), orden dentro de cada bloque, plan de tiempo de 3 horas y lista antes de la defensa |
| `ejercicios/13-integrador-biblioteca` (nuevo) | Un enunciado con todos los temas: TCP, UDP, RMI que usa TCP + UDP + JGroups, pantallas JGroups con estado, cliente Java que usa RMI **y** REST con JWT, Laravel con roles que consume TCP (`fsockopen`) y SOAP (sobre XML con `Http`), SOAP en C# y el mismo en Java, GraphQL que lee la misma base y cliente web. **Probado todo junto** menos el C# |
| `defensa.md` | Preguntas de integración entre servicios (409 contra 422, servicio caído, misma base, PHP con sockets, SOAP sin `SoapClient`) |
| Revisión de código | Se compilaron **todas** las carpetas Java del repositorio (31, todas bien), `node --check` a todos los `.js` y `php -l` a todos los `.php` (solo fallan los fragmentos de `logica/` y `variantes/`, que son pedazos para pegar dentro de una clase, a propósito) |
| Correcciones | Título de `COMO-COLABORAR.md` (tenía una URL pegada) y una línea "si" suelta en el ejercicio 7 |

## 6. Tercera revisión (examen mezclado)

| Qué | Detalle |
|---|---|
| `ejercicios/14-aerolinea-integrado` (nuevo) | El examen en formato del final (un solo sistema): Java RMI que llama a TCP, a **GraphQL** y a un **REST con token**, dos servidores RMI (1099 y 1100), Antifraude UDP que cuenta cobros por día, **anulación** si el banco rechaza, JGroups con estado, Laravel con `RolMiddleware` (403) que consume SOAP, GraphQL Node que llama al REST con token y estados que solo avanzan, Forms y pantalla web. **Probado todo junto** (13 casos del cliente, mostrador que llega tarde, servicios apagados) menos el C#. Incluye variantes paso a paso |
| `logica/integracion` (nuevo) | `ClienteHttp.java` (Java → REST con login y token, Java → GraphQL, leer JSON sin librerías), `RolMiddleware.php`, `clienteRest.js` (Node → REST con token), `LaravelAGraphQL.php`; sección "Integración" en `logica/README.md` con compensación, contadores por día, correlativos, dos RMI, timeouts, concurrencia, estados y JGroups con estado |
| `examenes-de-practica` (nuevo) | Dos enunciados en PDF con formato del docente y a dónde ver la solución |

## 7. Cuarta revisión (final de recetas médicas)

| Qué | Detalle |
|---|---|
| `ejercicios/15-recetas-medicas` (nuevo) | Final real de un semestre anterior resuelto en **3 versiones** (todo Node; REST Laravel + GraphQL/TCP Node; todo Laravel con TCP por `artisan`), SEGIP SOAP en C# y en Java, médico en Forms (SOAP + REST con JWT), farmacia en Forms y en Java (GraphQL + TCP con avisos en tiempo real), paciente web. Probadas las 3 versiones y los clientes Java y web |
| `plantillas/17-socket-tcp-node` (nueva) | Servidor TCP en Node con avisos en tiempo real y cliente |
| `logica/integracion/jwtAMano.js` | JWT en Node sin `jsonwebtoken` (no está en la base sin internet) con middleware de roles |
| `COMO-RESOLVER.md` | "Si el enunciado no dice la tecnología": qué elegir para cada cosa y cómo son los finales del docente |
| `examenes-de-practica/03-recetas-medicas.pdf` | El enunciado original |
| `ClienteHttp.java` | Ahora acepta login con otro campo (`matricula`) además de `email` |

## 8. Quinta revisión (enunciados, examen 02 resuelto y aportes)

| Qué | Detalle |
|---|---|
| `ejercicios/1-sockets`, `2-rmi-sockets`, `7-jgroups` | Cada versión tiene ahora **enunciado** (como lo escribiría el docente) y **paso a paso en NetBeans** (qué clases crear, en qué orden ejecutar, qué probar). En el 7 v2 la ruta del jar apunta al jar del repo |
| `ejercicios/16-aerolinea-por-partes` (nuevo) | Solución de `examenes-de-practica/02`: Ej. 1 solo Java (SEGIP TCP, Migración UDP, Banco RMI con límite diario de Bs 4000, Aerolínea RMI con descuentos y concurrencia, mostradores JGroups con `/abordar` replicado y transferencia de estado) y Ej. 2 web (Aduana SOAP en C# y en Java, equipajes en Laravel con JWT, roles, 409/422/403/503 y excedente por kg, vuelos GraphQL en Node que llama al REST con token, Forms y pantalla pública). **Probado** todo menos el C# (10 casos del agente, 2 mostradores, servicios apagados, compra simultánea, 20 peticiones REST, GraphQL y la pantalla en navegador) |
| `examenes-de-practica/README.md` | Cada examen con su guía de por dónde empezar, qué programa usar y enlaces a cada parte de la solución |
| `zz-aportes` (nuevo) | Carpeta aparte para archivos de compañeros (sin revisar), con su `.gitignore` y cómo subir un `.zip` grande |

