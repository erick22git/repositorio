const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_aeropuerto', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Vuelo = sequelize.define('Vuelo', {
  codigo:  { type: Sequelize.STRING(10), allowNull: false, unique: true },
  origen:  { type: Sequelize.STRING, allowNull: false },
  destino: { type: Sequelize.STRING, allowNull: false },
  fecha:   { type: Sequelize.DATEONLY, allowNull: false },
  hora:    { type: Sequelize.STRING(5), allowNull: false },
  estado:  { type: Sequelize.STRING, allowNull: false, defaultValue: 'programado' }
}, { tableName: 'vuelos', timestamps: false });

async function datosIniciales() {
  if (await Vuelo.count() > 0) return;
  const hoy = new Date().toISOString().slice(0, 10);
  await Vuelo.bulkCreate([
    { codigo: 'OB-101', origen: 'Sucre', destino: 'La Paz', fecha: hoy, hora: '07:30' },
    { codigo: 'OB-202', origen: 'Sucre', destino: 'Santa Cruz', fecha: hoy, hora: '10:15' },
    { codigo: 'OB-303', origen: 'La Paz', destino: 'Cobija', fecha: hoy, hora: '13:40' },
    { codigo: 'OB-404', origen: 'Sucre', destino: 'Tarija', fecha: hoy, hora: '16:00', estado: 'cancelado' },
    { codigo: 'OB-505', origen: 'Sucre', destino: 'Cochabamba', fecha: hoy, hora: '18:20' }
  ]);
}

module.exports = { sequelize, Vuelo, datosIniciales };
