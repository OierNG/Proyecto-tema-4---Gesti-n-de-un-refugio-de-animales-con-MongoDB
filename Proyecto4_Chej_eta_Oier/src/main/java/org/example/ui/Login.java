package org.example.ui;

import org.example.exception.ValidacionException;
import org.example.model.Usuario;
import org.example.service.UsuarioService;
import org.example.util.Consola;

import java.util.Optional;

// Pantalla de acceso: se muestra antes del menú principal
public class Login {

    private static final int INTENTOS = 3;

    private final UsuarioService service;

    public Login(UsuarioService service) {
        this.service = service;
    }

    // Devuelve el nombre del usuario que ha entrado, o null si falla todos los intentos
    public String iniciar() {
        if (!service.hayUsuarios()) {
            crearPrimerUsuario();
        }
        System.out.println("\n========== INICIO DE SESIÓN ==========");
        for (int intento = 1; intento <= INTENTOS; intento++) {
            String nombre = Consola.leerTexto("Usuario: ", 20);
            Optional<Usuario> usuario = service.iniciarSesion(nombre, Consola.leerContrasena("Contraseña: "));
            if (usuario.isPresent()) {
                System.out.println("  ✓ Bienvenido, " + usuario.get().getNombre() + ".");
                return usuario.get().getNombre();
            }
            System.out.println("  ✗ Usuario o contraseña incorrectos. Intentos restantes: " + (INTENTOS - intento));
        }
        return null;
    }

    // Primer arranque: no hay contraseñas escritas en el código, se crea el administrador
    private void crearPrimerUsuario() {
        System.out.println("\nNo hay ningún usuario registrado. Crea el usuario administrador.");
        while (true) {
            try {
                String nombre = Consola.leerTexto("Usuario: ", 20);
                service.crear(nombre, Consola.leerNuevaContrasena());
                System.out.println("  ✓ Usuario " + nombre + " creado.");
                return;
            } catch (ValidacionException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }
    }
}
