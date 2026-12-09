package org.example.service;

import org.example.exception.IntegridadException;
import org.example.exception.ValidacionException;
import org.example.model.Animal;
import org.example.model.EstadoAnimal;
import org.example.model.RegistroMedico;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimalServiceTest extends MongoTestBase {

    @Test
    void altaAsignaIdsConsecutivos() {
        assertEquals(1, crearAnimal("Luna").getId());
        assertEquals(2, crearAnimal("Max").getId());
    }

    @Test
    void altaConDatosNoValidosLanzaExcepcion() {
        Animal sinNombre = new Animal(" ", "Perro", "Labrador", 3, "Macho", "", LocalDate.now(), EstadoAnimal.DISPONIBLE);
        Animal edadNoValida = new Animal("Luna", "Perro", "Labrador", 50, "Macho", "", LocalDate.now(), EstadoAnimal.DISPONIBLE);

        assertThrows(ValidacionException.class, () -> animalService.alta(sinNombre));
        assertThrows(ValidacionException.class, () -> animalService.alta(edadNoValida));
        assertTrue(animalService.listarTodos().isEmpty());
    }

    @Test
    void registroMedicoSeGuardaEnElArrayEmbebido() {
        Animal animal = crearAnimal("Luna");
        animalService.anadirRegistroMedico(animal.getId(),
                new RegistroMedico(LocalDate.of(2026, 2, 1), "Vacuna", "Rabia", "Ane"));
        animalService.anadirRegistroMedico(animal.getId(),
                new RegistroMedico(LocalDate.of(2026, 3, 1), "Revisión", "Todo bien", "Ane"));

        List<RegistroMedico> historial = animalService.buscarPorId(animal.getId()).getHistorialMedico();
        assertEquals(2, historial.size());
        assertEquals("Vacuna", historial.get(0).getTipo());
    }

    @Test
    void bajaLogicaOcultaElAnimalPeroNoLoBorra() {
        Animal animal = crearAnimal("Luna");
        animalService.baja(animal.getId(), false);

        assertTrue(animalService.listarTodos().isEmpty());
        assertEquals(1, documentosEn("animales"));
    }

    @Test
    void bajaDefinitivaNoSePermiteSiTieneAdopciones() {
        Animal animal = crearAnimal("Luna");
        adopcionService.registrarSolicitud(animal.getId(), crearAdoptante("12345678Z", "Jon").getId(), "");

        assertThrows(IntegridadException.class, () -> animalService.baja(animal.getId(), true));
        assertEquals(1, animalService.listarTodos().size());
    }

    @Test
    void bajaDefinitivaBorraElAnimalSinAdopciones() {
        Animal animal = crearAnimal("Luna");
        animalService.baja(animal.getId(), true);

        assertEquals(0, documentosEn("animales"));
    }

    @Test
    void buscarCombinaCriteriosSinDistinguirMayusculas() {
        crearAnimal("Luna", "Perro", 3, LocalDate.of(2026, 1, 1), EstadoAnimal.DISPONIBLE);
        crearAnimal("Max", "perro", 8, LocalDate.of(2026, 1, 1), EstadoAnimal.DISPONIBLE);
        crearAnimal("Michi", "Gato", 2, LocalDate.of(2026, 1, 1), EstadoAnimal.DISPONIBLE);

        List<Animal> perros = animalService.buscar(null, "PERRO", null, null, null, null);
        List<Animal> perrosJovenes = animalService.buscar(null, "perro", null, null, 5, EstadoAnimal.DISPONIBLE);

        assertEquals(2, perros.size());
        assertEquals(1, perrosJovenes.size());
        assertEquals("Luna", perrosJovenes.get(0).getNombre());
    }

    @Test
    void buscarConEdadMinimaMayorQueMaximaLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> animalService.buscar(null, null, null, 8, 2, null));
    }

    @Test
    void buscarNoDevuelveAnimalesEliminados() {
        Animal animal = crearAnimal("Luna");
        animalService.baja(animal.getId(), false);

        assertFalse(animalService.buscar("Luna", null, null, null, null, null).stream()
                .anyMatch(a -> a.getId() == animal.getId()));
    }
}
