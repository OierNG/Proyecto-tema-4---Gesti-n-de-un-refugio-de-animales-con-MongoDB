package org.example.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.dto.Total;
import org.example.exception.RefugioException;
import org.example.util.MongoUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Filters.lte;
import static com.mongodb.client.model.Filters.ne;

// Consultas de estadísticas con el framework de agregación de MongoDB ($match, $group, $lookup...)
public class EstadisticasRepository {

    public long contarAnimalesIngresados(LocalDate desde, LocalDate hasta) {
        return consultar(bd -> bd.getCollection("animales").countDocuments(enPeriodo("fechaIngreso", desde, hasta)));
    }

    public long contarAdopcionesRealizadas(LocalDate desde, LocalDate hasta) {
        return consultar(bd -> bd.getCollection("adopciones").countDocuments(
                and(eq("estado", "APROBADA"), enPeriodo("fechaResolucion", desde, hasta))));
    }

    // $toLower para que "Perro" y "perro" cuenten como la misma especie
    public List<Total> especiesIngresadas(LocalDate desde, LocalDate hasta) {
        return agrupar("animales", enPeriodo("fechaIngreso", desde, hasta), new Document("$toLower", "$especie"));
    }

    // Situación actual, sin periodo
    public List<Total> animalesPorEstado() {
        return agrupar("animales", ne("eliminado", true), "$estado");
    }

    public List<Total> solicitudesPorEstado(LocalDate desde, LocalDate hasta) {
        return agrupar("adopciones", enPeriodo("fechaSolicitud", desde, hasta), "$estado");
    }

    // $lookup trae el animal referenciado para restar su fecha de ingreso a la fecha en que se aprobó la adopción
    public Double diasMedioHastaAdopcion(LocalDate desde, LocalDate hasta) {
        List<Bson> pipeline = List.of(
                Aggregates.match(and(eq("estado", "APROBADA"), enPeriodo("fechaResolucion", desde, hasta))),
                Aggregates.lookup("animales", "animalId", "_id", "animal"),
                Aggregates.unwind("$animal"),
                Aggregates.project(new Document("dias", new Document("$dateDiff",
                        new Document("startDate", "$animal.fechaIngreso")
                                .append("endDate", "$fechaResolucion")
                                .append("unit", "day")))),
                Aggregates.group(null, Accumulators.avg("media", "$dias")));
        Document resultado = consultar(bd -> bd.getCollection("adopciones").aggregate(pipeline).first());
        return resultado == null ? null : resultado.getDouble("media");
    }

    private List<Total> agrupar(String coleccion, Bson filtro, Object campo) {
        List<Bson> pipeline = List.of(
                Aggregates.match(filtro),
                Aggregates.group(campo, Accumulators.sum("total", 1)),
                Aggregates.sort(Sorts.orderBy(Sorts.descending("total"), Sorts.ascending("_id"))));
        return consultar(bd -> {
            List<Total> totales = new ArrayList<>();
            bd.getCollection(coleccion).aggregate(pipeline).forEach(documento -> totales.add(
                    new Total(String.valueOf(documento.get("_id")), documento.get("total", Number.class).longValue())));
            return totales;
        });
    }

    // Documentos no eliminados con la fecha dentro del periodo (null = sin límite)
    private static Bson enPeriodo(String campo, LocalDate desde, LocalDate hasta) {
        List<Bson> filtros = new ArrayList<>();
        filtros.add(ne("eliminado", true));
        if (desde != null) filtros.add(gte(campo, RepositorioBase.aDate(desde)));
        if (hasta != null) filtros.add(lte(campo, RepositorioBase.aDate(hasta)));
        return and(filtros);
    }

    private static <R> R consultar(Function<MongoDatabase, R> consulta) {
        try {
            return consulta.apply(MongoUtil.getBaseDatos());
        } catch (MongoException e) {
            throw new RefugioException("Error al calcular las estadísticas. Comprueba que MongoDB está arrancado.", e);
        }
    }
}
