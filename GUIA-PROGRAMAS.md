# Qué programa uso y dónde hago cada cosa (clic por clic)

[← Índice](README.md)

En el examen hay tres programas principales. Cada pieza del enunciado va en **uno** de ellos:

| Si la pieza es… | Programa | Ícono | Tipo de proyecto |
|---|---|---|---|
| Socket TCP / UDP, RMI, JGroups, REST en Java, SOAP en Java, cliente Java | **NetBeans** (o VS Code con Java) | cubo naranja/azul | *Java with Ant → Java Application* |
| SOAP en C# (ASMX) | **Visual Studio** (el **morado**) | infinito morado | *Sitio web vacío de ASP.NET (.NET Framework)* |
| Cliente de escritorio C# (Windows Forms) | **Visual Studio** (morado) | infinito morado | *Aplicación de Windows Forms (.NET Framework)* |
| REST / JWT / GraphQL en **Laravel** | **VS Code** (el **azul**) + terminal | cinta azul | carpeta de `nuevo-laravel.bat` |
| REST / GraphQL en **Node** | **VS Code** (azul) + terminal | cinta azul | carpeta de `nuevo-node.bat` |
| Cliente web (HTML + JS) | **VS Code** (azul) + navegador | cinta azul | un archivo `.html` |
| Base de datos MySQL | **XAMPP** + phpMyAdmin en el navegador | X naranja | — |
| Probar sin cliente | Postman, SoapUI, `curl` o las páginas de prueba de la guía | — | — |

> **Visual Studio (morado) y VS Code (azul) son programas distintos.** C# va en el morado; Laravel, Node y HTML van en el azul.

## Dónde guardar todo (siempre igual)
```
C:\guia\                    <- el repositorio clonado (solo para leer y copiar)
C:\examen\                  <- todo lo que tú creas
   central-rest\            <- un Laravel (nuevo-laravel.bat central-rest)
   central-graphql\         <- un Node (nuevo-node.bat central-graphql)
   java\                    <- proyectos de NetBeans
   vs\                      <- proyectos de Visual Studio
```
- No trabajes **dentro** de `C:\guia`: si lo vuelves a clonar, pierdes lo tuyo.
- Nombres de carpeta **sin espacios ni tildes** (`central-rest`, no `Central REST`).
- Rutas cortas: Windows falla con rutas de más de 260 letras (`vendor` de Laravel tiene rutas largas).

---

## 1. XAMPP (primero que todo)
1. Abrir **XAMPP Control Panel** → **Start** en **Apache** y **MySQL** (se ponen en verde).
2. Navegador → `http://localhost/phpmyadmin` → **Nueva** (izquierda) → nombre de la base → **Crear**.
3. Una base **por cada** proyecto Laravel (salvo que el enunciado diga "misma base").

| Problema | Solución |
|---|---|
| MySQL no arranca (puerto 3306 ocupado) | Cerrar otro MySQL (servicio de Windows) o *Config → my.ini* cambiar puerto y poner el mismo en `.env` |
| Apache no arranca (puerto 80) | No hace falta Apache para Laravel; solo para phpMyAdmin. Cerrar Skype/IIS o cambiar el puerto |

---

## 2. NetBeans (Java: sockets, RMI, JGroups, REST/SOAP Java)

### 2.1 Crear el proyecto
1. *File → New Project* (`Ctrl + Shift + N`).
2. Categoría **Java with Ant** → **Java Application** → *Next*.
   - **No** uses *Java with Maven*: Maven descarga cosas de internet al compilar la primera vez.
3. *Project Name*: por ejemplo `CarnetTCP`. *Project Location*: `C:\examen\java`.
4. **Desmarca** *Create Main Class* (las clases las pegas tú) → *Finish*.

