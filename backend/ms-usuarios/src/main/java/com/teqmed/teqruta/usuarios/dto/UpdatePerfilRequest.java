package com.teqmed.teqruta.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePerfilRequest(
        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres")
        String nombre,

        String telefono,
        String cargo,
        String perfil,
        String fotoPerfil,
        String nuevaClave
) {}
