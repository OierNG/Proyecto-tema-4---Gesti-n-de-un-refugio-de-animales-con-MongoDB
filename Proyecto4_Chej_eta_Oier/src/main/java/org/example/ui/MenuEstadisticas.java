package org.example.ui;

import org.example.dto.EstadisticasAdopciones;
import org.example.dto.EstadisticasRefugio;
import org.example.model.Adopcion;
import org.example.model.Adoptante;
import org.example.service.AdoptanteService;
import org.example.service.EstadisticasService;
import org.example.service.ExportacionService;
import org.example.util.Consola;

import java.time.LocalDate;
import java.util.List;

public class MenuEstadisticas extends MenuBase {

    private final EstadisticasService service;
    private final AdoptanteService adoptanteService;
    private final ExportacionService exportacionService;

    public MenuEstadisticas(EstadisticasService service, AdoptanteService adoptanteService,
                            ExportacionService exportacionService) {
        super("ESTADÍSTICAS", "Volver");
        this.service = service;
        this.adoptanteService = adoptanteService;
        this.exportacionService = exportacionService;
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Histórico de un adoptante",
                "Estadísticas del refugio",
                "Estadísticas de adopciones"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> historico();
            case 2 -> refugio();
            case 3 -> adopciones();
        }
    }

    private void historico() {
        Adoptante adoptante = adoptanteService.buscarPorId(leerId("adoptante"));
        System.out.println("Periodo (pulsa Enter para no poner límite):");
        LocalDate desde = Consola.leerFiltroFecha("Desde");
        LocalDate hasta = Consola.leerFiltroFecha("Hasta");
        List<Adopcion> historico = service.historicoAdoptante(adoptante.getId(), desde, hasta);

        System.out.println("\nSolicitudes y adopciones de " + adoptante.getNombre() + " " + adoptante.getApellidos()
                + " (" + periodo(desde, hasta) + "):");
        mostrarLista(historico);
        if (!historico.isEmpty() && Consola.confirmar("¿Quieres exportarlo?")) {
            exportar(exportacionService, historico, "historico_adoptante_" + adoptante.getId(), "adopcion");
        }
    }

    private void refugio() {
        System.out.println("Periodo (pulsa Enter para no poner límite):");
        LocalDate desde = Consola.leerFiltroFecha("Desde");
        LocalDate hasta = Consola.leerFiltroFecha("Hasta");
        EstadisticasRefugio e = service.refugio(desde, hasta);

        System.out.println("\nPeriodo: " + periodo(desde, hasta));
        System.out.println("Animales acogidos: " + e.animalesAcogidos());
        System.out.println("Adopciones realizadas: " + e.adopcionesRealizadas());
        System.out.println("Especies más habituales:");
        mostrarLista(e.especies());
        System.out.println("\nAnimales por estado (situación actual):");
        mostrarLista(e.animalesPorEstado());
        System.out.println("Animales pendientes de adopción (no adoptados): " + e.animalesPendientes());
        if (Consola.confirmar("¿Quieres exportarlas?")) {
            exportar(exportacionService, e, "estadisticas_refugio");
        }
    }

    private void adopciones() {
        System.out.println("Periodo (pulsa Enter para no poner límite):");
        LocalDate desde = Consola.leerFiltroFecha("Desde");
        LocalDate hasta = Consola.leerFiltroFecha("Hasta");
        EstadisticasAdopciones e = service.adopciones(desde, hasta);

        System.out.println("\nPeriodo: " + periodo(desde, hasta));
        System.out.println("Solicitudes: " + e.solicitudes() + " (pendientes: " + e.pendientes() + ")");
        System.out.printf("Aprobadas: %d (%.1f %% de las resueltas)%n", e.aprobadas(), e.porcentajeAprobadas());
        System.out.printf("Rechazadas: %d (%.1f %% de las resueltas)%n", e.rechazadas(), e.porcentajeRechazadas());
        System.out.println("Tiempo medio desde el ingreso hasta la adopción: " + (e.diasMedioHastaAdopcion() == null
                ? "sin adopciones aprobadas"
                : String.format("%.1f días", e.diasMedioHastaAdopcion())));
        if (Consola.confirmar("¿Quieres exportarlas?")) {
            exportar(exportacionService, e, "estadisticas_adopciones");
        }
    }

    private static String periodo(LocalDate desde, LocalDate hasta) {
        return (desde == null ? "sin límite" : Consola.formatear(desde)) + " - "
                + (hasta == null ? "sin límite" : Consola.formatear(hasta));
    }
}
