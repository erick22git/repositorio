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
