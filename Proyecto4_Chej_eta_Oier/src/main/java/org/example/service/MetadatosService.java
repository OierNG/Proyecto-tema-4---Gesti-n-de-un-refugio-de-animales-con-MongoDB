package org.example.service;

import org.example.dto.MetadatosBD;
import org.example.repository.MetadatosRepository;

public class MetadatosService {

    private final MetadatosRepository repository;

    public MetadatosService(MetadatosRepository repository) {
        this.repository = repository;
    }

    public MetadatosBD obtener() {
        return repository.obtener();
    }
}