### 2.2 Agregar cada archivo `.java` de la guía
1. Clic derecho en **Source Packages** → *New → Java Class*.
2. *Class Name*: **exactamente** el nombre del archivo sin `.java` (`ServidorTCP`). *Package*: déjalo **vacío** (paquete por defecto) → *Finish*.
3. Borra todo lo que generó y **pega el archivo completo** de la guía.
4. Si NetBeans subraya en rojo: `Ctrl + Shift + I` (arregla imports) y revisa que el nombre de la clase sea igual al del archivo.

> Si prefieres usar un paquete (ej. `servidor`), pon `package servidor;` como **primera línea** en **todos** los archivos de ese proyecto. En RMI, la interfaz debe tener **el mismo paquete** en el servidor y en el cliente.

### 2.3 Ejecutar (y ejecutar varios a la vez)
- Clic derecho **dentro del archivo** → **Run File** (`Shift + F6`). Cada programa abre su **pestaña** en la ventana *Output*.
- Para servidor + cliente: primero `Shift + F6` en el servidor, después `Shift + F6` en el cliente. Ves dos pestañas en *Output*.
- Si el programa pide datos por teclado (`Scanner`), **escribe en la ventana Output** y presiona Enter.
- Detener: cuadrado rojo a la izquierda de la pestaña *Output* (o *Run → Stop Build/Run*). Si no lo detienes, al volver a correr sale *Address already in use*.
- `F6` corre la *Main Class* del proyecto (se configura en *Properties → Run*). Para estos ejercicios es más fácil `Shift + F6` sobre cada archivo.

### 2.4 Programas que necesitan argumentos (JGroups: `Nodo ana`)
- Forma 1: clic derecho en el proyecto → *Properties → Run* → *Main Class* = `Nodo`, *Arguments* = `ana` → OK → `F6`. Para el segundo nodo cambia el argumento a `beto` y `F6` otra vez.
- Forma 2 (más rápida para varios nodos): la **consola** (ver 2.7).
- Si el programa tiene valor por defecto (`args.length > 0 ? args[0] : "nodo"+...`), basta con `Shift + F6` varias veces.

### 2.5 Agregar un `.jar` (JGroups)
1. En el proyecto, clic derecho en **Libraries** → **Add JAR/Folder…**
2. Elegir `C:\guia\00-preparacion\sin-internet\libs\jgroups-5.5.6.Final.jar` → *Abrir*.
3. Al ejecutar agrega en *Properties → Run → VM Options*: `-Djava.net.preferIPv4Stack=true`.

### 2.6 RMI: ¿uno o dos proyectos?
| Opción | Cuándo | Cómo |
|---|---|---|
| **Un proyecto** con todo | Siempre que puedas (más rápido) | Pega interfaz, objeto, implementación, servidor y cliente. `Shift + F6` en el servidor, luego en el cliente |
| Dos proyectos (servidor y cliente) | Si piden dos PCs o el docente lo exige | Copia la **interfaz** y las clases que viajan (`Serializable`) a los **dos**, con el **mismo paquete** |

### 2.7 Consola (cuando NetBeans molesta) **[EXTRA]**
En la carpeta donde están los `.java` (en el Explorador: escribir `cmd` en la barra de dirección):
```bat
javac -d out *.java
java -cp out ServidorTCP
```
Otra ventana `cmd` para el cliente. Con jar: `javac -cp ruta\jgroups.jar -d out *.java` y `java -cp "out;ruta\jgroups.jar" Nodo ana`.

### 2.8 Java en VS Code (alternativa)
Abrir la carpeta (*File → Open Folder*), crear los `.java`, y clic en **Run** que aparece encima de `main`. Jar: panel *Java Projects → Referenced Libraries → +*.

---

## 3. Visual Studio (el morado): SOAP ASMX y Windows Forms

> En el instalador debe estar **Desarrollo de ASP.NET y web** y **Desarrollo de escritorio de .NET** con los componentes de **.NET Framework 4.7.2/4.8**. Si no salen las plantillas "(.NET Framework)", no están instalados.
> Si tu Visual Studio está en inglés, entre paréntesis va el nombre en inglés.

### 3.1 Servicio SOAP (ASMX) — como el docente (`App_Code`)
1. *Archivo → Nuevo → Proyecto* (*File → New → Project*). Buscar **"Sitio web vacío de ASP.NET"** (*ASP.NET Empty Web Site*), lenguaje **C#**, la de **.NET Framework**.
   - Si no aparece: *Archivo → Nuevo → Sitio web…* (*File → New → Web Site…*) → *Sitio web vacío de ASP.NET*.
2. Ubicación: `C:\examen\vs\SitioServicio` → *Crear*.
3. En el *Explorador de soluciones* (derecha): clic derecho en el **sitio** → *Agregar → Agregar nuevo elemento…* (*Add → Add New Item*) → **Servicio web (ASMX)** (*Web Service (ASMX)*) → nombre `Servicio.asmx` → *Agregar*.
4. Se crean `Servicio.asmx` y **`App_Code/Servicio.cs`**. Abre `App_Code/Servicio.cs`, borra todo y **pega** el de la guía.
5. Si la clase se llama distinto (ej. `wsPagos`), cambia también `Class="..."` dentro de `Servicio.asmx` (clic derecho → *Ver marcado*).
6. Clic en `Servicio.asmx` → `Ctrl + F5`. Se abre el navegador con la lista de operaciones.
7. **Anota la URL** (ej. `http://localhost:51305/Servicio.asmx`). El contrato es esa URL + `?WSDL`.
8. Fijar el puerto (para que no cambie): clic en el sitio → `F4` (ventana Propiedades) → **Usar puerto dinámico = False** → **Número de puerto = 51305**.

**Otra forma** (*Aplicación web ASP.NET (.NET Framework)* → plantilla *Vacío*): igual, pero el código queda en `Servicio.asmx.cs` en vez de `App_Code`. Pega el **contenido de la clase** ahí. El puerto se ve en *Propiedades del proyecto → Web → URL del proyecto*.

**Proyecto ya hecho:** abrir `C:\guia\plantillas\16-proyectos-visual-studio\SitioServicio\SitioServicio.sln` (copiar antes la carpeta a `C:\examen\vs`).

### 3.2 Cliente Windows Forms
1. *Archivo → Nuevo → Proyecto* → **Aplicación de Windows Forms (.NET Framework)** (*Windows Forms App (.NET Framework)*). **Ojo:** la que dice **.NET Framework**, no la otra.
2. Nombre `WindowsFormsApp1`, ubicación `C:\examen\vs` → *Crear*.
3. Referencia para JSON (REST/GraphQL): *Explorador de soluciones* → clic derecho en **Referencias** → *Agregar referencia…* → *Ensamblados* → marcar **System.Web.Extensions** → *Aceptar*.
4. Clic derecho en `Form1.cs` → **Ver código** (`F7`) → borrar todo y pegar el de la guía. **Deja el `namespace` de tu proyecto** si le pusiste otro nombre.
5. `F5` para ejecutar.

**Diseñar con el mouse (como en clase):** doble clic en `Form1.cs` → *Ver → Cuadro de herramientas* (`Ctrl + Alt + X`) → arrastrar `TextBox`, `Button`, `Label`, `DataGridView` → en *Propiedades* (`F4`) cambiar **(Name)** a `txtCi`, `btnBuscar`, `lblResultado` → **doble clic en el botón** crea `btnBuscar_Click`, ahí va el código.

