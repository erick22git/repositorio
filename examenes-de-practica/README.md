# Exámenes de práctica

[← Índice](../README.md)

Enunciados en PDF con el formato del docente. Resuélvelos **sin internet**, con el cronómetro en 3 horas y siguiendo [COMO-RESOLVER.md](../COMO-RESOLVER.md#examen-de-todos-los-temas-por-dónde-empiezo). Cada uno tiene su solución completa y probada.

| PDF | Qué es | Guía y solución |
|---|---|---|
| [01-aerolinea-integrado.pdf](01-aerolinea-integrado.pdf) | **Un solo sistema mezclado** (como el final pasado): RMI, TCP, UDP, JGroups, GraphQL desde Java, REST con JWT y roles, SOAP, Forms y web | [Práctica guiada fase por fase](01-aerolinea-guiada.md) · solución: [ejercicio 14](../ejercicios/14-aerolinea-integrado/README.md) |
| [02-aerolinea-por-partes.pdf](02-aerolinea-por-partes.pdf) | **Dos ejercicios separados**: uno solo Java (RMI, TCP, UDP, JGroups, dos servidores RMI) y otro solo web (SOAP, REST con roles, GraphQL, Forms, web) | [Guía de abajo](#02--aerolínea-por-partes) · solución: [ejercicio 16](../ejercicios/16-aerolinea-por-partes/README.md) |
| [03-recetas-medicas.pdf](03-recetas-medicas.pdf) | **Final real** de un semestre anterior: SOAP + REST + GraphQL + socket TCP en un "Central", médico en Forms, farmacia y paciente web. No dice el lenguaje del Central | [Guía de abajo](#03--recetas-médicas-final-real) · solución: [ejercicio 15](../ejercicios/15-recetas-medicas/README.md) (3 versiones) |
| Final del semestre pasado (tours, solo Java) | Turista → Operadora (RMI) → Migración (TCP), Banco (RMI) → Antifraude (UDP) | [Guía de abajo](#final-de-tours-solo-java) · solución: [ejercicio 2, versión 2](../ejercicios/2-rmi-sockets/README.md#versión-2--turismo-operadora-migración-banco-y-antifraude) |

## ¿Cuál hago primero?

1. **02** (por partes): es el más parecido a los finales que ya tomó el docente y se puede hacer de a pedazos.
2. **03** (recetas): es un final real; practica decidir la tecnología cuando no la dicen.
3. **01** (integrado): el más difícil, porque todo depende de todo. Hazlo con la [práctica guiada](01-aerolinea-guiada.md).

## Lo mismo para cualquier examen (los primeros 15 minutos)

1. Clona el repo, abre la carpeta en VS Code y ten esta página abierta ([GUIA-PROGRAMAS 4.5](../GUIA-PROGRAMAS.md#45-leer-la-guía-los-md-como-en-github) para ver los `.md` como en GitHub).
2. Lee el PDF entero y **haz el dibujo**: cajas = servidores, flechas = quién llama a quién, con la tecnología y el puerto encima ([COMO-RESOLVER, paso 1](../COMO-RESOLVER.md)).
3. Al lado de cada caja escribe en qué programa va (tabla "¿En qué programa hago cada parte?" de la solución): **NetBeans** = Java; **VS Code** (azul) = Laravel y Node; **Visual Studio** (morado) = SOAP C# y Forms.
4. Prepara todo de una vez: XAMPP (Apache + MySQL), la base en phpMyAdmin, `nuevo-laravel.bat` y `nuevo-node.bat` ([00-preparacion/sin-internet](../00-preparacion/sin-internet/README.md)), el proyecto NetBeans con el jar de JGroups.
5. Construye **de abajo hacia arriba**: primero los servidores que no llaman a nadie, al final los clientes. Prueba cada servidor solo antes de conectarlo.

---

## 02 · Aerolínea por partes

**Dibujo:** dos dibujos, uno por ejercicio. No se conectan entre sí.

**Ejercicio 1 (solo Java, NetBeans, un proyecto):**

| Paso | Qué haces | Dónde está |
|---|---|---|
| 1 | Proyecto `Pasajes` sin Main Class + jar de JGroups + VM Options | [Paso a paso · Ejercicio 1](../ejercicios/16-aerolinea-por-partes/README.md#paso-a-paso--ejercicio-1-netbeans) |
| 2 | `ServidorSegip` (TCP 5002) y `ServidorMigracion` (UDP 6789). Probar con el cliente de la [plantilla 01](../plantillas/01-socket-tcp-java/README.md) | [Archivos · Ejercicio 1](../ejercicios/16-aerolinea-por-partes/README.md#archivos--ejercicio-1-java) |
| 3 | `Cobro`, `IBanco`, `Banco` (saldo + límite diario con `ci + "\|" + fecha`), `ServidorBanco` (1100) | mismo lugar |
| 4 | `Boleto`, `IAerolinea`, `Aerolinea` **primero sin JGroups** (comenta el `try` del constructor), `ServidorAerolinea`, `AgenteViajes`. Probar los 7 motivos | [Pruebas](../ejercicios/16-aerolinea-por-partes/README.md#pruebas-corrida-real) |
| 5 | `Manifiesto`, `Mostrador`; descomentar JGroups en `Aerolinea`. Probar dos mostradores, `/abordar` y uno que entra tarde | mismo lugar |

**Ejercicio 2 (web):**

| Paso | Programa | Qué haces | Dónde está |
|---|---|---|---|
| 1 | Visual Studio (o NetBeans con la versión Java) | SOAP **Aduana** en el puerto 51305 | [A. SOAP Aduana](../ejercicios/16-aerolinea-por-partes/README.md#a-soap-aduana) |
| 2 | VS Code | Laravel: `nuevo-laravel.bat equipajes`, artisan, pegar archivos, `migrate:fresh --seed`, probar en Postman | [B. API EQUIPAJES](../ejercicios/16-aerolinea-por-partes/README.md#b-api-equipajes-laravel-vs-code) |
| 3 | VS Code | Node: `nuevo-node.bat vuelos`, 4 archivos + `public/pantalla.html`, `node server.js` | [C. SERVICIO VUELOS](../ejercicios/16-aerolinea-por-partes/README.md#c-servicio-vuelos-node-vs-code) |
| 4 | Visual Studio | Forms (abrir `proyecto-vs/ClienteForms.sln`) | [D. Clientes](../ejercicios/16-aerolinea-por-partes/README.md#d-clientes) |
| 5 | Navegador | `http://localhost:4000/pantalla.html` y apagar la Aduana para ver el 503 | [Pruebas](../ejercicios/16-aerolinea-por-partes/README.md#pruebas-corrida-real) |

---

## 03 · Recetas médicas (final real)

**Lo primero:** el enunciado **no dice** en qué lenguaje va el Central. Lee [¿Qué versión elijo?](../ejercicios/15-recetas-medicas/README.md#qué-versión-elijo) y decide en 2 minutos (si dudas: **versión A, todo en Node**).

| Paso | Programa | Qué haces | Dónde está |
|---|---|---|---|
| 1 | — | Entender cómo escribe el docente y qué espera | [Cómo escribe el docente sus finales](../ejercicios/15-recetas-medicas/README.md#cómo-escribe-el-docente-sus-finales-y-qué-hacer-con-eso) |
| 2 | Visual Studio (o NetBeans) | SOAP **SEGIP** (`verificarCI`, `obtenerPersona`) | [Archivos · SEGIP](../ejercicios/15-recetas-medicas/README.md#archivos--segip) |
| 3 | VS Code | Central: REST con JWT + GraphQL + socket TCP, en el orden del paso a paso de tu versión | [Paso a paso · versión A](../ejercicios/15-recetas-medicas/README.md#paso-a-paso--versión-a-todo-en-node) |
| 4 | Visual Studio | Forms del médico (referencia de servicio `srSegip`) y de la farmacia (TCP) | [Archivos · clientes](../ejercicios/15-recetas-medicas/README.md#archivos--clientes) |
| 5 | Navegador | Página del paciente | mismo lugar |
| 6 | — | Probar todo y los casos de error | [Pruebas](../ejercicios/15-recetas-medicas/README.md#pruebas-corridas-reales) |

Orden completo con tiempos: [Por dónde empiezo](../ejercicios/15-recetas-medicas/README.md#por-dónde-empiezo).

---

## Final de tours (solo Java)

Todo en **NetBeans**, un solo proyecto, sin jar (no hay JGroups).

| Paso | Qué haces | Dónde está |
|---|---|---|
| 1 | Leer el enunciado y el paso a paso | [Ejercicio 2, versión 2](../ejercicios/2-rmi-sockets/README.md#versión-2--turismo-operadora-migración-banco-y-antifraude) |
| 2 | `ServidorMigracion` (TCP) y `ServidorAntifraude` (UDP) | mismo lugar |
| 3 | `Pago`, `IBanco`, `BancoRMI`, `ServidorBanco` (RMI 1100) | mismo lugar |
| 4 | `Voucher`, `IOperadora`, `Operadora`, `ServidorOperadora` (RMI 1099), `Turista` | mismo lugar |
| 5 | Versión más completa con motivos exactos y concurrencia | [Ejercicio 16, Ejercicio 1](../ejercicios/16-aerolinea-por-partes/README.md#paso-a-paso--ejercicio-1-netbeans) |
