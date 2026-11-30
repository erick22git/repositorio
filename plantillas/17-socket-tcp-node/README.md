# Plantilla 17 · Socket TCP en Node (servidor con avisos en tiempo real)

[← Plantillas](../README.md) · [Índice](../../README.md)

**Programa:** VS Code (azul) → `nuevo-node.bat nombre` (o cualquier carpeta: `net` viene con Node, no hay que instalar nada) → `node servidorTcp.js` ([paso a paso](../../GUIA-PROGRAMAS.md#43-node)).

Para cuando el enunciado pide un **socket TCP** pero el resto está en Node (o en el mismo proyecto que un REST/GraphQL), como el "Central Registro" del [ejercicio 15](../../ejercicios/15-recetas-medicas/README.md). El protocolo es el mismo que el de Java (una línea de texto por mensaje), así que un cliente Java, C# o PHP le puede hablar sin cambiar nada.

| Mensaje | Respuesta |
|---|---|
| `consultar:A1` | `estado:A1:disponible` |
| `usar:A1` | `ok:A1:usado` (y avisa a todos los que escuchan) |
| `usar:A1` otra vez | `error:A1 ya fue usado` |
| `escuchar` | `ok:escuchando` y **la conexión queda abierta**: llegan los avisos `usado:A1` en tiempo real |

## servidorTcp.js
```js
const net = require('net');

const PUERTO = 5005;
const datos = { A1: 'disponible', A2: 'disponible' };
const oyentes = new Set();

function avisar(texto) {
  for (const s of oyentes) s.write(texto + '\n');
}

function procesar(linea, socket) {
  const partes = linea.trim().split(':');
  switch (partes[0]) {
    case 'consultar':
      return datos[partes[1]] ? 'estado:' + partes[1] + ':' + datos[partes[1]] : 'error:no existe ' + partes[1];
    case 'usar':
      if (!datos[partes[1]]) return 'error:no existe ' + partes[1];
      if (datos[partes[1]] === 'usado') return 'error:' + partes[1] + ' ya fue usado';
      datos[partes[1]] = 'usado';
      avisar('usado:' + partes[1]);
      return 'ok:' + partes[1] + ':usado';
    case 'escuchar':
      oyentes.add(socket);
      socket.on('close', () => oyentes.delete(socket));
      return 'ok:escuchando';
    default:
      return 'error:comando desconocido';
  }
}

const servidor = net.createServer((socket) => {
  let resto = '';
  socket.on('data', (trozo) => {
    resto += trozo.toString();
    let i;
    while ((i = resto.indexOf('\n')) >= 0) {
      const linea = resto.substring(0, i);
      resto = resto.substring(i + 1);
      if (!linea.trim()) continue;
      const respuesta = procesar(linea, socket);
      console.log(linea.trim() + '  ->  ' + respuesta);
      socket.write(respuesta + '\n');
    }
  });
  socket.on('error', () => oyentes.delete(socket));
});

servidor.listen(PUERTO, () => console.log('Servidor TCP (Node) en el puerto ' + PUERTO));
```

## clienteTcp.js (cliente en Node)
```js
const net = require('net');

function enviar(mensaje) {
  return new Promise((resolve, reject) => {
    const socket = net.createConnection({ host: '127.0.0.1', port: 5005 }, () => socket.write(mensaje + '\n'));
    socket.setTimeout(3000, () => { socket.destroy(); reject(new Error('El servidor TCP no responde')); });
    socket.on('data', (d) => { resolve(d.toString().trim()); socket.end(); });
    socket.on('error', () => reject(new Error('El servidor TCP no responde')));
  });
}

async function main() {
  console.log(await enviar('consultar:A1'));
  console.log(await enviar('usar:A1'));
  console.log(await enviar('usar:A1'));
}

main().catch(e => console.log(e.message));
```

## Clientes en otros lenguajes
| Desde | Cómo |
|---|---|
| Java | Igual que la [plantilla 01](../01-socket-tcp-java/README.md): `PrintStream.println("usar:A1")` y `BufferedReader.readLine()` |
| C# | `new TcpClient("localhost", 5005)`, `StreamWriter.WriteLine` y `StreamReader.ReadLine` ([farmacia del ejercicio 15](../../ejercicios/15-recetas-medicas/README.md)) |
| PHP / Laravel | `fsockopen('127.0.0.1', 5005)`, `fwrite`, `fgets` ([Carnet.php del ejercicio 13](../../ejercicios/13-integrador-biblioteca/README.md)) |
| Navegador | **No se puede** (el navegador no abre sockets TCP): pasa por un REST |

## Escuchar avisos sin bloquear el programa
- Java: un `Thread` que abre otra conexión, envía `escuchar` y hace `readLine()` en un bucle (`ClienteFarmacia.escucharAvisos`).
- C#: un `Thread` con `IsBackground = true` y `Invoke(...)` para tocar los controles del formulario.

## Mismo servidor TCP en Laravel (PHP)
`php artisan make:command ServidorTcp` y adentro `stream_socket_server("tcp://0.0.0.0:5005")` + `stream_socket_accept` en un `while (true)`; se corre con `php artisan tcp:recetas`. Ejemplo completo: `version-b-laravel-rest/app/Console/Commands/ServidorTcp.php` del [ejercicio 15](../../ejercicios/15-recetas-medicas/README.md).
