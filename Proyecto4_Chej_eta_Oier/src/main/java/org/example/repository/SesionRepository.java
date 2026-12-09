package org.example.repository;

import org.example.exception.RefugioException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Registro de sesiones en un fichero de texto: una línea por evento, se va añadiendo al final
public class SesionRepository {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final Path fichero;

    public SesionRepository() {
        this(Path.of("datos", "sesiones.log"));
    }

    public SesionRepository(Path fichero) {
        this.fichero = fichero;
    }

    public void registrar(String usuario, String evento) {
        String linea = LocalDateTime.now().format(FORMATO) + " | " + usuario + " | " + evento + System.lineSeparator();
        try {
            Files.createDirectories(fichero.toAbsolutePath().getParent());
            Files.writeString(fichero, linea, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RefugioException("No se pudo escribir en el registro de sesiones.", e);
        }
    }

    public List<String> leerTodas() {
        if (!Files.exists(fichero)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(fichero, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RefugioException("No se pudo leer el registro de sesiones.", e);
        }
    }
}
