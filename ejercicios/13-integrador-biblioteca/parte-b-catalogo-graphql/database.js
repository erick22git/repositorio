const { Sequelize } = require('sequelize');

const sequelize = new Sequelize('bd_biblioteca', 'root', '', {
  host: 'localhost',
  dialect: 'mysql',
  logging: false
});

const Libro = sequelize.define('Libro', {
  codigo:     Sequelize.STRING,
  isbn:       Sequelize.STRING,
  titulo:     Sequelize.STRING,
  autor:      Sequelize.STRING,
  editorial:  Sequelize.STRING,
  anio:       Sequelize.INTEGER,
  ejemplares: Sequelize.INTEGER
}, { tableName: 'libros', timestamps: false });

const Prestamo = sequelize.define('Prestamo', {
  libro_id:         Sequelize.INTEGER,
  ru:               Sequelize.STRING,
  estudiante:       Sequelize.STRING,
  fecha_prestamo:   Sequelize.DATEONLY,
  fecha_limite:     Sequelize.DATEONLY,
  fecha_devolucion: Sequelize.DATEONLY,
  dias_retraso:     Sequelize.INTEGER,
  multa:            Sequelize.FLOAT
}, { tableName: 'prestamos', timestamps: false });

Libro.hasMany(Prestamo, { foreignKey: 'libro_id' });
Prestamo.belongsTo(Libro, { foreignKey: 'libro_id' });

module.exports = { sequelize, Libro, Prestamo };
