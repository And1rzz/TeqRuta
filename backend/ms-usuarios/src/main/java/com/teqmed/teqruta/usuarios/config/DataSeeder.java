package com.teqmed.teqruta.usuarios.config;

import com.teqmed.teqruta.usuarios.model.Usuario;
import com.teqmed.teqruta.usuarios.repository.UsuarioRepository;
import com.teqmed.teqruta.usuarios.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsuarios(UsuarioRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                String claveDemo = UsuarioService.hashClave("123456");
                repo.save(new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", claveDemo, "Técnico"));
                repo.save(new Usuario("Camila Soto", "c.soto@teqmed.cl", claveDemo, "Jefe Técnico"));
                repo.save(new Usuario("Gerencia Finanzas", "admin@teqmed.cl", claveDemo, "Admin / Finanzas"));
            }
        };
    }
}
