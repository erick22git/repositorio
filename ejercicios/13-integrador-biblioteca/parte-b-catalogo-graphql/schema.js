const {
  GraphQLObjectType, GraphQLString, GraphQLFloat, GraphQLInt, GraphQLBoolean,
  GraphQLSchema, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Op } = require('sequelize');
const { Libro, Prestamo } = require('./database');

async function prestados(libroId) {
  return Prestamo.count({ where: { libro_id: libroId, fecha_devolucion: null } });
}

const LibroType = new GraphQLObjectType({
  name: 'Libro',
  fields: () => ({
    codigo:      { type: GraphQLString },
    isbn:        { type: GraphQLString },
    titulo:      { type: GraphQLString },
    autor:       { type: GraphQLString },
    editorial:   { type: GraphQLString },
    anio:        { type: GraphQLInt },
    ejemplares:  { type: GraphQLInt },
    disponibles: { type: GraphQLInt, resolve: async (l) => l.ejemplares - await prestados(l.id) },
    vecesPrestado: { type: GraphQLInt, resolve: (l) => Prestamo.count({ where: { libro_id: l.id } }) }
  })
});

const PrestamoType = new GraphQLObjectType({
  name: 'Prestamo',
  fields: () => ({
    id:               { type: GraphQLInt },
    ru:               { type: GraphQLString },
    estudiante:       { type: GraphQLString },
    fecha_prestamo:   { type: GraphQLString },
    fecha_limite:     { type: GraphQLString },
    fecha_devolucion: { type: GraphQLString },
    multa:            { type: GraphQLFloat },
    vencido: {
      type: GraphQLBoolean,
      resolve: (p) => !p.fecha_devolucion && p.fecha_limite < new Date().toISOString().substring(0, 10)
    },
    libro: { type: LibroType, resolve: (p) => Libro.findByPk(p.libro_id) }
  })
});

const RootQuery = new GraphQLObjectType({
  name: 'RootQueryType',
  fields: {
    libros: {
      type: new GraphQLList(LibroType),
      args: { texto: { type: GraphQLString } },
      resolve(parent, args) {
        const where = {};
        if (args.texto) {
          where[Op.or] = [
            { titulo: { [Op.like]: '%' + args.texto + '%' } },
            { autor: { [Op.like]: '%' + args.texto + '%' } }
          ];
        }
        return Libro.findAll({ where, order: [['titulo', 'ASC']] });
      }
    },
    libro: {
      type: LibroType,
      args: { codigo: { type: new GraphQLNonNull(GraphQLString) } },
      async resolve(parent, args) {
        const l = await Libro.findOne({ where: { codigo: args.codigo } });
        if (!l) throw new Error('No existe el libro ' + args.codigo);
        return l;
      }
    },
    prestamosDe: {
      type: new GraphQLList(PrestamoType),
      args: { ru: { type: new GraphQLNonNull(GraphQLString) }, activos: { type: GraphQLBoolean } },
      resolve(parent, args) {
        const where = { ru: args.ru };
        if (args.activos) where.fecha_devolucion = null;
        return Prestamo.findAll({ where, order: [['id', 'ASC']] });
      }
    },
    masPrestados: {
      type: new GraphQLList(LibroType),
      args: { limite: { type: GraphQLInt } },
      async resolve(parent, args) {
        const libros = await Libro.findAll();
        const conteo = await Promise.all(libros.map(l => Prestamo.count({ where: { libro_id: l.id } })));
        return libros
          .map((l, i) => ({ l, n: conteo[i] }))
          .sort((a, b) => b.n - a.n)
          .slice(0, args.limite || 5)
          .map(x => x.l);
      }
    }
  }
});

module.exports = new GraphQLSchema({ query: RootQuery });
