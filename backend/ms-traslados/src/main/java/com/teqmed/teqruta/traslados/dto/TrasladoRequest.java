package com.teqmed.teqruta.traslados.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TrasladoRequest(
        Long clienteLocalId,

        @NotBlank(message = "El técnico es obligatorio")
        String tecnico,

        @NotBlank(message = "El vehículo es obligatorio")
        String vehiculo,

        @NotBlank(message = "El tipo de vehículo es obligatorio")
        String tipoVehiculo,

        @NotBlank(message = "El destino es obligatorio")
        String destino,

        @NotBlank(message = "La ciudad es obligatoria")
        String ciudad,

        @NotBlank(message = "La hora de inicio es obligatoria")
        String horaInicio,

        @NotBlank(message = "La hora de término es obligatoria")
        String horaFin,

        @Min(value = 1, message = "Kilometraje oficial debe ser > 0")
        int kmOficiales,

        @Min(value = 1, message = "Kilometraje declarado debe ser > 0")
        int kmDeclarados,

        @Min(value = 0, message = "El peaje no puede ser negativo")
        int peaje,

        @Min(value = 500, message = "Tarifa de combustible fuera de rango")
        int tarifaCombustible,

        Double rendimientoKmLitro,
        Integer costoCombustible,
        String ubicacionGps,
        String fotoUri,
        String estadoValidacion,
        String observacionJefatura
) {}
