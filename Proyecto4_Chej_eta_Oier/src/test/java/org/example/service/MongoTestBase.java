package org.example.service;

import org.bson.Document;
import org.example.model.Adoptante;
import org.example.model.Animal;
import org.example.model.EstadoAnimal;
import org.example.model.Preferencias;
import org.example.repository.AdopcionRepository;
import org.example.repository.AdoptanteRepository;
import org.example.repository.AnimalRepository;
import org.example.util.MongoUtil;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;

// Base de los tests que usan MongoDB: trabajan sobre la base de datos refugio_test, que se vacía antes de cada test
public abstract class MongoTestBase {

    // Se fija antes de que se cargue MongoUtil, también al ejecutar los tests desde IntelliJ
    static {
        System.setProperty("refugio.bd", "refugio_test");
    }

    protected AnimalRepository animalRepository;
    protected AdoptanteRepository adoptanteRepository;
    protected AdopcionRepository adopcionRepository;

    protected AnimalService animalService;
    protected AdoptanteService adoptanteService;
    protected AdopcionService adopcionService;

    // Si MongoDB no está arrancado, los tests se omiten en vez de fallar
    @BeforeAll
    static void comprobarMongo() {
        boolean conectado;
        try {
            MongoUtil.getBaseDatos().runCommand(new Document("ping", 1));
            conectado = true;
        } catch (Exception e) {
            conectado = false;
        }
        Assumptions.assumeTrue(conectado, "MongoDB no está arrancado: se omiten los tests de base de datos.");
    }

    @BeforeEach
    void prepararBaseDatos() {
        MongoUtil.getBaseDatos().drop();
        MongoUtil.inicializar();

        animalRepository = new AnimalRepository();
        adoptanteRepository = new AdoptanteRepository();
        adopcionRepository = new AdopcionRepository();
        animalService = new AnimalService(animalRepository, adopcionRepository);
        adoptanteService = new AdoptanteService(adoptanteRepository, adopcionRepository);
        adopcionService = new AdopcionService(adopcionRepository, animalRepository, adoptanteRepository);
    }

    // Cuenta todos los documentos de la colección, también los marcados como eliminados
    protected long documentosEn(String coleccion) {
        return MongoUtil.getBaseDatos().getCollection(coleccion).countDocuments();
    }

    protected Animal crearAnimal(String nombre, String especie, int edad, LocalDate fechaIngreso, EstadoAnimal estado) {
        Animal animal = new Animal(nombre, especie, "Mestizo", edad, "Macho", "Descripción", fechaIngreso, estado);
        animalService.alta(animal);
        return animal;
    }

    protected Animal crearAnimal(String nombre) {
        return crearAnimal(nombre, "Perro", 3, LocalDate.of(2026, 1, 1), EstadoAnimal.DISPONIBLE);
    }

    protected Adoptante crearAdoptante(String dni, String nombre) {
        Adoptante adoptante = new Adoptante(dni, nombre, "Apellido Apellido", "600000000", "Calle 1",
                "correo@email.com", LocalDate.of(2026, 1, 1), new Preferencias("Perro", "Macho", 5));
        adoptanteService.alta(adoptante);
        return adoptante;
    }
}
