package com.teqmed.teqruta.catalogo.config;

import com.teqmed.teqruta.catalogo.model.DestinoEntity;
import com.teqmed.teqruta.catalogo.model.TarifaCombustibleEntity;
import com.teqmed.teqruta.catalogo.model.VehiculoEntity;
import com.teqmed.teqruta.catalogo.repository.DestinoRepository;
import com.teqmed.teqruta.catalogo.repository.TarifaRepository;
import com.teqmed.teqruta.catalogo.repository.VehiculoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedCatalogo(
            DestinoRepository destinoRepo,
            VehiculoRepository vehiculoRepo,
            TarifaRepository tarifaRepo
    ) {
        return args -> {
            if (destinoRepo.count() == 0) {
                destinoRepo.save(new DestinoEntity("Clínica Biobío", "Concepción", 16, 0, -36.7953, -73.0614));
                destinoRepo.save(new DestinoEntity("Hospital G. Grant Benavente", "Concepción", 10, 0, -36.8277, -73.0439));
                destinoRepo.save(new DestinoEntity("Centro de Diálisis Chillán", "Chillán", 204, 5600, -36.6063, -72.1023));
                destinoRepo.save(new DestinoEntity("Clínica Los Ángeles", "Los Ángeles", 252, 6400, -37.4697, -72.3537));
                destinoRepo.save(new DestinoEntity("Hospital H. Henríquez Aravena", "Temuco", 580, 12800, -38.7397, -72.5984));
            }
            if (vehiculoRepo.count() == 0) {
                vehiculoRepo.save(new VehiculoEntity("Citroën Berlingo (ABCD-12)", "Empresa", 14.5));
                vehiculoRepo.save(new VehiculoEntity("Peugeot Partner (FGHI-34)", "Empresa", 15.0));
                vehiculoRepo.save(new VehiculoEntity("Chevrolet Sail (JKLM-56)", "Particular", 12.5));
            }
            if (!tarifaRepo.existsById(1L)) {
                tarifaRepo.save(new TarifaCombustibleEntity(1L, 1320, "Tarifa Base TEQMED Biobío"));
            }
        };
    }
}
