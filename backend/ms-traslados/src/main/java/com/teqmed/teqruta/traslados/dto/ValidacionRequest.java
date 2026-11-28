package com.teqmed.teqruta.traslados.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidacionRequest(
        @NotBlank(message = "El estado de validación es obligatorio")
        String estadoValidacion,
        String observacionJefatura
) {}
