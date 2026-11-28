package com.teqmed.teqruta.usuarios.controller;

import com.teqmed.teqruta.usuarios.dto.AuthResponse;
import com.teqmed.teqruta.usuarios.dto.LoginRequest;
import com.teqmed.teqruta.usuarios.dto.UsuarioResumenDto;
import com.teqmed.teqruta.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Usuarios y Autenticación", description = "Gestión de colaboradores y roles TEQMED SpA")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/health")
    @Operation(summary = "Estado del microservicio ms-usuarios")
    public Map<String, String> health() {
        return Map.of("service", "ms-usuarios", "status", "UP");
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Autenticar colaborador o registrar nuevo colaborador corporativo")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(usuarioService.autenticarORegistrar(request));
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar colaboradores registrados")
    public List<UsuarioResumenDto> listar() {
        return usuarioService.listarUsuarios();
    }

    @PatchMapping("/usuarios/{id}/perfil")
    @Operation(summary = "Actualizar perfil de un colaborador")
    public UsuarioResumenDto cambiarPerfil(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String perfil = body.getOrDefault("perfil", "Técnico");
        return usuarioService.actualizarPerfil(id, perfil);
    }
}
