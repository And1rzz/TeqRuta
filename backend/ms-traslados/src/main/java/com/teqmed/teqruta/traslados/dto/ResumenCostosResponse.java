package com.teqmed.teqruta.traslados.dto;

import java.util.List;

public record ResumenCostosResponse(
        int totalTraslados,
        int kmTotales,
        int gastoTotal,
        int totalDesviaciones,
        int pendientesValidacion,
        List<ItemAgrupado> porCliente,
        List<ItemAgrupado> porTecnico,
        List<ItemAgrupado> porVehiculo
) {
    public record ItemAgrupado(
            String nombre,
            int cantidadViajes,
            int kmTotales,
            int costoTotal
    ) {}
}
