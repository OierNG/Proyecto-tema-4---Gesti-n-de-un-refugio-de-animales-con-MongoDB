package org.example.service;

import org.example.exception.IntegridadException;
import org.example.exception.ValidacionException;
import org.example.model.Adoptante;
import org.example.model.Preferencias;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdoptanteServiceTest extends MongoTestBase {

    private Adoptante adoptante(String dni) {
        return new Adoptante(dni, "Jon", "Agirre", "600111222", "Calle 1", "jon@email.com",
                LocalDate.now(), new Preferencias("Gato", "Hembra", 4));
    }

    @Test
    void dniNoValidoLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> adoptanteService.alta(adoptante("1234")));
        assertThrows(ValidacionException.class, () -> adoptanteService.alta(adoptante("ABCDEFGHI")));
    }

    @Test
    void dniSeGuardaEnMayusculas() {
        Adoptante adoptante = adoptante("x1234567l");
        adoptanteService.alta(adoptante);

        assertEquals("X1234567L", adoptanteService.buscarPorId(adoptante.getId()).getDni());
    }

    @Test
    void noSePuedenRepetirDni() {
        adoptanteService.alta(adoptante("12345678Z"));

        assertThrows(ValidacionException.class, () -> adoptanteService.alta(adoptante("12345678z")));
        assertEquals(1, adoptanteService.listarTodos().size());
    }

    @Test
    void bajaDefinitivaNoSePermiteSiTieneSolicitudes() {
        Adoptante adoptante = crearAdoptante("12345678Z", "Jon");
        adopcionService.registrarSolicitud(crearAnimal("Luna").getId(), adoptante.getId(), "");

        assertThrows(IntegridadException.class, () -> adoptanteService.baja(adoptante.getId(), true));
    }

    @Test
    void buscarPorDniYPorPreferencias() {
        adoptanteService.alta(adoptante("12345678Z"));
        Adoptante otro = new Adoptante("87654321X", "Maite", "Gómez", "611333444", "Calle 2", "maite@email.com",
                LocalDate.now(), new Preferencias("Perro", "Macho", 6));
        adoptanteService.alta(otro);

        List<Adoptante> porDni = adoptanteService.buscar(null, null, "87654321x", null, null);
        List<Adoptante> quierenGato = adoptanteService.buscar(null, null, null, "gato", null);

        assertEquals(1, porDni.size());
        assertEquals("Maite", porDni.get(0).getNombre());
        assertEquals(1, quierenGato.size());
        assertEquals("Jon", quierenGato.get(0).getNombre());
    }
}
