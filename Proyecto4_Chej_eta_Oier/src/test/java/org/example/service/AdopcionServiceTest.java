package org.example.service;

import org.example.exception.EntidadNoEncontradaException;
import org.example.exception.ValidacionException;
import org.example.model.Adopcion;
import org.example.model.Animal;
import org.example.model.EstadoAdopcion;
import org.example.model.EstadoAnimal;
import org.example.model.Seguimiento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Comprueba que cada paso de la adopción mantiene coherente el estado del animal
class AdopcionServiceTest extends MongoTestBase {

    private Animal luna;
    private int jon;

    @BeforeEach
    void crearDatos() {
        luna = crearAnimal("Luna");
        jon = crearAdoptante("12345678Z", "Jon").getId();
    }

    private EstadoAnimal estadoDeLuna() {
        return animalService.buscarPorId(luna.getId()).getEstado();
    }

    @Test
    void registrarSolicitudReservaElAnimal() {
        Adopcion adopcion = adopcionService.registrarSolicitud(luna.getId(), jon, "Primera visita");

        assertEquals(EstadoAdopcion.PENDIENTE, adopcionService.buscarPorId(adopcion.getId()).getEstado());
        assertEquals(EstadoAnimal.RESERVADO, estadoDeLuna());
    }

    @Test
    void noSePuedeSolicitarUnAnimalNoDisponible() {
        adopcionService.registrarSolicitud(luna.getId(), jon, "");
        int maite = crearAdoptante("87654321X", "Maite").getId();

        assertThrows(ValidacionException.class, () -> adopcionService.registrarSolicitud(luna.getId(), maite, ""));
    }

    @Test
    void referenciasInexistentesLanzanExcepcion() {
        assertThrows(EntidadNoEncontradaException.class, () -> adopcionService.registrarSolicitud(99, jon, ""));
        assertThrows(EntidadNoEncontradaException.class, () -> adopcionService.registrarSolicitud(luna.getId(), 99, ""));
    }

    @Test
    void aprobarMarcaElAnimalComoAdoptado() {
        Adopcion adopcion = adopcionService.registrarSolicitud(luna.getId(), jon, "");
        adopcionService.resolver(adopcion.getId(), EstadoAdopcion.APROBADA);

        assertEquals(EstadoAnimal.ADOPTADO, estadoDeLuna());
        assertNotNull(adopcionService.buscarPorId(adopcion.getId()).getFechaResolucion());
    }

    @Test
    void rechazarDejaElAnimalDisponible() {
        Adopcion adopcion = adopcionService.registrarSolicitud(luna.getId(), jon, "");
        adopcionService.resolver(adopcion.getId(), EstadoAdopcion.RECHAZADA);

        assertEquals(EstadoAnimal.DISPONIBLE, estadoDeLuna());
    }

    @Test
    void noSePuedeResolverDosVeces() {
        Adopcion adopcion = adopcionService.registrarSolicitud(luna.getId(), jon, "");
        adopcionService.resolver(adopcion.getId(), EstadoAdopcion.APROBADA);

        assertThrows(ValidacionException.class,
                () -> adopcionService.resolver(adopcion.getId(), EstadoAdopcion.RECHAZADA));
    }

    @Test
    void seguimientoSoloEnAdopcionesAprobadas() {
        Adopcion adopcion = adopcionService.registrarSolicitud(luna.getId(), jon, "");
        Seguimiento visita = new Seguimiento(LocalDate.now(), "Visita al mes");

        assertThrows(ValidacionException.class, () -> adopcionService.anadirSeguimiento(adopcion.getId(), visita));

        adopcionService.resolver(adopcion.getId(), EstadoAdopcion.APROBADA);
        adopcionService.anadirSeguimiento(adopcion.getId(), visita);
        assertEquals(1, adopcionService.buscarPorId(adopcion.getId()).getSeguimiento().size());
    }

    @Test
    void bajaDeSolicitudPendienteLiberaElAnimal() {
        Adopcion adopcion = adopcionService.registrarSolicitud(luna.getId(), jon, "");
        adopcionService.baja(adopcion.getId(), true);

        assertEquals(EstadoAnimal.DISPONIBLE, estadoDeLuna());
        assertEquals(0, documentosEn("adopciones"));
    }

    @Test
    void buscarPorNombreDelAnimalYDniDelAdoptante() {
        adopcionService.registrarSolicitud(luna.getId(), jon, "");
        Animal max = crearAnimal("Max");
        int maite = crearAdoptante("87654321X", "Maite").getId();
        adopcionService.registrarSolicitud(max.getId(), maite, "");

        List<Adopcion> deLuna = adopcionService.buscar("luna", null, null, null, null);
        List<Adopcion> deMaite = adopcionService.buscar(null, "87654321x", null, null, EstadoAdopcion.PENDIENTE);

        assertEquals(1, deLuna.size());
        assertEquals(luna.getId(), deLuna.get(0).getAnimalId());
        assertEquals(1, deMaite.size());
        assertEquals(max.getId(), deMaite.get(0).getAnimalId());
    }
}
