const express = require('express');
const cors = require('cors');
const { graphqlHTTP } = require('express-graphql');
const schema = require('./schema');
const { iniciarTcp } = require('./tcp');
const { sequelize } = require('./database');

const app = express();
const PUERTO = 4000;

app.use(cors());
app.use('/graphql', graphqlHTTP({ schema, graphiql: true }));

async function iniciar() {
  await sequelize.authenticate();
  app.listen(PUERTO, () => console.log(`GraphQL de recetas (version B) en http://localhost:${PUERTO}/graphql`));
  iniciarTcp();
}

iniciar().catch(err => console.error('No pude conectar a la base de datos:', err.message));
