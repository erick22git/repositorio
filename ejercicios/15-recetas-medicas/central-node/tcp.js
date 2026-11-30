const net = require('net');
const { validar } = require('./reglas');
const avisos = require('./avisos');

const PUERTO_TCP = 5005;

async function procesar(linea, socket) {
  const partes = linea.trim().split(':');
  const comando = partes[0];

  if (comando === 'escuchar') {
    avisos.agregar(socket);
    return 'ok:escuchando avisos';
  }
  if (comando === 'avisar' && partes.length >= 2) {
    avisos.avisar(linea.trim().substring(7));
    return 'ok:aviso enviado';
  }
  if (comando === 'estado' && partes.length === 2) {
    const { Receta } = require('./database');
    const r = await Receta.findOne({ where: { codigo: partes[1] } });
    return r ? 'estado:' + r.codigo + ':' + r.estado : 'error:no existe la receta ' + partes[1];
  }
  if (comando === 'vender' && partes.length === 4) {
    const [, codigo, ci, farmacia] = partes;
    const v = await validar(codigo, ci);
    if (!v.habilitada) return 'error:' + v.motivo;
    v.receta.estado = 'vendida';
    v.receta.farmacia = farmacia;
    v.receta.fecha_venta = new Date();
    await v.receta.save();
    avisos.avisar('vendida:' + codigo + ':' + farmacia);
    return 'ok:' + codigo + ':vendida';
  }
  return 'error:comando desconocido. Use vender:CODIGO:CI:FARMACIA, estado:CODIGO, escuchar o avisar:TEXTO';
}

function iniciarTcp() {
  const servidor = net.createServer((socket) => {
    let resto = '';
    socket.on('data', async (datos) => {
      resto += datos.toString();
      let i;
      while ((i = resto.indexOf('\n')) >= 0) {
        const linea = resto.substring(0, i);
        resto = resto.substring(i + 1);
        if (!linea.trim()) continue;
        let respuesta;
        try {
          respuesta = await procesar(linea, socket);
        } catch (e) {
          respuesta = 'error:' + e.message;
        }
        console.log('[tcp] ' + linea.trim() + '  ->  ' + respuesta);
        socket.write(respuesta + '\n');
      }
    });
    socket.on('error', () => {});
  });
  servidor.listen(PUERTO_TCP, () => console.log('Socket TCP de recetas en el puerto ' + PUERTO_TCP));
}

module.exports = { iniciarTcp };
