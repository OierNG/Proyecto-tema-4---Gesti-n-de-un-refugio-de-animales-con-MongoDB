package org.example;

import org.example.repository.AdopcionRepository;
import org.example.repository.AdoptanteRepository;
import org.example.repository.AnimalRepository;
import org.example.repository.EstadisticasRepository;
import org.example.repository.MetadatosRepository;
import org.example.repository.RefugioRepository;
import org.example.repository.SesionRepository;
import org.example.repository.UsuarioRepository;
import org.example.service.AdopcionService;
import org.example.service.AdoptanteService;
import org.example.service.AnimalService;
import org.example.service.EstadisticasService;
import org.example.service.ExportacionService;
import org.example.service.MetadatosService;
import org.example.service.RefugioService;
import org.example.service.UsuarioService;
import org.example.ui.Login;
import org.example.ui.MenuAdopciones;
import org.example.ui.MenuAdoptantes;
import org.example.ui.MenuAnimales;
import org.example.ui.MenuEstadisticas;
import org.example.ui.MenuMetadatos;
import org.example.ui.MenuPrincipal;
import org.example.ui.MenuRefugio;
import org.example.ui.MenuUsuarios;
import org.example.util.MongoUtil;

public class Main {

    public static void main(String[] args) {
        System.out.println("""
                ║     REFUGIO DE ANIMALES     ║""");

        // Acceso con usuario y contraseña antes de conectar con la base de datos
        UsuarioService usuarioService = new UsuarioService(new UsuarioRepository(), new SesionRepository());
        String usuario;
        try {
            usuario = new Login(usuarioService).iniciar();
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            return;
        }
        if (usuario == null) {
            System.out.println("Demasiados intentos fallidos. Saliendo de la aplicación.");
            return;
        }

        try {
            arrancar(usuarioService, usuario);
        } finally {
            try {
                usuarioService.cerrarSesion(usuario);
            } catch (Exception e) {
                System.out.println("Aviso: " + e.getMessage());
            }
        }
    }

    private static void arrancar(UsuarioService usuarioService, String usuario) {
        System.out.println("Conectando con MongoDB...");

        try {
            MongoUtil.inicializar();
        } catch (Exception e) {
            System.out.println("ERROR: no se pudo conectar con MongoDB en localhost:27017. ¿Está arrancado el servidor?");
            MongoUtil.cerrar();
            return;
        }

        try {
            // Construcción de dependencias: repository → service → menú
            AnimalRepository animalRepository = new AnimalRepository();
            AdoptanteRepository adoptanteRepository = new AdoptanteRepository();
            AdopcionRepository adopcionRepository = new AdopcionRepository();

            AnimalService animalService = new AnimalService(animalRepository, adopcionRepository);
            AdoptanteService adoptanteService = new AdoptanteService(adoptanteRepository, adopcionRepository);
            AdopcionService adopcionService = new AdopcionService(adopcionRepository, animalRepository, adoptanteRepository);
            RefugioService refugioService = new RefugioService(new RefugioRepository());
            MetadatosService metadatosService = new MetadatosService(new MetadatosRepository());
            EstadisticasService estadisticasService = new EstadisticasService(new EstadisticasRepository(), adopcionRepository);
            ExportacionService exportacionService = new ExportacionService();

            refugioService.crearSiNoExiste();

            MenuPrincipal menuPrincipal = new MenuPrincipal(
                    refugioService,
                    new MenuAnimales(animalService, exportacionService),
                    new MenuAdoptantes(adoptanteService, adopcionService, exportacionService),
                    new MenuAdopciones(adopcionService, exportacionService),
                    new MenuRefugio(refugioService),
                    new MenuMetadatos(metadatosService, exportacionService),
                    new MenuEstadisticas(estadisticasService, adoptanteService, exportacionService),
                    new MenuUsuarios(usuarioService, usuario)
            );

            menuPrincipal.mostrar();
            System.out.println("¡Hasta pronto!");
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        } finally {
            MongoUtil.cerrar();
        }
    }
}
