package com.teqmed.teqruta.usuarios;

import com.teqmed.teqruta.usuarios.dto.*;
import com.teqmed.teqruta.usuarios.model.Usuario;
import com.teqmed.teqruta.usuarios.repository.UsuarioRepository;
import com.teqmed.teqruta.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void loginExitosoConUsuarioExistente() {
        Usuario existente = new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", UsuarioService.hashClave("123456"), "Técnico");
        existente.setId(1L);
        when(usuarioRepository.findByCorreoIgnoreCase("n.ruiz@teqmed.cl")).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse resp = usuarioService.autenticarORegistrar(
                new LoginRequest("Nicolás Ruiz", "n.ruiz@teqmed.cl", "123456", "Jefe Técnico")
        );

        assertTrue(resp.autenticado());
        assertEquals("Jefe Técnico", resp.perfil());
        assertNotNull(resp.token());
    }

    @Test
    void loginFallidoConClaveIncorrectaLanzaUnauthorized() {
        Usuario existente = new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", UsuarioService.hashClave("123456"), "Técnico");
        when(usuarioRepository.findByCorreoIgnoreCase("n.ruiz@teqmed.cl")).thenReturn(Optional.of(existente));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                usuarioService.autenticarORegistrar(
                        new LoginRequest("Nicolás Ruiz", "n.ruiz@teqmed.cl", "claveMala", "Técnico")
                )
        );

        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void registrarUsuarioNuevoCreaCuentaConRolFinanzas() {
        when(usuarioRepository.findByCorreoIgnoreCase("nuevo@teqmed.cl")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        AuthResponse resp = usuarioService.registrarUsuario(
                new RegisterRequest("María Pérez", "nuevo@teqmed.cl", "clave123", "Finanzas", "+56912345678", "Analista")
        );

        assertTrue(resp.autenticado());
        assertEquals("Finanzas", resp.perfil());
        assertEquals(10L, resp.id());
    }

    @Test
    void registrarUsuarioDuplicadoLanzaConflict409() {
        Usuario existente = new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", UsuarioService.hashClave("123456"), "Técnico");
        when(usuarioRepository.findByCorreoIgnoreCase("n.ruiz@teqmed.cl")).thenReturn(Optional.of(existente));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                usuarioService.registrarUsuario(
                        new RegisterRequest("Nicolás Ruiz", "n.ruiz@teqmed.cl", "123456", "Técnico", "", "")
                )
        );

        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void flujoCompletoRecuperarContrasenaActualizaHash() {
        Usuario existente = new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", UsuarioService.hashClave("123456"), "Técnico");
        when(usuarioRepository.findByCorreoIgnoreCase("n.ruiz@teqmed.cl")).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        RecoverResponse solicitud = usuarioService.solicitarRecuperacion("n.ruiz@teqmed.cl");
        assertTrue(solicitud.exitoso());
        assertNotNull(solicitud.codigoDemo());
        assertEquals(6, solicitud.codigoDemo().length());

        RecoverResponse confirmacion = usuarioService.confirmarRecuperacion(
                new RecoverConfirmRequest("n.ruiz@teqmed.cl", solicitud.codigoDemo(), "nuevaClave99")
        );
        assertTrue(confirmacion.exitoso());
        assertEquals(UsuarioService.hashClave("nuevaClave99"), existente.getClaveHash());
        assertNull(existente.getCodigoRecuperacion());
    }

    @Test
    void confirmarRecuperacionConCodigoIncorrectoLanzaBadRequest() {
        Usuario existente = new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", UsuarioService.hashClave("123456"), "Técnico");
        existente.setCodigoRecuperacion("654321");
        when(usuarioRepository.findByCorreoIgnoreCase("n.ruiz@teqmed.cl")).thenReturn(Optional.of(existente));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                usuarioService.confirmarRecuperacion(
                        new RecoverConfirmRequest("n.ruiz@teqmed.cl", "000000", "nuevaClave99")
                )
        );

        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void actualizarDatosUsuarioModificaNombreTelefonoYCargo() {
        Usuario existente = new Usuario("Nicolás Ruiz", "n.ruiz@teqmed.cl", UsuarioService.hashClave("123456"), "Técnico");
        existente.setId(1L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResumenDto actualizado = usuarioService.actualizarDatosUsuario(
                1L,
                new UpdatePerfilRequest("Nicolás Andrés Ruiz", "+56999998888", "Técnico Senior", "Administrador", "", "")
        );

        assertEquals("Nicolás Andrés Ruiz", actualizado.nombre());
        assertEquals("+56999998888", actualizado.telefono());
        assertEquals("Administrador", actualizado.perfil());
    }

    @Test
    void eliminarUsuarioValidoEliminaPorId() {
        when(usuarioRepository.count()).thenReturn(4L);
        when(usuarioRepository.existsById(2L)).thenReturn(true);

        usuarioService.eliminarUsuario(2L);

        verify(usuarioRepository).deleteById(2L);
    }
}
