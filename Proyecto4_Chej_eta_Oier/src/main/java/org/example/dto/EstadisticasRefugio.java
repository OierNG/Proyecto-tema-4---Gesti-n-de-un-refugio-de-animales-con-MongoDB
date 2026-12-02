package org.example.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.time.LocalDate;
import java.util.List;

public record EstadisticasRefugio(
        LocalDate desde,
        LocalDate hasta,
        long animalesAcogidos,
        long adopcionesRealizadas,
        @JacksonXmlElementWrapper(localName = "especies") @JacksonXmlProperty(localName = "especie")
        List<Total> especies,
        long animalesPendientes,
        @JacksonXmlElementWrapper(localName = "animalesPorEstado") @JacksonXmlProperty(localName = "estado")
        List<Total> animalesPorEstado) {
}
