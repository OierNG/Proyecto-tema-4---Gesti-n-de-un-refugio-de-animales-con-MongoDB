package org.example.repository;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.model.Adoptante;
import org.example.model.Preferencias;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.ne;

public class AdoptanteRepository extends RepositorioBase<Adoptante> {

    public AdoptanteRepository() {
        super("adoptantes");
    }

    @Override
    public void guardar(Adoptante adoptante) {
        adoptante.setId(siguienteId());
        super.guardar(adoptante);
    }

    // Se excluye el propio adoptante para poder modificarlo sin cambiar el DNI
    public boolean existeDni(String dni, int idExcluido) {
        return contar(and(eq("dni", dni), ne("_id", idExcluido))) > 0;
    }

    // El DNI se busca exacto para aprovechar su índice único; las preferencias son campos del documento embebido
    public List<Adoptante> buscar(String nombre, String apellidos, String dni, String especiePreferida,
                                  String sexoPreferido) {
        List<Bson> filtros = new ArrayList<>();
        contiene(filtros, "nombre", nombre);
        contiene(filtros, "apellidos", apellidos);
        igual(filtros, "dni", dni);
        contiene(filtros, "preferencias.especie", especiePreferida);
        igual(filtros, "preferencias.sexo", sexoPreferido);
        return buscar(filtros);
    }

    @Override
    protected Document aDocumento(Adoptante adoptante) {
        Preferencias p = adoptante.getPreferencias();
        return new Document("_id", adoptante.getId())
                .append("dni", adoptante.getDni())
                .append("nombre", adoptante.getNombre())
                .append("apellidos", adoptante.getApellidos())
                .append("telefono", adoptante.getTelefono())
                .append("direccion", adoptante.getDireccion())
                .append("email", adoptante.getEmail())
                .append("fechaRegistro", aDate(adoptante.getFechaRegistro()))
                .append("preferencias", new Document("especie", p.getEspecie())
                        .append("sexo", p.getSexo())
                        .append("edadMaxima", p.getEdadMaxima()))
                .append("eliminado", adoptante.isEliminado());
    }

    @Override
    protected Adoptante aEntidad(Document documento) {
        Document p = documento.get("preferencias", new Document());
        Adoptante adoptante = new Adoptante(
                documento.getString("dni"),
                documento.getString("nombre"),
                documento.getString("apellidos"),
                documento.getString("telefono"),
                documento.getString("direccion"),
                documento.getString("email"),
                aLocalDate(documento.getDate("fechaRegistro")),
                new Preferencias(p.getString("especie"), p.getString("sexo"), p.getInteger("edadMaxima", 0)));
        adoptante.setId(documento.getInteger("_id"));
        adoptante.setEliminado(documento.getBoolean("eliminado", false));
        return adoptante;
    }
}
