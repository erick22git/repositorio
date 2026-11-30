const {
  GraphQLObjectType, GraphQLString, GraphQLFloat, GraphQLInt,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Vuelo } = require('./database');
const { equipajesDe } = require('./equipajes');

const ESTADOS = ['programado', 'abordando', 'despegado', 'cancelado'];
const FINALES = ['despegado', 'cancelado'];

const EquipajeType = new GraphQLObjectType({
  name: 'Equipaje',
  fields: {
    codigo_etiqueta: { type: GraphQLString },
    ci:              { type: GraphQLString },
    peso_kg:         { type: GraphQLFloat },
    contenido:       { type: GraphQLString },
    impuesto:        { type: GraphQLFloat },
    excedente:       { type: GraphQLFloat },
    estado:          { type: GraphQLString }
  }
});

const VueloType = new GraphQLObjectType({
  name: 'Vuelo',
  fields: {
    codigo:  { type: GraphQLString },
    origen:  { type: GraphQLString },
    destino: { type: GraphQLString },
    fecha:   { type: GraphQLString },
    hora:    { type: GraphQLString },
    estado:  { type: GraphQLString },
    equipajes: {
      type: new GraphQLList(EquipajeType),
      resolve: (v) => equipajesDe(v.codigo)
    },
    totalEquipajes: {
      type: GraphQLInt,
      resolve: async (v) => (await equipajesDe(v.codigo)).length
    }
  }
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    vuelos: {
      type: new GraphQLList(VueloType),
      args: { estado: { type: GraphQLString }, fecha: { type: GraphQLString } },
      resolve(parent, args) {
        const where = {};
        if (args.estado) where.estado = args.estado;
        if (args.fecha) where.fecha = args.fecha;
        return Vuelo.findAll({ where, order: [['fecha', 'ASC'], ['hora', 'ASC']] });
      }
    },
    vuelo: {
      type: VueloType,
      args: { codigo: { type: new GraphQLNonNull(GraphQLString) } },
      async resolve(parent, args) {
        const v = await Vuelo.findOne({ where: { codigo: args.codigo } });
        if (!v) throw new Error('No existe el vuelo ' + args.codigo);
        return v;
      }
    }
  }
});

const Mutation = new GraphQLObjectType({
  name: 'Mutation',
  fields: {
    cambiarEstado: {
      type: VueloType,
      args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        estado: { type: new GraphQLNonNull(GraphQLString) }
      },
      async resolve(parent, args) {
        const v = await Vuelo.findOne({ where: { codigo: args.codigo } });
        if (!v) throw new Error('No existe el vuelo ' + args.codigo);
        if (!ESTADOS.includes(args.estado)) {
          throw new Error('Estado no valido. Opciones: ' + ESTADOS.join(', '));
        }
        if (FINALES.includes(v.estado)) {
          throw new Error('El vuelo ' + v.codigo + ' ya esta ' + v.estado + ' y no cambia de estado');
        }
        if (v.estado === args.estado) {
          throw new Error('El vuelo ' + v.codigo + ' ya esta ' + v.estado);
        }
        if (args.estado === 'despegado') {
          const registrados = await equipajesDe(v.codigo, 'registrado');
          if (registrados.length > 0) throw new Error('Hay equipajes sin embarcar');
        }
        v.estado = args.estado;
        await v.save();
        return v;
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery, mutation: Mutation });
