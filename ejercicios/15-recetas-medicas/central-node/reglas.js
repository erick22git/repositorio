const { Receta } = require('./database');

function hoy() {
  return new Date().toISOString().substring(0, 10);
}

async function validar(codigo, ci) {
  const r = await Receta.findOne({ where: { codigo } });
  if (!r) return { habilitada: false, motivo: 'La receta ' + codigo + ' no existe', receta: null };
  if (r.ci_paciente !== ci) return { habilitada: false, motivo: 'La receta no fue emitida para el CI ' + ci, receta: null };
  if (r.estado === 'vendida') return { habilitada: false, motivo: 'La receta ya fue utilizada en ' + r.farmacia, receta: r };
  if (r.estado === 'anulada') return { habilitada: false, motivo: 'La receta fue anulada por el medico', receta: r };
  if (r.fecha_vencimiento < hoy()) return { habilitada: false, motivo: 'La receta vencio el ' + r.fecha_vencimiento, receta: r };
  return { habilitada: true, motivo: 'Receta habilitada para la venta', receta: r };
}

module.exports = { validar, hoy };
