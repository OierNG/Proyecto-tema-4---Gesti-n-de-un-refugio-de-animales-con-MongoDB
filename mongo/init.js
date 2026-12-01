// Crea la base de datos "refugio" con sus colecciones, índices y datos iniciales.
// Se ejecuta solo al arrancar el contenedor por primera vez (docker-entrypoint-initdb.d)
// o a mano con mongosh (ver README). Si las colecciones ya existen, las borra y las vuelve a cargar.
const fs = require('fs');
const carpeta = typeof __dirname !== 'undefined' ? __dirname : '.';

db = db.getSiblingDB('refugio');

// relaxed: false para que los números enteros se guarden como int (Java los lee con getInteger)
function cargar(coleccion) {
    const datos = EJSON.parse(fs.readFileSync(carpeta + '/' + coleccion + '.json', 'utf8'), { relaxed: false });
    db.getCollection(coleccion).drop();
    db.getCollection(coleccion).insertMany(datos);
    print(coleccion + ': ' + datos.length + ' documentos');
}

cargar('refugio');
cargar('animales');
cargar('adoptantes');
cargar('adopciones');

db.adoptantes.createIndex({ dni: 1 }, { unique: true });
db.adopciones.createIndex({ animalId: 1 });
db.adopciones.createIndex({ adoptanteId: 1 });

// Índices para las búsquedas
db.animales.createIndex({ estado: 1 });
db.animales.createIndex({ edad: 1 });
db.adopciones.createIndex({ estado: 1 });
db.adopciones.createIndex({ fechaSolicitud: 1 });

// Contadores de los ids autoincrementales (RepositorioBase.siguienteId)
db.contadores.drop();
db.contadores.insertMany([
    { _id: 'animales', valor: NumberInt(db.animales.countDocuments()) },
    { _id: 'adoptantes', valor: NumberInt(db.adoptantes.countDocuments()) },
    { _id: 'adopciones', valor: NumberInt(db.adopciones.countDocuments()) }
]);
