package org.example.service;

import org.example.exception.RefugioException;
import org.example.exception.ValidacionException;
import org.example.model.Usuario;
import org.example.repository.SesionRepository;
import org.example.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// No necesita MongoDB: los ficheros de usuarios y sesiones se crean en una carpeta temporal
class UsuarioServiceTest {

    @TempDir
    Path carpeta;

    private Path ficheroUsuarios;
    private UsuarioService service;

    @BeforeEach
    void crearServicio() {
        ficheroUsuarios = carpeta.resolve("usuarios.dat");
        service = new UsuarioService(new UsuarioRepository(ficheroUsuarios),
                new SesionRepository(carpeta.resolve("sesiones.log")));
    }

    @Test
    void sinUsuariosAlEmpezar() {
        assertFalse(service.hayUsuarios());
    }

    @Test
    void loginCorrectoEIncorrecto() {
        service.crear("admin", "secreto1".toCharArray());

        assertTrue(service.iniciarSesion("admin", "secreto1".toCharArray()).isPresent());
        assertTrue(service.iniciarSesion("ADMIN", "secreto1".toCharArray()).isPresent());
        assertFalse(service.iniciarSesion("admin", "otra".toCharArray()).isPresent());
        assertFalse(service.iniciarSesion("nadie", "secreto1".toCharArray()).isPresent());
    }

    @Test
    void laContrasenaNoSeGuardaEnElFichero() throws IOException {
        service.crear("admin", "secreto1".toCharArray());
        String contenido = new String(Files.readAllBytes(ficheroUsuarios), StandardCharsets.ISO_8859_1);

        assertTrue(contenido.contains("admin"));
        assertFalse(contenido.contains("secreto1"));
    }

    @Test
    void mismaContrasenaDistintoHashGraciasAlSalt() {
        service.crear("admin", "secreto1".toCharArray());
        service.crear("oier", "secreto1".toCharArray());
        List<Usuario> usuarios = service.listar();

        assertFalse(Arrays.equals(usuarios.get(0).getHash(), usuarios.get(1).getHash()));
    }

    @Test
    void validacionesAlCrear() {
        service.crear("admin", "secreto1".toCharArray());

        assertThrows(ValidacionException.class, () -> service.crear("ab", "secreto1".toCharArray()));
        assertThrows(ValidacionException.class, () -> service.crear("pepe", "123".toCharArray()));
        assertThrows(ValidacionException.class, () -> service.crear("Admin", "secreto1".toCharArray()));
    }

    @Test
    void cambiarContrasena() {
        service.crear("admin", "secreto1".toCharArray());

        assertThrows(ValidacionException.class,
                () -> service.cambiarContrasena("admin", "mala".toCharArray(), "nueva123".toCharArray()));
        service.cambiarContrasena("admin", "secreto1".toCharArray(), "nueva123".toCharArray());

        assertFalse(service.iniciarSesion("admin", "secreto1".toCharArray()).isPresent());
        assertTrue(service.iniciarSesion("admin", "nueva123".toCharArray()).isPresent());
    }

    @Test
    void seRegistranLasSesiones() {
        service.crear("admin", "secreto1".toCharArray());
        service.iniciarSesion("admin", "mala".toCharArray());
        service.iniciarSesion("admin", "secreto1".toCharArray());
        service.cerrarSesion("admin");

        List<String> registro = service.registroSesiones();
        assertEquals(3, registro.size());
        assertTrue(registro.get(0).endsWith("admin | INTENTO FALLIDO"));
        assertTrue(registro.get(1).endsWith("admin | INICIO DE SESIÓN"));
        assertTrue(registro.get(2).endsWith("admin | CIERRE DE SESIÓN"));
    }

    @Test
    void ficheroDanadoLanzaExcepcion() throws IOException {
        Files.write(ficheroUsuarios, new byte[]{0, 0, 0, 5, 1});

        assertThrows(RefugioException.class, () -> service.hayUsuarios());
    }
}
