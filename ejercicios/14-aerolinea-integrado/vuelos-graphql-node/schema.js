const {
  GraphQLObjectType, GraphQLString, GraphQLFloat, GraphQLInt,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Vuelo } = require('./database');
const { pasajerosDe, ocupados } = require('./pasajeros');

const SIGUIENTES = {
  programado: ['abordando', 'cancelado'],
  abordando: ['despegado', 'cancelado'],
  despegado: [],
  cancelado: []
};

const PasajeroType = new GraphQLObjectType({
  name: 'Pasajero',
  fields: {
    id:             { type: GraphQLInt },
    ci:             { type: GraphQLString },
    nombre:         { type: GraphQLString },
    asientos:       { type: GraphQLInt },
    estado:         { type: GraphQLString },
    codigo_reserva: { type: GraphQLString }
  }
});

const VueloType = new GraphQLObjectType({
  name: 'Vuelo',
  fields: {
    codigo:      { type: GraphQLString },
    ruta:        { type: GraphQLString },
    hora:        { type: GraphQLString },
    precio:      { type: GraphQLFloat },
    capacidad:   { type: GraphQLInt },
    estado:      { type: GraphQLString },
    ocupados:    { type: GraphQLInt, resolve: (v) => ocupados(v.codigo) },
    disponibles: { type: GraphQLInt, resolve: async (v) => v.capacidad - await ocupados(v.codigo) },
    pasajeros: {
      type: new GraphQLList(PasajeroType),
      resolve: (v) => pasajerosDe(v.codigo, 'confirmado,abordado')
    }
  }
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    vuelos: {
      type: new GraphQLList(VueloType),
      args: { estado: { type: GraphQLString } },
      resolve(parent, args) {
        const where = args.estado ? { estado: args.estado } : {};
        return Vuelo.findAll({ where, order: [['hora', 'ASC']] });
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
        if (!(args.estado in SIGUIENTES)) {
          throw new Error('Estado no valido. Opciones: ' + Object.keys(SIGUIENTES).join(', '));
        }
        if (!SIGUIENTES[v.estado].includes(args.estado)) {
          throw new Error('No se puede pasar de ' + v.estado + ' a ' + args.estado);
        }
        if (args.estado === 'despegado') {
          const sinAbordar = await pasajerosDe(v.codigo, 'confirmado');
          if (sinAbordar.length > 0) {
            throw new Error('Hay ' + sinAbordar.length + ' pasajero(s) confirmados sin abordar');
          }
        }
        v.estado = args.estado;
        await v.save();
        return v;
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery, mutation: Mutation });
