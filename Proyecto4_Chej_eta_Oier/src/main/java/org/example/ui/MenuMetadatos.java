package org.example.ui;

import org.example.dto.MetadatosBD;
import org.example.dto.MetadatosColeccion;
import org.example.service.ExportacionService;
import org.example.service.MetadatosService;
import org.example.util.Consola;

import java.nio.file.Path;

public class MenuMetadatos extends MenuBase {

    private final MetadatosService service;
    private final ExportacionService exportacionService;

    public MenuMetadatos(MetadatosService service, ExportacionService exportacionService) {
        super("METADATOS DE LA BASE DE DATOS", "Volver");
        this.service = service;
        this.exportacionService = exportacionService;
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Base de datos",
                "Colecciones",
                "Índices",
                "Exportar metadatos (JSON / XML)"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        MetadatosBD metadatos = service.obtener();
        switch (opcion) {
            case 1 -> baseDatos(metadatos);
            case 2 -> mostrarLista(metadatos.colecciones());
            case 3 -> indices(metadatos);
            case 4 -> exportar(metadatos);
        }
    }

    private void baseDatos(MetadatosBD metadatos) {
        System.out.println("Nombre: " + metadatos.nombre());
        System.out.println("Colecciones: " + metadatos.colecciones().size());
        int indices = 0;
        for (MetadatosColeccion coleccion : metadatos.colecciones()) {
            System.out.println("  " + coleccion.nombre());
            indices += coleccion.indices().size();
        }
        System.out.println("Índices: " + indices);
    }

    private void indices(MetadatosBD metadatos) {
        for (MetadatosColeccion coleccion : metadatos.colecciones()) {
            System.out.println("\n" + coleccion.nombre() + ":");
            mostrarLista(coleccion.indices());
        }
    }

    private void exportar(MetadatosBD metadatos) {
        int formato = Consola.leerEntero("Formato (1 = JSON, 2 = XML): ", 1, 2);
        Path fichero = formato == 1
                ? exportacionService.exportarJSON(metadatos, "metadatos")
                : exportacionService.exportarXML(metadatos, "metadatos");
        exito("Exportado en: " + fichero.toAbsolutePath());
    }
}
