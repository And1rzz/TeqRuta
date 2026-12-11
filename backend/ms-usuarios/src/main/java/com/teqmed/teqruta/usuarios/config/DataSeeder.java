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
            String claveDemo = UsuarioService.hashClave("123456");

            asegurarUsuario(repo, "Nicolás Ruiz", "n.ruiz@teqmed.cl", claveDemo,
                    "Técnico", "+56 9 8412 3301", "Técnico Biomédico en Terreno");

            asegurarUsuario(repo, "Camila Soto", "c.soto@teqmed.cl", claveDemo,
                    "Jefe Técnico", "+56 9 7731 9042", "Jefa de Servicio Técnico Biobío");

            asegurarUsuario(repo, "Rodrigo Paredes", "finanzas@teqmed.cl", claveDemo,
                    "Finanzas", "+56 9 6520 1184", "Analista de Control y Finanzas");

            asegurarUsuario(repo, "Dirección TEQMED", "admin@teqmed.cl", claveDemo,
                    "Administrador", "+56 41 290 4400", "Administrador General de Plataforma");
        };
    }

    private void asegurarUsuario(
            UsuarioRepository repo,
            String nombre,
            String correo,
            String claveHash,
            String rol,
            String telefono,
            String cargo
    ) {
        repo.findByCorreoIgnoreCase(correo).ifPresentOrElse(existente -> {
            if ("Admin / Finanzas".equalsIgnoreCase(existente.getPerfil())) {
                existente.setPerfil("Administrador");
            }
            if (existente.getTelefono().isBlank()) {
                existente.setTelefono(telefono);
            }
            if (existente.getCargo().isBlank()) {
                existente.setCargo(cargo);
            }
            repo.save(existente);
        }, () -> repo.save(new Usuario(nombre, correo, claveHash, rol, telefono, cargo)));
    }
}
