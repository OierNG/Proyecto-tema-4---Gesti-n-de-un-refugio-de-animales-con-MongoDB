package org.example.dto;

public record MetadatosIndice(String nombre, String campos, String tipo, boolean unico) {

    @Override
    public String toString() {
        return String.format("%s -> campos: %s | tipo: %s%s", nombre, campos, tipo, unico ? " | único" : "");
    }
}
