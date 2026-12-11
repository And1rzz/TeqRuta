package com.teqmed.teqruta.usuarios.dto;

public record AuthResponse(
        Long id,
        String nombre,
        String correo,
        String perfil,
        String telefono,
        String cargo,
        String fotoPerfil,
        String token,
        boolean autenticado,
        String mensaje
) {}
