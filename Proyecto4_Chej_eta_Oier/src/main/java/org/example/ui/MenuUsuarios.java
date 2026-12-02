package org.example.ui;

import org.example.service.UsuarioService;
import org.example.util.Consola;

public class MenuUsuarios extends MenuBase {

    private final UsuarioService service;
    private final String usuarioActual;

    public MenuUsuarios(UsuarioService service, String usuarioActual) {
        super("USUARIOS", "Volver");
        this.service = service;
        this.usuarioActual = usuarioActual;
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Crear usuario",
                "Cambiar mi contraseña",
                "Listar usuarios",
                "Ver registro de sesiones"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> crear();
            case 2 -> cambiarContrasena();
            case 3 -> mostrarLista(service.listar());
            case 4 -> mostrarLista(service.registroSesiones());
        }
    }

    private void crear() {
        String nombre = Consola.leerTexto("Nombre de usuario: ", 20);
        service.crear(nombre, Consola.leerNuevaContrasena());
        exito("Usuario " + nombre + " creado.");
    }

    private void cambiarContrasena() {
        char[] actual = Consola.leerContrasena("Contraseña actual: ");
        service.cambiarContrasena(usuarioActual, actual, Consola.leerNuevaContrasena());
        exito("Contraseña cambiada.");
    }
}
