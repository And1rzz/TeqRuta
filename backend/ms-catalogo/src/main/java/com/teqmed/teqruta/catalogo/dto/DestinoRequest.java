package com.teqmed.teqruta.catalogo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record DestinoRequest(
        @NotBlank(message = "El nombre del destino es obligatorio")
        String nombre,

        @NotBlank(message = "La ciudad es obligatoria")
        String ciudad,

        @Min(value = 1, message = "La distancia oficial debe ser mayor a 0 km")
        int distanciaOficialKm,

        @Min(value = 0, message = "El peaje referencial no puede ser negativo")
        int peajeReferencial,

        Double latitud,
        Double longitud
) {}
