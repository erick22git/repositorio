const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_vuelos', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Vuelo = sequelize.define('Vuelo', {
  codigo:    { type: Sequelize.STRING(10), allowNull: false, unique: true },
  ruta:      { type: Sequelize.STRING(80), allowNull: false },
  hora:      { type: Sequelize.STRING(5), allowNull: false },
  precio:    { type: Sequelize.FLOAT, allowNull: false },
  capacidad: { type: Sequelize.INTEGER, allowNull: false },
  estado:    { type: Sequelize.STRING(15), allowNull: false, defaultValue: 'programado' }
}, { tableName: 'vuelos', timestamps: false });

async function datosIniciales() {
  if (await Vuelo.count() > 0) return;
  await Vuelo.bulkCreate([
    { codigo: 'OB-101', ruta: 'Sucre - La Paz', hora: '07:30', precio: 450, capacidad: 4 },
    { codigo: 'OB-202', ruta: 'Sucre - Santa Cruz', hora: '10:15', precio: 520, capacidad: 3 },
    { codigo: 'OB-303', ruta: 'La Paz - Cobija', hora: '13:40', precio: 980, capacidad: 2 },
    { codigo: 'OB-404', ruta: 'Sucre - Tarija', hora: '16:00', precio: 400, capacidad: 5, estado: 'cancelado' },
    { codigo: 'OB-505', ruta: 'Sucre - Cochabamba', hora: '18:20', precio: 350, capacidad: 6 }
  ]);
}

module.exports = { sequelize, Vuelo, datosIniciales };
