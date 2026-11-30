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
