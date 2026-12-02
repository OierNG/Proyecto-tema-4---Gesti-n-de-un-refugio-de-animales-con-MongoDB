package org.example.dto;

import java.time.LocalDate;

// Los porcentajes se calculan sobre las solicitudes ya resueltas (aprobadas + rechazadas)
public record EstadisticasAdopciones(
        LocalDate desde,
        LocalDate hasta,
        long solicitudes,
        long pendientes,
        long aprobadas,
        long rechazadas,
        double porcentajeAprobadas,
        double porcentajeRechazadas,
        Double diasMedioHastaAdopcion) {
}
