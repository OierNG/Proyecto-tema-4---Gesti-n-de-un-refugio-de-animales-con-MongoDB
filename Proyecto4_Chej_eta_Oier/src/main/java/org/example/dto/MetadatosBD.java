package org.example.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

public record MetadatosBD(
        String nombre,
        @JacksonXmlElementWrapper(localName = "colecciones") @JacksonXmlProperty(localName = "coleccion")
        List<MetadatosColeccion> colecciones) {
}
