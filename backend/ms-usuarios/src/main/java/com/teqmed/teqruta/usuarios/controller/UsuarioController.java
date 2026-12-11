package com.teqmed.teqruta.usuarios.controller;

import com.teqmed.teqruta.usuarios.dto.*;
import com.teqmed.teqruta.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Usuarios y Autenticación", description = "Gestión de colaboradores, 4 roles, registro, recuperación y perfil TEQMED SpA")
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
    @Operation(summary = "Iniciar sesión con credenciales de colaborador")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(usuarioService.autenticarORegistrar(request));
    }

    @PostMapping("/auth/register")
    @Operation(summary = "Registrar un nuevo colaborador con uno de los 4 roles oficiales")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrarUsuario(request));
    }

    @PostMapping("/auth/recover/solicitar")
    @Operation(summary = "Solicitar código de verificación de 6 dígitos para recuperar contraseña")
    public ResponseEntity<RecoverResponse> solicitarRecuperacion(@Valid @RequestBody RecoverSolicitarRequest request) {
        return ResponseEntity.ok(usuarioService.solicitarRecuperacion(request.correo()));
    }

    @PostMapping("/auth/recover")
    @Operation(summary = "Confirmar código de verificación y restablecer contraseña")
    public ResponseEntity<RecoverResponse> confirmarRecuperacion(@Valid @RequestBody RecoverConfirmRequest request) {
        return ResponseEntity.ok(usuarioService.confirmarRecuperacion(request));
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar colaboradores registrados")
    public List<UsuarioResumenDto> listar() {
        return usuarioService.listarUsuarios();
    }

    @PutMapping("/usuarios/{id}")
    @Operation(summary = "Modificar datos del perfil de un colaborador")
    public ResponseEntity<UsuarioResumenDto> actualizarDatos(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePerfilRequest request
    ) {
        return ResponseEntity.ok(usuarioService.actualizarDatosUsuario(id, request));
    }

    @PatchMapping("/usuarios/{id}/perfil")
    @Operation(summary = "Actualizar rol operativo de un colaborador")
    public UsuarioResumenDto cambiarPerfil(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String perfil = body.getOrDefault("perfil", "Técnico");
        return usuarioService.actualizarPerfil(id, perfil);
    }

    @DeleteMapping("/usuarios/{id}")
    @Operation(summary = "Eliminar colaborador por ID")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
