package org.example.service;

import org.example.dto.EstadisticasAdopciones;
import org.example.dto.EstadisticasRefugio;
import org.example.exception.ValidacionException;
import org.example.model.EstadoAdopcion;
import org.example.model.EstadoAnimal;
import org.example.repository.EstadisticasRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstadisticasServiceTest extends MongoTestBase {

    private static final LocalDate HOY = LocalDate.now();

    private EstadisticasService estadisticasService;

    @BeforeEach
    void crearServicio() {
        estadisticasService = new EstadisticasService(new EstadisticasRepository(), adopcionRepository);
    }

    // 3 solicitudes: una aprobada (el animal ingresó hace 10 días), una rechazada y una pendiente
    private void crearAdopciones() {
        int jon = crearAdoptante("12345678Z", "Jon").getId();
        int perro = crearAnimal("Luna", "Perro", 3, HOY.minusDays(10), EstadoAnimal.DISPONIBLE).getId();
        int gato = crearAnimal("Michi", "Gato", 2, HOY.minusDays(5), EstadoAnimal.DISPONIBLE).getId();
        int otroPerro = crearAnimal("Max", "perro", 5, HOY.minusDays(1), EstadoAnimal.DISPONIBLE).getId();

        adopcionService.resolver(adopcionService.registrarSolicitud(perro, jon, "").getId(), EstadoAdopcion.APROBADA);
        adopcionService.resolver(adopcionService.registrarSolicitud(gato, jon, "").getId(), EstadoAdopcion.RECHAZADA);
        adopcionService.registrarSolicitud(otroPerro, jon, "");
    }

    @Test
    void estadisticasDeAdopciones() {
        crearAdopciones();
        EstadisticasAdopciones e = estadisticasService.adopciones(null, null);

        assertEquals(3, e.solicitudes());
        assertEquals(1, e.pendientes());
        assertEquals(50.0, e.porcentajeAprobadas());
        assertEquals(50.0, e.porcentajeRechazadas());
        assertEquals(10.0, e.diasMedioHastaAdopcion());
    }

    @Test
    void sinAdopcionesNoHayTiempoMedioNiDivisionEntreCero() {
        EstadisticasAdopciones e = estadisticasService.adopciones(null, null);

        assertEquals(0, e.solicitudes());
        assertEquals(0.0, e.porcentajeAprobadas());
        assertNull(e.diasMedioHastaAdopcion());
    }

    @Test
    void estadisticasDelRefugio() {
        crearAdopciones();
        EstadisticasRefugio e = estadisticasService.refugio(null, null);

        assertEquals(3, e.animalesAcogidos());
        assertEquals(1, e.adopcionesRealizadas());
        assertEquals(2, e.animalesPendientes());
        // "Perro" y "perro" cuentan como la misma especie y es la más habitual
        assertEquals("perro", e.especies().get(0).nombre());
        assertEquals(2, e.especies().get(0).total());
    }

    @Test
    void elPeriodoFiltraPorFecha() {
        crearAdopciones();
        EstadisticasRefugio e = estadisticasService.refugio(HOY.minusDays(6), HOY);

        assertEquals(2, e.animalesAcogidos());
    }

    @Test
    void historicoDeUnAdoptante() {
        crearAdopciones();
        int jon = adoptanteService.buscar(null, null, "12345678Z", null, null).get(0).getId();

        assertEquals(3, estadisticasService.historicoAdoptante(jon, null, null).size());
        assertEquals(0, estadisticasService.historicoAdoptante(jon, HOY.plusDays(1), null).size());
    }

    @Test
    void periodoAlRevesLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> estadisticasService.refugio(HOY, HOY.minusDays(1)));
        assertThrows(ValidacionException.class, () -> estadisticasService.adopciones(HOY, HOY.minusDays(1)));
    }
}
