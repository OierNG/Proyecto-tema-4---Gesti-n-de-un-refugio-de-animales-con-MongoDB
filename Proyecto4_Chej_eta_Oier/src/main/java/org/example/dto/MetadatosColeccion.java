package org.example.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

// En XML cada índice sale como <indice> dentro de <indices>
public record MetadatosColeccion(
        String nombre,
        long documentos,
        @JacksonXmlElementWrapper(localName = "indices") @JacksonXmlProperty(localName = "indice")
        List<MetadatosIndice> indices) {

    @Override
    public String toString() {
        return String.format("%s -> %d documento(s), %d índice(s)", nombre, documentos, indices.size());
    }
}
