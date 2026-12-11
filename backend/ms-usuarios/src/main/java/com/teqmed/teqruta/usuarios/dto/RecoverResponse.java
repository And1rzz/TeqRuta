package com.teqmed.teqruta.usuarios.dto;

public record RecoverResponse(
        boolean exitoso,
        String codigoDemo,
        String mensaje
) {}
