const {
  GraphQLObjectType, GraphQLString, GraphQLInt, GraphQLBoolean,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Receta } = require('./database');
const { validar } = require('./reglas');

const MedicamentoType = new GraphQLObjectType({
  name: 'Medicamento',
  fields: {
    nombre:       { type: GraphQLString },
    cantidad:     { type: GraphQLInt },
    indicaciones: { type: GraphQLString }
  }
});

const RecetaType = new GraphQLObjectType({
  name: 'Receta',
  fields: {
    codigo:            { type: GraphQLString },
    ci_paciente:       { type: GraphQLString },
    nombre_paciente:   { type: GraphQLString },
    matricula_medico:  { type: GraphQLString },
    diagnostico:       { type: GraphQLString },
    fecha_emision:     { type: GraphQLString },
    fecha_vencimiento: { type: GraphQLString },
    estado:            { type: GraphQLString },
    farmacia:          { type: GraphQLString },
    medicamentos: {
      type: new GraphQLList(MedicamentoType),
      resolve: (r) => JSON.parse(r.medicamentos)
    }
  }
});

const ValidacionType = new GraphQLObjectType({
  name: 'Validacion',
  fields: {
    habilitada: { type: GraphQLBoolean },
    motivo:     { type: GraphQLString },
    receta:     { type: RecetaType }
  }
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    validarReceta: {
      type: ValidacionType,
      args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        ci:     { type: new GraphQLNonNull(GraphQLString) }
      },
      resolve: (parent, args) => validar(args.codigo, args.ci)
    },
    receta: {
      type: RecetaType,
      args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        ci:     { type: new GraphQLNonNull(GraphQLString) }
      },
      async resolve(parent, args) {
        const r = await Receta.findOne({ where: { codigo: args.codigo } });
        if (!r) throw new Error('La receta ' + args.codigo + ' no existe');
        if (r.ci_paciente !== args.ci) throw new Error('La receta no fue emitida para el CI ' + args.ci);
        return r;
      }
    },
    recetasDe: {
      type: new GraphQLList(RecetaType),
      args: { ci: { type: new GraphQLNonNull(GraphQLString) }, estado: { type: GraphQLString } },
      resolve(parent, args) {
        const where = { ci_paciente: args.ci };
        if (args.estado) where.estado = args.estado;
        return Receta.findAll({ where, order: [['id', 'DESC']] });
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery });
