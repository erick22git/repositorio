const express = require('express');
const { Medico, Receta } = require('./database');
const { crearToken, cifrar, soloMedicos } = require('./jwt');
const { avisar } = require('./avisos');
const { hoy } = require('./reglas');

const router = express.Router();

function mostrar(r) {
  const datos = r.toJSON();
  datos.medicamentos = JSON.parse(datos.medicamentos);
  return datos;
}

router.post('/login', async (req, res) => {
  const { matricula, password } = req.body || {};
  const m = await Medico.findOne({ where: { matricula: matricula || '' } });
  if (!m || m.password !== cifrar(password || '')) {
    return res.status(401).json({ mensaje: 'Matricula o password incorrectos' });
  }
  const token = crearToken({ matricula: m.matricula, nombre: m.nombre });
  res.json({ token, type: 'bearer', medico: { matricula: m.matricula, nombre: m.nombre, especialidad: m.especialidad } });
});

router.post('/recetas', soloMedicos, async (req, res) => {
  const { ci, nombre, diagnostico, medicamentos, dias } = req.body || {};
  if (!ci || !nombre || !diagnostico) {
    return res.status(400).json({ mensaje: 'ci, nombre y diagnostico son obligatorios' });
  }
  if (!Array.isArray(medicamentos) || medicamentos.length === 0) {
    return res.status(400).json({ mensaje: 'Debe recetar al menos un medicamento' });
  }
  for (const m of medicamentos) {
    if (!m.nombre || !(m.cantidad > 0)) {
      return res.status(422).json({ mensaje: 'Cada medicamento necesita nombre y cantidad mayor a 0' });
    }
  }
  const validez = Number(dias) > 0 ? Number(dias) : 30;
  const vence = new Date();
  vence.setDate(vence.getDate() + validez);

  const total = await Receta.count();
  const codigo = 'REC-' + String(total + 1).padStart(4, '0');
  const r = await Receta.create({
    codigo,
    ci_paciente: ci,
    nombre_paciente: nombre,
    matricula_medico: req.medico.matricula,
    diagnostico,
    medicamentos: JSON.stringify(medicamentos),
    fecha_emision: hoy(),
    fecha_vencimiento: vence.toISOString().substring(0, 10)
  });
  avisar('emitida:' + codigo + ':' + ci);
  res.status(201).json(mostrar(r));
});

router.get('/recetas', async (req, res) => {
  if (!req.query.ci) return res.status(400).json({ mensaje: 'Indique el CI: /api/recetas?ci=1001' });
  const lista = await Receta.findAll({ where: { ci_paciente: req.query.ci }, order: [['id', 'DESC']] });
  res.json(lista.map(mostrar));
});

router.get('/recetas/:codigo', async (req, res) => {
  const r = await Receta.findOne({ where: { codigo: req.params.codigo } });
  if (!r) return res.status(404).json({ mensaje: 'No existe la receta ' + req.params.codigo });
  res.json(mostrar(r));
});

router.put('/recetas/:codigo/anular', soloMedicos, async (req, res) => {
  const r = await Receta.findOne({ where: { codigo: req.params.codigo } });
  if (!r) return res.status(404).json({ mensaje: 'No existe la receta ' + req.params.codigo });
  if (r.matricula_medico !== req.medico.matricula) {
    return res.status(403).json({ mensaje: 'Solo el medico que la emitio puede anularla' });
  }
  if (r.estado !== 'emitida') return res.status(409).json({ mensaje: 'La receta ya esta ' + r.estado });
  r.estado = 'anulada';
  await r.save();
  avisar('anulada:' + r.codigo);
  res.json(mostrar(r));
});

module.exports = router;
