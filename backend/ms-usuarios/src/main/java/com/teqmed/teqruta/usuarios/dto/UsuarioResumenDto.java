package com.teqmed.teqruta.usuarios.dto;

public record UsuarioResumenDto(
        Long id,
        String nombre,
        String correo,
        String perfil,
        boolean activo
) {}
