package com.teqmed.teqruta.catalogo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record TarifaRequest(
        @Min(value = 500, message = "La tarifa mínima permitida es $500/L")
        @Max(value = 3000, message = "La tarifa máxima permitida es $3.000/L")
        int precioLitro,

        String fuente
) {}
