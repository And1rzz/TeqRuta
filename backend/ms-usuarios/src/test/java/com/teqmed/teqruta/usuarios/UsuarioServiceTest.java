package com.teqmed.teqruta.usuarios;

import com.teqmed.teqruta.usuarios.dto.AuthResponse;
import com.teqmed.teqruta.usuarios.dto.LoginRequest;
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
}
