package org.example.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.dto.MetadatosBD;
import org.example.dto.MetadatosColeccion;
import org.example.dto.MetadatosIndice;
import org.example.exception.RefugioException;
import org.example.util.MongoUtil;

import java.util.ArrayList;
import java.util.List;

// Lee la información de la propia base de datos: colecciones, número de documentos e índices
public class MetadatosRepository {

    public MetadatosBD obtener() {
        try {
            MongoDatabase bd = MongoUtil.getBaseDatos();
            List<MetadatosColeccion> colecciones = new ArrayList<>();
            for (String nombre : bd.listCollectionNames()) {
                colecciones.add(new MetadatosColeccion(nombre,
                        bd.getCollection(nombre).countDocuments(),
                        indices(bd, nombre)));
            }
            colecciones.sort((a, b) -> a.nombre().compareTo(b.nombre()));
            return new MetadatosBD(bd.getName(), colecciones);
        } catch (MongoException e) {
            throw new RefugioException("Error al leer los metadatos. Comprueba que MongoDB está arrancado.", e);
        }
    }

    // Cada índice es un documento como { name: "dni_1", key: { dni: 1 }, unique: true }
    private List<MetadatosIndice> indices(MongoDatabase bd, String coleccion) {
        List<MetadatosIndice> indices = new ArrayList<>();
        for (Document indice : bd.getCollection(coleccion).listIndexes()) {
            Document clave = indice.get("key", Document.class);
            List<String> tipos = new ArrayList<>();
            clave.values().forEach(valor -> tipos.add(tipo(valor)));
            indices.add(new MetadatosIndice(
                    indice.getString("name"),
                    String.join(", ", clave.keySet()),
                    String.join(", ", tipos),
                    indice.getBoolean("unique", false)));
        }
        return indices;
    }

    // 1 = ascendente, -1 = descendente; el resto ("text", "2dsphere", "hashed"...) se muestra tal cual
    private String tipo(Object valor) {
        if (valor instanceof Number numero) {
            return numero.intValue() == 1 ? "ascendente" : "descendente";
        }
        return String.valueOf(valor);
    }
}
