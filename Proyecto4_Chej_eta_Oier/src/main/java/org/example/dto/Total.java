package org.example.dto;

// Un grupo y cuántos documentos tiene (por ejemplo, especie "perro" -> 3)
public record Total(String nombre, long total) {

    @Override
    public String toString() {
        return nombre + ": " + total;
    }
}
