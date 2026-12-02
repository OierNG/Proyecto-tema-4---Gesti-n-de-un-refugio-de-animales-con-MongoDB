package org.example.service;

import org.example.dto.EstadisticasAdopciones;
import org.example.dto.EstadisticasRefugio;
import org.example.dto.Total;
import org.example.exception.ValidacionException;
import org.example.model.Adopcion;
import org.example.model.EstadoAdopcion;
import org.example.model.EstadoAnimal;
import org.example.repository.AdopcionRepository;
import org.example.repository.EstadisticasRepository;

import java.time.LocalDate;
import java.util.List;

public class EstadisticasService {

    private final EstadisticasRepository repository;
    private final AdopcionRepository adopcionRepository;

    public EstadisticasService(EstadisticasRepository repository, AdopcionRepository adopcionRepository) {
        this.repository = repository;
        this.adopcionRepository = adopcionRepository;
    }

    // Reutiliza la búsqueda de adopciones filtrando por el adoptante y las fechas de solicitud
    public List<Adopcion> historicoAdoptante(int adoptanteId, LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        return adopcionRepository.buscar(null, List.of(adoptanteId), desde, hasta, null);
    }

    public EstadisticasRefugio refugio(LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        List<Total> porEstado = repository.animalesPorEstado().stream()
                .map(t -> new Total(EstadoAnimal.valueOf(t.nombre()).toString(), t.total()))
                .toList();
        long pendientes = porEstado.stream()
                .filter(t -> !t.nombre().equals(EstadoAnimal.ADOPTADO.toString()))
                .mapToLong(Total::total).sum();

        return new EstadisticasRefugio(desde, hasta,
                repository.contarAnimalesIngresados(desde, hasta),
                repository.contarAdopcionesRealizadas(desde, hasta),
                repository.especiesIngresadas(desde, hasta),
                pendientes,
                porEstado);
    }

    public EstadisticasAdopciones adopciones(LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        long pendientes = 0, aprobadas = 0, rechazadas = 0;
        for (Total t : repository.solicitudesPorEstado(desde, hasta)) {
            switch (EstadoAdopcion.valueOf(t.nombre())) {
                case PENDIENTE -> pendientes = t.total();
                case APROBADA -> aprobadas = t.total();
                case RECHAZADA -> rechazadas = t.total();
            }
        }
        long resueltas = aprobadas + rechazadas;
        return new EstadisticasAdopciones(desde, hasta,
                pendientes + resueltas, pendientes, aprobadas, rechazadas,
                porcentaje(aprobadas, resueltas),
                porcentaje(rechazadas, resueltas),
                repository.diasMedioHastaAdopcion(desde, hasta));
    }

    private static double porcentaje(long parte, long total) {
        return total == 0 ? 0 : Math.round(parte * 1000.0 / total) / 10.0;
    }

    private static void validarPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ValidacionException("La fecha inicial no puede ser posterior a la final.");
        }
    }
}
