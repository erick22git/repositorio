const express = require('express');
const cors = require('cors');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const rest = require('./rest');
const { iniciarTcp } = require('./tcp');
const { sequelize, datosIniciales } = require('./database');

const app = express();
const PUERTO = 3000;

app.use(cors());
app.use(express.json());
app.use(express.static(__dirname + '/public'));
app.use('/api', rest);
app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  await sequelize.sync();
  await datosIniciales();
  app.listen(PUERTO, () => {
    console.log(`Central Registro: REST  http://localhost:${PUERTO}/api/recetas`);
    console.log(`                  GraphQL http://localhost:${PUERTO}/graphql`);
    console.log(`                  Paciente http://localhost:${PUERTO}/paciente.html`);
  });
  iniciarTcp();
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
