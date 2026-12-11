package com.teqmed.teqruta.usuarios.service;

import com.teqmed.teqruta.usuarios.dto.*;
import com.teqmed.teqruta.usuarios.model.Usuario;
import com.teqmed.teqruta.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UsuarioService {

    public static final Set<String> ROLES_OFICIALES = Set.of(
            "Técnico",
            "Jefe Técnico",
            "Finanzas",
            "Administrador"
    );

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public AuthResponse autenticarORegistrar(LoginRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();
        String hashIngresado = hashClave(request.clave());
        String rolNormalizado = normalizarRol(request.perfil());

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
            if (!request.nombre().isBlank()) {
                usuario.setNombre(request.nombre().trim());
            }
            usuario.setPerfil(rolNormalizado);
            usuario = usuarioRepository.save(usuario);
            mensaje = "Sesión autenticada correctamente en ms-usuarios (" + usuario.getPerfil() + ")";
        } else {
            usuario = usuarioRepository.save(new Usuario(
                    request.nombre().trim(),
                    correoNormalizado,
                    hashIngresado,
                    rolNormalizado
            ));
            mensaje = "Colaborador registrado y autenticado en ms-usuarios";
        }

        return construirAuthResponse(usuario, mensaje);
    }

    public AuthResponse registrarUsuario(RegisterRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();
        if (usuarioRepository.findByCorreoIgnoreCase(correoNormalizado).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un colaborador registrado con el correo " + correoNormalizado
            );
        }

        String rolNormalizado = normalizarRol(request.perfil());
        Usuario nuevo = new Usuario(
                request.nombre().trim(),
                correoNormalizado,
                hashClave(request.clave()),
                rolNormalizado,
                request.telefono(),
                request.cargo()
        );
        Usuario guardado = usuarioRepository.save(nuevo);
        return construirAuthResponse(guardado, "Cuenta creada exitosamente en ms-usuarios (" + rolNormalizado + ")");
    }

    public RecoverResponse solicitarRecuperacion(String correo) {
        String correoNormalizado = correo.trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe una cuenta registrada con el correo " + correoNormalizado
                ));

        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuarioRepository.save(usuario);

        return new RecoverResponse(
                true,
                codigo,
                "Código de verificación generado para " + correoNormalizado
        );
    }

    public RecoverResponse confirmarRecuperacion(RecoverConfirmRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe una cuenta registrada con el correo " + correoNormalizado
                ));

        String codigoGuardado = usuario.getCodigoRecuperacion();
        if (codigoGuardado == null || !codigoGuardado.equals(request.codigo().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Código de verificación inválido o expirado"
            );
        }

        usuario.setClaveHash(hashClave(request.nuevaClave()));
        usuario.setCodigoRecuperacion(null);
        usuarioRepository.save(usuario);

        return new RecoverResponse(
                true,
                null,
                "Contraseña restablecida correctamente para " + correoNormalizado
        );
    }

    public List<UsuarioResumenDto> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::aResumenDto)
                .toList();
    }

    public UsuarioResumenDto actualizarDatosUsuario(Long id, UpdatePerfilRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        usuario.setNombre(request.nombre().trim());
        if (request.telefono() != null) {
            usuario.setTelefono(request.telefono().trim());
        }
        if (request.cargo() != null) {
            usuario.setCargo(request.cargo().trim());
        }
        if (request.perfil() != null && !request.perfil().isBlank()) {
            usuario.setPerfil(normalizarRol(request.perfil()));
        }
        if (request.fotoPerfil() != null) {
            usuario.setFotoPerfil(request.fotoPerfil().trim());
        }
        if (request.nuevaClave() != null && !request.nuevaClave().isBlank()) {
            if (request.nuevaClave().length() < 6) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La nueva contraseña debe tener al menos 6 caracteres"
                );
            }
            usuario.setClaveHash(hashClave(request.nuevaClave()));
        }

        return aResumenDto(usuarioRepository.save(usuario));
    }

    public UsuarioResumenDto actualizarPerfil(Long id, String nuevoPerfil) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuario.setPerfil(normalizarRol(nuevoPerfil));
        return aResumenDto(usuarioRepository.save(usuario));
    }

    public void eliminarUsuario(Long id) {
        if (usuarioRepository.count() <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe existir al menos un usuario activo en el sistema"
            );
        }
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    public static String normalizarRol(String perfil) {
        if (perfil == null || perfil.isBlank()) return "Técnico";
        String limpio = perfil.trim();
        if (ROLES_OFICIALES.contains(limpio)) return limpio;
        return switch (limpio.toLowerCase()) {
            case "tecnico", "técnico" -> "Técnico";
            case "jefe", "jefe tecnico", "jefe técnico" -> "Jefe Técnico";
            case "finanzas", "contabilidad" -> "Finanzas";
            case "admin", "administrador", "admin / finanzas" -> "Administrador";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rol no válido. Roles permitidos: Técnico, Jefe Técnico, Finanzas, Administrador"
            );
        };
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

    private AuthResponse construirAuthResponse(Usuario usuario, String mensaje) {
        String token = generarToken(usuario);
        return new AuthResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getPerfil(),
                usuario.getTelefono(),
                usuario.getCargo(),
                usuario.getFotoPerfil(),
                token,
                true,
                mensaje
        );
    }

    private UsuarioResumenDto aResumenDto(Usuario u) {
        return new UsuarioResumenDto(
                u.getId(),
                u.getNombre(),
                u.getCorreo(),
                u.getPerfil(),
                u.getTelefono(),
                u.getCargo(),
                u.getFotoPerfil(),
                u.isActivo()
        );
    }

    private String generarToken(Usuario usuario) {
        String payload = usuario.getId() + ":" + usuario.getCorreo() + ":" + usuario.getPerfil() + ":" + System.currentTimeMillis();
        return "teqruta." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }
}
