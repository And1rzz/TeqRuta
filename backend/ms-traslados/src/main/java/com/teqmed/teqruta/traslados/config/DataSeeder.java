package com.teqmed.teqruta.traslados.config;

import com.teqmed.teqruta.traslados.dto.TrasladoRequest;
import com.teqmed.teqruta.traslados.repository.TrasladoRepository;
import com.teqmed.teqruta.traslados.service.TrasladoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedTraslados(TrasladoRepository repo, TrasladoService service) {
        return args -> {
            if (repo.count() == 0) {
                service.registrar(new TrasladoRequest(
                        1001L,
                        "Nicolás Ruiz",
                        "Citroën Berlingo (ABCD-12)",
                        "Empresa",
                        "Clínica Biobío",
                        "Concepción",
                        "08:45",
                        "10:30",
                        16,
                        17,
                        0,
                        1320,
                        14.5,
                        null,
                        "Lat: -36.7953, Lon: -73.0614",
                        "",
                        "Validado",
                        "Mantenimiento preventivo monitor multiparámetro."
                ));

                service.registrar(new TrasladoRequest(
                        1002L,
                        "Camila Soto",
                        "Chevrolet Sail (JKLM-56)",
                        "Particular",
                        "Centro de Diálisis Chillán",
                        "Chillán",
                        "11:00",
                        "15:20",
                        204,
                        260,
                        5600,
                        1320,
                        12.5,
                        null,
                        "Lat: -36.6063, Lon: -72.1023",
                        "",
                        "Pendiente",
                        ""
                ));
            }
        };
    }
}
