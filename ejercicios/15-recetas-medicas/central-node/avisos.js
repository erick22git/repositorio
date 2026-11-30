const oyentes = new Set();

function agregar(socket) {
  oyentes.add(socket);
  socket.on('close', () => oyentes.delete(socket));
  socket.on('error', () => oyentes.delete(socket));
}

function avisar(texto) {
  console.log('[aviso] ' + texto);
  for (const s of oyentes) s.write(texto + '\n');
}

module.exports = { agregar, avisar };
