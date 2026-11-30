const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_recetas', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Medico = sequelize.define('Medico', {
  matricula:    { type: Sequelize.STRING(20), allowNull: false, unique: true },
  nombre:       { type: Sequelize.STRING(100), allowNull: false },
  especialidad: { type: Sequelize.STRING(60), allowNull: false },
  password:     { type: Sequelize.STRING(100), allowNull: false }
}, { tableName: 'medicos', timestamps: false });

const Receta = sequelize.define('Receta', {
  codigo:            { type: Sequelize.STRING(20), allowNull: false, unique: true },
  ci_paciente:       { type: Sequelize.STRING(15), allowNull: false },
  nombre_paciente:   { type: Sequelize.STRING(120), allowNull: false },
  matricula_medico:  { type: Sequelize.STRING(20), allowNull: false },
  diagnostico:       { type: Sequelize.STRING(255), allowNull: false },
  medicamentos:      { type: Sequelize.TEXT, allowNull: false },
  fecha_emision:     { type: Sequelize.DATEONLY, allowNull: false },
  fecha_vencimiento: { type: Sequelize.DATEONLY, allowNull: false },
  estado:            { type: Sequelize.STRING(15), allowNull: false, defaultValue: 'emitida' },
  farmacia:          { type: Sequelize.STRING(80), allowNull: true },
  fecha_venta:       { type: Sequelize.DATE, allowNull: true }
}, {
  tableName: 'recetas',
  timestamps: true,
  createdAt: 'created_at',
  updatedAt: 'updated_at'
});

async function datosIniciales() {
  const { cifrar } = require('./jwt');
  if (await Medico.count() === 0) {
    await Medico.bulkCreate([
      { matricula: 'MED-100', nombre: 'Dra. Carla Paredes', especialidad: 'Medicina General', password: cifrar('123456') },
      { matricula: 'MED-200', nombre: 'Dr. Raul Mendez', especialidad: 'Pediatria', password: cifrar('123456') }
    ]);
  }
  if (await Receta.count() === 0) {
    await Receta.create({
      codigo: 'REC-0001', ci_paciente: '1001', nombre_paciente: 'ANA FLORES', matricula_medico: 'MED-100',
      diagnostico: 'Faringitis', medicamentos: JSON.stringify([{ nombre: 'Amoxicilina 500 mg', cantidad: 21 }]),
      fecha_emision: '2026-01-05', fecha_vencimiento: '2026-02-04'
    });
  }
}

module.exports = { sequelize, Medico, Receta, datosIniciales };
