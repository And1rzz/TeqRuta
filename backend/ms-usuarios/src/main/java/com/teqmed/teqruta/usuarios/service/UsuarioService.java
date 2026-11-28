package com.teqmed.teqruta.usuarios.service;

import com.teqmed.teqruta.usuarios.dto.AuthResponse;
import com.teqmed.teqruta.usuarios.dto.LoginRequest;
import com.teqmed.teqruta.usuarios.dto.UsuarioResumenDto;
import com.teqmed.teqruta.usuarios.model.Usuario;
import com.teqmed.teqruta.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public AuthResponse autenticarORegistrar(LoginRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();
        String hashIngresado = hashClave(request.clave());

        Optional<Usuario> existente = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado);
        Usuario usuario;
        String mensaje;

        if (existente.isPresent()) {
            usuario = existente.get();
            if (!usuario.getClaveHash().equals(hashIngresado)) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Contraseña incorrecta para " + correoNormalizado
                );
            }
            // Permite actualizar nombre/perfil activo durante la sesión
            usuario.setNombre(request.nombre().trim());
            usuario.setPerfil(request.perfil().trim());
            usuario = usuarioRepository.save(usuario);
            mensaje = "Sesión autenticada correctamente en ms-usuarios";
        } else {
            usuario = usuarioRepository.save(new Usuario(
                    request.nombre().trim(),
                    correoNormalizado,
                    hashIngresado,
                    request.perfil().trim()
            ));
            mensaje = "Colaborador registrado y autenticado en ms-usuarios";
        }

        String token = generarToken(usuario);
        return new AuthResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getPerfil(),
                token,
                true,
                mensaje
        );
    }

    public List<UsuarioResumenDto> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> new UsuarioResumenDto(u.getId(), u.getNombre(), u.getCorreo(), u.getPerfil(), u.isActivo()))
                .toList();
    }

    public UsuarioResumenDto actualizarPerfil(Long id, String nuevoPerfil) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuario.setPerfil(nuevoPerfil.trim());
        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioResumenDto(guardado.getId(), guardado.getNombre(), guardado.getCorreo(), guardado.getPerfil(), guardado.isActivo());
    }

    public static String hashClave(String clavePlana) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(("teqruta-salt:" + clavePlana).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private String generarToken(Usuario usuario) {
        String payload = usuario.getId() + ":" + usuario.getCorreo() + ":" + usuario.getPerfil() + ":" + System.currentTimeMillis();
        return "teqruta." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }
}