### 3.3 Consumir un SOAP desde Forms (referencia de servicio)
1. El servicio SOAP debe estar **corriendo** (otra ventana de Visual Studio con `Ctrl + F5`, o el Java de la plantilla 15).
2. En el proyecto Forms: clic derecho en el **proyecto** → *Agregar → Referencia de servicio…* (*Add → Service Reference*).
3. *Dirección*: `http://localhost:51305/Servicio.asmx?WSDL` → **Ir** → aparece `ServicioSoap` con sus operaciones.
4. *Espacio de nombres*: `srServicio` (el docente usa `sr...`) → *Aceptar*.
5. En el código: `var cliente = new srServicio.ServicioSoapClient();` y `cliente.Verificar("A1")`.
6. Si cambias el servicio (agregas una operación): clic derecho en `srServicio` → **Actualizar referencia de servicio**.
7. Error *"hay más de un endpoint"*: usa `new srServicio.ServicioSoapClient("ServicioSoap")`.

### 3.4 Correr el SOAP y el Forms al mismo tiempo
- **Lo más fácil:** dos ventanas de Visual Studio (una con el sitio, `Ctrl + F5`; otra con el Forms, `F5`).
- En una sola solución: clic derecho en la **solución** → *Propiedades* → *Proyecto de inicio* → **Varios proyectos de inicio** → *Iniciar* en los dos.

### 3.5 Consola C# (para probar rápido)
*Aplicación de consola (.NET Framework)*. Sirve el mismo código de `WebClient` del Forms, pero con `Console.WriteLine`.

---

## 4. VS Code (el azul): Laravel, Node y páginas web

### 4.1 Abrir el proyecto y la terminal
1. Crear el proyecto (con `cmd`): `C:\guia\00-preparacion\sin-internet\nuevo-laravel.bat central-rest` (o `nuevo-node.bat`).
2. VS Code → *File → Open Folder…* → `C:\examen\central-rest` → *Seleccionar carpeta* (si pregunta "¿confías en los autores?" → *Sí*).
3. *Terminal → New Terminal* (`Ctrl + ñ` en teclado español, `` Ctrl + ` `` en inglés).
4. **Cambiar la terminal a cmd** (PowerShell bloquea `npm`): flecha **⌄** junto al **+** de la terminal → *Command Prompt*. Para que sea siempre así: `Ctrl + Shift + P` → *Terminal: Select Default Profile* → *Command Prompt*.
5. Varios servidores a la vez: botón **+** (otra terminal) o el ícono de **dividir**. Cada servidor queda corriendo en su terminal; **no la cierres**.
6. Detener un servidor: clic en su terminal → `Ctrl + C` → `S` (si pregunta).

### 4.2 Laravel (dónde va cada archivo)
| Archivo de la guía | Dónde va en tu proyecto | Lo crea |
|---|---|---|
| `database/migrations/…_create_x_table.php` | `database/migrations/` (pega el contenido **dentro** del que creó artisan) | `php artisan make:model X -m` |
| `app/Models/X.php` | `app/Models/` | `make:model` |
| `app/Http/Controllers/XController.php` | `app/Http/Controllers/` | `php artisan make:controller XController --api` |
| `app/Http/Middleware/JwtMiddleware.php` | `app/Http/Middleware/` | `php artisan make:middleware JwtMiddleware` |
| `database/seeders/DatabaseSeeder.php` | `database/seeders/` (reemplazar) | ya existe |
| `database/factories/XFactory.php` | `database/factories/` | `make:model X -mf` |
| `routes/api.php` | `routes/` (reemplazar) | `php artisan install:api` |
| `app/GraphQL/Esquema.php` | crear la carpeta `app/GraphQL` (clic derecho en `app` → *New Folder*) | a mano |
| `public/pagina.html` | `public/` → se abre en `http://localhost:8000/pagina.html` | a mano |

Comandos en la terminal (siempre **dentro** de la carpeta del proyecto):
```bat
php artisan install:api
php artisan migrate:fresh --seed
php artisan serve
php artisan serve --port=8001
php artisan route:list --path=api
```
Dos Laravel a la vez: cada uno en su terminal y **puerto distinto** (`8000`, `8001`).

### 4.3 Node
| Archivo | Dónde |
|---|---|
| `database.js`, `schema.js`, `server.js` | raíz de la carpeta (junto a `package.json`) |
| `package.json` | ya viene en la base; si la guía trae otro, reemplázalo **sin borrar** `node_modules` |

```bat
node server.js
npm run dev
```
`npm run dev` usa nodemon: se reinicia solo al guardar.

### 4.4 Página web (HTML + JS)
- **Mejor:** ponerla en `public/` del Laravel → `http://localhost:8000/pagina.html` (sin problemas de CORS con ese Laravel).
- O abrir el `.html` con doble clic (queda como `file:///...`): funciona si los servicios que llama tienen CORS (los Node de la guía lo tienen; Laravel 12 lo trae activado para `api/*`).
- Errores de JavaScript: en el navegador `F12` → pestaña **Consola**.


### 4.5 Leer la guía (los `.md`) como en GitHub
- *File → Open Folder* → `C:\guia`. El repo trae `.vscode/settings.json`, que hace que **todo `.md` se abra en vista previa** (tablas, negritas, enlaces que se pueden clickear). Funciona en cualquier PC, sin internet y sin configurar nada.
- Si pregunta "¿confías en los autores de esta carpeta?" → **Sí, confío**.
- Volver al archivo anterior: `Alt + ←`. Ver el texto plano (para copiar código con más comodidad): clic derecho en la pestaña → *Reopen Editor With… → Text Editor*.
- Un `.md` abierto suelto (sin abrir la carpeta): `Ctrl + Shift + V`, o `Ctrl + K` y luego `V` para verlo al lado.

---

## 5. Probar sin cliente

| Qué | Herramienta | Cómo |
|---|---|---|
| REST | **Postman** | *New → HTTP* → método y URL → *Headers*: `Accept: application/json` → *Body → raw → JSON*. Token: *Authorization → Bearer Token*. Si pide iniciar sesión, usa el **Lightweight API Client** (funciona sin cuenta ni internet) |
| REST | `curl` en **cmd** | `curl -H "Accept: application/json" http://localhost:8000/api/recursos` |
| GraphQL Node | Navegador | `http://localhost:4000/graphql` (GraphiQL viene incluido) |
| GraphQL Laravel | Navegador | `http://localhost:8000/graphiql.html` (copiar de la [plantilla 14](plantillas/14-graphql-laravel/README.md)) |
| SOAP | Navegador | `http://localhost:PUERTO/Servicio.asmx` → clic en la operación → *Invocar* (solo con parámetros simples) |
| SOAP | **SoapUI** | *File → New SOAP Project* → *Initial WSDL*: la URL con `?WSDL` → *OK* → abrir la operación → *Request 1* → llenar `?` → botón verde ▶ |
| Socket TCP | Cliente de la guía o `telnet localhost 5002` | |

---

## 6. Si algo no abre
| Síntoma | Qué hacer |
|---|---|
| NetBeans: *"No main classes found"* | Usa `Shift + F6` sobre el archivo, o *Properties → Run → Main Class* |
| NetBeans: rojo en `org.jgroups` | Falta el jar (2.5) |
| Visual Studio: no está la plantilla *.NET Framework* | Abrir *Visual Studio Installer → Modificar* (necesita los paquetes ya instalados; sin internet no se puede). Usa el SOAP en Java ([plantilla 15](plantillas/15-soap-java/README.md)) |
| Visual Studio: *"No se puede agregar la referencia de servicio"* | El servicio no está corriendo o la URL no termina en `?WSDL` |
| VS Code: `php` / `node` no se reconoce | Cierra y abre VS Code después de instalar; o usa la ruta completa `C:\xampp\php\php.exe artisan serve` |
| VS Code: *"la ejecución de scripts está deshabilitada"* | Terminal en **cmd** (4.1 paso 4) |

Más errores: [errores.md](errores.md).
