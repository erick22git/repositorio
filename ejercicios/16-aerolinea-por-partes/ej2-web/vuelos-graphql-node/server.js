const express = require('express');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const { sequelize, datosIniciales } = require('./database');

const app = express();
const PUERTO = 4000;

app.use((req, res, next) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

app.use(express.static(__dirname + '/public'));
app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  await sequelize.sync();
  await datosIniciales();
  app.listen(PUERTO, () => {
    console.log(`GraphQL de vuelos en http://localhost:${PUERTO}/graphql`);
    console.log(`Pantalla publica en http://localhost:${PUERTO}/pantalla.html`);
  });
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
